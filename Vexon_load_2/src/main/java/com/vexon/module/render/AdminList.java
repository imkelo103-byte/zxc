package com.vexon.module.render;

import com.vexon.gui.ClickGUI;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.client.HUD;
import com.vexon.module.setting.ModeSetting;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.Render2DUtility;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_640;
import net.minecraft.class_7532;
import net.minecraft.class_8685;

public final class AdminList extends Module {
   public static AdminList INSTANCE;
   private final Setting<String> adminNames = new Setting<String>("Admins", "");
   private final ModeSetting scale = new ModeSetting("Scale", "3", new String[]{"1", "2", "3"});
   private final Setting<Boolean> onlyOnline = new Setting<Boolean>("Only Online", false);
   private final Setting<Boolean> showHeads = new Setting<Boolean>("Show Heads", true);
   private final Setting<Double> headSize = new Setting<Double>("Head Size", (double)14.0F, (double)8.0F, (double)24.0F);
   private final Setting<Double> bgOpacity = new Setting<Double>("BG Opacity", (double)225.0F, (double)0.0F, (double)255.0F);
   private final Setting<Double> cardWidth = new Setting<Double>("Card Width", (double)190.0F, (double)120.0F, (double)300.0F);

   public AdminList() {
      super("Admin List", Category.RENDER);
      INSTANCE = this;
      this.addSetting(this.adminNames);
      this.addSetting(this.scale);
      this.addSetting(this.onlyOnline);
      this.addSetting(this.showHeads);
      this.addSetting(this.headSize);
      this.addSetting(this.bgOpacity);
      this.addSetting(this.cardWidth);
   }

   public static boolean isActive() {
      return INSTANCE != null && INSTANCE.isEnabled();
   }

   public static float getScale() {
      if (INSTANCE == null) {
         return 1.0F;
      } else {
         float var10000;
         switch ((String)INSTANCE.scale.getValue()) {
            case "1" -> var10000 = 0.5F;
            case "2" -> var10000 = 0.75F;
            default -> var10000 = 1.0F;
         }

         return var10000;
      }
   }

   public static int getCardW() {
      return INSTANCE != null ? ((Double)INSTANCE.cardWidth.getValue()).intValue() : 190;
   }

   public static int getCardH() {
      if (INSTANCE == null) {
         return 42;
      } else {
         String[] admins = INSTANCE.getAdminArray();
         if (admins.length == 0) {
            return 42;
         } else {
            int count = admins.length;
            if ((Boolean)INSTANCE.onlyOnline.getValue() && mc != null && mc.method_1562() != null) {
               int onlineCount = 0;

               for(String adminName : admins) {
                  for(class_640 entry : mc.method_1562().method_2880()) {
                     if (entry.method_2966() != null && entry.method_2966().name() != null && entry.method_2966().name().equalsIgnoreCase(adminName)) {
                        ++onlineCount;
                        break;
                     }
                  }
               }

               count = onlineCount;
            }

            if (count == 0) {
               return 42;
            } else {
               int h = ((Double)INSTANCE.headSize.getValue()).intValue();
               return Math.max(40, 26 + count * (h + 6) + 6);
            }
         }
      }
   }

