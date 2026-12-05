package com.ymgc.maga.event;

import com.ymgc.maga.MagaConfig;
import com.ymgc.maga.gear.InfinityArmor;
import com.ymgc.maga.sword.InfinitySword;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ArmorEvents {

    private static final Map<UUID, Long> LAST_SWORD_HIT = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingAttack(LivingAttackEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if (!InfinityArmor.isWearingFullSet(victim) || victim.world == null || victim.world.isRemote) {
            return;
        }
        if (!InfinitySword.isKillSource(event.getSource())) {
            event.setCanceled(true);
            return;
        }

        UUID id = victim.getUniqueID();
        long now = victim.world.getTotalWorldTime();
        Long last = LAST_SWORD_HIT.get(id);
        if (last != null && last.longValue() == now) {
            event.setCanceled(true);
            return;
        }
        LAST_SWORD_HIT.put(id, Long.valueOf(now));

        if (event.isCanceled()) {
            event.setCanceled(false);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if (!InfinityArmor.isWearingFullSet(victim)) {
            return;
        }
        if (InfinitySword.isKillSource(event.getSource())) {
            if (event.isCanceled()) {
                event.setCanceled(false);
            }
            event.setAmount(swordDamage());
            return;
        }
        event.setCanceled(true);
        event.setAmount(0.0F);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDamage(LivingDamageEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if (!InfinityArmor.isWearingFullSet(victim)) {
            return;
        }
        if (InfinitySword.isKillSource(event.getSource())) {
            if (event.isCanceled()) {
                event.setCanceled(false);
            }
            event.setAmount(swordDamage());
            return;
        }
        event.setCanceled(true);
        event.setAmount(0.0F);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDeath(LivingDeathEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if (!InfinityArmor.isWearingFullSet(victim)) {
            return;
        }
        event.setCanceled(true);
        victim.deathTime = 0;
        victim.setHealth(victim.getMaxHealth());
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
        if (!InfinityArmor.isWearingFullSet(player)) {
            return;
        }
        float max = player.getMaxHealth();
        if (player.getHealth() <= 0.0F) {
            player.deathTime = 0;
            player.setHealth(max);
        } else if (player.getHealth() < max) {
            player.setHealth(Math.min(max, player.getHealth() + 1.0F));
        }
    }

    private static float swordDamage() {
        double value = MagaConfig.armorSwordDamage;
        if (value < 0.0D) {
            value = 0.0D;
        }
        return (float) value;
    }
}
