package com.ymgc.maga.kill;

import com.ymgc.maga.Main;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public final class DeathHelper {

    private static Field fDead;
    private static Field fRecentlyHit;
    private static Field fAttackingPlayer;
    private static Method mDropLoot;
    private static Method mExperience;

    static {
        fDead = findField(EntityLivingBase.class, "dead", "field_70729_aU");
        fRecentlyHit = findField(EntityLivingBase.class, "recentlyHit", "field_70718_bc");
        fAttackingPlayer = findField(EntityLivingBase.class, "attackingPlayer", "field_70717_bb");
        mDropLoot = findMethod(EntityLivingBase.class, new String[]{"dropLoot", "func_184610_a"},
                boolean.class, int.class, DamageSource.class);
        mExperience = findMethod(EntityLivingBase.class, new String[]{"getExperiencePoints", "func_70693_a"},
                EntityPlayer.class);
    }

    private DeathHelper() {
    }

    public static void report() {
        Main.LOGGER.info("dead={}, recentlyHit={}, attackingPlayer={}, dropLoot={}, experience={}",
                fDead != null, fRecentlyHit != null, fAttackingPlayer != null, mDropLoot != null, mExperience != null);
    }

    public static boolean isDeathFlag(EntityLivingBase entity) {
        if (fDead == null) {
            return false;
        }
        try {
            return fDead.getBoolean(entity);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setDeathFlag(EntityLivingBase entity, boolean value) {
        if (fDead == null) {
            return;
        }
        try {
            fDead.setBoolean(entity, value);
        } catch (Throwable ignored) {
        }
    }

    public static void markPlayerKill(EntityLivingBase entity, EntityPlayer player) {
        if (player == null) {
            return;
        }
        try {
            if (fRecentlyHit != null) {
                fRecentlyHit.setInt(entity, 100);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (fAttackingPlayer != null) {
                fAttackingPlayer.set(entity, player);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean dropLoot(EntityLivingBase entity, boolean wasRecentlyHit, int looting, DamageSource source) {
        if (mDropLoot == null) {
            return false;
        }
        try {
            mDropLoot.invoke(entity, wasRecentlyHit, looting, source);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getExperiencePoints(EntityLivingBase entity, EntityPlayer player) {
        if (mExperience == null) {
            return 0;
        }
        try {
            Object value = mExperience.invoke(entity, player);
            return value instanceof Integer ? (Integer) value : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean zeroHealthRaw(EntityLivingBase entity) {
        if (entity.getHealth() <= 0.0F) {
            return true;
        }
        try {
            float current = entity.getHealth();
            EntityDataManager manager = entity.getDataManager();
            List<EntityDataManager.DataEntry<?>> entries = manager.getAll();
            DataParameter<?> candidate = null;
            int matches = 0;
            for (EntityDataManager.DataEntry<?> entry : entries) {
                Object value = entry.getValue();
                if (value instanceof Float && Math.abs(((Float) value) - current) < 1.0E-4F) {
                    candidate = entry.getKey();
                    matches++;
                }
            }
            if (candidate == null || matches != 1) {
                return false;
            }
            manager.set((DataParameter) candidate, Float.valueOf(0.0F));
            return entity.getHealth() <= 0.0F;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final java.util.Map<Class<?>, Boolean> CUSTOM_DEATH_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    public static boolean hasCustomDeathAnimation(EntityLivingBase entity) {
        Class<?> type = entity.getClass();
        Boolean cached = CUSTOM_DEATH_CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        boolean custom = false;
        for (Class<?> c = type; c != null && c != EntityLivingBase.class; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (method.getParameterCount() != 0) {
                    continue;
                }
                String name = method.getName();
                if ("onDeathUpdate".equals(name) || "func_70609_aI".equals(name)) {
                    custom = true;
                    break;
                }
            }
            if (custom) {
                break;
            }
        }
        CUSTOM_DEATH_CACHE.put(type, custom);
        return custom;
    }

    private static Field findField(Class<?> owner, String... names) {
        for (String name : names) {
            try {
                Field field = owner.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> owner, String[] names, Class<?>... params) {
        for (String name : names) {
            try {
                Method method = owner.getDeclaredMethod(name, params);
                method.setAccessible(true);
                return method;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
