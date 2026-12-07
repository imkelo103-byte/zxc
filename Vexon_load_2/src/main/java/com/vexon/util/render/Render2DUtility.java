package com.vexon.util.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderPass;
import com.vexon.VexonClient;
import com.vexon.util.render.shader.ArcGPU;
import com.vexon.util.render.shader.ArcOutlineGPU;
import com.vexon.util.render.shader.BlurShader;
import com.vexon.util.render.shader.LiquidGlassShader;
import com.vexon.util.render.shader.OutlineShader;
import com.vexon.util.render.shader.RoundedRectShader;
import com.vexon.util.render.shader.TextureShader;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1041;
import net.minecraft.class_1044;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_408;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;

public final class Render2DUtility {
   private static final List<Runnable> deferredTasks = new ArrayList();
   private static final ThreadLocal<Matrix4f> projectionScratch = ThreadLocal.withInitial(Matrix4f::new);
   private static boolean scissorActive;
   private static int scissorX;
   private static int scissorY;
   private static int scissorWidth;
   private static int scissorHeight;
   private static boolean shadersAvailable = true;

   private Render2DUtility() {
   }

   public static int getFixedScaledWidth() {
      return class_310.method_1551().method_22683().method_4480();
   }

   public static int getFixedScaledHeight() {
      return class_310.method_1551().method_22683().method_4507();
   }

   public static float getScaleFactor() {
      return (float)class_310.method_1551().method_22683().method_4495();
   }

   public static float convertX(float value) {
      return value * getScaleFactor();
   }

   public static float convertY(float value) {
      return value * getScaleFactor();
   }

   public static float convertSize(float value) {
      return value * getScaleFactor();
   }

   public static Matrix4f createProjection() {
      Matrix4f projection = (Matrix4f)projectionScratch.get();
      return projection.identity().ortho(0.0F, (float)getFixedScaledWidth(), (float)getFixedScaledHeight(), 0.0F, -1000.0F, 1000.0F);
   }

   public static Matrix4f createProjection(class_332 drawContext) {
      class_1041 window = class_310.method_1551().method_22683();
      Matrix3x2fStack matrices = drawContext.method_51448();
      Matrix4f projection = (Matrix4f)projectionScratch.get();
      projection.identity().ortho(0.0F, (float)window.method_4486(), (float)window.method_4502(), 0.0F, -1000.0F, 1000.0F).mul(new Matrix4f(matrices.m00(), matrices.m01(), 0.0F, 0.0F, matrices.m10(), matrices.m11(), 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, matrices.m20(), matrices.m21(), 0.0F, 1.0F));
      return projection;
   }

   public static Matrix4f copyProjection(class_332 drawContext) {
      return new Matrix4f(createProjection(drawContext));
   }

   public static boolean hasScreenOpen() {
      class_310 client = class_310.method_1551();
      return client.field_1755 != null && !(client.field_1755 instanceof class_408);
   }

   public static void drawRoundedRect(class_332 drawContext, float x, float y, float width, float height, float radius, int color, boolean deferred) {
      drawRoundedRect(createProjection(drawContext), x, y, width, height, radius, color, deferred);
   }

   public static void drawRoundedRect(class_332 drawContext, float x, float y, float width, float height, float radius, boolean deferred, int... colors) {
      drawRoundedRect(createProjection(drawContext), x, y, width, height, radius, radius, radius, radius, deferred, colors);
   }

   public static void drawRoundedRect(class_332 drawContext, float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, boolean deferred, int... colors) {
      drawRoundedRect(createProjection(drawContext), x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, deferred, colors);
   }

   public static void drawRoundedRect(Matrix4f projection, float x, float y, float width, float height, float radius, int color, boolean deferred) {
      drawRoundedRect(projection, x, y, width, height, radius, radius, radius, radius, deferred, color);
   }

   public static void drawRoundedRect(Matrix4f projection, float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, boolean deferred, int... colors) {
      if (shadersAvailable) {
         if (deferred) {
            Matrix4f copiedProjection = new Matrix4f(projection);
            deferredTasks.add((Runnable)() -> RoundedRectShader.draw(copiedProjection, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, 0.0F, colors));
         } else {
            RoundedRectShader.draw(projection, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, 0.0F, colors);
         }
      }
   }

