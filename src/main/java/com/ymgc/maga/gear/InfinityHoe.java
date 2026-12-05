package com.ymgc.maga.gear;

import morph.avaritia.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockStem;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.List;

public final class InfinityHoe {

    private InfinityHoe() {
    }

    public static boolean isHoe(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() == ModItems.infinity_hoe;
    }

    public static boolean isHeld(EntityPlayer player) {
        return player != null && isHoe(player.getHeldItemMainhand());
    }

    public static boolean tryTill(EntityPlayer player, World world, BlockPos pos, IBlockState state,
                                  EnumFacing face, EnumHand hand) {
        if (face == null || face == EnumFacing.DOWN) {
            return false;
        }
        if (!world.isAirBlock(pos.up())) {
            return false;
        }
        Block block = state.getBlock();
        boolean tillable = block == Blocks.GRASS || block == Blocks.GRASS_PATH
                || (block == Blocks.DIRT && state.getValue(BlockDirt.VARIANT) != BlockDirt.DirtType.PODZOL);
        if (!tillable) {
            return false;
        }

        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(pos, face, stack)) {
            return false;
        }
        if (ForgeEventFactory.onHoeUse(stack, player, world, pos) != -1) {
            return false;
        }

        IBlockState farmland = Blocks.FARMLAND.getDefaultState()
                .withProperty(BlockFarmland.MOISTURE, Integer.valueOf(7));
        world.setBlockState(pos, farmland, 11);
        world.playSound(null, pos, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
        player.swingArm(hand);
        return true;
    }

    public static boolean tryHarvest(EntityPlayer player, World world, BlockPos pos, IBlockState state, EnumHand hand) {
        IBlockState mature = matureState(state);
        if (mature == null) {
            return false;
        }
        Block block = state.getBlock();

        if (!state.equals(mature)) {
            world.setBlockState(pos, mature, 2);
        }

        int fortune = 0;
        try {
            fortune = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.FORTUNE, player);
        } catch (Throwable ignored) {
        }

        List<ItemStack> drops;
        try {
            drops = block.getDrops(world, pos, mature, fortune);
        } catch (Throwable t) {
            drops = java.util.Collections.emptyList();
        }

        for (ItemStack drop : drops) {
            if (drop == null || drop.isEmpty() || isSeed(drop)) {
                continue;
            }
            Block.spawnAsEntity(world, pos, drop);
        }
        player.swingArm(hand);
        world.playSound(null, pos, SoundEvents.BLOCK_GRASS_BREAK, SoundCategory.BLOCKS, 0.6F, 1.4F);
        return true;
    }

    private static boolean isSeed(ItemStack stack) {
        return stack.getItem() == net.minecraft.init.Items.WHEAT_SEEDS
                || stack.getItem() == net.minecraft.init.Items.BEETROOT_SEEDS;
    }

    public static boolean isCrop(IBlockState state) {
        Block block = state.getBlock();
        return block instanceof BlockCrops || block instanceof BlockNetherWart
                || block instanceof BlockStem || block instanceof BlockCocoa;
    }

    public static IBlockState grownState(IBlockState state, int step) {
        if (step <= 0) {
            return null;
        }
        Block block = state.getBlock();
        if (block instanceof BlockCrops) {
            BlockCrops crops = (BlockCrops) block;
            int age = ((Integer) state.getValue(BlockCrops.AGE)).intValue();
            int max = crops.getMaxAge();
            if (age >= max) {
                return null;
            }
            return crops.withAge(Math.min(max, age + step));
        }
        if (block instanceof BlockNetherWart) {
            int age = ((Integer) state.getValue(BlockNetherWart.AGE)).intValue();
            if (age >= 3) {
                return null;
            }
            return state.withProperty(BlockNetherWart.AGE, Integer.valueOf(Math.min(3, age + step)));
        }
        if (block instanceof BlockStem) {
            int age = ((Integer) state.getValue(BlockStem.AGE)).intValue();
            if (age >= 7) {
                return null;
            }
            return state.withProperty(BlockStem.AGE, Integer.valueOf(Math.min(7, age + step)));
        }
        if (block instanceof BlockCocoa) {
            int age = ((Integer) state.getValue(BlockCocoa.AGE)).intValue();
            if (age >= 2) {
                return null;
            }
            return state.withProperty(BlockCocoa.AGE, Integer.valueOf(Math.min(2, age + step)));
        }
        return null;
    }

    public static IBlockState grownState(IBlockState state) {
        return grownState(state, 99);
    }

    private static IBlockState matureState(IBlockState state) {
        Block block = state.getBlock();
        if (block instanceof BlockCrops) {
            return ((BlockCrops) block).withAge(((BlockCrops) block).getMaxAge());
        }
        if (block instanceof BlockNetherWart) {
            return state.withProperty(BlockNetherWart.AGE, Integer.valueOf(3));
        }
        if (block instanceof BlockCocoa) {
            return state.withProperty(BlockCocoa.AGE, Integer.valueOf(2));
        }
        return null;
    }

    public static int growAround(EntityPlayer player, int radius, int step) {
        World world = player.world;
        if (world.isRemote || radius <= 0 || step <= 0) {
            return 0;
        }
        BlockPos center = new BlockPos(player.posX, player.posY, player.posZ);
        BlockPos min = center.add(-radius, -3, -radius);
        BlockPos max = center.add(radius, 3, radius);
        int grown = 0;
        for (BlockPos.MutableBlockPos cursor : BlockPos.getAllInBoxMutable(min, max)) {
            IBlockState state = world.getBlockState(cursor);
            if (!isCrop(state)) {
                continue;
            }
            BlockPos pos = cursor.toImmutable();
            IBlockState next = grownState(state, step);
            if (next != null) {
                world.setBlockState(pos, next, 2);
                state = next;
                grown++;
            }
            if (state.getBlock() instanceof BlockStem) {
                for (int i = 0; i < 4; i++) {
                    try {
                        state.getBlock().updateTick(world, pos, state, world.rand);
                    } catch (Throwable ignored) {
                        break;
                    }
                }
            }
        }
        return grown;
    }
}
