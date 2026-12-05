package com.ymgc.maga.config;

import com.ymgc.maga.MagaConfig;
import net.minecraft.nbt.NBTTagCompound;

public final class GearSettings {

    public int swordRadius = 12;
    public boolean swordDrops = true;
    public boolean swordExp = true;
    public boolean swordShiftHitsPlayers = false;

    public boolean bowNoGravity = true;
    public boolean bowArrowRain = true;

    public boolean bowExplosion = false;

    public int bowExplosionRadius = 4;

    public int bowDrawSpeed = 3;

    public int bowAimBox = 0;

    public boolean bowPhaseBlocks = false;

    public boolean bowPierceEntities = false;

    public int pickSpeedLevel = 5;
    public boolean pickSilkTouch = false;
    public boolean pickDrops = true;
    public int hammerRadius = 16;
    public boolean hammerClusters = true;

    public boolean helmetNightVision = true;
    public boolean helmetFeed = true;

    public boolean chestClearDebuffs = true;
    public boolean chestClearBuffs = false;
    public boolean chestAllowFlight = true;
    public int chestFlySpeed = 1;
    public boolean chestNoInertia = false;
    public int chestVerticalSpeed = 0;
    public boolean chestLockFlight = false;
    public boolean chestPenetration = false;

    public boolean legsNoLiquidInertia = false;
    public boolean legsNoSneakSlow = true;

    public int bootsJump = 0;
    public int bootsSpeed = 0;
    public boolean bootsAutoStep = true;

    public int hoeGrowth = 5;

    public void clamp() {
        swordRadius = clampInt(swordRadius, MagaConfig.swordRadiusMin, MagaConfig.swordRadiusMax);
        pickSpeedLevel = clampInt(pickSpeedLevel, MagaConfig.digSpeedMin, MagaConfig.digSpeedMax);
        hammerRadius = clampInt(hammerRadius, MagaConfig.hammerRadiusMin, MagaConfig.hammerRadiusMax);
        chestFlySpeed = clampInt(chestFlySpeed, MagaConfig.flySpeedMin, MagaConfig.flySpeedMax);
        chestVerticalSpeed = clampInt(chestVerticalSpeed, MagaConfig.verticalSpeedMin, MagaConfig.verticalSpeedMax);
        bootsJump = clampInt(bootsJump, MagaConfig.jumpMin, MagaConfig.jumpMax);
        bootsSpeed = clampInt(bootsSpeed, MagaConfig.bootsSpeedMin, MagaConfig.bootsSpeedMax);
        bowExplosionRadius = clampInt(bowExplosionRadius, MagaConfig.explosionRadiusMin, MagaConfig.explosionRadiusMax);
        bowDrawSpeed = clampInt(bowDrawSpeed, MagaConfig.bowDrawSpeedMin, MagaConfig.bowDrawSpeedMax);
        bowAimBox = clampInt(bowAimBox, MagaConfig.aimBoxMin, MagaConfig.aimBoxMax);
        hoeGrowth = clampInt(hoeGrowth, MagaConfig.hoeGrowthMin, MagaConfig.hoeGrowthMax);
    }

    private static int clampInt(int value, int min, int max) {
        if (min > max) {
            int swap = min;
            min = max;
            max = swap;
        }
        return Math.max(min, Math.min(max, value));
    }

    public void copyFrom(GearSettings other) {
        if (other == null) {
            return;
        }
        swordRadius = other.swordRadius;
        swordDrops = other.swordDrops;
        swordExp = other.swordExp;
        swordShiftHitsPlayers = other.swordShiftHitsPlayers;
        bowNoGravity = other.bowNoGravity;
        bowArrowRain = other.bowArrowRain;
        bowExplosion = other.bowExplosion;
        bowExplosionRadius = other.bowExplosionRadius;
        bowDrawSpeed = other.bowDrawSpeed;
        bowAimBox = other.bowAimBox;
        bowPhaseBlocks = other.bowPhaseBlocks;
        bowPierceEntities = other.bowPierceEntities;
        pickSpeedLevel = other.pickSpeedLevel;
        pickSilkTouch = other.pickSilkTouch;
        pickDrops = other.pickDrops;
        hammerRadius = other.hammerRadius;
        hammerClusters = other.hammerClusters;
        helmetNightVision = other.helmetNightVision;
        helmetFeed = other.helmetFeed;
        chestClearDebuffs = other.chestClearDebuffs;
        chestClearBuffs = other.chestClearBuffs;
        chestAllowFlight = other.chestAllowFlight;
        chestFlySpeed = other.chestFlySpeed;
        chestNoInertia = other.chestNoInertia;
        chestVerticalSpeed = other.chestVerticalSpeed;
        chestLockFlight = other.chestLockFlight;
        chestPenetration = other.chestPenetration;
        legsNoLiquidInertia = other.legsNoLiquidInertia;
        legsNoSneakSlow = other.legsNoSneakSlow;
        bootsJump = other.bootsJump;
        bootsSpeed = other.bootsSpeed;
        bootsAutoStep = other.bootsAutoStep;
        hoeGrowth = other.hoeGrowth;
    }