   public String[] getAdminArray() {
      String raw = this.adminNames.getValue();
      if (raw != null && !raw.isBlank()) {
         String[] parts = raw.split(",");
         List<String> list = new ArrayList();

         for(String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty()) {
               list.add(trimmed);
            }
         }

         return (String[])list.toArray(new String[0]);
      } else {
         return new String[0];
      }
   }

   public void addAdmin(String name) {
      if (name != null && !name.trim().isEmpty()) {
         String trimmed = name.trim();
         String current = this.adminNames.getValue();
         if (current != null && !current.isEmpty()) {
            List<String> list = new ArrayList(Arrays.asList(current.split(",")));

            for(String s : list) {
               if (s.trim().equalsIgnoreCase(trimmed)) {
                  return;
               }
            }

            list.add(trimmed);
            this.adminNames.setValue(String.join(",", list));
         } else {
            this.adminNames.setValue(trimmed);
         }

      }
   }

   public void removeAdmin(String name) {
      String current = this.adminNames.getValue();
      if (current != null && !current.isEmpty()) {
         List<String> list = new ArrayList();

         for(String s : current.split(",")) {
            String trimmed = s.trim();
            if (!trimmed.equalsIgnoreCase(name.trim()) && !trimmed.isEmpty()) {
               list.add(trimmed);
            }
         }

         this.adminNames.setValue(String.join(",", list));
      }
   }

   public static void renderHud(class_332 drawContext) {
      if (isActive() && mc != null && mc.field_1724 != null) {
         if (!(mc.field_1755 instanceof ClickGUI)) {
            if (!mc.method_53526().method_53536()) {
               int[] pos = HUD.getElementPos(HUD.HudElement.ADMIN_LIST);
               int width = getCardW();
               int height = getCardH();
               float s = getScale();
               drawContext.method_51448().pushMatrix();
               drawContext.method_51448().translate((float)pos[0], (float)pos[1]);
               drawContext.method_51448().scale(s, s);
               class_327 textRenderer = mc.field_1772;
               int accent = ClickGUIModule.getAccentARGB();
               int lineCol = ClickGUIModule.getLineARGB();
               int opacity = ((Double)INSTANCE.bgOpacity.getValue()).intValue();
               int bgCol = opacity << 24 | 1053210;
               Render2DUtility.drawRoundedRect(drawContext, 0.0F, 0.0F, (float)width, (float)height, 12.0F, bgCol, false);
               Render2DUtility.drawOutline(drawContext, 0.5F, 0.5F, (float)width - 1.0F, (float)height - 1.0F, 11.5F, 1.2F, lineCol, false);
               drawContext.method_51433(textRenderer, "Online Admin List", 12, 8, -1, false);
               String[] admins = INSTANCE.getAdminArray();
               if (admins.length == 0) {
                  drawContext.method_51433(textRenderer, "No Admins Configured", 12, 24, -2002081110, false);
                  drawContext.method_51448().popMatrix();
               } else {
                  int yOffset = 26;
                  boolean filterOnline = (Boolean)INSTANCE.onlyOnline.getValue();
                  boolean drawHeads = (Boolean)INSTANCE.showHeads.getValue();
                  int headS = ((Double)INSTANCE.headSize.getValue()).intValue();
                  int renderedCount = 0;

                  for(String adminName : admins) {
                     boolean isOnline = false;
                     class_8685 skinTextures = null;
                     if (mc.method_1562() != null) {
                        for(class_640 entry : mc.method_1562().method_2880()) {
                           if (entry.method_2966() != null && entry.method_2966().name() != null && entry.method_2966().name().equalsIgnoreCase(adminName)) {
                              isOnline = true;
                              skinTextures = entry.method_52810();
                              break;
                           }
                        }
                     }

                     if (!filterOnline || isOnline) {
                        int headX = 12;
                        if (drawHeads) {
                           if (skinTextures != null) {
                              class_7532.method_52722(drawContext, skinTextures, headX, yOffset, headS);
                           } else {
                              Render2DUtility.drawRoundedRect(drawContext, (float)headX, (float)yOffset, (float)headS, (float)headS, 3.0F, isOnline ? -14505387 : -12303275, false);
                           }
                        }

                        int nameX = drawHeads ? headX + headS + 8 : headX;
                        int nameColor = isOnline ? -1 : -2002081110;
                        drawContext.method_51433(textRenderer, adminName, nameX, yOffset + Math.max(0, (headS - 8) / 2), nameColor, false);
                        int dotX = width - 18;
                        int dotY = yOffset + Math.max(0, (headS - 6) / 2);
                        int dotColor = isOnline ? -16711834 : -10066330;
                        Render2DUtility.drawArc(drawContext, (float)dotX, (float)dotY, 6.0F, 6.0F, 360.0F, 0.0F, dotColor, false);
                        yOffset += headS + 6;
                        ++renderedCount;
                     }
                  }

                  if (filterOnline && renderedCount == 0) {
                     drawContext.method_51433(textRenderer, "No Admins Online", 12, 24, -2002081110, false);
                  }

                  drawContext.method_51448().popMatrix();
               }
            }
         }
      }
   }
}
