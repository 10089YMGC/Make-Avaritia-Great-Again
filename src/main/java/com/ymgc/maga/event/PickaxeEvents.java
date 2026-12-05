package com.ymgc.maga.event;

import com.ymgc.maga.config.GearSettings;
import com.ymgc.maga.config.SettingsManager;
import com.ymgc.maga.tool.WorldBreaker;
import morph.avaritia.item.ItemMatterCluster;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PickaxeEvents {

    private static final int FORTUNE_LEVEL = 10;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        EntityPlayer player = event.getEntityPlayer();
        if (!WorldBreaker.isHeld(player)) {
            return;
        }
        float speed = WorldBreaker.digSpeed(SettingsManager.get(player).pickSpeedLevel);
        if (event.getNewSpeed() < speed) {
            event.setNewSpeed(speed);
        }
    }

    @SubscribeEvent
    public void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        if (WorldBreaker.isHeld(event.getEntityPlayer()) && !event.canHarvest()) {
            event.setCanHarvest(true);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        EntityPlayer player = event.player;
        if (player == null || player.world == null || player.world.isRemote) {
            return;
        }
        ItemStack stack = player.getHeldItemMainhand();
        if (!WorldBreaker.isPickaxe(stack)) {
            return;
        }
        GearSettings settings = SettingsManager.get(player);
        if (settings.pickSilkTouch) {
            removeEnchant(stack, Enchantments.FORTUNE);
            ensureEnchant(stack, Enchantments.SILK_TOUCH, 1);
        } else {
            removeEnchant(stack, Enchantments.SILK_TOUCH);
            ensureEnchant(stack, Enchantments.FORTUNE, FORTUNE_LEVEL);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        World world = event.getWorld();
        if (world == null || world.isRemote) {
            return;
        }
        EntityPlayer player = event.getEntityPlayer();
        if (!WorldBreaker.isHeld(player)) {
            return;
        }
        BlockPos pos = event.getPos();
        IBlockState state = world.getBlockState(pos);
        if (state.getMaterial() == Material.AIR) {
            return;
        }
        boolean creative = player.capabilities.isCreativeMode;
        if (!creative && state.getBlockHardness(world, pos) >= 0.0F) {
            return;
        }
        WorldBreaker.harvest(player, world, pos);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        EntityPlayer player = event.getHarvester();
        if (player == null || event.getWorld() == null || event.getWorld().isRemote) {
            return;
        }
        if (!WorldBreaker.isHeld(player)) {
            return;
        }
        GearSettings settings = SettingsManager.get(player);
        if (!settings.pickDrops || player.capabilities.isCreativeMode) {
            event.getDrops().clear();
            event.setDropChance(0.0F);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        World world = event.getWorld();
        if (world == null || world.isRemote || event.isCanceled()) {
            return;
        }
        EntityPlayer player = event.getPlayer();
        if (!WorldBreaker.isHeld(player)) {
            return;
        }
        GearSettings settings = SettingsManager.get(player);
        boolean creative = player.capabilities.isCreativeMode;

        if (!settings.pickDrops || creative) {
            event.setExpToDrop(0);
        }

        ItemStack stack = player.getHeldItemMainhand();
        if (!WorldBreaker.isHammer(stack)) {
            return;
        }
        int diameter = settings.hammerRadius;
        if (diameter <= 1) {
            return;
        }

        int half = diameter / 2;
        int low = -half;
        int high = diameter - half - 1;
        BlockPos center = event.getPos();

        boolean cluster = settings.hammerClusters && settings.pickDrops && !creative;
        Set<ItemStack> collected = cluster ? new HashSet<>() : null;

        for (int dx = low; dx <= high; dx++) {
            for (int dy = low; dy <= high; dy++) {
                for (int dz = low; dz <= high; dz++) {
                    BlockPos target = center.add(dx, dy, dz);
                    if (cluster) {
                        WorldBreaker.breakAoeInto(player, world, target, collected);
                    } else {
                        WorldBreaker.breakAoe(player, world, target);
                    }
                }
            }
        }

        if (cluster && !collected.isEmpty()) {
            boolean spawned = false;
            try {
                List<ItemStack> results = ItemMatterCluster.makeClusters(mergeStacks(collected));
                if (results != null) {
                    for (ItemStack result : results) {
                        if (result != null && !result.isEmpty()) {
                            Block.spawnAsEntity(world, center, result);
                            spawned = true;
                        }
                    }
                }
            } catch (Throwable ignored) {
                spawned = false;
            }
            if (!spawned) {
                for (ItemStack stack2 : collected) {
                    if (stack2 != null && !stack2.isEmpty()) {
                        Block.spawnAsEntity(world, center, stack2);
                    }
                }
            }
        }
    }

    private static Set<ItemStack> mergeStacks(Set<ItemStack> input) {
        java.util.Map<String, ItemStack> merged = new java.util.LinkedHashMap<>();
        for (ItemStack stack : input) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            String key = String.valueOf(stack.getItem().getRegistryName()) + '|' + stack.getMetadata()
                    + '|' + String.valueOf(stack.getTagCompound());
            ItemStack existing = merged.get(key);
            if (existing == null) {
                merged.put(key, stack.copy());
            } else {
                existing.setCount(Math.min(existing.getMaxStackSize(), existing.getCount() + stack.getCount()));
            }
        }
        return new java.util.LinkedHashSet<>(merged.values());
    }

    private static void ensureEnchant(ItemStack stack, Enchantment enchantment, int level) {
        if (EnchantmentHelper.getEnchantmentLevel(enchantment, stack) == level) {
            return;
        }
        removeEnchant(stack, enchantment);
        stack.addEnchantment(enchantment, level);
    }

    private static void removeEnchant(ItemStack stack, Enchantment enchantment) {
        NBTTagList list = stack.getEnchantmentTagList();
        if (list == null) {
            return;
        }
        boolean changed = false;
        for (int i = list.tagCount() - 1; i >= 0; i--) {
            if (Enchantment.getEnchantmentByID(list.getCompoundTagAt(i).getShort("id")) == enchantment) {
                list.removeTag(i);
                changed = true;
            }
        }
        if (changed && list.tagCount() == 0) {
            stack.getTagCompound().removeTag("ench");
        }
    }
}
