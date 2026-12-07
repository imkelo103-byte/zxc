package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_243;
import net.minecraft.class_4184;
import net.minecraft.class_4587;

public final class JumpCircles extends Module {
   private final Setting<Float> lifetime = new Setting<Float>("Lifetime", 1.5F, 0.1F, 5.0F);
   private final Setting<Float> startRadius = new Setting<Float>("Start Radius", 0.55F, 0.1F, 3.0F);
   private final Setting<Float> endRadius = new Setting<Float>("End Radius", 1.8F, 0.2F, 6.0F);
   private final Setting<Float> lineWidth = new Setting<Float>("Line Width", 2.0F, 0.5F, 6.0F);
   private final Setting<Color> color = new Setting<Color>("Color", new Color(120, 220, 255, 255));
   private final Setting<Boolean> glowMode = new Setting<Boolean>("Glow Mode", false);
   private final Setting<Boolean> glowFilled = new Setting<Boolean>("Glow Filled", false);
   private final List<JumpCircle> circles = new ArrayList();
   private boolean wasOnGround = true;
   private double lastJumpX;
   private double lastJumpY;
   private double lastJumpZ;

   public JumpCircles() {
      super("JumpCircles", Category.RENDER);
      this.addSetting(this.lifetime);
      this.addSetting(this.startRadius);
      this.addSetting(this.endRadius);
      this.addSetting(this.lineWidth);
      this.addSetting(this.color);
      this.addSetting(this.glowMode);
      this.addSetting(this.glowFilled);
   }

   public void onEnable() {
      this.circles.clear();
      this.wasOnGround = true;
   }

   public void onDisable() {
      this.circles.clear();
   }

   public void onTick() {
      if (mc.field_1724 != null) {
         boolean onGround = mc.field_1724.method_24828();
         if (onGround) {
            this.lastJumpX = mc.field_1724.method_23317();
            this.lastJumpY = mc.field_1724.method_23318();
            this.lastJumpZ = mc.field_1724.method_23321();
         }

         if (this.wasOnGround && !onGround && mc.field_1724.method_18798().field_1351 > (double)0.0F) {
            this.circles.add(new JumpCircle(this.lastJumpX, this.lastJumpY + 0.02, this.lastJumpZ, System.currentTimeMillis()));
         }

         this.wasOnGround = onGround;
         long now = System.currentTimeMillis();
         long lifetimeMs = (long)((Float)this.lifetime.getValue() * 1000.0F);
         Iterator<JumpCircle> iterator = this.circles.iterator();

         while(iterator.hasNext()) {
            if (now - ((JumpCircle)iterator.next()).startTimeMs >= lifetimeMs) {
               iterator.remove();
            }
         }

      }
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null && !this.circles.isEmpty()) {
         class_4184 camera = World3DRenderer.getCamera();
         if (camera != null) {
            class_243 cameraPos = World3DRenderer.getCameraPos(camera);
            long now = System.currentTimeMillis();
            long lifetimeMs = (long)((Float)this.lifetime.getValue() * 1000.0F);
            double start = (double)(Float)this.startRadius.getValue();
            double end = (double)(Float)this.endRadius.getValue();
            float width = (Float)this.lineWidth.getValue();
            Color baseColor = this.color.getValue();
            int baseAlpha = baseColor.getAlpha();
            matrices.method_22903();
            World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);

            for(JumpCircle circle : this.circles) {
               float progress = (float)(now - circle.startTimeMs) / (float)lifetimeMs;
               progress = Math.max(0.0F, Math.min(1.0F, progress));
               progress = 1.0F - (1.0F - progress) * (1.0F - progress) * (1.0F - progress);
               double radius = start + (end - start) * (double)progress;
               int alpha = (int)((float)baseAlpha * (1.0F - progress));
               if (alpha > 0) {
                  Color drawColor = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), alpha);
                  double relX = circle.x - cameraPos.field_1352;
                  double relY = circle.y - cameraPos.field_1351;
                  double relZ = circle.z - cameraPos.field_1350;
                  class_243[] points = new class_243[129];

                  for(int i = 0; i <= 128; ++i) {
                     double angle = (Math.PI * 2D) * ((double)i / (double)128.0F);
                     points[i] = new class_243(relX + Math.cos(angle) * radius, relY, relZ + Math.sin(angle) * radius);
                  }

                  if ((Boolean)this.glowFilled.getValue()) {
                     int r = baseColor.getRed();
                     int g = baseColor.getGreen();
                     int b = baseColor.getBlue();

                     for(int ring = 1; ring <= 32; ++ring) {
                        double scale = (double)ring / (double)32.0F;
                        double ringRadius = radius * ((double)1.0F - scale);
                        if (!(ringRadius < 0.05)) {
                           int ringAlpha = Math.max(1, (int)((double)alpha * ((double)1.0F - scale * 0.6) * 0.55));
                           Color ringColor = new Color(r, g, b, ringAlpha);
                           class_243[] ringPoints = new class_243[129];

                           for(int i = 0; i <= 128; ++i) {
                              double angle = (Math.PI * 2D) * ((double)i / (double)128.0F);
                              ringPoints[i] = new class_243(relX + Math.cos(angle) * ringRadius, relY, relZ + Math.sin(angle) * ringRadius);
                           }

                           drawCircle(batch, ringPoints, ringColor, width * 8.0F);
                        }
                     }
                  }

                  if ((Boolean)this.glowMode.getValue()) {
                     int r = baseColor.getRed();
                     int g = baseColor.getGreen();
                     int b = baseColor.getBlue();
                     drawCircle(batch, points, new Color(r, g, b, Math.max(1, alpha / 16)), width * 18.0F);
                     drawCircle(batch, points, new Color(r, g, b, Math.max(1, alpha / 12)), width * 14.0F);
                     drawCircle(batch, points, new Color(r, g, b, Math.max(1, alpha / 9)), width * 11.0F);
                     drawCircle(batch, points, new Color(r, g, b, Math.max(1, alpha / 6)), width * 8.5F);
                     drawCircle(batch, points, new Color(r, g, b, Math.max(1, alpha / 4)), width * 6.0F);
                     drawCircle(batch, points, new Color(r, g, b, Math.max(1, alpha / 2)), width * 4.0F);
                     drawCircle(batch, points, new Color(r, g, b, Math.min(255, alpha)), width * 2.8F);
                     drawCircle(batch, points, new Color(255, 255, 255, Math.min(255, (int)((float)alpha * 1.4F))), width * 1.6F);
                  } else {
                     drawCircle(batch, points, drawColor, width);
                  }
               }
            }

            batch.flush();
            matrices.method_22909();
         }
      }
   }

   private static void drawCircle(World3DRenderer.WorldBatch batch, class_243[] points, Color color, float width) {
      for(int i = 1; i < points.length; ++i) {
         batch.renderLine(color, points[i - 1], points[i], width);
      }

   }

   private static final class JumpCircle {
      final double x;
      final double y;
      final double z;
      final long startTimeMs;

      JumpCircle(double x, double y, double z, long startTimeMs) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.startTimeMs = startTimeMs;
      }
   }
}
