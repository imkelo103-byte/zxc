package com.vexon.mixin;

import com.vexon.module.donut.FakeRoles;
import com.vexon.module.misc.FreeLook;
import com.vexon.module.misc.NameProtect;
import com.vexon.module.render.Freecam;
import net.minecraft.class_1297;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1297.class})
public class EntityMixin {
   @Inject(
      method = {"method_5872(DD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onChangeLookDirection(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
      if (this == class_310.method_1551().field_1724) {
         if (Freecam.instance != null && Freecam.instance.isEnabled()) {
            Freecam.instance.updateRotation(cursorDeltaX * 0.15 * (double)Freecam.instance.getLookSensitivity(), cursorDeltaY * 0.15 * (double)Freecam.instance.getLookSensitivity());
            ci.cancel();
         } else {
            if (FreeLook.instance != null && FreeLook.instance.isCameraActive()) {
               FreeLook.instance.consumeMouseDelta(cursorDeltaX, cursorDeltaY);
               ci.cancel();
            }

         }
      }
   }

   @Inject(
      method = {"method_5715()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onIsSneaking(CallbackInfoReturnable<Boolean> cir) {
      if (Freecam.instance != null && Freecam.instance.isEnabled() && (class_1297)this == class_310.method_1551().field_1724) {
         cir.setReturnValue(false);
      }

   }

   @Inject(
      method = {"method_5640(D)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onShouldRender(double distance, CallbackInfoReturnable<Boolean> cir) {
      if (Freecam.instance != null && Freecam.instance.isEnabled() && distance < (double)25600.0F) {
         cir.setReturnValue(true);
      }

   }

   @Inject(
      method = {"method_5476()Lnet/minecraft/class_2561;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetDisplayName(CallbackInfoReturnable<class_2561> cir) {
      if (NameProtect.instance != null && NameProtect.instance.isEnabled() && class_310.method_1551().method_1548() != null) {
         String username = class_310.method_1551().method_1548().method_1676();
         if (username != null) {
            class_2561 nameText = (class_2561)cir.getReturnValue();
            if (nameText != null) {
               String text = nameText.getString();
               if (text.contains(username)) {
                  cir.setReturnValue(class_2561.method_43470(text.replace(username, NameProtect.instance.getFakeName())));
               }
            }
         }
      }

      if (FakeRoles.isActive()) {
         class_2561 modified = FakeRoles.modifyChatText((class_2561)cir.getReturnValue());
         if (modified != cir.getReturnValue()) {
            cir.setReturnValue(modified);
         }
      }

   }

   @Inject(
      method = {"method_5477()Lnet/minecraft/class_2561;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetName(CallbackInfoReturnable<class_2561> cir) {
      if (NameProtect.instance != null && NameProtect.instance.isEnabled() && class_310.method_1551().method_1548() != null) {
         String username = class_310.method_1551().method_1548().method_1676();
         if (username != null) {
            class_2561 nameText = (class_2561)cir.getReturnValue();
            if (nameText != null) {
               String text = nameText.getString();
               if (text.contains(username)) {
                  cir.setReturnValue(class_2561.method_43470(text.replace(username, NameProtect.instance.getFakeName())));
               }
            }
         }
      }

      if (FakeRoles.isActive()) {
         class_2561 modified = FakeRoles.modifyChatText((class_2561)cir.getReturnValue());
         if (modified != cir.getReturnValue()) {
            cir.setReturnValue(modified);
         }
      }

   }
}