   public static void drawRoundedRect(Matrix4f projection, float x, float y, float width, float height, float radius, boolean deferred, int... colors) {
      drawRoundedRect(projection, x, y, width, height, radius, radius, radius, radius, deferred, colors);
   }

   public static void drawOutline(class_332 drawContext, float x, float y, float width, float height, float radius, float thickness, int color, boolean deferred) {
      drawOutline(createProjection(drawContext), x, y, width, height, radius, radius, radius, radius, thickness, color, deferred);
   }

   public static void drawOutline(class_332 drawContext, float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, float thickness, int color, boolean deferred) {
      drawOutline(createProjection(drawContext), x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, thickness, color, deferred);
   }

   public static void drawOutline(class_332 drawContext, float x, float y, float width, float height, float radius, float thickness, boolean deferred, int... colors) {
      drawOutline(createProjection(drawContext), x, y, width, height, radius, radius, radius, radius, thickness, deferred, colors);
   }

   public static void drawOutline(class_332 drawContext, float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, float thickness, boolean deferred, int... colors) {
      drawOutline(createProjection(drawContext), x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, thickness, deferred, colors);
   }

   public static void drawOutline(Matrix4f projection, float x, float y, float width, float height, float radius, float thickness, int color, boolean deferred) {
      drawOutline(projection, x, y, width, height, radius, radius, radius, radius, thickness, color, deferred);
   }

   public static void drawOutline(Matrix4f projection, float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, float thickness, int color, boolean deferred) {
      if (shadersAvailable) {
         if (deferred) {
            Matrix4f copiedProjection = new Matrix4f(projection);
            deferredTasks.add((Runnable)() -> OutlineShader.draw(copiedProjection, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, thickness, 0.0F, color));
         } else {
            OutlineShader.draw(projection, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, thickness, 0.0F, color);
         }
      }
   }

   public static void drawOutline(Matrix4f projection, float x, float y, float width, float height, float radius, float thickness, boolean deferred, int... colors) {
      drawOutline(projection, x, y, width, height, radius, radius, radius, radius, thickness, deferred, colors);
   }

   public static void drawOutline(Matrix4f projection, float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, float thickness, boolean deferred, int... colors) {
      if (shadersAvailable) {
         if (deferred) {
            Matrix4f copiedProjection = new Matrix4f(projection);
            deferredTasks.add((Runnable)() -> OutlineShader.draw(copiedProjection, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, thickness, 0.0F, colors));
         } else {
            OutlineShader.draw(projection, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, thickness, 0.0F, colors);
         }
      }
   }

   public static void drawBlur(class_332 drawContext, float x, float y, float width, float height, float alpha, float radius, boolean deferred) {
      if (shadersAvailable) {
         Matrix4f projection = createProjection(drawContext);
         if (deferred) {
            Matrix4f copiedProjection = new Matrix4f(projection);
            deferredTasks.add((Runnable)() -> BlurShader.draw(copiedProjection, x, y, width, height, alpha, radius, 0.0F));
         } else {
            BlurShader.draw(projection, x, y, width, height, alpha, radius, 0.0F);
         }
      }
   }

   public static void drawArc(class_332 drawContext, float x, float y, float width, float height, float start, float end, int color, boolean deferred) {
      drawArc(createProjection(drawContext), x, y, width, height, start, end, color, deferred);
   }

   public static void drawArc(class_332 drawContext, float x, float y, float width, float height, float start, float end, boolean deferred, int... colors) {
      drawArc(createProjection(drawContext), x, y, width, height, start, end, deferred, colors);
   }

   public static void drawArc(Matrix4f projection, float x, float y, float width, float height, float start, float end, int color, boolean deferred) {
      if (shadersAvailable) {
         if (deferred) {
            Matrix4f copiedProjection = new Matrix4f(projection);
            deferredTasks.add((Runnable)() -> ArcGPU.draw(copiedProjection, x, y, width, height, start, end, 0.0F, color));
         } else {
            ArcGPU.draw(projection, x, y, width, height, start, end, 0.0F, color);
         }
      }
   }

   public static void drawArc(Matrix4f projection, float x, float y, float width, float height, float start, float end, boolean deferred, int... colors) {
      if (shadersAvailable) {
         if (deferred) {
            Matrix4f copiedProjection = new Matrix4f(projection);
            deferredTasks.add((Runnable)() -> ArcGPU.draw(copiedProjection, x, y, width, height, start, end, 0.0F, colors));
         } else {
            ArcGPU.draw(projection, x, y, width, height, start, end, 0.0F, colors);
         }
      }
   }

