package com.ymgc.maga.kill;

import com.ymgc.maga.MagaConfig;
import com.ymgc.maga.sword.InfinitySword;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.ForgeEventFactory;

public final class KillExecutor {

    private KillExecutor() {
    }

    public static boolean isDying(EntityLivingBase target) {
        return target == null
                || target.isDead
                || target.getHealth() <= 0.0F
                || DeathHelper.isDeathFlag(target);
    }

    public static void strike(EntityPlayer player, EntityLivingBase target) {
        if (target == null || target.isDead || player == null) {
            return;
        }
        if (com.ymgc.maga.gear.InfinityArmor.isWearingFullSet(target)) {
            attackOnce(player, target, InfinitySword.damageSource(player));
            return;
        }
        if (isDying(target)) {
            KillManager.watch(target, player);
            return;
        }

        DamageSource source = InfinitySword.damageSource(player);

        attackOnce(player, target, source);

        if (!isDying(target)) {
            target.setEntityInvulnerable(false);
            attackOnce(player, target, source);
        }

        if (!isDying(target)) {
            forceDeath(target, player, source);
        }

        KillManager.watch(target, player);
    }

    private static void attackOnce(EntityPlayer player, EntityLivingBase target, DamageSource source) {
        try {
            target.hurtResistantTime = 0;
            target.attackEntityFrom(source, InfinitySword.damageFor(target));
        } catch (Throwable t) {
            com.ymgc.maga.Main.LOGGER.warn("ERRORS DAMAGE {}", target.getClass().getName(), t);
        }
    }

    public static void forceDeath(EntityLivingBase target, EntityPlayer killer, DamageSource source) {
        if (target == null || target.isDead) {
            return;
        }
        if (com.ymgc.maga.gear.InfinityArmor.isWearingFullSet(target)) {
            return;
        }
        try {
            target.setEntityInvulnerable(false);
            target.hurtResistantTime = 0;
            target.maxHurtResistantTime = 0;
            DeathHelper.markPlayerKill(target, killer);
            if (killer != null) {
                target.getCombatTracker().trackDamage(source, Math.max(target.getHealth(), 1.0F), target.getMaxHealth());
            }

            target.setHealth(0.0F);
            if (target.getHealth() > 0.0F) {
                DeathHelper.zeroHealthRaw(target);
            }
            if (target.getHealth() > 0.0F) {
                KillManager.watch(target, killer);
                return;
            }

            target.onDeath(source);

            if (!DeathHelper.isDeathFlag(target)) {
                completeDeath(target, killer, source);
            }
        } catch (Throwable t) {
            com.ymgc.maga.Main.LOGGER.warn("ERROR KILL {}", target.getClass().getName(), t);
        }
    }

    private static void completeDeath(EntityLivingBase target, EntityPlayer killer, DamageSource source) {
        DeathHelper.setDeathFlag(target, true);
        try {
            target.getCombatTracker().reset();
        } catch (Throwable ignored) {
        }

        if (killer != null) {
            try {
                killer.onKillEntity(target);
            } catch (Throwable ignored) {
            }
        }

        if (!target.world.isRemote && target.world.getGameRules().getBoolean("doMobLoot")
                && (killer == null || com.ymgc.maga.config.SettingsManager.get(killer).swordDrops)) {
            int looting = 0;
            try {
                looting = ForgeHooks.getLootingLevel(target, killer, source);
            } catch (Throwable ignored) {
            }
            target.captureDrops = true;
            target.capturedDrops.clear();
            DeathHelper.dropLoot(target, true, looting, source);
            target.captureDrops = false;
            try {
                if (!ForgeHooks.onLivingDrops(target, source, target.capturedDrops, looting, true)) {
                    for (EntityItem item : target.capturedDrops) {
                        target.world.spawnEntity(item);
                    }
                }
            } catch (Throwable ignored) {
            }
            target.capturedDrops.clear();
        }

        target.world.setEntityState(target, (byte) 3);
    }

    public static void finishCorpse(EntityLivingBase target, EntityPlayer killer) {
        if (target == null || target.isDead) {
            return;
        }
        try {
            if (!target.world.isRemote && !(target instanceof EntityPlayer)
                    && target.world.getGameRules().getBoolean("doMobLoot")
                    && (killer == null || com.ymgc.maga.config.SettingsManager.get(killer).swordExp)) {
                int xp = DeathHelper.getExperiencePoints(target, killer);
                xp = ForgeEventFactory.getExperienceDrop(target, killer, xp);
                while (xp > 0) {
                    int split = EntityXPOrb.getXPSplit(xp);
                    xp -= split;
                    target.world.spawnEntity(new EntityXPOrb(target.world, target.posX, target.posY, target.posZ, split));
                }
            }
        } catch (Throwable ignored) {
        }
        target.setDead();
    }

    public static void erase(EntityLivingBase target) {
        if (target == null) {
            return;
        }
        try {
            Entity entity = target;
            entity.setDead();
        } catch (Throwable ignored) {
        }
    }
}
