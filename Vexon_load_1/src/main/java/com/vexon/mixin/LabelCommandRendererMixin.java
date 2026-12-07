package com.vexon.mixin;

import com.vexon.util.render.WitherRaidTracker;
import net.minecraft.class_11689;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_4597;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({class_11689.class})
public class LabelCommandRendererMixin {
   @Redirect(
      method = {"method_73014(Lnet/minecraft/class_11788;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_327;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_327;method_27522(Lnet/minecraft/class_2561;FFIZLorg/joml/Matrix4f;Lnet/minecraft/class_4597;Lnet/minecraft/class_327$class_6415;II)V",
   ordinal = 1
),
      require = 0
   )
   private void vexon$drawHealthLabelsWithOutline(class_327 textRenderer, class_2561 text, float x, float y, int color, boolean shadow, Matrix4f matrix, class_4597 vertexConsumers, class_327.class_6415 layerType, int backgroundColor, int light) {
      if (!WitherRaidTracker.isOutlinedLabel(text)) {
         textRenderer.method_27522(text, x, y, color, shadow, matrix, vertexConsumers, layerType, backgroundColor, light);
      } else {
         textRenderer.method_37296(text.method_30937(), x, y, color, -16777216, matrix, vertexConsumers, light);
      }
   }
}
