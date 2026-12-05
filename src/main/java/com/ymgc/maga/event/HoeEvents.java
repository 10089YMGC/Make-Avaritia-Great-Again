package com.ymgc.maga.event;

import com.ymgc.maga.MagaConfig;
import com.ymgc.maga.gear.InfinityHoe;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class HoeEvents {

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        if (world == null || world.isRemote) {
            return;
        }
        EntityPlayer player = event.getEntityPlayer();
        if (!InfinityHoe.isHeld(player)) {
            return;
        }
        BlockPos pos = event.getPos();
        IBlockState state = world.getBlockState(pos);
        if (InfinityHoe.tryHarvest(player, world, pos, state, EnumHand.MAIN_HAND)) {
            event.setCanceled(true);
            return;
        }
        if (InfinityHoe.tryTill(player, world, pos, state, event.getFace(), EnumHand.MAIN_HAND)) {
            event.setCanceled(true);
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
        if (!InfinityHoe.isHeld(player) || MagaConfig.cropRadius <= 0) {
            return;
        }
        int level = com.ymgc.maga.config.SettingsManager.get(player).hoeGrowth;
        if (level <= 0) {
            return;
        }
        int interval = growthInterval(level);
        if (player.world.getTotalWorldTime() % interval != 0) {
            return;
        }
        InfinityHoe.growAround(player, MagaConfig.cropRadius, growthStep(level));
    }

    private static int growthInterval(int level) {
        switch (level) {
            case 1:
                return 40;
            case 2:
                return 30;
            case 3:
                return 20;
            case 4:
                return 20;
            case 5:
            default:
                return 20;
        }
    }

    private static int growthStep(int level) {
        if (level >= 5) {
            return 99;
        }
        if (level >= 4) {
            return 3;
        }
        if (level >= 3) {
            return 2;
        }
        return 1;
    }
}
