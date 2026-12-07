package com.vexon.gui;

import com.vexon.module.ModuleManager;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.client.ConfigShare;
import com.vexon.util.render.CustomFontRenderer;
import com.vexon.util.render.Render2DUtility;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class ConfigShareScreen extends class_437 {
   private static final int W = 340;
   private static final int H = 380;
   private static final int PAD = 14;
   private static final int ROW_H = 42;
   private static final int ROWS = 4;
   private static final int MAX_CFG = 5;
   private static final float R = 16.0F;
   private static final float RR = 10.0F;
   private static final int BG = -15855080;
   private static final int SURFACE = -15459806;
   private static final int SURFACE2 = -15064528;
   private static final int BORDER = -14471362;
   private static final int TEXT = -1117441;
   private static final int TEXT2 = -7824982;
   private static final int TEXT3 = -12298906;
   private static final int GREEN = -14498466;
   private static final int GREEN_BG = -15914984;
   private static final int RED = -1096636;
   private static final int RED_BG = -13824498;
   private static final int AMBER = -680437;
   private static final int AMBER_BG = -13821184;
   private static final int SEL_BG = -14799547;
   private static final int SEL_BD = -12881964;
   private Tab tab;
   private final List<String> configs;
   private int sel;
   private int scroll;
   private boolean newOpen;
   private boolean importOpen;
   private String newName;
   private String importCode;
   private String status;
   private int statusCol;
   private long statusAt;
   private int panelX;
   private int panelY;

   private int getAccent() {
      return ClickGUIModule.getAccentARGB();
   }

   private int getAccentHover() {
      return ClickGUIModule.getAccentARGB() & 16777215 | -1442840576;
   }

   private void drawText(class_332 DrawContext, String string, int n2, int n3, int n4) {
      CustomFontRenderer.INSTANCE.drawString(DrawContext, string, (float)n2, (float)n3, n4);
   }

   private void drawCenteredText(class_332 DrawContext, String string, int n2, int n3, int n4) {
      int n5 = CustomFontRenderer.INSTANCE.getWidth(string);
      CustomFontRenderer.INSTANCE.drawString(DrawContext, string, (float)(n2 - n5 / 2), (float)n3, n4);
   }

   private int fontWidth(String string) {
      return CustomFontRenderer.INSTANCE.getWidth(string);
   }

   public ConfigShareScreen() {
      super(class_2561.method_43470("Vexon Configs"));
      this.tab = ConfigShareScreen.Tab.CONFIGS;
      this.configs = new ArrayList();
      this.sel = 0;
      this.scroll = 0;
      this.newOpen = false;
      this.importOpen = false;
      this.newName = "";
      this.importCode = "";
      this.status = "";
      this.statusCol = -7824982;
      this.statusAt = 0L;
   }

   protected void method_25426() {
      this.panelX = (this.field_22789 - 340) / 2;
      this.panelY = (this.field_22790 - 380) / 2;
      this.refreshConfigs();
   }

   public void method_25394(class_332 DrawContext, int n2, int n3, float f2) {
      CustomFontRenderer.clearClip();
      Render2DUtility.drawRoundedRect(DrawContext, (float)this.panelX, (float)this.panelY, 340.0F, 380.0F, 16.0F, -15855080, false);
      Render2DUtility.drawOutline(DrawContext, (float)this.panelX, (float)this.panelY, 340.0F, 380.0F, 16.0F, 1.0F, -14471362, false);
      this.renderHeader(DrawContext, n2, n3);
      this.renderTabs(DrawContext, n2, n3);
      if (this.tab == ConfigShareScreen.Tab.CONFIGS) {
         this.renderConfigs(DrawContext, n2, n3);
      } else {
         this.renderShare(DrawContext, n2, n3);
      }

      this.renderFooter(DrawContext, n2, n3);
      if (!this.status.isEmpty() && System.currentTimeMillis() - this.statusAt < 3000L) {
         int n4 = this.fontWidth(this.status) + 24;
         int n5 = this.panelX + 170 - n4 / 2;
         int n6 = this.panelY + 380 - 36;
         Render2DUtility.drawRoundedRect(DrawContext, (float)n5, (float)n6, (float)n4, 22.0F, 6.0F, -871756268, false);
         Render2DUtility.drawOutline(DrawContext, (float)n5, (float)n6, (float)n4, 22.0F, 6.0F, 1.0F, this.statusCol & 1442840575, false);
         this.drawCenteredText(DrawContext, this.status, this.panelX + 170, n6 + 7, this.statusCol);
      }

      if (this.newOpen) {
         this.renderNewPopup(DrawContext, n2, n3);
      }

      if (this.importOpen) {
         this.renderImportPopup(DrawContext, n2, n3);
      }

   }

   private void renderHeader(class_332 DrawContext, int n2, int n3) {
      int n4 = this.panelY + 18;
      this.drawText(DrawContext, "VEXON CONFIGS", this.panelX + 14, n4, -1117441);
      int var10000 = this.configs.size();
      String string = var10000 + " / 5";
      int n5 = this.fontWidth(string) + 16;
      Render2DUtility.drawRoundedRect(DrawContext, (float)(this.panelX + 340 - 14 - n5), (float)(n4 - 4), (float)n5, 20.0F, 5.0F, -15064528, false);
      this.drawCenteredText(DrawContext, string, this.panelX + 340 - 14 - n5 / 2, n4, -7824982);
      n2 = this.isHovered(n2, n3, this.panelX + 340 - 28, n4 - 4, 20, 20);
      this.drawText(DrawContext, "x", this.panelX + 340 - 22, n4, n2 ? -1117441 : -7824982);
      DrawContext.method_25294(this.panelX + 14, this.panelY + 46, this.panelX + 340 - 14, this.panelY + 47, -14471362);
   }

   private void renderTabs(class_332 DrawContext, int n2, int n3) {
      n2 = this.panelY + 56;
      String string = "MY CONFIGS";
      String string2 = "SHARE / IMPORT";
      boolean bl = this.tab == ConfigShareScreen.Tab.CONFIGS;
      int n4 = this.panelX + 14;
      int n5 = this.panelX + 14 + 130;
      Render2DUtility.drawRoundedRect(DrawContext, (float)(n4 - 6), (float)(n2 - 4), (float)(this.fontWidth(string) + 12), 24.0F, 5.0F, bl ? -15064528 : 0, false);
      Render2DUtility.drawRoundedRect(DrawContext, (float)(n5 - 6), (float)(n2 - 4), (float)(this.fontWidth(string2) + 12), 24.0F, 5.0F, !bl ? -15064528 : 0, false);
      this.drawText(DrawContext, string, n4, n2 + 3, bl ? -1117441 : -7824982);
      this.drawText(DrawContext, string2, n5, n2 + 3, !bl ? -1117441 : -7824982);
      n4 = bl ? n4 : n5;
      int n6 = bl ? this.fontWidth(string) : this.fontWidth(string2);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n4, (float)(n2 + 22), (float)n6, 3.0F, 2.0F, this.getAccent(), false);
      DrawContext.method_25294(this.panelX + 14, n2 + 28, this.panelX + 340 - 14, n2 + 29, -14471362);
   }

   private void renderConfigs(class_332 DrawContext, int n2, int n3) {
      int n4 = this.panelY + 100;
      if (this.configs.isEmpty()) {
         this.drawCenteredText(DrawContext, "No configs yet — create one below", this.panelX + 170, n4 + 84 - 6, -12298906);
      } else {
         for(int i2 = 0; i2 < 4; ++i2) {
            int n6 = i2 + this.scroll;
            if (n6 >= this.configs.size()) {
               if (n6 == this.configs.size() && this.configs.size() < 5) {
                  int n5 = n4 + i2 * 42 + 4;
                  Render2DUtility.drawRoundedRect(DrawContext, (float)(this.panelX + 14), (float)n5, 312.0F, 34.0F, 10.0F, 587202559, false);
                  Render2DUtility.drawOutline(DrawContext, (float)(this.panelX + 14), (float)n5, 312.0F, 34.0F, 10.0F, 1.0F, 587202559, false);
                  this.drawCenteredText(DrawContext, "+ new config slot", this.panelX + 170, n5 + 17 - 5, -12298906);
               }
            } else {
               int n5 = n4 + i2 * 42 + 4;
               int n7 = n6 == this.sel ? 1 : 0;
               int n8 = this.isHovered(n2, n3, this.panelX + 14, n5, 312, 34) ? 1 : 0;
               n8 = n7 != 0 ? -14799547 : (n8 != 0 ? -15064528 : -15459806);
               int n9 = n7 != 0 ? -12881964 : -14471362;
               Render2DUtility.drawRoundedRect(DrawContext, (float)(this.panelX + 14), (float)n5, 312.0F, 34.0F, 10.0F, n8, false);
               Render2DUtility.drawOutline(DrawContext, (float)(this.panelX + 14), (float)n5, 312.0F, 34.0F, 10.0F, 1.0F, n9, false);
               if (n7 != 0) {
                  Render2DUtility.drawRoundedRect(DrawContext, (float)(this.panelX + 14), (float)(n5 + 8), 3.0F, 18.0F, 2.0F, this.getAccent(), false);
               }

               this.drawText(DrawContext, (String)this.configs.get(n6), this.panelX + 14 + (n7 != 0 ? 14 : 10), n5 + 17 - 5, n7 != 0 ? -1117441 : -7824982);
               n6 = n5 + 17 - 10;
               int bDelX = this.panelX + 340 - 14 - 55;
               int bSavX = bDelX - 60;
               int bLodX = bSavX - 60;
               int hLoad = this.isHovered(n2, n3, bLodX, n6, 55, 20) ? 1 : 0;
               Render2DUtility.drawRoundedRect(DrawContext, (float)bLodX, (float)n6, 55.0F, 20.0F, 5.0F, hLoad != 0 ? -15914984 : -15459806, false);
               Render2DUtility.drawOutline(DrawContext, (float)bLodX, (float)n6, 55.0F, 20.0F, 5.0F, 1.0F, hLoad != 0 ? -14498466 : 872415231, false);
               this.drawCenteredText(DrawContext, "Load", bLodX + 27, n6 + 5, -14498466);
               int hSave = this.isHovered(n2, n3, bSavX, n6, 55, 20) ? 1 : 0;
               Render2DUtility.drawRoundedRect(DrawContext, (float)bSavX, (float)n6, 55.0F, 20.0F, 5.0F, hSave != 0 ? -13821184 : -15459806, false);
               Render2DUtility.drawOutline(DrawContext, (float)bSavX, (float)n6, 55.0F, 20.0F, 5.0F, 1.0F, hSave != 0 ? -680437 : 872415231, false);
               this.drawCenteredText(DrawContext, "Save", bSavX + 27, n6 + 5, -680437);
               int hDel = this.isHovered(n2, n3, bDelX, n6, 55, 20) ? 1 : 0;
               Render2DUtility.drawRoundedRect(DrawContext, (float)bDelX, (float)n6, 55.0F, 20.0F, 5.0F, hDel != 0 ? -13824498 : -15459806, false);
               Render2DUtility.drawOutline(DrawContext, (float)bDelX, (float)n6, 55.0F, 20.0F, 5.0F, 1.0F, hDel != 0 ? -1096636 : 872415231, false);
               this.drawCenteredText(DrawContext, "Delete", bDelX + 27, n6 + 5, -1096636);
            }
         }

      }
   }

   private void renderShare(class_332 DrawContext, int n2, int n3) {
      ConfigShare configShare;
      int n4;
      int n5;
      int n6;
      boolean var10000;
      label81: {
         configShare = ConfigShare.getInstance();
         n4 = configShare == null || !configShare.uploading && !configShare.downloading ? 0 : 1;
         n5 = this.panelX + 14;
         n6 = this.panelY + 105;
         if (n4 == 0) {
            n6 += 8;
            if (this.isHovered(n2, n3, n5, n6, 312, 36)) {
               var10000 = true;
               break label81;
            }
         }

         var10000 = false;
      }

      label70: {
         boolean bl = var10000;
         Render2DUtility.drawRoundedRect(DrawContext, (float)n5, (float)n6, 312.0F, 36.0F, 10.0F, bl ? this.getAccentHover() : -15064528, false);
         Render2DUtility.drawOutline(DrawContext, (float)n5, (float)n6, 312.0F, 36.0F, 10.0F, 1.0F, bl ? this.getAccent() : -14471362, false);
         String string = configShare != null && configShare.uploading ? "Uploading..." : "Share Config";
         this.drawCenteredText(DrawContext, string, this.panelX + 170, n6 + 11, -1117441);
         if (n4 == 0) {
            n6 += 44;
            if (this.isHovered(n2, n3, n5, n6, 312, 36)) {
               var10000 = true;
               break label70;
            }
         }

         var10000 = false;
      }

      n2 = var10000;
      Render2DUtility.drawRoundedRect(DrawContext, (float)n5, (float)n6, 312.0F, 36.0F, 10.0F, n2 ? -15064528 : -15459806, false);
      Render2DUtility.drawOutline(DrawContext, (float)n5, (float)n6, 312.0F, 36.0F, 10.0F, 1.0F, n2 ? this.getAccent() : -14471362, false);
      String string2 = configShare != null && configShare.downloading ? "Importing..." : "Import Config";
      this.drawCenteredText(DrawContext, string2, this.panelX + 170, n6 + 11, n2 ? -1117441 : -7824982);
      n6 += 48;
      if (configShare != null && !configShare.lastCode.isEmpty()) {
         String string3 = "Code: " + configShare.lastCode + "  (copied)";
         int n7 = this.fontWidth(string3) + 24;
         n4 = this.panelX + 170 - n7 / 2;
         Render2DUtility.drawRoundedRect(DrawContext, (float)n4, (float)n6, (float)n7, 26.0F, 6.0F, -15064528, false);
         Render2DUtility.drawOutline(DrawContext, (float)n4, (float)n6, (float)n7, 26.0F, 6.0F, 1.0F, this.getAccent(), false);
         this.drawCenteredText(DrawContext, string3, this.panelX + 170, n6 + 8, this.getAccent());
      }

      if (configShare != null && !configShare.lastError.isEmpty()) {
         this.drawCenteredText(DrawContext, configShare.lastError, this.panelX + 170, this.panelY + 380 - 70, -1096636);
      }

   }

   private void renderFooter(class_332 DrawContext, int n2, int n3) {
      int n4 = this.panelY + 380 - 54;
      DrawContext.method_25294(this.panelX + 14, n4, this.panelX + 340 - 14, n4 + 1, -14471362);
      n4 += 14;
      if (this.tab == ConfigShareScreen.Tab.CONFIGS) {
         int n5 = this.configs.size() >= 5 ? 1 : 0;
         boolean bl = n5 == 0 && this.isHovered(n2, n3, this.panelX + 14, n4, 110, 18);
         this.drawText(DrawContext, "+ New config", this.panelX + 14, n4 + 2, bl ? this.getAccent() : (n5 != 0 ? -12298906 : -7824982));
         n5 = this.panelX + 340 - 14 - 90;
         n2 = this.isHovered(n2, n3, n5, n4 - 4, 90, 26);
         Render2DUtility.drawRoundedRect(DrawContext, (float)n5, (float)(n4 - 4), 90.0F, 26.0F, 6.0F, n2 ? -13821184 : -15459806, false);
         Render2DUtility.drawOutline(DrawContext, (float)n5, (float)(n4 - 4), 90.0F, 26.0F, 6.0F, 1.0F, n2 ? -680437 : -14471362, false);
         this.drawCenteredText(DrawContext, "Reset all", n5 + 45, n4 + 2, -680437);
      }

   }

   private void renderNewPopup(class_332 DrawContext, int n2, int n3) {
      int n4 = this.panelX + 170 - 170;
      int n5 = this.panelY + 190 - 65;
      Render2DUtility.drawRoundedRect(DrawContext, (float)n4, (float)n5, 340.0F, 130.0F, 12.0F, -15855080, false);
      Render2DUtility.drawOutline(DrawContext, (float)n4, (float)n5, 340.0F, 130.0F, 12.0F, 1.0F, -14471362, false);
      this.drawCenteredText(DrawContext, "New Config Name", n4 + 170, n5 + 14, -1117441);
      Render2DUtility.drawRoundedRect(DrawContext, (float)(n4 + 16), (float)(n5 + 40), 308.0F, 30.0F, 6.0F, -15064528, false);
      Render2DUtility.drawOutline(DrawContext, (float)(n4 + 16), (float)(n5 + 40), 308.0F, 30.0F, 6.0F, 1.0F, this.newName.isEmpty() ? -14471362 : this.getAccent(), false);
      String string = this.newName.isEmpty() ? "Enter name..." : this.newName;
      this.drawText(DrawContext, string, n4 + 26, n5 + 50, this.newName.isEmpty() ? -12298906 : -1117441);
      n4 = n4 + 170 - 55;
      n2 = this.isHovered(n2, n3, n4, n5 + 88, 110, 28);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n4, (float)(n5 + 88), 110.0F, 28.0F, 7.0F, n2 ? this.getAccentHover() : -15064528, false);
      Render2DUtility.drawOutline(DrawContext, (float)n4, (float)(n5 + 88), 110.0F, 28.0F, 7.0F, 1.0F, n2 ? this.getAccent() : -14471362, false);
      this.drawCenteredText(DrawContext, "Create", n4 + 55, n5 + 97, -1117441);
   }

   private void renderImportPopup(class_332 DrawContext, int n2, int n3) {
      int n4 = this.panelX + 170 - 190;
      int n5 = this.panelY + 190 - 65;
      Render2DUtility.drawRoundedRect(DrawContext, (float)n4, (float)n5, 380.0F, 130.0F, 12.0F, -15855080, false);
      Render2DUtility.drawOutline(DrawContext, (float)n4, (float)n5, 380.0F, 130.0F, 12.0F, 1.0F, -14471362, false);
      this.drawCenteredText(DrawContext, "Enter Config Code", n4 + 190, n5 + 14, -1117441);
      Render2DUtility.drawRoundedRect(DrawContext, (float)(n4 + 16), (float)(n5 + 40), 348.0F, 30.0F, 6.0F, -15064528, false);
      Render2DUtility.drawOutline(DrawContext, (float)(n4 + 16), (float)(n5 + 40), 348.0F, 30.0F, 6.0F, 1.0F, this.importCode.isEmpty() ? -14471362 : this.getAccent(), false);
      String string = this.importCode.isEmpty() ? "Paste code here (Ctrl+V)..." : this.importCode;
      this.drawText(DrawContext, string, n4 + 26, n5 + 50, this.importCode.isEmpty() ? -12298906 : -1117441);
      n4 = n4 + 190 - 55;
      n2 = this.isHovered(n2, n3, n4, n5 + 88, 110, 28);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n4, (float)(n5 + 88), 110.0F, 28.0F, 7.0F, n2 ? this.getAccentHover() : -15064528, false);
      Render2DUtility.drawOutline(DrawContext, (float)n4, (float)(n5 + 88), 110.0F, 28.0F, 7.0F, 1.0F, n2 ? this.getAccent() : -14471362, false);
      this.drawCenteredText(DrawContext, "Import", n4 + 55, n5 + 97, -1117441);
   }

   public boolean method_25402(class_11909 click, boolean bl) {
      int n2 = (int)click.comp_4798();
      int n3 = (int)click.comp_4799();
      int n4 = this.panelX;
      int n5 = this.panelY;
      if (this.newOpen) {
         int n6 = n4 + 170 - 170;
         int n7 = n6 + 170 - 55;
         int n8 = n5 + 190 - 65;
         if (this.isHovered(n2, n3, n7, n8 + 88, 110, 28)) {
            this.doCreate();
            return true;
         } else if (!this.isHovered(n2, n3, n6, n8, 340, 130)) {
            this.newOpen = false;
            return true;
         } else {
            return true;
         }
      } else if (this.importOpen) {
         int n9 = n4 + 170 - 190;
         int n10 = n9 + 190 - 55;
         int n11 = n5 + 190 - 65;
         if (this.isHovered(n2, n3, n10, n11 + 88, 110, 28)) {
            this.doImport();
            return true;
         } else if (!this.isHovered(n2, n3, n9, n11, 380, 130)) {
            this.importOpen = false;
            return true;
         } else {
            return true;
         }
      } else if (this.isHovered(n2, n3, n4 + 340 - 28, n5 + 14, 20, 20)) {
         this.method_25419();
         return true;
      } else if (this.isHovered(n2, n3, n4 + 14 - 6, n5 + 52, this.fontWidth("MY CONFIGS") + 12, 28)) {
         this.tab = ConfigShareScreen.Tab.CONFIGS;
         return true;
      } else if (this.isHovered(n2, n3, n4 + 14 + 124, n5 + 52, this.fontWidth("SHARE / IMPORT") + 12, 28)) {
         this.tab = ConfigShareScreen.Tab.SHARE;
         return true;
      } else {
         if (this.tab == ConfigShareScreen.Tab.CONFIGS) {
            int n15 = n5 + 100;

            int n13;
            for(int n14 = 0; n14 < 4 && (n13 = n14 + this.scroll) < this.configs.size(); ++n14) {
               int bDelX = n4 + 340 - 14 - 55;
               int bSavX = bDelX - 60;
               int bLodX = bSavX - 60;
               int n18 = n15 + n14 * 42 + 4;
               int n12 = n18 + 17 - 10;
               if (this.isHovered(n2, n3, bLodX, n12, 55, 20)) {
                  this.sel = n13;
                  this.doLoad();
                  return true;
               }

               if (this.isHovered(n2, n3, bSavX, n12, 55, 20)) {
                  this.sel = n13;
                  this.doSave();
                  return true;
               }

               if (this.isHovered(n2, n3, bDelX, n12, 55, 20)) {
                  this.sel = n13;
                  this.doDelete();
                  return true;
               }

               if (this.isHovered(n2, n3, n4 + 14, n18, 312, 34)) {
                  this.sel = n13;
                  return true;
               }
            }

            int n14 = n5 + 380 - 54 + 14;
            n13 = this.configs.size() >= 5 ? 1 : 0;
            if (n13 == 0 && this.isHovered(n2, n3, n4 + 14, n14, 110, 18)) {
               this.newOpen = true;
               this.newName = "";
               return true;
            }

            if (n13 != 0 && this.isHovered(n2, n3, n4 + 14, n14, 110, 18)) {
               this.setStatus("Max 5 configs!", -1096636);
               return true;
            }

            int n12 = n4 + 340 - 14 - 90;
            if (this.isHovered(n2, n3, n12, n14 - 4, 90, 26)) {
               this.doReset();
               return true;
            }
         } else {
            ConfigShare configShare = ConfigShare.getInstance();
            boolean bl2 = configShare != null && (configShare.uploading || configShare.downloading);
            int n19 = n4 + 14;
            int n20 = n5 + 127;
            if (!bl2 && this.isHovered(n2, n3, n19, n20, 312, 36)) {
               this.doShare();
               return true;
            }

            if (!bl2 && this.isHovered(n2, n3, n19, n20 + 36 + 8, 312, 36)) {
               this.importOpen = true;
               this.importCode = "";
               return true;
            }
         }

         return super.method_25402(click, bl);
      }
   }

   public boolean method_25401(double d2, double d3, double d4, double d5) {
      int n2 = Math.max(0, this.configs.size() - 4);
      this.scroll = (int)Math.max((double)0.0F, Math.min((double)n2, (double)this.scroll - d5));
      return true;
   }

   public boolean method_25404(class_11908 keyInput) {
      int n2 = keyInput.method_74228();
      if (this.newOpen) {
         if (n2 == 256) {
            this.newOpen = false;
            return true;
         } else if (n2 == 257) {
            this.doCreate();
            return true;
         } else if (n2 == 259 && !this.newName.isEmpty()) {
            this.newName = this.newName.substring(0, this.newName.length() - 1);
            return true;
         } else {
            return true;
         }
      } else if (this.importOpen) {
         if (n2 == 256) {
            this.importOpen = false;
            return true;
         } else if (n2 == 257) {
            this.doImport();
            return true;
         } else if (n2 == 259 && !this.importCode.isEmpty()) {
            this.importCode = this.importCode.substring(0, this.importCode.length() - 1);
            return true;
         } else if (keyInput.method_74243()) {
            String clipboard = class_310.method_1551().field_1774.method_1460();
            if (clipboard != null) {
               this.importCode = clipboard.trim();
            }

            return true;
         } else {
            return true;
         }
      } else if (n2 == 256) {
         this.method_25419();
         return true;
      } else {
         return super.method_25404(keyInput);
      }
   }

   public boolean method_25400(class_11905 class_119052) {
      String string = class_119052.method_74226();
      if (this.newOpen && this.newName.length() < 24) {
         this.newName = this.newName + string;
         return true;
      } else if (this.importOpen && this.importCode.length() < 64) {
         this.importCode = this.importCode + string;
         return true;
      } else {
         return super.method_25400(class_119052);
      }
   }

   private void doLoad() {
      if (!this.configs.isEmpty()) {
         String name = (String)this.configs.get(this.sel);
         ModuleManager.INSTANCE.loadConfig(name);
         this.setStatus("Loaded: " + name, -14498466);
      }
   }

   private void doSave() {
      if (!this.configs.isEmpty()) {
         String name = (String)this.configs.get(this.sel);
         ModuleManager.INSTANCE.saveConfig(name);
         this.setStatus("Saved to: " + name, -680437);
      }
   }

   private void doDelete() {
      if (!this.configs.isEmpty()) {
         try {
            class_310 client = class_310.method_1551();
            if (client != null) {
               File configFile = new File(client.field_1697, "vexon_config_" + (String)this.configs.get(this.sel) + ".txt");
               if (configFile.exists()) {
                  configFile.delete();
               }
            }
         } catch (Exception var3) {
         }

         this.configs.remove(this.sel);
         if (this.sel >= this.configs.size()) {
            this.sel = Math.max(0, this.configs.size() - 1);
         }

         this.setStatus("Config deleted.", -1096636);
      }
   }

   private void doReset() {
      ModuleManager.INSTANCE.getModules().forEach((module) -> {
         if (module.isEnabled()) {
            module.toggle();
         }

      });
      this.setStatus("All modules disabled!", -680437);
   }

   private void doShare() {
      ConfigShare configShare = ConfigShare.getInstance();
      if (configShare != null) {
         this.setStatus("Uploading...", -680437);
         configShare.uploadConfig(() -> {
            if (configShare.lastError.isEmpty()) {
               this.setStatus("Code copied: " + configShare.lastCode, -14498466);
            } else {
               this.setStatus(configShare.lastError, -1096636);
            }
         });
      }
   }

   private void doImport() {
      if (this.importCode.trim().isEmpty()) {
         this.setStatus("Paste a code first!", -1096636);
      } else {
         ConfigShare configShare = ConfigShare.getInstance();
         if (configShare != null) {
            this.setStatus("Loading...", -680437);
            configShare.downloadConfig(this.importCode.trim(), () -> {
               this.importOpen = false;
               if (configShare.lastError.isEmpty()) {
                  this.setStatus("Config imported!", -14498466);
               } else {
                  this.setStatus(configShare.lastError, -1096636);
               }
            });
         }
      }
   }

   private void doCreate() {
      if (this.configs.size() >= 5) {
         this.setStatus("Max 5 configs!", -1096636);
      } else if (this.newName.trim().isEmpty()) {
         this.setStatus("Enter a name first!", -1096636);
      } else {
         String string = this.newName.trim();

         try {
            class_310 client = class_310.method_1551();
            if (client != null) {
               File configFile = new File(client.field_1697, "vexon_config_" + string + ".txt");
               if (!configFile.exists()) {
                  configFile.createNewFile();
               }
            }
         } catch (Exception var4) {
         }

         if (!this.configs.contains(string)) {
            this.configs.add(string);
         }

         this.newOpen = false;
         this.sel = this.configs.indexOf(string);
         this.setStatus("\"" + string + "\" created!", -14498466);
      }
   }

   private void refreshConfigs() {
      this.configs.clear();

      try {
         File gameDir = class_310.method_1551().field_1697;
         if (gameDir != null) {
            File[] files = gameDir.listFiles((file) -> file.isFile() && file.getName().startsWith("vexon_config_") && file.getName().endsWith(".txt"));
            if (files != null) {
               for(File file2 : files) {
                  this.configs.add(file2.getName().replace("vexon_config_", "").replace(".txt", ""));
               }
            }
         }
      } catch (Exception var7) {
      }

      this.sel = 0;
   }

   private void setStatus(String string, int n2) {
      this.status = string;
      this.statusCol = n2;
      this.statusAt = System.currentTimeMillis();
   }

   private boolean isHovered(int n2, int n3, int n4, int n5, int n6, int n7) {
      return n2 >= n4 && n2 <= n4 + n6 && n3 >= n5 && n3 <= n5 + n7;
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 DrawContext, int n2, int n3, float f2) {
   }

   static enum Tab {
      CONFIGS,
      SHARE;

      // $FF: synthetic method
      private static Tab[] $values() {
         return new Tab[]{CONFIGS, SHARE};
      }
   }
}
