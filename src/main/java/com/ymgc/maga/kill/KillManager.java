package com.ymgc.maga.kill;

import com.ymgc.maga.MagaConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class KillManager {

    private static final Map<EntityLivingBase, Watch> WATCHES = new IdentityHashMap<>();

    private KillManager() {
    }

    public static final class Watch {
        final EntityPlayer killer;
        int age;
        int attempts;
        boolean dying;
        boolean deathBodyHandled;
        int lastDeathTime = -1;
        int frozenTicks;

        Watch(EntityPlayer killer) {
            this.killer = killer;
        }
    }

    public static void watch(EntityLivingBase target, EntityPlayer killer) {
        if (target == null || target.world == null || target.isDead) {
            return;
        }
        if (com.ymgc.maga.gear.InfinityArmor.isWearingFullSet(target)) {
            return;
        }
        if (!WATCHES.containsKey(target)) {
            WATCHES.put(target, new Watch(killer));
        }
    }

    public static boolean isTracked(EntityLivingBase target) {
        return target != null && WATCHES.containsKey(target);
    }

    public static void clearWorld(World world) {
        Iterator<Map.Entry<EntityLivingBase, Watch>> it = WATCHES.entrySet().iterator();
        while (it.hasNext()) {
            EntityLivingBase entity = it.next().getKey();
            if (entity == null || entity.world == null || entity.world == world || entity.isDead) {
                it.remove();
            }
        }
    }

    public static void clearAll() {
        WATCHES.clear();
    }

    public static void tick() {
        if (WATCHES.isEmpty()) {
            return;
        }
        List<Map.Entry<EntityLivingBase, Watch>> snapshot = new ArrayList<>(WATCHES.entrySet());
        for (Map.Entry<EntityLivingBase, Watch> entry : snapshot) {
            EntityLivingBase target = entry.getKey();
            Watch watch = entry.getValue();

            if (target == null || target.world == null || target.isDead) {
                WATCHES.remove(target);
                continue;
            }

            watch.age++;
            if (watch.age > 400) {
                WATCHES.remove(target);
                continue;
            }

            boolean isPlayer = target instanceof EntityPlayer;

            if (!KillExecutor.isDying(target)) {
                if (isPlayer && watch.dying) {
                    WATCHES.remove(target);
                    continue;
                }
                watch.dying = false;
                if (watch.attempts++ >= MagaConfig.maxKillAttempts) {
                    KillExecutor.erase(target);
                    WATCHES.remove(target);
                    continue;
                }
                KillExecutor.strike(watch.killer, target);
                continue;
            }

            if (!watch.dying) {
                watch.dying = true;
                if (isPlayer) {
                    WATCHES.remove(target);
                    continue;
                }
            }

            if (!watch.deathBodyHandled && !DeathHelper.isDeathFlag(target)) {
                watch.deathBodyHandled = true;
                KillExecutor.forceDeath(target, watch.killer,
                        com.ymgc.maga.sword.InfinitySword.damageSource(watch.killer));
            }

            if (target.getHealth() > 0.0F) {
                target.setHealth(0.0F);
                if (target.getHealth() > 0.0F) {
                    DeathHelper.zeroHealthRaw(target);
                }
            }

            if (target.deathTime == watch.lastDeathTime) {
                watch.frozenTicks++;
            } else {
                watch.frozenTicks = 0;
                watch.lastDeathTime = target.deathTime;
            }
            if (MagaConfig.frozenCorpseTicks > 0 && watch.frozenTicks > MagaConfig.frozenCorpseTicks
                    && !DeathHelper.hasCustomDeathAnimation(target)) {
                KillExecutor.finishCorpse(target, watch.killer);
                WATCHES.remove(target);
            }
        }
    }
}
