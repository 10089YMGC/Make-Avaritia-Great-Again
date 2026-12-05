package com.ymgc.maga.tool;

import com.ymgc.maga.Main;
import com.ymgc.maga.config.GearSettings;
import com.ymgc.maga.config.SettingsManager;
import morph.avaritia.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import java.util.ArrayList;
import java.util.List;

public final class WorldBreaker {

    public static final float MAX_DIG_SPEED = 1.0E6F;

    private WorldBreaker() {
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() == ModItems.infinity_pickaxe;
    }

    public static boolean isHeld(EntityPlayer player) {
        return player != null && isPickaxe(player.getHeldItemMainhand());
    }

    public static boolean isHammer(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.getBoolean("hammer");
    }

    public static float digSpeed(int level) {
        switch (level) {
            case 1:
                return 10.0F;
            case 2:
                return 50.0F;
            case 3:
                return 250.0F;
            case 4:
                return 2000.0F;
            case 5:
            default:
                return MAX_DIG_SPEED;
        }
    }

    public static boolean isAvaritiaHammerBreak(EntityPlayer player, IBlockState state) {
        if (player == null || player.capabilities.isCreativeMode) {
            return false;
        }
        if (!isHammer(player.getHeldItemMainhand())) {
            return false;
        }
        Material material = state.getMaterial();
        return material == Material.ROCK || material == Material.IRON;
    }

    public static boolean isNonBlockState(IBlockState state) {
        Material material = state.getMaterial();
        return material == Material.AIR
                || material == Material.WATER
                || material == Material.LAVA
                || material == Material.FIRE
                || material == Material.PORTAL;
    }

    public static ItemStack silkDrop(IBlockState state) {
        if (state == null || isNonBlockState(state)) {
            return null;
        }
        Block block = state.getBlock();
        Item item = Item.getItemFromBlock(block);
        if (item == null || item == Items.AIR) {
            return null;
        }
        return new ItemStack(item, 1, block.damageDropped(state));
    }

    public static boolean harvest(EntityPlayer player, World world, BlockPos pos) {
        return breakBlock(player, world, pos, true, true, null);
    }

    public static boolean breakAoe(EntityPlayer player, World world, BlockPos pos) {
        return breakBlock(player, world, pos, false, false, null);
    }

    public static boolean breakAoeInto(EntityPlayer player, World world, BlockPos pos, java.util.Collection<ItemStack> out) {
        return breakBlock(player, world, pos, false, false, out);
    }

    private static boolean breakBlock(EntityPlayer player, World world, BlockPos pos, boolean withEvent,
                                      boolean effects, java.util.Collection<ItemStack> out) {
        if (player == null || world == null || world.isRemote) {
            return false;
        }

        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block.isAir(state, world, pos) || isNonBlockState(state)) {
            return false;
        }

        GearSettings settings = SettingsManager.get(player);
        boolean creative = player.capabilities.isCreativeMode;
        boolean allowDrops = settings.pickDrops && !creative;

        int exp = 0;
        if (withEvent) {
            if (!(player instanceof EntityPlayerMP)) {
                return false;
            }
            try {
                exp = ForgeHooks.onBlockBreakEvent(world, ((EntityPlayerMP) player).interactionManager.getGameType(),
                        (EntityPlayerMP) player, pos);
            } catch (Throwable t) {
                return false;
            }
            if (exp == -1) {
                return false;
            }
            state = world.getBlockState(pos);
            block = state.getBlock();
            if (block.isAir(state, world, pos) || isNonBlockState(state)) {
                return false;
            }
        }

        List<ItemStack> drops = new ArrayList<>();
        if (allowDrops) {
            ItemStack tool = player.getHeldItemMainhand();
            boolean silk = EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0;
            if (silk) {
                ItemStack silkStack = silkDrop(state);
                if (silkStack != null) {
                    drops.add(silkStack);
                }
            } else {
                int fortune = 0;
                try {
                    fortune = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, tool);
                } catch (Throwable ignored) {
                }
                try {
                    drops.addAll(block.getDrops(world, pos, state, fortune));
                } catch (Throwable t) {
                    Main.LOGGER.debug("Failed {} Caught", block.getRegistryName(), t);
                }
                if (drops.isEmpty()) {
                    Item item = Item.getItemFromBlock(block);
                    if (item != null && item != Items.AIR) {
                        drops.add(new ItemStack(item, 1, block.damageDropped(state)));
                    }
                }
            }
        }

        if (withEvent && !allowDrops) {
            Item item = Item.getItemFromBlock(block);
            if (item == null || item == Items.AIR) {
                return false;
            }
        }

        TileEntity tile = world.getTileEntity(pos);
        if (effects) {
            world.playEvent(player, 2001, pos, Block.getStateId(state));
        }
        try {
            block.onBlockHarvested(world, pos, state, player);
        } catch (Throwable ignored) {
        }

        boolean removed = false;
        try {
            removed = block.removedByPlayer(state, world, pos, player, true);
        } catch (Throwable ignored) {
        }
        if (!removed) {
            IBlockState current = world.getBlockState(pos);
            if (current.getBlock() == block) {
                try {
                    world.setBlockToAir(pos);
                } catch (Throwable ignored) {
                }
                current = world.getBlockState(pos);
                removed = current.getBlock().isAir(current, world, pos);
            } else {
                removed = true;
            }
        }
        if (!removed) {
            return false;
        }

        try {
            block.onPlayerDestroy(world, pos, state);
        } catch (Throwable ignored) {
        }
        if (tile != null) {
            try {
                world.removeTileEntity(pos);
            } catch (Throwable ignored) {
            }
        }

        if (out != null) {
            out.addAll(drops);
        } else {
            for (ItemStack drop : drops) {
                if (drop != null && !drop.isEmpty()) {
                    Block.spawnAsEntity(world, pos, drop);
                }
            }
        }

        if (allowDrops && exp > 0) {
            try {
                block.dropXpOnBlockBreak(world, pos, exp);
            } catch (Throwable ignored) {
            }
        } else if (allowDrops && !withEvent) {
            try {
                int blockExp = block.getExpDrop(state, world, pos, 0);
                if (blockExp > 0) {
                    block.dropXpOnBlockBreak(world, pos, blockExp);
                }
            } catch (Throwable ignored) {
            }
        }
        return true;
    }
}
