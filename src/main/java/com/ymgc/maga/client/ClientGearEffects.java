package com.ymgc.maga.client;

import com.ymgc.maga.MagaConfig;
import com.ymgc.maga.config.GearSettings;
import com.ymgc.maga.config.SettingsManager;
import com.ymgc.maga.gear.InfinityArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientGearEffects {

    private static final float DEFAULT_FLY_SPEED = 0.05F;
    private static final float DEFAULT_STEP = 0.6F;

    private boolean adjustedFlySpeed;
    private boolean adjustedStep;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayerSP player = minecraft.player;
        if (player == null || player.world == null) {
            return;
        }

        if (!MagaConfig.infinityGearEnabled) {
            restore(player);
            return;
        }

        GearSettings settings = SettingsManager.get(player);
        boolean chest = InfinityArmor.hasChestplate(player);
        boolean legs = InfinityArmor.hasLeggings(player);
        boolean boots = InfinityArmor.hasBoots(player);

        if (chest) {
            player.capabilities.setFlySpeed(InfinityArmor.flySpeedFor(player, settings));
            adjustedFlySpeed = true;

            if (settings.chestAllowFlight) {
                player.capabilities.allowFlying = true;
                if (settings.chestLockFlight) {
                    player.capabilities.isFlying = true;
                }
            } else {
                player.capabilities.allowFlying = false;
                player.capabilities.isFlying = false;
            }

            boolean noInput = player.moveForward == 0.0F && player.moveStrafing == 0.0F;
            if (settings.chestNoInertia && player.capabilities.isFlying && noInput) {
                player.motionX = 0.0D;
                player.motionZ = 0.0D;
            }

            if (settings.chestVerticalSpeed > 0 && player.capabilities.isFlying && player.movementInput != null) {
                double extra = 0.05D * settings.chestVerticalSpeed;
                if (player.movementInput.jump) {
                    player.motionY += extra;
                } else if (player.movementInput.sneak) {
                    player.motionY -= extra;
                }
            }
        } else if (adjustedFlySpeed) {
            player.capabilities.setFlySpeed(DEFAULT_FLY_SPEED);
            adjustedFlySpeed = false;
        }

        if (boots) {
            player.stepHeight = settings.bootsAutoStep ? 1.0F : DEFAULT_STEP;
            adjustedStep = true;
            InfinityArmor.applyBootsSpeed(player, settings.bootsSpeed);
        } else {
            if (adjustedStep) {
                player.stepHeight = DEFAULT_STEP;
                adjustedStep = false;
            }
            InfinityArmor.removeBootsSpeed(player);
        }

        if (legs && settings.legsNoLiquidInertia && (player.isInWater() || player.isInLava())) {
            if (player.moveForward == 0.0F && player.moveStrafing == 0.0F) {
                player.motionX = 0.0D;
                player.motionZ = 0.0D;
            }
            if (player.movementInput != null && !player.movementInput.jump && !player.movementInput.sneak) {
                player.motionY = 0.0D;
            }
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayerSP)) {
            return;
        }
        EntityPlayerSP player = (EntityPlayerSP) event.getEntityLiving();
        if (player.world == null || player.isSpectator() || !MagaConfig.infinityGearEnabled) {
            return;
        }
        GearSettings settings = SettingsManager.get(player);
        if (InfinityArmor.hasChestplate(player) && settings.chestPenetration) {
            player.noClip = true;
            player.onGround = false;
        }

        if (InfinityArmor.hasLeggings(player) && settings.legsNoLiquidInertia
                && (player.isInWater() || player.isInLava())) {
            if (player.moveForward == 0.0F && player.moveStrafing == 0.0F) {
                player.motionX = 0.0D;
                player.motionZ = 0.0D;
            }
            if (player.movementInput != null && !player.movementInput.jump && !player.movementInput.sneak) {
                player.motionY = 0.0D;
            }
        }
    }

    @SubscribeEvent
    public void onInputUpdate(InputUpdateEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (!(player instanceof EntityPlayerSP) || !MagaConfig.infinityGearEnabled) {
            return;
        }
        if (!InfinityArmor.hasLeggings(player)) {
            return;
        }
        GearSettings settings = SettingsManager.get(player);
        MovementInput input = event.getMovementInput();
        if (input != null && input.sneak && settings.legsNoSneakSlow && !player.capabilities.isFlying) {
            input.moveForward = (float) (input.moveForward / 0.3D);
            input.moveStrafe = (float) (input.moveStrafe / 0.3D);
        }
    }

    private void restore(EntityPlayerSP player) {
        if (adjustedFlySpeed) {
            player.capabilities.setFlySpeed(DEFAULT_FLY_SPEED);
            adjustedFlySpeed = false;
        }
        if (adjustedStep) {
            player.stepHeight = DEFAULT_STEP;
            adjustedStep = false;
        }
        InfinityArmor.removeBootsSpeed(player);
    }

    @SubscribeEvent
    public void onJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayerSP)) {
            return;
        }
        EntityPlayerSP player = (EntityPlayerSP) event.getEntityLiving();
        if (!MagaConfig.infinityGearEnabled || !InfinityArmor.hasBoots(player)) {
            return;
        }
        GearSettings settings = SettingsManager.get(player);
        if (settings.bootsJump > 0) {
            player.motionY += 0.08D * settings.bootsJump;
        }
    }
}
