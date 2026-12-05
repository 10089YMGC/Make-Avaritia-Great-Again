package com.ymgc.maga.mixin;

import com.ymgc.maga.config.SettingsManager;
import morph.avaritia.entity.EntityHeavenArrow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityHeavenArrow.class, remap = false)
public class MixinEntityHeavenArrow {

    @Inject(method = "barrage", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void maga$controlArrowRain(CallbackInfo ci) {
        EntityArrow self = (EntityArrow) (Object) this;
        Entity shooter = self.shootingEntity;
        if (shooter instanceof EntityPlayer && !SettingsManager.get((EntityPlayer) shooter).bowArrowRain) {
            ci.cancel();
        }
    }
}
