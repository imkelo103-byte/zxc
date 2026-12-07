package com.vexon.mixin;

import com.mojang.authlib.GameProfile;
import com.vexon.module.donut.FakeRoles;
import com.vexon.module.misc.SkinChanger;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_640;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_640.class})
public abstract class PlayerListEntryMixin {
   @Shadow
   public abstract GameProfile method_2966();

   @Inject(
      method = {"method_52810()Lnet/minecraft/class_8685;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$overrideListEntrySkin(CallbackInfoReturnable<class_8685> cir) {
      GameProfile profile = this.method_2966();
      if (profile != null && profile.id() != null) {
         class_8685 overrideSkin = SkinChanger.getOverrideSkin(profile.id());
         if (overrideSkin != null) {
            cir.setReturnValue(overrideSkin);
         }

      }
   }

   @Inject(
      method = {"method_2971()Lnet/minecraft/class_2561;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void vexon$fakeRoleDisplayName(CallbackInfoReturnable<class_2561> cir) {
      if (FakeRoles.isActive()) {
         GameProfile profile = this.method_2966();
         class_310 client = class_310.method_1551();
         if (profile != null && profile.id() != null && client != null && client.field_1724 != null) {
            if (profile.id().equals(client.field_1724.method_5667())) {
               class_2561 displayName = FakeRoles.buildPrefixedDisplayName(profile.name());
               if (displayName != null) {
                  cir.setReturnValue(displayName);
               }

            }
         }
      }
   }
}
