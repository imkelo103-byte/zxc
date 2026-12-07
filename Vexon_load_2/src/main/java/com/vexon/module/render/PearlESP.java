package com.vexon.module.render;

import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import java.awt.Color;
import net.minecraft.class_10799;
import net.minecraft.class_12246;
import net.minecraft.class_12247;
import net.minecraft.class_1297;
import net.minecraft.class_1684;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_9801;
import net.minecraft.class_12247.class_4750;
import org.lwjgl.opengl.GL11;

public final class PearlESP extends Module {
   public static PearlESP INSTANCE;
   private final Setting<Boolean> tracers = new Setting<Boolean>("Tracers", true);
   private final Setting<Double> tracerWidth = new Setting<Double>("Tracer Width", (double)1.5F, (double)0.5F, (double)5.0F);
   private final Setting<Boolean> filledBox = new Setting<Boolean>("Box", true);
   private final Setting<Integer> fillAlpha = new Setting<Integer>("Fill Alpha", 100, 0, 255);
   private final Setting<Color> colorSetting = new Setting<Color>("Color", new Color(148, 0, 211));
   private static final class_1921 PEARL_LINES;
   private static final class_1921 PEARL_FILL;

   public PearlESP() {
      super("Pearl ESP", Category.RENDER);
      INSTANCE = this;
      this.addSetting(this.tracers);
      this.addSetting(this.tracerWidth);
      this.addSetting(this.filledBox);
      this.addSetting(this.fillAlpha);
      this.addSetting(this.colorSetting);
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null && matrices != null) {
         class_4184 camera = mc.field_1773.method_19418();
         class_243 cameraPos = camera.method_71156();
         class_243 tracerStart = Freecam.resolveTracerOrigin(cameraPos, tickDelta).method_1020(cameraPos);
         Color c = this.colorSetting.getValue();
         int r = c.getRed();
         int g = c.getGreen();
         int b = c.getBlue();
         int fa = (Integer)this.fillAlpha.getValue();
         int fillColor = fa << 24 | r << 16 | g << 8 | b;
         int lineColour = -16777216 | r << 16 | g << 8 | b;
         float tw = ((Double)this.tracerWidth.getValue()).floatValue();
         class_4597 consumers = mc.method_22940().method_23000();
         class_4588 tracerConsumer = (Boolean)this.tracers.getValue() && consumers != null ? consumers.method_73477(PEARL_LINES) : null;
         class_287 fillBuilder = (Boolean)this.filledBox.getValue() ? class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576) : null;

         for(class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1684) {
               class_1684 pearl = (class_1684)entity;
               double x = class_3532.method_16436((double)tickDelta, pearl.field_6038, pearl.method_23317()) - cameraPos.field_1352;
               double y = class_3532.method_16436((double)tickDelta, pearl.field_5971, pearl.method_23318()) - cameraPos.field_1351;
               double z = class_3532.method_16436((double)tickDelta, pearl.field_5989, pearl.method_23321()) - cameraPos.field_1350;
               double size = (double)0.25F;
               if (fillBuilder != null) {
                  writeFilledBox(fillBuilder, matrices, x - size, y, z - size, x + size, y + size * (double)2.0F, z + size, fillColor);
               }

               if (tracerConsumer != null) {
                  class_243 target = new class_243(x, y + size, z);
                  drawTracer(matrices, tracerConsumer, tracerStart, target, lineColour, tw);
               }
            }
         }

         if (fillBuilder != null) {
            class_9801 buf = fillBuilder.method_60794();
            if (buf != null) {
               GL11.glDisable(2929);
               PEARL_FILL.method_60895(buf);
               GL11.glEnable(2929);
               buf.close();
            }
         }

         if (tracerConsumer != null && consumers instanceof class_4597.class_4598) {
            class_4597.class_4598 immediate = (class_4597.class_4598)consumers;
            GL11.glDisable(2929);
            immediate.method_22994(PEARL_LINES);
            GL11.glEnable(2929);
         }

      }
   }

   private static void drawTracer(class_4587 matrices, class_4588 consumer, class_243 from, class_243 to, int color, float lineWidth) {
      int alpha = color >>> 24 & 255;
      int red = color >>> 16 & 255;
      int green = color >>> 8 & 255;
      int blue = color & 255;
      class_4587.class_4665 entry = matrices.method_23760();
      float nx = (float)(to.field_1352 - from.field_1352);
      float ny = (float)(to.field_1351 - from.field_1351);
      float nz = (float)(to.field_1350 - from.field_1350);
      float len = (float)Math.sqrt((double)(nx * nx + ny * ny + nz * nz));
      if (len > 0.0F) {
         nx /= len;
         ny /= len;
         nz /= len;
      } else {
         ny = 1.0F;
      }

      consumer.method_56824(entry, (float)from.field_1352, (float)from.field_1351, (float)from.field_1350).method_1336(red, green, blue, alpha).method_60831(entry, nx, ny, nz).method_75298(lineWidth);
      consumer.method_56824(entry, (float)to.field_1352, (float)to.field_1351, (float)to.field_1350).method_1336(red, green, blue, alpha).method_60831(entry, nx, ny, nz).method_75298(lineWidth);
   }

   private static void writeFilledBox(class_287 builder, class_4587 matrices, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int color) {
      int alpha = color >>> 24 & 255;
      int red = color >>> 16 & 255;
      int green = color >>> 8 & 255;
      int blue = color & 255;
      float x0 = (float)minX;
      float y0 = (float)minY;
      float z0 = (float)minZ;
      float x1 = (float)maxX;
      float y1 = (float)maxY;
      float z1 = (float)maxZ;
      class_4587.class_4665 entry = matrices.method_23760();
      builder.method_56824(entry, x0, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z1).method_1336(red, green, blue, alpha);
   }

   static {
      PEARL_LINES = class_1921.method_75940("vexon_pearl_lines", class_12247.method_75927(class_10799.field_56833).method_75931(class_12246.field_63980).method_75932(class_4750.field_21853).method_75929(1024).method_75938());
      PEARL_FILL = class_1921.method_75940("vexon_pearl_fill", class_12247.method_75927(class_10799.field_56837).method_75931(class_12246.field_63981).method_75932(class_4750.field_21853).method_75929(2048).method_75938());
   }
}
