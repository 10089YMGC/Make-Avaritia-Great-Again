package com.ymgc.maga.entity;

import com.ymgc.maga.gear.InfinityBow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EntityMagaArrow extends EntityArrow {

    private static final DataParameter<Integer> TARGET_ID =
            EntityDataManager.createKey(EntityMagaArrow.class, DataSerializers.VARINT);
    private static final DataParameter<Byte> FLAGS =
            EntityDataManager.createKey(EntityMagaArrow.class, DataSerializers.BYTE);

    private static final int FLAG_PHASE = 1;
    private static final int MAX_LIFE = 300;

    private boolean pierceEntities;
    private boolean explosive;
    private float explosionRadius = 4.0F;
    private boolean exploded;
    private final Set<Integer> hitEntities = new HashSet<>();
    private int life;

    public EntityMagaArrow(World worldIn) {
        super(worldIn);
        this.setup();
    }

    public EntityMagaArrow(World worldIn, EntityLivingBase shooter) {
        super(worldIn, shooter);
        this.setup();
    }

    public EntityMagaArrow(World worldIn, double x, double y, double z) {
        super(worldIn, x, y, z);
        this.setup();
    }

    private void setup() {
        this.pickupStatus = PickupStatus.DISALLOWED;
        this.dataManager.register(TARGET_ID, 0);
        this.dataManager.register(FLAGS, (byte) 0);
        this.getEntityData().setBoolean(InfinityBow.TAG_INFINITY_ARROW, true);
        this.setIsCritical(true);
        this.noClip = false;
    }

    public void configure(boolean homing, Entity target, boolean phaseBlocks, boolean pierceEntities,
                          boolean explosive, float explosionRadius) {
        this.pierceEntities = pierceEntities;
        this.explosive = explosive;
        this.explosionRadius = explosionRadius;
        this.dataManager.set(FLAGS, (byte) (phaseBlocks ? FLAG_PHASE : 0));
        if (homing && target != null) {
            this.dataManager.set(TARGET_ID, target.getEntityId());
        }
    }

    public void configureAsRain() {
        this.pierceEntities = false;
        this.explosive = false;
        this.getEntityData().setBoolean(InfinityBow.TAG_RAIN_ARROW, true);
    }

    @Override
    public void onUpdate() {
        if (this.world == null) {
            return;
        }
        this.lastTickPosX = this.posX;
        this.lastTickPosY = this.posY;
        this.lastTickPosZ = this.posZ;
        this.prevRotationYaw = this.rotationYaw;
        this.prevRotationPitch = this.rotationPitch;

        ++this.life;
        if (!this.world.isRemote && this.life > MAX_LIFE) {
            this.setDead();
            return;
        }

        Entity target = this.getTargetEntity();
        if (target != null && target.isEntityAlive() && target.world == this.world) {
            this.steerTowards(target);
        }

        Vec3d from = new Vec3d(this.posX, this.posY, this.posZ);
        Vec3d to = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        RayTraceResult blockHit = null;
        double blockDistance = Double.MAX_VALUE;
        if (!this.isPhasing()) {
            RayTraceResult result = this.world.rayTraceBlocks(from, to, false, true, false);
            if (result != null && result.typeOfHit == RayTraceResult.Type.BLOCK) {
                blockHit = result;
                blockDistance = from.distanceTo(result.hitVec);
            }
        }

        EntityLivingBase entityHit = null;
        double entityDistance = Double.MAX_VALUE;
        if (!this.world.isRemote) {
            entityHit = this.findHittableEntity();
            if (entityHit != null) {
                entityDistance = from.distanceTo(new Vec3d(entityHit.posX,
                        entityHit.posY + entityHit.height * 0.5D, entityHit.posZ));
            }
        }

        if (entityHit != null && entityDistance <= blockDistance) {
            this.hitEntities.add(entityHit.getEntityId());
            entityHit.attackEntityFrom(DamageSource.causeArrowDamage(this, this.shootingEntity), InfinityBow.ARROW_DAMAGE);
            if (this.explosive) {
                this.explode(entityHit.posX, entityHit.posY + entityHit.height * 0.5D, entityHit.posZ);
            }
            if (!this.pierceEntities) {
                this.setDead();
                return;
            }
        } else if (blockHit != null) {
            if (this.explosive) {
                this.explode(blockHit.hitVec.x, blockHit.hitVec.y, blockHit.hitVec.z);
            }
            this.setDead();
            return;
        }

        this.posX += this.motionX;
        this.posY += this.motionY;
        this.posZ += this.motionZ;
        this.setPosition(this.posX, this.posY, this.posZ);

        double horizontal = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
        this.rotationYaw = (float) (MathHelper.atan2(this.motionX, this.motionZ) * (180.0D / Math.PI));
        this.rotationPitch = (float) (MathHelper.atan2(this.motionY, horizontal) * (180.0D / Math.PI));

        double drag = 0.99D;
        if (this.isInWater()) {
            drag = 0.6D;
        }
        this.motionX *= drag;
        this.motionY *= drag;
        this.motionZ *= drag;
        if (!this.hasNoGravity()) {
            this.motionY -= 0.05D;
        }
    }

    @Override
    protected ItemStack getArrowStack() {
        return new ItemStack(Items.ARROW);
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    private Entity getTargetEntity() {
        int id = this.dataManager.get(TARGET_ID);
        return id == 0 ? null : this.world.getEntityByID(id);
    }

    private boolean isPhasing() {
        return (this.dataManager.get(FLAGS) & FLAG_PHASE) != 0;
    }

    private void steerTowards(Entity target) {
        double tx = target.posX;
        double ty = target.posY + target.height * 0.5D;
        double tz = target.posZ;
        double dx = tx - this.posX;
        double dy = ty - this.posY;
        double dz = tz - this.posZ;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.01D) {
            return;
        }
        double speed = Math.sqrt(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
        if (speed < 2.5D) {
            speed = 2.5D;
        }
        this.motionX = dx / len * speed;
        this.motionY = dy / len * speed;
        this.motionZ = dz / len * speed;
        this.velocityChanged = true;
    }

    private EntityLivingBase findHittableEntity() {
        AxisAlignedBB box = this.getEntityBoundingBox().grow(0.8D)
                .expand(this.motionX, this.motionY, this.motionZ);
        List<EntityLivingBase> candidates = this.world.getEntitiesWithinAABB(EntityLivingBase.class, box);
        EntityLivingBase best = null;
        double bestDistance = Double.MAX_VALUE;
        for (EntityLivingBase candidate : candidates) {
            if (candidate == this.shootingEntity || !candidate.isEntityAlive()
                    || this.hitEntities.contains(candidate.getEntityId())) {
                continue;
            }
            double distance = this.getDistanceSq(candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private void spawnParticle(EnumParticleTypes type, double x, double y, double z, double speed) {
        this.spawnParticle(type, x, y, z, 0.0D, 0.0D, 0.0D, speed);
    }

    private void spawnParticle(EnumParticleTypes type, double x, double y, double z,
                               double offsetX, double offsetY, double offsetZ, double speed) {
        if (this.world instanceof WorldServer) {
            ((WorldServer) this.world).spawnParticle(type, x, y, z, 1, offsetX, offsetY, offsetZ, speed);
        }
    }

    private void explode(double x, double y, double z) {
        if (!this.explosive || this.exploded || this.world.isRemote) {
            return;
        }
        this.exploded = true;
        this.world.playSound(null, x, y, z, SoundEvents.ENTITY_GENERIC_EXPLODE,
                SoundCategory.BLOCKS, 4.0F, 0.9F);
        this.world.playSound(null, x, y, z, SoundEvents.ENTITY_FIREWORK_BLAST,
                SoundCategory.BLOCKS, 1.4F, 0.6F);
        this.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, x, y, z, 1.0D, 0.0D, 0.0D, 0.0D);

        double ringRadius = Math.max(0.6D, this.explosionRadius * 0.55D);
        for (int i = 0; i < 16; i++) {
            double angle = Math.PI * 2.0D * i / 16.0D;
            this.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE,
                    x + Math.cos(angle) * ringRadius, y + 0.2D, z + Math.sin(angle) * ringRadius, 0.0D);
        }
        for (int i = 0; i < 24; i++) {
            double dx = (this.rand.nextDouble() - 0.5D) * this.explosionRadius * 1.6D;
            double dy = this.rand.nextDouble() * this.explosionRadius * 0.8D;
            double dz = (this.rand.nextDouble() - 0.5D) * this.explosionRadius * 1.6D;
            this.spawnParticle(EnumParticleTypes.SMOKE_LARGE, x + dx, y + dy, z + dz, 0.03D);
        }
        for (int i = 0; i < 18; i++) {
            double dx = (this.rand.nextDouble() - 0.5D) * this.explosionRadius * 1.2D;
            double dy = (this.rand.nextDouble() - 0.5D) * this.explosionRadius * 0.6D;
            double dz = (this.rand.nextDouble() - 0.5D) * this.explosionRadius * 1.2D;
            this.spawnParticle(EnumParticleTypes.FIREWORKS_SPARK, x + dx, y + dy, z + dz, 0.16D);
        }

        double r = this.explosionRadius;
        AxisAlignedBB area = new AxisAlignedBB(x - r, y - r, z - r, x + r, y + r, z + r);
        DamageSource source = this.shootingEntity instanceof EntityLivingBase
                ? DamageSource.causeExplosionDamage((EntityLivingBase) this.shootingEntity)
                : new DamageSource("explosion").setExplosion();
        for (EntityLivingBase entity : this.world.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
            if (entity == null || entity == this.shootingEntity || !entity.isEntityAlive()) {
                continue;
            }
            entity.attackEntityFrom(source, InfinityBow.ARROW_DAMAGE);
        }
    }
}
