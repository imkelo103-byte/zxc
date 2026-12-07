package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.setting.EntityTypeSetSetting;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;

public final class MobESP extends Module {
   private final EntityTypeSetSetting mobTypes = new EntityTypeSetSetting("Mobs", new class_1299[0]);
   private final Setting<Double> alpha = new Setting<Double>("Alpha", (double)100.0F, (double)0.0F, (double)255.0F);
   private final Setting<Double> range = new Setting<Double>("Range", (double)128.0F, (double)16.0F, (double)512.0F);
   private final Setting<Boolean> tracers = new Setting<Boolean>("Tracers", false);
   private final Setting<Color> outlineColor = new Setting<Color>("Outline color", new Color(255, 80, 80));
   private final Setting<Color> fillColor = new Setting<Color>("Fill color", new Color(255, 80, 80));
   private final Setting<Color> tracerColor = new Setting<Color>("Tracer color", new Color(255, 80, 80));

   public MobESP() {
      super("Mob ESP", Category.RENDER);
      this.addSetting(this.mobTypes);
      this.addSetting(this.alpha);
      this.addSetting(this.range);
      this.addSetting(this.tracers);
      this.addSetting(this.outlineColor);
      this.addSetting(this.fillColor);
      this.addSetting(this.tracerColor);
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         Set<class_1299<?>> selectedMobs = this.mobTypes.getSelectedMobs();
         if (!selectedMobs.isEmpty()) {
            class_4184 camera = World3DRenderer.getCamera();
            if (camera != null) {
               class_243 cameraPos = World3DRenderer.getCameraPos(camera);
               double rangeSq = (Double)this.range.getValue() * (Double)this.range.getValue();
               int alphaValue = Math.max(0, Math.min(255, (int)Math.round((Double)this.alpha.getValue())));
               boolean drawTracers = (Boolean)this.tracers.getValue();
               Color outline = applyAlpha(this.outlineColor.getValue(), alphaValue);
               Color fill = applyAlpha(this.fillColor.getValue(), Math.max(0, alphaValue / 3));
               Color tracer = drawTracers ? applyAlpha(this.tracerColor.getValue(), 255) : null;
               class_243 forward = drawTracers ? World3DRenderer.getCameraForward(camera) : null;
               class_243 right = drawTracers ? World3DRenderer.getCameraRight(camera) : null;
               class_243 up = drawTracers ? World3DRenderer.getCameraUp(forward, right) : null;
               class_243 tracerStart = drawTracers ? forward.method_1021((double)150.0F) : null;
               List<EspBox> boxes = new ArrayList();

               for(class_1297 entity : mc.field_1687.method_18112()) {
                  if (entity != mc.field_1724 && !(entity instanceof class_1657) && entity instanceof class_1309) {
                     class_1309 living = (class_1309)entity;
                     if (living.method_5805() && selectedMobs.contains(entity.method_5864())) {
                        class_243 lerpedPos = getLerpedPos(entity, tickDelta);
                        double relX = lerpedPos.field_1352 - cameraPos.field_1352;
                        double relY = lerpedPos.field_1351 - cameraPos.field_1351;
                        double relZ = lerpedPos.field_1350 - cameraPos.field_1350;
                        if (!(relX * relX + relY * relY + relZ * relZ > rangeSq)) {
                           double halfWidth = (double)entity.method_17681() / (double)2.0F;
                           double height = (double)entity.method_17682();
                           double centerY = relY + height * (double)0.5F;
                           boxes.add(new EspBox(relX, relY, relZ, centerY, halfWidth, height));
                        }
                     }
                  }
               }

               if (!boxes.isEmpty()) {
                  matrices.method_22903();
                  World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);

                  for(EspBox box : boxes) {
                     batch.renderOutlineBox(box.x - box.halfWidth, box.y, box.z - box.halfWidth, box.x + box.halfWidth, box.y + box.height, box.z + box.halfWidth, outline);
                     batch.renderFilledBox(box.x - box.halfWidth, box.y, box.z - box.halfWidth, box.x + box.halfWidth, box.y + box.height, box.z + box.halfWidth, fill);
                  }

                  batch.flush();
                  if (drawTracers) {
                     World3DRenderer.WorldBatch tracerBatch = World3DRenderer.beginWorldBatch(matrices);

                     for(EspBox box : boxes) {
                        class_243 tracerEnd = World3DRenderer.getSpreadTracerEnd(box.x, box.centerY, box.z, forward, right, up, (double)24.0F, (double)2.75F);
                        tracerBatch.renderLine(tracer, tracerStart, tracerEnd, ClickGUIModule.tracerLineWidth());
                     }

                     tracerBatch.flush();
                  }

                  matrices.method_22909();
               }
            }
         }
      }
   }

   private static Color applyAlpha(Color color, int alpha) {
      int scaledAlpha = Math.max(0, Math.min(255, Math.round((float)color.getAlpha() / 255.0F * (float)alpha)));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), scaledAlpha);
   }

   private static class_243 getLerpedPos(class_1297 entity, float tickDelta) {
      try {
         return entity.method_30950(tickDelta);
      } catch (Throwable var9) {
         double x = class_3532.method_16436((double)tickDelta, entity.field_6038, entity.method_23317());
         double y = class_3532.method_16436((double)tickDelta, entity.field_5971, entity.method_23318());
         double z = class_3532.method_16436((double)tickDelta, entity.field_5989, entity.method_23321());
         return new class_243(x, y, z);
      }
   }

   private static final class EspBox {
      final double x;
      final double y;
      final double z;
      final double centerY;
      final double halfWidth;
      final double height;

      EspBox(double x, double y, double z, double centerY, double halfWidth, double height) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.centerY = centerY;
         this.halfWidth = halfWidth;
         this.height = height;
      }
   }
}