   public static void arcOutline(class_332 drawContext, float x, float y, float width, float height, float start, float end, float thickness, int color, int segments, boolean deferred) {
      arcOutline(createProjection(drawContext), x, y, width, height, start, end, thickness, color, segments, deferred);
   }

   public static void arcOutline(Matrix4f projection, float x, float y, float width, float height, float start, float end, float thickness, int color, int segments, boolean deferred) {
      if (shadersAvailable) {
         if (deferred) {
            Matrix4f copiedProjection = new Matrix4f(projection);
            deferredTasks.add((Runnable)() -> ArcOutlineGPU.draw(copiedProjection, x, y, width, height, start, end, thickness, color, segments, 0.0F));
         } else {
            ArcOutlineGPU.draw(projection, x, y, width, height, start, end, thickness, color, segments, 0.0F);
         }
      }
   }

   public static void drawTexture(class_332 drawContext, float x, float y, float size, class_2960 textureId, int color, float alpha, boolean deferred) {
      drawTexture(createProjection(drawContext), x, y, size, textureId, color, alpha, deferred);
   }

   public static void drawTexture(Matrix4f projection, float x, float y, float size, class_2960 textureId, int color, float alpha, boolean deferred) {
      if (shadersAvailable) {
         class_1044 texture = class_310.method_1551().method_1531().method_4619(textureId);
         if (texture != null) {
            if (deferred) {
               Matrix4f copiedProjection = new Matrix4f(projection);
               deferredTasks.add((Runnable)() -> TextureShader.draw(copiedProjection, x, y, size, texture.method_71659(), color, alpha, 0.0F));
            } else {
               TextureShader.draw(projection, x, y, size, texture.method_71659(), color, alpha, 0.0F);
            }
         }
      }
   }

   public static void drawLiquidGlass(class_332 drawContext, float x, float y, float width, float height, float radius, float blurRadius, float cornerSmoothness, int color, boolean deferred) {
      if (shadersAvailable) {
         Matrix4f projection = createProjection(drawContext);
         float[] cornerRadii = new float[]{cornerSmoothness * radius / 2.0F, cornerSmoothness * radius / 2.0F, cornerSmoothness * radius / 2.0F, cornerSmoothness * radius / 2.0F};
         float alpha = (float)(color >> 24 & 255) / 255.0F;
         float refraction = height == 240.0F ? 100.0F : 50.0F;
         int opaqueColor = color | -16777216;
         if (deferred) {
            Matrix4f copiedProjection = new Matrix4f(projection);
            deferredTasks.add((Runnable)() -> LiquidGlassShader.draw(copiedProjection, x, y, width, height, cornerRadii, color, alpha, refraction, opaqueColor, 1.0F, true, 0.0F, blurRadius, radius, 0.0F));
         } else {
            LiquidGlassShader.draw(projection, x, y, width, height, cornerRadii, color, alpha, refraction, opaqueColor, 1.0F, true, 0.0F, blurRadius, radius, 0.0F);
         }
      }
   }

   public static void addOverrideTask(Runnable task) {
      deferredTasks.add(task);
   }

   public static void renderOverrides(class_332 drawContext) {
      if (!deferredTasks.isEmpty()) {
         GlStateManager._disableDepthTest();
         deferredTasks.forEach(Runnable::run);
         deferredTasks.clear();
         GlStateManager._enableDepthTest();
         scissorActive = false;
         GlStateManager._disableScissorTest();
      }
   }

   public static void clearOverrideTasks() {
      deferredTasks.clear();
   }

   public static boolean areShadersAvailable() {
      return shadersAvailable;
   }

   public static void reinitializeShaders() {
      try {
         RoundedRectShader.shutdown();
         OutlineShader.shutdown();
         TextureShader.shutdown();
         BlurShader.shutdown();
         LiquidGlassShader.shutdown();
         ArcGPU.shutdown();
         ArcOutlineGPU.shutdown();
         shadersAvailable = true;
      } catch (Error | Exception e) {
         shadersAvailable = false;
         VexonClient.LOGGER.warn("Shaders not available (mobile/GLES?): {}", ((Throwable)e).getMessage());
      }

      clearOverrideTasks();
   }

