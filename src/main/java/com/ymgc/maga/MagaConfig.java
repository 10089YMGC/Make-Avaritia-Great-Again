package com.ymgc.maga;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class MagaConfig {

    private static final String COMBAT = "1_combat";
    private static final String SWEEP = "2_sweep";
    private static final String KILL = "3_guaranteed_kill";
    private static final String BREAKER = "4_world_breaker";
    private static final String GEAR = "5_infinity_gear";
    private static final String LIMITS = "6_limits";

    public static double swordDamage = 1.0E15D;

    public static double attackSpeedBonus = 4.0D;

    public static boolean killPlayers = true;

    public static boolean sweepEnabled = true;

    public static double sweepRadius = 12.0D;

    public static int sweepCooldown = 10;

    public static boolean sweepHitPlayers = false;

    public static boolean sweepFriendlyFire = false;

    public static boolean sweepOnBlockClick = true;

    public static int maxKillAttempts = 40;

    public static int frozenCorpseTicks = 60;

    public static boolean breakerAoeInHammerMode = false;

    public static double armorSwordDamage = 10.0D;

    public static int cropRadius = 8;

    public static int cropInterval = 20;

    public static boolean infinityGearEnabled = true;

    public static int swordRadiusMin = 4;
    public static int swordRadiusMax = 32;
    public static int hammerRadiusMin = 1;
    public static int hammerRadiusMax = 32;
    public static int digSpeedMin = 1;
    public static int digSpeedMax = 5;
    public static int flySpeedMin = 0;
    public static int flySpeedMax = 5;
    public static int verticalSpeedMin = 0;
    public static int verticalSpeedMax = 5;
    public static int jumpMin = 0;
    public static int jumpMax = 10;
    public static int bootsSpeedMin = 0;
    public static int bootsSpeedMax = 10;
    public static int explosionRadiusMin = 1;
    public static int explosionRadiusMax = 10;
    public static int bowDrawSpeedMin = 1;
    public static int bowDrawSpeedMax = 5;
    public static int aimBoxMin = 0;
    public static int aimBoxMax = 100;
    public static int hoeGrowthMin = 0;
    public static int hoeGrowthMax = 5;

    public static void load(File file) {
        Configuration cfg = new Configuration(file);
        try {
            cfg.load();

            swordDamage = cfg.getFloat("swordDamage", COMBAT, (float) swordDamage, 0.0F, Float.MAX_VALUE,
                    "寰宇支配之剑的攻击力。默认 1e15，足以击杀任何生物。");
            attackSpeedBonus = cfg.getFloat("attackSpeedBonus", COMBAT, (float) attackSpeedBonus, 0.0F, 1024.0F,
                    "手持寰宇支配之剑时额外增加的攻击速度（原版玩家基础为 4.0）。设为 0 表示不修改。");
            killPlayers = cfg.getBoolean("killPlayers", COMBAT, killPlayers,
                    "左键直接攻击玩家时是否也能击杀。");

            sweepEnabled = cfg.getBoolean("enabled", SWEEP, sweepEnabled,
                    "是否启用右键范围抹除。");
            sweepRadius = cfg.getFloat("radius", SWEEP, (float) sweepRadius, 1.0F, 128.0F,
                    "右键范围抹除的半径（格）。");
            sweepCooldown = cfg.getInt("cooldown", SWEEP, sweepCooldown, 0, 72000,
                    "右键范围抹除的冷却时间（tick，20 tick = 1 秒）。");
            sweepHitPlayers = cfg.getBoolean("hitPlayers", SWEEP, sweepHitPlayers,
                    "右键范围抹除是否波及玩家。建议保持 false 以免误杀。");
            sweepFriendlyFire = cfg.getBoolean("friendlyFire", SWEEP, sweepFriendlyFire,
                    "右键范围抹除是否波及友方（同队伍、自己驯服的生物）。");
            sweepOnBlockClick = cfg.getBoolean("onBlockClick", SWEEP, sweepOnBlockClick,
                    "对着方块右键时是否也触发范围抹除。设为 false 则只能对着空气右键。");

            maxKillAttempts = cfg.getInt("maxAttempts", KILL, maxKillAttempts, 1, 2000,
                    "目标顽固不死时，最多连续尝试击杀多少 tick，超过后直接清除实体。");
            frozenCorpseTicks = cfg.getInt("frozenCorpseTicks", KILL, frozenCorpseTicks, 0, 2000,
                    "死亡动画被卡住多少 tick 后强制结算经验并移除实体。");

            breakerAoeInHammerMode = cfg.getBoolean("hammerAoeOnUnbreakable", BREAKER, breakerAoeInHammerMode,
                    "锤子形态下挖基岩等不可破坏方块时，是否交给无尽贪婪自己的 16x16 范围破坏。\n"
                            + "false（默认）= 只破坏点中的一格，掉落方块本身；true = 范围破坏，掉落会合并成物质团。");

            armorSwordDamage = cfg.getFloat("armorSwordDamage", COMBAT, (float) armorSwordDamage, 0.0F, 2048.0F,
                    "寰宇支配之剑攻击穿满无尽套装的玩家时的固定伤害（默认 10）。");

            cropRadius = cfg.getInt("cropRadius", GEAR, cropRadius, 0, 32,
                    "地蕴复生之锄让周围农作物成熟的半径（格）。0 = 关闭。");
            cropInterval = cfg.getInt("cropInterval", GEAR, cropInterval, 1, 1200,
                    "地蕴复生之锄让周围农作物成熟的间隔（tick，20 tick = 1 秒）。");

            infinityGearEnabled = cfg.getBoolean("enabled", GEAR, infinityGearEnabled,
                    "是否启用无尽套装强化。关闭后恢复无尽贪婪原本的套装行为。");

            swordRadiusMin = cfg.getInt("swordRadiusMin", LIMITS, swordRadiusMin, 0, 64, "剑范围半径下限");
            swordRadiusMax = cfg.getInt("swordRadiusMax", LIMITS, swordRadiusMax, 0, 64, "剑范围半径上限");
            hammerRadiusMin = cfg.getInt("hammerRadiusMin", LIMITS, hammerRadiusMin, 1, 64, "锤子范围半径下限");
            hammerRadiusMax = cfg.getInt("hammerRadiusMax", LIMITS, hammerRadiusMax, 1, 64, "锤子范围半径上限");
            digSpeedMin = cfg.getInt("digSpeedMin", LIMITS, digSpeedMin, 1, 5, "镐子挖掘速度等级下限");
            digSpeedMax = cfg.getInt("digSpeedMax", LIMITS, digSpeedMax, 1, 5, "镐子挖掘速度等级上限");
            flySpeedMax = cfg.getInt("flySpeedMax", LIMITS, flySpeedMax, 1, 10, "飞行速度等级上限");
            flySpeedMin = 0;
            verticalSpeedMin = cfg.getInt("verticalSpeedMin", LIMITS, verticalSpeedMin, 0, 10, "纵向速度等级下限");
            verticalSpeedMax = cfg.getInt("verticalSpeedMax", LIMITS, verticalSpeedMax, 0, 10, "纵向速度等级上限");
            jumpMin = cfg.getInt("jumpMin", LIMITS, jumpMin, 0, 32, "跳跃等级下限");
            jumpMax = cfg.getInt("jumpMax", LIMITS, jumpMax, 0, 32, "跳跃等级上限");
            bootsSpeedMin = cfg.getInt("bootsSpeedMin", LIMITS, bootsSpeedMin, 0, 32, "靴子速度等级下限");
            bootsSpeedMax = cfg.getInt("bootsSpeedMax", LIMITS, bootsSpeedMax, 0, 32, "靴子速度等级上限");
            explosionRadiusMin = cfg.getInt("explosionRadiusMin", LIMITS, explosionRadiusMin, 1, 10, "长弓爆炸半径下限");
            explosionRadiusMax = cfg.getInt("explosionRadiusMax", LIMITS, explosionRadiusMax, 1, 10, "长弓爆炸半径上限");
            bowDrawSpeedMin = cfg.getInt("bowDrawSpeedMin", LIMITS, bowDrawSpeedMin, 1, 5, "长弓拉弓速度下限（1 = 普通弓，5 = 秒发）");
            bowDrawSpeedMax = cfg.getInt("bowDrawSpeedMax", LIMITS, bowDrawSpeedMax, 1, 5, "长弓拉弓速度上限");
            aimBoxMin = cfg.getInt("aimBoxMin", LIMITS, aimBoxMin, 0, 100, "自瞄准方框大小下限（0 = 关闭）");
            aimBoxMax = cfg.getInt("aimBoxMax", LIMITS, aimBoxMax, 0, 100, "自瞄准方框大小上限");
            hoeGrowthMin = cfg.getInt("hoeGrowthMin", LIMITS, hoeGrowthMin, 0, 10, "锄头生长速度下限");
            hoeGrowthMax = cfg.getInt("hoeGrowthMax", LIMITS, hoeGrowthMax, 0, 10, "锄头生长速度上限");
        } catch (Exception e) {
            Main.LOGGER.error("读取配置失败，将使用默认值", e);
        } finally {
            if (cfg.hasChanged()) {
                cfg.save();
            }
        }
    }

    private MagaConfig() {
    }
}
