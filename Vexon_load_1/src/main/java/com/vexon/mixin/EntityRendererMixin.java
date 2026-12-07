package com.vexon.mixin;

import com.vexon.module.combat.Hitbox;
import com.vexon.module.misc.NameTags;
import com.vexon.util.render.WitherRaidTracker;
import net.minecraft.class_10017;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_4587;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_897.class})
public class EntityRendererMixin {
   @Inject(
      method = {"method_62354(Lnet/minecraft/class_1297;Lnet/minecraft/class_10017;F)V"},
      at = {@At("TAIL")}
   )
   private void vexon$updateNametagState(class_1297 entity, class_10017 state, float tickDelta, CallbackInfo ci) {
      if (entity instanceof class_1309 livingEntity) {
         if (NameTags.isActive()) {
            NameTags nameTags = NameTags.instance;
            if (nameTags != null && nameTags.shouldRenderForState(livingEntity, state.field_53332) && !state.field_53333) {
               WitherRaidTracker.mark(state);
               return;
            }

            WitherRaidTracker.clear(state);
            return;
         }
      }

      WitherRaidTracker.clear(state);
   }

   @Inject(
      method = {"method_3926(Lnet/minecraft/class_10017;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$renderCustomNametag(class_10017 state, class_4587 matrices, class_11659 commandQueue, class_12075 cameraState, CallbackInfo ci) {
      if (WitherRaidTracker.hasEntry(state)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_55831(Lnet/minecraft/class_10017;)F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void vexon$hitbox(class_10017 state, CallbackInfoReturnable<Float> cir) {
      Hitbox hitbox = Hitbox.INSTANCE;
      if (hitbox != null && hitbox.isEnabled()) {
         cir.setReturnValue((Float)cir.getReturnValue() + (Float)hitbox.size.getValue());
      }

   }
}
