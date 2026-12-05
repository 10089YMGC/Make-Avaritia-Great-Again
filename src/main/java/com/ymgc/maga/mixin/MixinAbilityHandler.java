package com.ymgc.maga.mixin;

import com.ymgc.maga.MagaConfig;
import com.ymgc.maga.gear.InfinityArmor;
import morph.avaritia.handler.AbilityHandler;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbilityHandler.class, remap = false)
public class MixinAbilityHandler {

    @Inject(method = "tickBootsAbilities", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void maga$noBootsBoost(EntityLivingBase entity, CallbackInfo ci) {
        if (MagaConfig.infinityGearEnabled && InfinityArmor.hasBoots(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "handleBootsStateChange", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void maga$noStepOverride(EntityLivingBase entity, CallbackInfo ci) {
        if (MagaConfig.infinityGearEnabled && InfinityArmor.hasBoots(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "jumpBoost", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void maga$noJumpBoost(LivingEvent.LivingJumpEvent event, CallbackInfo ci) {
        EntityPlayer player = event.getEntityLiving() instanceof EntityPlayer
                ? (EntityPlayer) event.getEntityLiving() : null;
        if (MagaConfig.infinityGearEnabled && player != null && InfinityArmor.hasBoots(player)) {
            ci.cancel();
        }
    }
}
