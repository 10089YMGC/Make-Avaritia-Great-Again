package com.ymgc.maga.sword;

import com.google.common.collect.ImmutableSet;
import com.ymgc.maga.MagaConfig;
import morph.avaritia.init.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;

import java.util.Set;

public final class InfinitySword {

    public static final String DAMAGE_TYPE = "infinity_sword";

    public static final int LOOTING_LEVEL = 10;

    private static final Set<String> KILL_TYPES = ImmutableSet.of("player", "infinity", DAMAGE_TYPE);

    private InfinitySword() {
    }

    public static boolean isSword(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() == ModItems.infinity_sword;
    }

    public static boolean isHeld(EntityPlayer player) {
        return player != null && (isSword(player.getHeldItemMainhand()) || isSword(player.getHeldItemOffhand()));
    }

    public static boolean isHeldMainHand(EntityPlayer player) {
        return player != null && isSword(player.getHeldItemMainhand());
    }

    public static DamageSource damageSource(EntityPlayer player) {
        return new EntityDamageSource(DAMAGE_TYPE, player)
                .setDamageBypassesArmor()
                .setDamageIsAbsolute()
                .setDamageAllowedInCreativeMode();
    }

    public static boolean isKillSource(DamageSource source) {
        if (source == null) {
            return false;
        }
        String type = source.getDamageType();
        if (!KILL_TYPES.contains(type)) {
            return false;
        }
        Entity trueSource = source.getTrueSource();
        if (!(trueSource instanceof EntityPlayer)) {
            return false;
        }
        EntityPlayer player = (EntityPlayer) trueSource;
        if (!isHeld(player)) {
            return false;
        }
        Entity immediate = source.getImmediateSource();
        return immediate == null || immediate == player || "infinity".equals(type);
    }

    public static float damageFor(EntityLivingBase target) {
        double hp = 20.0D;
        try {
            hp = target == null ? 20.0D : Math.max(1.0D, target.getMaxHealth());
        } catch (Throwable ignored) {
        }
        double value = Math.max(MagaConfig.swordDamage, hp * 1000.0D);
        if (value > 1.0E37D) {
            value = 1.0E37D;
        }
        if (value < 1.0D) {
            value = 1.0D;
        }
        return (float) value;
    }
}
