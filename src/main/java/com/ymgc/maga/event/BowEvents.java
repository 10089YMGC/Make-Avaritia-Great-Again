package com.ymgc.maga.event;

import com.ymgc.maga.config.GearSettings;
import com.ymgc.maga.config.SettingsManager;
import com.ymgc.maga.entity.EntityMagaArrow;
import com.ymgc.maga.gear.InfinityArmor;
import com.ymgc.maga.gear.InfinityBow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;
import java.util.Random;

public class BowEvents {

    private static final int RAIN_COUNT = 12;

    private static final double RAIN_HEIGHT = 24.0D;

    private static final double AIM_DISTANCE = 64.0D;

    @SubscribeEvent
    public void onUsingTick(LivingEntityUseItemEvent.Tick event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        if (player.world == null || player.world.isRemote) {
            return;
        }
        if (event.getDuration() != 1) {
            return;
        }
        ItemStack stack = event.getItem();
        if (!InfinityBow.isBow(stack)) {
            return;
        }
        fire(player);
    }

    @SubscribeEvent
    public void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        if (!InfinityBow.isBow(event.getItem())) {
            return;
        }
        GearSettings settings = SettingsManager.get((EntityPlayer) entity);
        event.setDuration(drawTicks(settings.bowDrawSpeed));
    }

    private static int drawTicks(int level) {
        switch (level) {
            case 1:
                return 20;
            case 2:
                return 15;
            case 3:
                return 10;
            case 4:
                return 5;
            case 5:
            default:
                return 1;
        }
    }

    private static void fire(EntityPlayer player) {
        World world = player.world;
        GearSettings settings = SettingsManager.get(player);

        EntityLivingBase aimTarget = settings.bowAimBox > 0
                ? findAimTarget(player, settings.bowAimBox) : null;

        EntityMagaArrow arrow = new EntityMagaArrow(world, player);
        arrow.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 3.0F, 1.0F);
        arrow.setNoGravity(settings.bowNoGravity);
        arrow.configure(aimTarget != null, aimTarget, settings.bowPhaseBlocks, settings.bowPierceEntities,
                settings.bowExplosion, settings.bowExplosionRadius);
        InfinityBow.mark(arrow, settings.bowNoGravity);
        world.spawnEntity(arrow);

        world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0F,
                1.0F / (world.rand.nextFloat() * 0.4F + 1.2F));

        if (settings.bowArrowRain) {
            spawnArrowRain(world, player);
        }
    }

    private static EntityLivingBase findAimTarget(EntityPlayer player, int boxSize) {
        double halfAngle = Math.atan((boxSize / 100.0D) * Math.tan(Math.toRadians(35.0D)));
        Vec3d eyes = player.getPositionEyes(1.0F);
        Vec3d look = player.getLookVec();
        double maxDistance = AIM_DISTANCE;

        List<EntityLivingBase> candidates = player.world.getEntitiesWithinAABB(
                EntityLivingBase.class, player.getEntityBoundingBox().grow(maxDistance));
        EntityLivingBase best = null;
        double bestDistance = maxDistance * maxDistance;
        for (EntityLivingBase candidate : candidates) {
            if (candidate == player || !candidate.isEntityAlive()) {
                continue;
            }
            Vec3d center = new Vec3d(candidate.posX, candidate.posY + candidate.height * 0.5D, candidate.posZ);
            Vec3d to = center.subtract(eyes);
            double distance = to.length();
            if (distance < 0.01D || distance > maxDistance) {
                continue;
            }
            double dot = look.dotProduct(to.scale(1.0D / distance));
            double angle = Math.acos(MathHelper.clamp(dot, -1.0D, 1.0D));
            if (angle > halfAngle) {
                continue;
            }
            double distanceSq = distance * distance;
            if (distanceSq < bestDistance) {
                bestDistance = distanceSq;
                best = candidate;
            }
        }
        return best;
    }

    private static void spawnArrowRain(World world, EntityPlayer player) {
        Vec3d eyes = player.getPositionEyes(1.0F);
        Vec3d look = player.getLookVec();
        Vec3d end = eyes.add(look.scale(AIM_DISTANCE));
        RayTraceResult hit = world.rayTraceBlocks(eyes, end, false, true, false);
        Vec3d center = hit != null && hit.hitVec != null
                ? hit.hitVec : eyes.add(look.scale(AIM_DISTANCE / 2.0D));

        Random random = world.rand;
        for (int i = 0; i < RAIN_COUNT; i++) {
            double x = center.x + random.nextGaussian() * 2.5D;
            double y = center.y + RAIN_HEIGHT + random.nextDouble() * 4.0D;
            double z = center.z + random.nextGaussian() * 2.5D;

            EntityMagaArrow rain = new EntityMagaArrow(world, player);
            rain.setPosition(x, y, z);
            rain.motionX = random.nextGaussian() * 0.06D;
            rain.motionY = -(1.2D + random.nextDouble());
            rain.motionZ = random.nextGaussian() * 0.06D;
            rain.configureAsRain();
            rain.setNoGravity(false);
            world.spawnEntity(rain);
        }
    }

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.getWorld() == null) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof EntityArrow)) {
            return;
        }
        EntityArrow arrow = (EntityArrow) entity;
        if (InfinityBow.isRainArrow(arrow)) {
            return;
        }
        Entity shooter = arrow.shootingEntity;
        if (!(shooter instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) shooter;
        if (!InfinityBow.isHeld(player)) {
            return;
        }
        InfinityBow.mark(arrow, SettingsManager.get(player).bowNoGravity);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingAttack(LivingAttackEvent event) {
        if (!isInfinityArrow(event.getSource()) || InfinityArmor.isWearingFullSet(event.getEntityLiving())) {
            return;
        }
        if (event.isCanceled()) {
            event.setCanceled(false);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingHurt(LivingHurtEvent event) {
        if (!isInfinityArrow(event.getSource()) || InfinityArmor.isWearingFullSet(event.getEntityLiving())) {
            return;
        }
        if (event.isCanceled()) {
            event.setCanceled(false);
        }
        event.setAmount(InfinityBow.ARROW_DAMAGE);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDamage(LivingDamageEvent event) {
        if (!isInfinityArrow(event.getSource()) || InfinityArmor.isWearingFullSet(event.getEntityLiving())) {
            return;
        }
        if (event.isCanceled()) {
            event.setCanceled(false);
        }
        event.setAmount(InfinityBow.ARROW_DAMAGE);
    }

    private static boolean isInfinityArrow(DamageSource source) {
        if (source == null) {
            return false;
        }
        Entity immediate = source.getImmediateSource();
        return InfinityBow.isMarked(immediate);
    }
}
