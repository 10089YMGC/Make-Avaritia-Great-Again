package com.ymgc.maga.gear;

import com.ymgc.maga.config.GearSettings;
import morph.avaritia.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.FoodStats;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class InfinityArmor {

    private static final UUID BOOTS_SPEED_UUID = UUID.fromString("8f3b0d1a-6b1f-4c2e-9a53-1f0d7c4e2b31");

    private static final Set<UUID> STEP_ADJUSTED = new HashSet<>();

    private static final float DEFAULT_STEP = 0.6F;

    private InfinityArmor() {
    }

    public static boolean isWearingFullSet(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) {
            return false;
        }
        return hasHelmet(entity) && hasChestplate(entity) && hasLeggings(entity) && hasBoots(entity);
    }

    public static boolean hasHelmet(EntityLivingBase entity) {
        return isPiece(entity, EntityEquipmentSlot.HEAD, ModItems.infinity_helmet);
    }

    public static boolean hasChestplate(EntityLivingBase entity) {
        return isPiece(entity, EntityEquipmentSlot.CHEST, ModItems.infinity_chestplate);
    }

    public static boolean hasLeggings(EntityLivingBase entity) {
        return isPiece(entity, EntityEquipmentSlot.LEGS, ModItems.infinity_pants);
    }

    public static boolean hasBoots(EntityLivingBase entity) {
        return isPiece(entity, EntityEquipmentSlot.FEET, ModItems.infinity_boots);
    }

    private static boolean isPiece(EntityLivingBase entity, EntityEquipmentSlot slot, Item expected) {
        if (expected == null) {
            return false;
        }
        ItemStack stack = entity.getItemStackFromSlot(slot);
        return stack != null && !stack.isEmpty() && stack.getItem() == expected;
    }

    public static float flySpeed(int level) {
        switch (level) {
            case 2:
                return 0.075F;
            case 3:
                return 0.1F;
            case 4:
                return 0.2F;
            case 5:
                return 0.4F;
            case 6:
                return 0.6F;
            case 7:
                return 0.8F;
            case 8:
                return 1.0F;
            case 9:
                return 1.5F;
            case 10:
                return 2.0F;
            case 0:
            case 1:
            default:
                return 0.05F;
        }
    }

    public static float flySpeedFor(EntityPlayer player, GearSettings settings) {
        return flySpeed(settings.chestFlySpeed);
    }

    public static void apply(EntityPlayer player, GearSettings settings) {
        boolean helmet = hasHelmet(player);
        boolean chest = hasChestplate(player);
        boolean legs = hasLeggings(player);
        boolean boots = hasBoots(player);

        if (helmet) {
            player.setAir(300);
            if (settings.helmetFeed) {
                FoodStats food = player.getFoodStats();
                food.setFoodLevel(20);
                food.setFoodSaturationLevel(20.0F);
            }
            if (settings.helmetNightVision) {
                player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 300, 0, true, false));
            }
        }

        if (chest) {
            clearEffects(player, settings);
            if (settings.chestAllowFlight) {
                player.capabilities.allowFlying = true;
                if (settings.chestLockFlight) {
                    player.capabilities.isFlying = true;
                }
            } else {
                player.capabilities.allowFlying = false;
                player.capabilities.isFlying = false;
            }
            player.capabilities.setFlySpeed(flySpeedFor(player, settings));
        }

        if (legs && player.isBurning()) {
            player.extinguish();
        }

        if (boots) {
            STEP_ADJUSTED.add(player.getUniqueID());
            player.stepHeight = settings.bootsAutoStep ? 1.0F : DEFAULT_STEP;
            applyBootsSpeed(player, settings.bootsSpeed);
        } else {
            if (STEP_ADJUSTED.remove(player.getUniqueID())) {
                player.stepHeight = DEFAULT_STEP;
            }
            removeBootsSpeed(player);
        }
    }

    private static void clearEffects(EntityPlayer player, GearSettings settings) {
        if (!settings.chestClearDebuffs && !settings.chestClearBuffs) {
            return;
        }
        List<PotionEffect> effects = new ArrayList<>(player.getActivePotionEffects());
        for (PotionEffect effect : effects) {
            if (effect == null || effect.getPotion() == null) {
                continue;
            }
            if (effect.getPotion() == MobEffects.NIGHT_VISION && settings.helmetNightVision) {
                continue;
            }
            boolean bad = effect.getPotion().isBadEffect();
            if ((bad && settings.chestClearDebuffs) || (!bad && settings.chestClearBuffs)) {
                player.removePotionEffect(effect.getPotion());
            }
        }
    }

    public static void applyBootsSpeed(EntityPlayer player, int level) {
        IAttributeInstance instance = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(BOOTS_SPEED_UUID);
        if (level <= 0) {
            if (existing != null) {
                instance.removeModifier(BOOTS_SPEED_UUID);
            }
            return;
        }
        double amount = 0.02D * level;
        if (existing == null) {
            instance.applyModifier(new AttributeModifier(BOOTS_SPEED_UUID, "maga.boots_speed", amount, 0));
        } else if (Math.abs(existing.getAmount() - amount) > 1.0E-6D) {
            instance.removeModifier(BOOTS_SPEED_UUID);
            instance.applyModifier(new AttributeModifier(BOOTS_SPEED_UUID, "maga.boots_speed", amount, 0));
        }
    }

    private static void removeModifier(EntityPlayer player, UUID uuid) {
        IAttributeInstance instance = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (instance != null && instance.getModifier(uuid) != null) {
            instance.removeModifier(uuid);
        }
    }

    public static void removeBootsSpeed(EntityPlayer player) {
        removeModifier(player, BOOTS_SPEED_UUID);
    }
}
