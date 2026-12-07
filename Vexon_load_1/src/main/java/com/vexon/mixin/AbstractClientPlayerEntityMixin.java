package com.vexon.mixin;

import com.vexon.module.misc.SkinChanger;
import net.minecraft.class_742;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_742.class})
public abstract class AbstractClientPlayerEntityMixin {
   @Inject(
      method = {"method_52814()Lnet/minecraft/class_8685;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$overrideOwnSkin(CallbackInfoReturnable<class_8685> callback) {
      class_8685 overrideSkin = SkinChanger.getOverrideSkin(((class_742)this).method_5667());
      if (overrideSkin != null) {
         callback.setReturnValue(overrideSkin);
      }

   }
}