   public static boolean hasOverrideTasks() {
      return !deferredTasks.isEmpty();
   }

   public static void setScissor(float x, float y, float width, float height, boolean deferred) {
      if (deferred) {
         deferredTasks.add((Runnable)() -> applyScissorState(x, y, width, height));
      } else {
         applyScissorState(x, y, width, height);
      }
   }

   private static void applyScissorState(float x, float y, float width, float height) {
      class_1041 window = class_310.method_1551().method_22683();
      double scale = (double)window.method_4495();
      int framebufferWidth = window.method_4489();
      int framebufferHeight = window.method_4506();
      scissorActive = true;
      scissorX = (int)x;
      scissorY = (int)y;
      scissorWidth = (int)width;
      scissorHeight = (int)height;
      int left = (int)Math.round((double)scissorX * scale);
      int bottom = (int)Math.round((double)scissorY * scale);
      int scissorW = (int)Math.round((double)scissorWidth * scale);
      int scissorH = (int)Math.round((double)scissorHeight * scale);
      bottom = framebufferHeight - (bottom + scissorH);
      int clampedLeft = Math.max(0, left);
      int clampedBottom = Math.max(0, bottom);
      int clampedRight = Math.min(framebufferWidth, left + scissorW);
      int clampedTop = Math.min(framebufferHeight, bottom + scissorH);
      scissorW = Math.max(0, clampedRight - clampedLeft);
      scissorH = Math.max(0, clampedTop - clampedBottom);
      if (scissorW != 0 && scissorH != 0) {
         GlStateManager._enableScissorTest();
         GlStateManager._scissorBox(clampedLeft, clampedBottom, scissorW, scissorH);
      } else {
         scissorActive = false;
         GlStateManager._disableScissorTest();
      }
   }

   public static void applyScissor(RenderPass renderPass) {
      if (scissorActive) {
         renderPass.enableScissor(scissorX, scissorY, scissorX + scissorWidth, scissorY + scissorHeight);
      }

   }

   public static void clearScissor(boolean deferred) {
      if (deferred) {
         deferredTasks.add((Runnable)() -> {
            scissorActive = false;
            GlStateManager._disableScissorTest();
         });
      } else {
         scissorActive = false;
         GlStateManager._disableScissorTest();
      }
   }

   public static boolean isOverrideActive() {
      class_310 client = class_310.method_1551();
      return client.field_1755 == null || client.field_1755 instanceof class_408;
   }

   public static void unscaledProjection(class_332 drawContext) {
      double scale = (double)class_310.method_1551().method_22683().method_4495();
      drawContext.method_51448().scale((float)((double)1.0F / scale), (float)((double)1.0F / scale));
   }

   public static void scaledProjection(class_332 drawContext) {
      double scale = (double)class_310.method_1551().method_22683().method_4495();
      drawContext.method_51448().scale((float)scale, (float)scale);
   }

   public static int multiplyColor(int color, float factor) {
      int alpha = color & -16777216;
      float red = Math.min((float)(color >> 16 & 255) / 255.0F * factor, 1.0F);
      float green = Math.min((float)(color >> 8 & 255) / 255.0F * factor, 1.0F);
      float blue = Math.min((float)(color & 255) / 255.0F * factor, 1.0F);
      return alpha | (int)(red * 255.0F) << 16 | (int)(green * 255.0F) << 8 | (int)(blue * 255.0F);
   }

   public static int interpolateColor(int from, int to, float progress) {
      int fromAlpha = from >> 24 & 255;
      int fromRed = from >> 16 & 255;
      int fromGreen = from >> 8 & 255;
      int fromBlue = from & 255;
      int toAlpha = to >> 24 & 255;
      int toRed = to >> 16 & 255;
      int toGreen = to >> 8 & 255;
      int toBlue = to & 255;
      int alpha = (int)((float)fromAlpha + (float)(toAlpha - fromAlpha) * progress);
      int red = (int)((float)fromRed + (float)(toRed - fromRed) * progress);
      int green = (int)((float)fromGreen + (float)(toGreen - fromGreen) * progress);
      int blue = (int)((float)fromBlue + (float)(toBlue - fromBlue) * progress);
      return alpha << 24 | red << 16 | green << 8 | blue;
   }
}
