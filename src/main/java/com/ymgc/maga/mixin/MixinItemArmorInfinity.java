package com.ymgc.maga.mixin;

import com.ymgc.maga.MagaConfig;
import morph.avaritia.item.ItemArmorInfinity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemArmorInfinity.class, remap = false)
public class MixinItemArmorInfinity {

    @Inject(method = "onArmorTick", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void maga$replaceArmorTick(World world, EntityPlayer player, ItemStack stack, CallbackInfo ci) {
        if (player == null) {
            return;
        }
        if (!MagaConfig.infinityGearEnabled) {
            return;
        }
        if (stack == null || stack.isEmpty()) {
            return;
        }
        ci.cancel();
    }
}
