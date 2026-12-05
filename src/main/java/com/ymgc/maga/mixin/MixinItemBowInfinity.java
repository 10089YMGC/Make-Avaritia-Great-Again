package com.ymgc.maga.mixin;

import morph.avaritia.item.tools.ItemBowInfinity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemBowInfinity.class, remap = false)
public class MixinItemBowInfinity {

    @Inject(method = "onUsingTick", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void maga$cancelAutoFire(ItemStack stack, EntityLivingBase entity, int count, CallbackInfo ci) {
        ci.cancel();
    }
}
