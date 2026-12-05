package com.ymgc.maga.event;

import com.ymgc.maga.MagaConfig;
import com.ymgc.maga.config.GearSettings;
import com.ymgc.maga.config.SettingsManager;
import com.ymgc.maga.gear.InfinityArmor;
import com.ymgc.maga.kill.KillExecutor;
import com.ymgc.maga.kill.KillManager;
import com.ymgc.maga.sword.InfinitySword;
import morph.avaritia.init.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.MultiPartEntityPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Enchantments;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class SwordEvents {

    private static final UUID DAMAGE_UUID = UUID.fromString("8f3b0d1a-6b1f-4c2e-9a53-1f0d7c4e2b11");
    private static final UUID SPEED_UUID = UUID.fromString("8f3b0d1a-6b1f-4c2e-9a53-1f0d7c4e2b12");

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        EntityPlayer player = event.player;
        if (player == null || player.world == null || player.world.isRemote) {
            return;
        }
        boolean holding = InfinitySword.isHeldMainHand(player);
        applyModifier(player, SharedMonsterAttributes.ATTACK_DAMAGE, DAMAGE_UUID,
                "maga.infinity_sword.damage", MagaConfig.swordDamage, holding);
        applyModifier(player, SharedMonsterAttributes.ATTACK_SPEED, SPEED_UUID,
                "maga.infinity_sword.speed", MagaConfig.attackSpeedBonus,
                holding && MagaConfig.attackSpeedBonus > 0.0D);
        ItemStack main = player.getHeldItemMainhand();
        if (InfinitySword.isSword(main)) {
            ensureLooting(main, player);
        }
    }

    private static void ensureLooting(ItemStack stack, EntityPlayer player) {
        if (stack.isEmpty() || EnchantmentHelper.getEnchantmentLevel(Enchantments.LOOTING, stack) >= InfinitySword.LOOTING_LEVEL) {
            return;
        }
        NBTTagList list = stack.getEnchantmentTagList();
        if (list != null) {
            for (int i = list.tagCount() - 1; i >= 0; i--) {
                NBTTagCompound tag = list.getCompoundTagAt(i);
                if (Enchantment.getEnchantmentByID(tag.getShort("id")) == Enchantments.LOOTING) {
                    list.removeTag(i);
                }
            }
        }
        stack.addEnchantment(Enchantments.LOOTING, InfinitySword.LOOTING_LEVEL);
    }

    private void applyModifier(EntityPlayer player, IAttribute attribute, UUID uuid,
                               String name, double amount, boolean active) {
        IAttributeInstance instance = player.getEntityAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(uuid);
        if (!active) {
            if (existing != null) {
                instance.removeModifier(uuid);
            }
            return;
        }
        if (existing == null) {
            instance.applyModifier(new AttributeModifier(uuid, name, amount, 0));
        } else if (existing.getAmount() != amount) {
            instance.removeModifier(uuid);
            instance.applyModifier(new AttributeModifier(uuid, name, amount, 0));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onAttackEntity(AttackEntityEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player == null || player.world == null || player.world.isRemote) {
            return;
        }
        if (!InfinitySword.isHeldMainHand(player)) {
            return;
        }
        EntityLivingBase target = resolveLiving(event.getTarget());
        if (target == null) {
            return;
        }
        if (!MagaConfig.killPlayers && target instanceof EntityPlayer) {
            return;
        }
        KillManager.watch(target, player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingAttack(LivingAttackEvent event) {
        if (!isOurKill(event.getEntityLiving(), event.getSource())) {
            return;
        }
        if (event.isCanceled()) {
            event.setCanceled(false);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingHurt(LivingHurtEvent event) {
        if (!isOurKill(event.getEntityLiving(), event.getSource())) {
            return;
        }
        if (event.isCanceled()) {
            event.setCanceled(false);
        }
        float amount = InfinitySword.damageFor(event.getEntityLiving());
        if (event.getAmount() < amount) {
            event.setAmount(amount);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDamage(LivingDamageEvent event) {
        if (!isOurKill(event.getEntityLiving(), event.getSource())) {
            return;
        }
        if (event.isCanceled()) {
            event.setCanceled(false);
        }
        float amount = InfinitySword.damageFor(event.getEntityLiving());
        if (event.getAmount() < amount) {
            event.setAmount(amount);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDeath(LivingDeathEvent event) {
        if (!isOurKill(event.getEntityLiving(), event.getSource())) {
            return;
        }
        if (event.isCanceled()) {
            event.setCanceled(false);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDrops(LivingDropsEvent event) {
        if (!isOurKill(event.getEntityLiving(), event.getSource()) && !KillManager.isTracked(event.getEntityLiving())) {
            return;
        }
        if (event.isCanceled()) {
            event.setCanceled(false);
        }
        Entity killer = event.getSource() == null ? null : event.getSource().getTrueSource();
        if (killer instanceof EntityPlayer && !SettingsManager.get((EntityPlayer) killer).swordDrops) {
            event.getDrops().clear();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onExperienceDrop(LivingExperienceDropEvent event) {
        if (!KillManager.isTracked(event.getEntityLiving()) && !InfinitySword.isHeld(event.getAttackingPlayer())) {
            return;
        }
        if (event.isCanceled()) {
            event.setCanceled(false);
        }
        EntityPlayer player = event.getAttackingPlayer();
        if (player != null && !SettingsManager.get(player).swordExp) {
            event.setDroppedExperience(0);
        }
    }

    private static boolean isOurKill(EntityLivingBase target, net.minecraft.util.DamageSource source) {
        if (InfinityArmor.isWearingFullSet(target)) {
            return false;
        }
        if (target instanceof EntityPlayer && !MagaConfig.killPlayers) {
            return false;
        }
        return InfinitySword.isKillSource(source) || KillManager.isTracked(target);
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getWorld() != null && event.getWorld().isRemote) {
            swingLocally(event.getEntityPlayer());
            return;
        }
        if (trySweep(event.getEntityPlayer(), event.getWorld())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!MagaConfig.sweepOnBlockClick) {
            return;
        }
        if (event.getWorld() != null && event.getWorld().isRemote) {
            swingLocally(event.getEntityPlayer());
            return;
        }
        if (trySweep(event.getEntityPlayer(), event.getWorld())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player == null || !player.isSneaking()) {
            return;
        }
        if (event.getWorld() != null && event.getWorld().isRemote) {
            swingLocally(player);
            return;
        }
        if (trySweep(player, event.getWorld())) {
            event.setCanceled(true);
        }
    }

    private static void swingLocally(EntityPlayer player) {
        if (player == null || player.world == null || !InfinitySword.isHeldMainHand(player)) {
            return;
        }
        if (player.getCooldownTracker().hasCooldown(ModItems.infinity_sword)) {
            return;
        }
        player.swingArm(EnumHand.MAIN_HAND);
    }

    private boolean trySweep(EntityPlayer player, World world) {
        if (!MagaConfig.sweepEnabled || player == null || world == null || world.isRemote) {
            return false;
        }
        if (!InfinitySword.isHeldMainHand(player)) {
            return false;
        }
        if (player.getCooldownTracker().hasCooldown(ModItems.infinity_sword)) {
            return false;
        }

        GearSettings settings = SettingsManager.get(player);
        double radius = settings.swordRadius;
        AxisAlignedBB area = player.getEntityBoundingBox().grow(radius);
        List<Entity> candidates = world.getEntitiesWithinAABB(Entity.class, area, entity -> entity != player);

        boolean everything = player.isSneaking();

        Set<EntityLivingBase> targets = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        for (Entity candidate : candidates) {
            EntityLivingBase living = resolveLiving(candidate);
            if (living == null || living == player || living.isDead) {
                continue;
            }
            if (living instanceof EntityArmorStand) {
                continue;
            }
            if (!everything) {
                if (!(MagaConfig.killPlayers && MagaConfig.sweepHitPlayers) && living instanceof EntityPlayer) {
                    continue;
                }
                if (!MagaConfig.sweepFriendlyFire && isFriendly(player, living)) {
                    continue;
                }
            } else if (!settings.swordShiftHitsPlayers && living instanceof EntityPlayer) {
                continue;
            }
            targets.add(living);
        }

        player.getCooldownTracker().setCooldown(ModItems.infinity_sword, MagaConfig.sweepCooldown);
        player.swingArm(EnumHand.MAIN_HAND);
        spawnSweepEffects(player, world, radius);

        for (EntityLivingBase target : targets) {
            KillExecutor.strike(player, target);
        }
        return true;
    }

    private static boolean isFriendly(EntityPlayer player, EntityLivingBase target) {
        if (target == player) {
            return true;
        }
        if (target instanceof EntityTameable) {
            UUID owner = ((EntityTameable) target).getOwnerId();
            if (owner != null && owner.equals(player.getUniqueID())) {
                return true;
            }
        }
        try {
            return player.isOnSameTeam(target);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void spawnSweepEffects(EntityPlayer player, World world, double radius) {
        try {
            world.playSound(null, player.posX, player.posY, player.posZ,
                    SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 0.6F);
        } catch (Throwable ignored) {
        }
        if (!(world instanceof WorldServer)) {
            return;
        }
        WorldServer server = (WorldServer) world;
        int points = (int) Math.max(24, Math.min(180, radius * 7.0D));
        double ring = Math.max(1.5D, radius * 0.92D);
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0D / points) * i;
            double x = player.posX + Math.cos(angle) * ring;
            double z = player.posZ + Math.sin(angle) * ring;
            server.spawnParticle(EnumParticleTypes.SWEEP_ATTACK, x, player.posY + 1.0D, z,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (radius >= 10.0D) {
            int inner = points / 2;
            double innerRing = ring * 0.55D;
            for (int i = 0; i < inner; i++) {
                double angle = (Math.PI * 2.0D / inner) * i;
                double x = player.posX + Math.cos(angle) * innerRing;
                double z = player.posZ + Math.sin(angle) * innerRing;
                server.spawnParticle(EnumParticleTypes.SWEEP_ATTACK, x, player.posY + 1.0D, z,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            KillManager.tick();
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        KillManager.clearWorld(event.getWorld());
    }

    private static EntityLivingBase resolveLiving(Entity entity) {
        if (entity instanceof EntityLivingBase) {
            return (EntityLivingBase) entity;
        }
        if (entity instanceof MultiPartEntityPart) {
            IEntityMultiPart parent = ((MultiPartEntityPart) entity).parent;
            if (parent instanceof EntityLivingBase) {
                return (EntityLivingBase) parent;
            }
        }
        return null;
    }
}
