package com.vexon.mixin;

import com.vexon.module.misc.FreeLook;
import com.vexon.module.render.Freecam;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_4184.class})
public abstract class CameraMixin {
   @Shadow
   protected abstract void method_19327(double var1, double var3, double var5);

   @Shadow
   protected abstract void method_19325(float var1, float var2);

   @Shadow
   protected abstract float method_19318(float var1);

   @Shadow
   protected abstract void method_19324(float var1, float var2, float var3);

   @Inject(
      method = {"method_19321(Lnet/minecraft/class_1937;Lnet/minecraft/class_1297;ZZF)V"},
      at = {@At("TAIL")}
   )
   private void onUpdate(class_1937 world, class_1297 entity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
      if (Freecam.instance != null && Freecam.instance.isEnabled()) {
         Freecam.instance.updateCameraMovement();
         double x = Freecam.instance.getInterpolatedX(tickDelta);
         double y = Freecam.instance.getInterpolatedY(tickDelta);
         double z = Freecam.instance.getInterpolatedZ(tickDelta);
         float yaw = Freecam.instance.getInterpolatedYaw(tickDelta);
         float pitch = Freecam.instance.getInterpolatedPitch(tickDelta);
         this.method_19327(x, y, z);
         this.method_19325(yaw, pitch);
      } else {
         FreeLook freeLook = FreeLook.instance;
         if (freeLook != null && freeLook.isCameraActive() && entity != null) {
            class_243 cameraPos = entity.method_5836(tickDelta);
            this.method_19325(freeLook.getCameraYaw(), freeLook.getCameraPitch());
            this.method_19327(cameraPos.field_1352, cameraPos.field_1351, cameraPos.field_1350);
            float distance = freeLook.getDistance();
            if (!freeLook.shouldWallClip()) {
               distance = this.method_19318(distance);
            }

            this.method_19324(-distance, 0.0F, 0.0F);
         }

      }
   }

   @Inject(
      method = {"method_19333()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onIsThirdPerson(CallbackInfoReturnable<Boolean> cir) {
      if (Freecam.instance != null && Freecam.instance.isEnabled()) {
         cir.setReturnValue(true);
      } else {
         if (FreeLook.instance != null && FreeLook.instance.isCameraActive()) {
            cir.setReturnValue(true);
         }

      }
   }
}
