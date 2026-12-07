package com.vexon.mixin;

import com.vexon.module.render.NoRender;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1937.class})
public class WorldMixin {
   @Inject(
      method = {"method_8430(F)F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$hideRainGradient(float tickDelta, CallbackInfoReturnable<Float> cir) {
      if (NoRender.hideRainGradient()) {
         cir.setReturnValue(0.0F);
      }

   }

   @Inject(
      method = {"method_8478(F)F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$hideThunderGradient(float tickDelta, CallbackInfoReturnable<Float> cir) {
      if (NoRender.hideThunder()) {
         cir.setReturnValue(0.0F);
      }

   }

   @Inject(
      method = {"method_8486(DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FFZ)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$cancelWeatherPointSound(double x, double y, double z, class_3414 soundEvent, class_3419 soundCategory, float volume, float pitch, boolean useDistance, CallbackInfo ci) {
      if (NoRender.shouldCancelWeatherSound(soundEvent)) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"method_45446(Lnet/minecraft/class_2338;Lnet/minecraft/class_3414;Lnet/minecraft/class_3419;FFZ)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$cancelWeatherBlockSound(class_2338 blockPos, class_3414 soundEvent, class_3419 soundCategory, float volume, float pitch, boolean useDistance, CallbackInfo ci) {
      if (NoRender.shouldCancelWeatherSound(soundEvent)) {
         ci.cancel();
      }

   }
}
