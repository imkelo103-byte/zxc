package com.vexon.mixin;

import com.vexon.module.render.NoRender;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_9976;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({class_9976.class})
public abstract class WeatherRenderingMixin {
   @Invoker("method_62317")
   protected abstract class_1959.class_1963 vexon$getPrecipitationAt(class_1937 var1, class_2338 var2);

   @Redirect(
      method = {"method_62315(Lnet/minecraft/class_1937;IFLnet/minecraft/class_243;Lnet/minecraft/class_12077;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_9976;method_62317(Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;)Lnet/minecraft/class_1959$class_1963;"
)
   )
   private class_1959.class_1963 vexon$filterRenderedPrecipitation(class_9976 instance, class_1937 world, class_2338 blockPos) {
      return NoRender.filterPrecipitation(this.vexon$getPrecipitationAt(world, blockPos));
   }

   @Redirect(
      method = {"method_62319(Lnet/minecraft/class_638;Lnet/minecraft/class_4184;ILnet/minecraft/class_4066;I)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_9976;method_62317(Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;)Lnet/minecraft/class_1959$class_1963;"
)
   )
   private class_1959.class_1963 vexon$filterWeatherParticlesAndSounds(class_9976 instance, class_1937 world, class_2338 blockPos) {
      return NoRender.filterPrecipitation(this.vexon$getPrecipitationAt(world, blockPos));
   }
}