    public void write(NBTTagCompound tag) {
        tag.setInteger("swordRadius", swordRadius);
        tag.setBoolean("swordDrops", swordDrops);
        tag.setBoolean("swordExp", swordExp);
        tag.setBoolean("swordShiftPlayers", swordShiftHitsPlayers);
        tag.setBoolean("bowNoGravity", bowNoGravity);
        tag.setBoolean("bowArrowRain", bowArrowRain);
        tag.setBoolean("bowExplosion", bowExplosion);
        tag.setInteger("bowExplosionRadius", bowExplosionRadius);
        tag.setInteger("bowDrawSpeed", bowDrawSpeed);
        tag.setInteger("bowAimBox", bowAimBox);
        tag.setBoolean("bowPhaseBlocks", bowPhaseBlocks);
        tag.setBoolean("bowPierceEntities", bowPierceEntities);
        tag.setInteger("pickSpeed", pickSpeedLevel);
        tag.setBoolean("pickSilk", pickSilkTouch);
        tag.setBoolean("pickDrops", pickDrops);
        tag.setInteger("hammerRadius", hammerRadius);
        tag.setBoolean("hammerClusters", hammerClusters);
        tag.setBoolean("helmetNV", helmetNightVision);
        tag.setBoolean("helmetFeed", helmetFeed);
        tag.setBoolean("chestClearDebuff", chestClearDebuffs);
        tag.setBoolean("chestClearBuff", chestClearBuffs);
        tag.setBoolean("chestFlight", chestAllowFlight);
        tag.setInteger("chestFlySpeed", chestFlySpeed);
        tag.setBoolean("chestNoInertia", chestNoInertia);
        tag.setInteger("chestVertical", chestVerticalSpeed);
        tag.setBoolean("chestLockFlight", chestLockFlight);
        tag.setBoolean("chestPenetration", chestPenetration);
        tag.setBoolean("legsNoLiquid", legsNoLiquidInertia);
        tag.setBoolean("legsNoSneak", legsNoSneakSlow);
        tag.setInteger("bootsJump", bootsJump);
        tag.setInteger("bootsSpeed", bootsSpeed);
        tag.setBoolean("bootsAutoStep", bootsAutoStep);
        tag.setInteger("hoeGrowth", hoeGrowth);
    }

    public void read(NBTTagCompound tag) {
        swordRadius = tag.getInteger("swordRadius");
        swordDrops = tag.getBoolean("swordDrops");
        swordExp = tag.getBoolean("swordExp");
        swordShiftHitsPlayers = tag.getBoolean("swordShiftPlayers");
        if (tag.hasKey("bowNoGravity")) {
            bowNoGravity = tag.getBoolean("bowNoGravity");
        }
        if (tag.hasKey("bowArrowRain")) {
            bowArrowRain = tag.getBoolean("bowArrowRain");
        }
        if (tag.hasKey("bowExplosion")) {
            bowExplosion = tag.getBoolean("bowExplosion");
        }
        if (tag.hasKey("bowExplosionRadius")) {
            bowExplosionRadius = tag.getInteger("bowExplosionRadius");
        }
        if (tag.hasKey("bowDrawSpeed")) {
            bowDrawSpeed = tag.getInteger("bowDrawSpeed");
        }
        if (tag.hasKey("bowAimBox")) {
            bowAimBox = tag.getInteger("bowAimBox");
        }
        if (tag.hasKey("bowPhaseBlocks")) {
            bowPhaseBlocks = tag.getBoolean("bowPhaseBlocks");
        }
        if (tag.hasKey("bowPierceEntities")) {
            bowPierceEntities = tag.getBoolean("bowPierceEntities");
        }
        pickSpeedLevel = tag.getInteger("pickSpeed");
        pickSilkTouch = tag.getBoolean("pickSilk");
        pickDrops = tag.getBoolean("pickDrops");
        hammerRadius = tag.getInteger("hammerRadius");
        hammerClusters = tag.getBoolean("hammerClusters");
        helmetNightVision = tag.getBoolean("helmetNV");
        helmetFeed = tag.getBoolean("helmetFeed");
        chestClearDebuffs = tag.getBoolean("chestClearDebuff");
        chestClearBuffs = tag.getBoolean("chestClearBuff");
        chestAllowFlight = tag.getBoolean("chestFlight");
        chestFlySpeed = tag.getInteger("chestFlySpeed");
        chestNoInertia = tag.getBoolean("chestNoInertia");
        chestVerticalSpeed = tag.getInteger("chestVertical");
        chestLockFlight = tag.getBoolean("chestLockFlight");
        chestPenetration = tag.getBoolean("chestPenetration");
        legsNoLiquidInertia = tag.getBoolean("legsNoLiquid");
        legsNoSneakSlow = tag.getBoolean("legsNoSneak");
        bootsJump = tag.getInteger("bootsJump");
        bootsSpeed = tag.getInteger("bootsSpeed");
        bootsAutoStep = tag.getBoolean("bootsAutoStep");
        hoeGrowth = tag.getInteger("hoeGrowth");
    }
}
