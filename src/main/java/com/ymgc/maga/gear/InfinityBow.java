package com.ymgc.maga.gear;

import morph.avaritia.init.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public final class InfinityBow {

    public static final String TAG_INFINITY_ARROW = "maga.infinity_arrow";

    public static final String TAG_RAIN_ARROW = "maga.rain_arrow";

    public static final double BASE_DAMAGE = 20.0D;

    public static final float ARROW_DAMAGE = 1.0E35F;

    private InfinityBow() {
    }

    public static boolean isBow(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() == ModItems.infinity_bow;
    }

    public static boolean isHeld(EntityPlayer player) {
        return player != null && (isBow(player.getHeldItemMainhand()) || isBow(player.getHeldItemOffhand()));
    }

    public static void mark(EntityArrow arrow, boolean noGravity) {
        arrow.setNoGravity(noGravity);
        arrow.getEntityData().setBoolean(TAG_INFINITY_ARROW, true);
    }

    public static void markRain(EntityArrow arrow) {
        arrow.setNoGravity(false);
        arrow.getEntityData().setBoolean(TAG_INFINITY_ARROW, true);
        arrow.getEntityData().setBoolean(TAG_RAIN_ARROW, true);
    }

    public static boolean isMarked(Entity entity) {
        if (!(entity instanceof EntityArrow)) {
            return false;
        }
        try {
            return ((EntityArrow) entity).getEntityData().getBoolean(TAG_INFINITY_ARROW);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isRainArrow(Entity entity) {
        if (!(entity instanceof EntityArrow)) {
            return false;
        }
        try {
            return ((EntityArrow) entity).getEntityData().getBoolean(TAG_RAIN_ARROW);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
