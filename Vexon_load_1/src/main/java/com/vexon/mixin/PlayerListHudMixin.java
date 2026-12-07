package com.vexon.mixin;

import com.vexon.module.donut.FakeStats;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_269;
import net.minecraft.class_332;
import net.minecraft.class_355;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_355.class})
public class PlayerListHudMixin {
   @Shadow
   private class_2561 field_2154;

   @Inject(
      method = {"method_1919(Lnet/minecraft/class_332;ILnet/minecraft/class_269;Lnet/minecraft/class_266;)V"},
      at = {@At("HEAD")}
   )
   private void vexon$fakeFooter(class_332 context, int width, class_269 scoreboard, class_266 objective, CallbackInfo ci) {
      FakeStats fakeStats = FakeStats.getInstance();
      if (fakeStats != null && fakeStats.isEnabled() && this.field_2154 != null) {
         class_2561 updatedFooter = fakeStats.fakeFooterText(this.field_2154);
         if (updatedFooter != null) {
            this.field_2154 = updatedFooter;
         }

      }
   }
}
