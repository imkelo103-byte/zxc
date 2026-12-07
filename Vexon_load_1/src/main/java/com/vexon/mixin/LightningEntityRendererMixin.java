package com.vexon.mixin;

import com.vexon.module.render.NoRender;
import net.minecraft.class_10041;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_4587;
import net.minecraft.class_919;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_919.class})
public class LightningEntityRendererMixin {
   @Inject(
      method = {"method_4034(Lnet/minecraft/class_10041;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$hideLightningEntity(class_10041 state, class_4587 matrices, class_11659 commandQueue, class_12075 cameraState, CallbackInfo ci) {
      if (NoRender.hideThunder()) {
         ci.cancel();
      }

   }
}
