package com.vexon.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.vexon.module.ModuleManager;
import com.vexon.module.render.NoRender;
import com.vexon.util.render.World3DRenderer;
import com.vexon.util.render.WorldToScreenProjector;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_761;
import net.minecraft.class_9779;
import net.minecraft.class_9909;
import net.minecraft.class_9922;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_761.class})
public class WorldRendererMixin {
   private static final Matrix4f capturedMatrix = new Matrix4f();
   private static boolean hasCapturedMatrix;
   private static float capturedTickDelta = 1.0F;

   @Inject(
      method = {"method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"},
      at = {@At("HEAD")}
   )
   private void captureRenderState(class_9922 allocator, class_9779 tickCounter, boolean renderBlockOutline, class_4184 camera, Matrix4f positionMatrix, Matrix4f projectionMatrix, Matrix4f fogMatrix, GpuBufferSlice fogBuffer, Vector4f fogColor, boolean renderSky, CallbackInfo ci) {
      capturedMatrix.set(positionMatrix);
      WorldToScreenProjector.modelViewMatrix.set(positionMatrix);
      WorldToScreenProjector.positionMatrix.set(positionMatrix);
      WorldToScreenProjector.projectionMatrix.set(projectionMatrix);
      World3DRenderer.updateFrustum(positionMatrix, projectionMatrix, camera.method_71156());
      hasCapturedMatrix = true;
      capturedTickDelta = tickCounter.method_60637(false);
   }

   @Inject(
      method = {"method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"},
      at = {@At("RETURN")}
   )
   private void onRender(CallbackInfo ci) {
      if (hasCapturedMatrix) {
         class_4587 matrices = new class_4587();
         matrices.method_34425(capturedMatrix);
         ModuleManager.INSTANCE.onRender(matrices, capturedTickDelta);
         World3DRenderer.flushImmediateDraws();
      }

   }

   @Inject(
      method = {"method_62203(Lnet/minecraft/class_9909;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$skipWeatherPass(class_9909 frameGraphBuilder, GpuBufferSlice fogBuffer, CallbackInfo ci) {
      if (NoRender.hideAllPrecipitation()) {
         ci.cancel();
      }

   }
}
