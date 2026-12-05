package com.ymgc.maga.event;

import com.ymgc.maga.MagaConfig;
import com.ymgc.maga.config.GearSettings;
import com.ymgc.maga.config.SettingsManager;
import com.ymgc.maga.gear.InfinityArmor;
import com.ymgc.maga.network.MagaNetwork;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class GearEvents {

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        EntityPlayer player = event.player;
        if (player == null || player.world == null || player.world.isRemote) {
            return;
        }
        if (!MagaConfig.infinityGearEnabled) {
            return;
        }
        InfinityArmor.apply(player, SettingsManager.get(player));
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();
        if (player.world == null || player.isSpectator()
                || !com.ymgc.maga.gear.InfinityArmor.hasChestplate(player)) {
            return;
        }
        if (SettingsManager.get(player).chestPenetration) {
            player.noClip = true;
            player.onGround = false;
        }
    }

    @SubscribeEvent
    public void onLoggedIn(PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.player;
            GearSettings settings = SettingsManager.get(player);
            MagaNetwork.CHANNEL.sendTo(new MagaNetwork.MessageSettingsS2C(settings), player);
        }
    }

    @SubscribeEvent
    public void onLoggedOut(PlayerLoggedOutEvent event) {
        SettingsManager.forget(event.player);
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        SettingsManager.copyForRespawn(event.getOriginal(), event.getEntityPlayer());
        if (event.getEntityPlayer() instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
            MagaNetwork.CHANNEL.sendTo(new MagaNetwork.MessageSettingsS2C(SettingsManager.get(player)), player);
        }
    }
}
