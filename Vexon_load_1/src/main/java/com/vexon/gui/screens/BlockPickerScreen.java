package com.vexon.gui.screens;

import com.vexon.module.Module;
import com.vexon.module.ModuleManager;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.setting.BlockSetSetting;
import com.vexon.util.render.Render2DUtility;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class BlockPickerScreen extends class_437 {
   private static final int POPUP_WIDTH = 540;
   private static final int POPUP_HEIGHT = 380;
   private static final int SIDEBAR_WIDTH = 160;
   private static final int GRID_COLS = 11;
   private static final int CELL_SIZE = 26;
   private static final int CELL_GAP = 3;
   private final class_437 parentScreen;
   private final Module ownerModule;
   private final BlockSetSetting setting;
   private final Set<class_2248> selectedBlocks = new LinkedHashSet();
   private final List<class_2248> availableBlocks = new ArrayList();
   private List<class_2248> filteredBlocks = new ArrayList();
   private String searchQuery = "";
   private boolean showOnlySelected = false;
   private int scrollOffset = 0;
   private float openAnimation = 0.0F;
   private long openTimeNanos = 0L;
   private int hoveredIndex = -1;

   public BlockPickerScreen(class_437 parentScreen, Module ownerModule, BlockSetSetting setting) {
      super(class_2561.method_43470("Block Picker"));
      this.parentScreen = parentScreen;
      this.ownerModule = ownerModule;
      this.setting = setting;
      this.selectedBlocks.addAll(setting.getSelectedBlocks());
      this.availableBlocks.addAll(setting.getAvailableBlocks());
      this.availableBlocks.removeIf((block) -> block == null || block == class_2246.field_10124 || (new class_1799(block)).method_7960());
      List var10000 = this.availableBlocks;
      Objects.requireNonNull(setting);
      var10000.sort(Comparator.comparing(setting::getDisplayName, String.CASE_INSENSITIVE_ORDER));
      this.updateFilteredList(false);
   }

   private void updateFilteredList(boolean keepScroll) {
      List<class_2248> source = (List<class_2248>)(this.showOnlySelected ? new ArrayList(this.selectedBlocks) : this.availableBlocks);
      if (this.searchQuery.isBlank()) {
         this.filteredBlocks = new ArrayList(source);
      } else {
         String query = this.searchQuery.trim().toLowerCase();
         this.filteredBlocks = new ArrayList();

         for(class_2248 block : source) {
            if (this.setting.getDisplayName(block).toLowerCase().contains(query)) {
               this.filteredBlocks.add(block);
            }
         }
      }

      if (!keepScroll) {
         this.scrollOffset = 0;
      } else {
         this.scrollOffset = Math.max(0, Math.min(this.getMaxScroll(), this.scrollOffset));
      }

   }

   private int getLeft() {
      return (this.field_22789 - 540) / 2;
   }

   private int getTop() {
      return (this.field_22790 - 380) / 2;
   }

   private int getGridLeft() {
      return this.getLeft() + 160 + 14;
   }

   private int getGridTop() {
      return this.getTop() + 40 + 30 + 30;
   }

   private int getVisibleRows() {
      return 8;
   }

   private int getTotalRows() {
      return (int)Math.ceil((double)this.filteredBlocks.size() / (double)11.0F);
   }

   private int getMaxScroll() {
      return Math.max(0, this.getTotalRows() - this.getVisibleRows());
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
      context.method_25294(0, 0, this.field_22789, this.field_22790, -2146759406);
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      if (this.openTimeNanos == 0L) {
         this.openTimeNanos = System.nanoTime();
      }

      float seconds = (float)(System.nanoTime() - this.openTimeNanos) / 1.0E9F;
      this.openAnimation = Math.min(1.0F, seconds / 0.18F);
      float animAlpha = 1.0F - (float)Math.pow((double)(1.0F - this.openAnimation), (double)3.0F);
      int left = this.getLeft();
      int top = this.getTop();
      int accent = ClickGUIModule.getAccentARGB();
      int bgDark = applyAlpha(1053467, animAlpha * 0.98F);
      int sidebarBg = applyAlpha(1448226, animAlpha * 0.95F);
      int cardBg = applyAlpha(1711657, animAlpha * 0.95F);
      int borderCol = applyAlpha(accent, animAlpha * 0.8F);
      Render2DUtility.drawRoundedRect(context, (float)left, (float)top, 540.0F, 380.0F, 16.0F, bgDark, false);
      Render2DUtility.drawOutline(context, (float)left, (float)top, 540.0F, 380.0F, 16.0F, 1.5F, borderCol, false);
      Render2DUtility.drawRoundedRect(context, (float)left, (float)top, 160.0F, 380.0F, 16.0F, 0.0F, 0.0F, 16.0F, false, sidebarBg);
      Render2DUtility.drawRoundedRect(context, (float)(left + 160 - 1), (float)top, 1.0F, 380.0F, 0.0F, applyAlpha(16777215, animAlpha * 0.1F), false);
      String headerTitle = this.ownerModule == null ? "BLOCK SELECTOR" : this.ownerModule.getName().toUpperCase();
      Render2DUtility.drawRoundedRect(context, (float)(left + 14), (float)(top + 14), 132.0F, 22.0F, 8.0F, applyAlpha(accent, animAlpha * 0.85F), false);
      context.method_51439(this.field_22793, class_2561.method_43470(headerTitle), left + 22, top + 21, applyAlpha(16777215, animAlpha), false);
      int infoY = top + 48;
      context.method_51439(this.field_22793, class_2561.method_43470("SETTINGS"), left + 16, infoY, applyAlpha(accent, animAlpha), false);
      context.method_25294(left + 16, infoY + 12, left + 160 - 16, infoY + 13, applyAlpha(16777215, animAlpha * 0.15F));
      context.method_51439(this.field_22793, class_2561.method_43470("Selected Count:"), left + 16, infoY + 22, applyAlpha(11184810, animAlpha), false);
      class_327 var10001 = this.field_22793;
      int var10002 = this.selectedBlocks.size();
      context.method_51439(var10001, class_2561.method_43470(var10002 + " blocks"), left + 16, infoY + 34, applyAlpha(16777215, animAlpha), false);
      context.method_51439(this.field_22793, class_2561.method_43470("TIPS:"), left + 16, infoY + 58, applyAlpha(accent, animAlpha), false);
      context.method_51439(this.field_22793, class_2561.method_43470("• Click to toggle"), left + 16, infoY + 70, applyAlpha(14540253, animAlpha), false);
      context.method_51439(this.field_22793, class_2561.method_43470("• Type to search"), left + 16, infoY + 82, applyAlpha(14540253, animAlpha), false);
      context.method_51439(this.field_22793, class_2561.method_43470("• Scroll grid"), left + 16, infoY + 94, applyAlpha(14540253, animAlpha), false);
      int contentLeft = left + 160 + 14;
      int tabY = top + 14;
      int tabW = 160;
      int tabH = 22;
      int var10006 = this.availableBlocks.size();
      this.renderTabButton(context, contentLeft, tabY, tabW, tabH, "ALL BLOCKS (" + var10006 + ")", !this.showOnlySelected, animAlpha, accent);
      var10002 = contentLeft + tabW + 10;
      var10006 = this.selectedBlocks.size();
      this.renderTabButton(context, var10002, tabY, tabW, tabH, "SELECTED (" + var10006 + ")", this.showOnlySelected, animAlpha, accent);
      int searchY = top + 44;
      int searchW = 330;
      int searchH = 22;
      Render2DUtility.drawRoundedRect(context, (float)contentLeft, (float)searchY, (float)searchW, (float)searchH, 8.0F, applyAlpha(1579040, animAlpha), false);
      Render2DUtility.drawOutline(context, (float)contentLeft, (float)searchY, (float)searchW, (float)searchH, 8.0F, 1.0F, applyAlpha(this.searchQuery.isEmpty() ? 1157627903 : accent, animAlpha), false);
      String searchDisplayText = this.searchQuery.isEmpty() ? "\ud83d\udd0d Search blocks..." : "\ud83d\udd0d " + this.searchQuery + "_";
      context.method_51433(this.field_22793, searchDisplayText, contentLeft + 10, searchY + 7, applyAlpha(this.searchQuery.isEmpty() ? 8947848 : 16777215, animAlpha), false);
      int gridX = this.getGridLeft();
      int gridY = this.getGridTop();
      int gridW = 324;
      int gridH = this.getVisibleRows() * 29 + 6;
      Render2DUtility.drawRoundedRect(context, (float)(gridX - 4), (float)(gridY - 4), (float)gridW, (float)gridH, 10.0F, cardBg, false);
      this.hoveredIndex = -1;
      int startIndex = this.scrollOffset * 11;
      int endIndex = Math.min(startIndex + this.getVisibleRows() * 11, this.filteredBlocks.size());

      for(int i = startIndex; i < endIndex; ++i) {
         int gridIdx = i - startIndex;
         int col = gridIdx % 11;
         int row = gridIdx / 11;
         int cellX = gridX + col * 29;
         int cellY = gridY + row * 29;
         class_2248 block = (class_2248)this.filteredBlocks.get(i);
         boolean isSelected = this.selectedBlocks.contains(block);
         boolean isHovered = mouseX >= cellX && mouseX < cellX + 26 && mouseY >= cellY && mouseY < cellY + 26;
         if (isHovered) {
            this.hoveredIndex = i;
         }

         int bgCol = isSelected ? applyAlpha(accent, 0.3F * animAlpha) : (isHovered ? applyAlpha(3487045, animAlpha) : applyAlpha(1710628, animAlpha));
         int outlineCol = isSelected ? applyAlpha(accent, animAlpha) : (isHovered ? applyAlpha(2013265919, animAlpha) : applyAlpha(587202559, animAlpha));
         Render2DUtility.drawRoundedRect(context, (float)cellX, (float)cellY, 26.0F, 26.0F, 6.0F, bgCol, false);
         Render2DUtility.drawOutline(context, (float)cellX, (float)cellY, 26.0F, 26.0F, 6.0F, 1.0F, outlineCol, false);
         class_1799 stack = new class_1799(block);
         if (!stack.method_7960()) {
            context.method_51448().pushMatrix();
            context.method_51448().translate((float)(cellX + 5), (float)(cellY + 5));
            context.method_51427(stack, 0, 0);
            context.method_51448().popMatrix();
         }

         if (isSelected) {
            Render2DUtility.drawRoundedRect(context, (float)(cellX + 26 - 7), (float)(cellY + 1), 6.0F, 6.0F, 3.0F, applyAlpha(accent, animAlpha), false);
         }
      }

      if (this.getTotalRows() > this.getVisibleRows()) {
         int scrollbarX = gridX + gridW - 2;
         float scrollThumbH = Math.max(16.0F, (float)gridH * ((float)this.getVisibleRows() / (float)this.getTotalRows()));
         float scrollThumbY = (float)gridY + ((float)gridH - scrollThumbH) * ((float)this.scrollOffset / (float)this.getMaxScroll());
         Render2DUtility.drawRoundedRect(context, (float)scrollbarX, (float)gridY, 4.0F, (float)gridH, 2.0F, applyAlpha(587202559, animAlpha), false);
         Render2DUtility.drawRoundedRect(context, (float)scrollbarX, scrollThumbY, 4.0F, scrollThumbH, 2.0F, applyAlpha(accent, animAlpha), false);
      }

      int footerY = top + 380 - 36;
      int btnH = 24;
      int clearX = left + 16;
      boolean clearHover = this.isMouseOver(mouseX, mouseY, clearX, footerY, 90, btnH);
      Render2DUtility.drawRoundedRect(context, (float)clearX, (float)footerY, 90.0F, (float)btnH, 6.0F, applyAlpha(clearHover ? -1999883469 : 1152000546, animAlpha), false);
      Render2DUtility.drawOutline(context, (float)clearX, (float)footerY, 90.0F, (float)btnH, 6.0F, 1.0F, applyAlpha(16733525, animAlpha), false);
      this.drawCenteredText(context, "CLEAR ALL", clearX, footerY, 90, btnH, applyAlpha(16777215, animAlpha));
      int saveX = left + 540 - 96;
      int cancelX = saveX - 96;
      boolean cancelHover = this.isMouseOver(mouseX, mouseY, cancelX, footerY, 86, btnH);
      Render2DUtility.drawRoundedRect(context, (float)cancelX, (float)footerY, 86.0F, (float)btnH, 6.0F, applyAlpha(cancelHover ? 1157627903 : 587202559, animAlpha), false);
      Render2DUtility.drawOutline(context, (float)cancelX, (float)footerY, 86.0F, (float)btnH, 6.0F, 1.0F, applyAlpha(1157627903, animAlpha), false);
      this.drawCenteredText(context, "CANCEL", cancelX, footerY, 86, btnH, applyAlpha(13421772, animAlpha));
      this.isMouseOver(mouseX, mouseY, saveX, footerY, 80, btnH);
      Render2DUtility.drawRoundedRect(context, (float)saveX, (float)footerY, 80.0F, (float)btnH, 6.0F, applyAlpha(accent, animAlpha), false);
      Render2DUtility.drawOutline(context, (float)saveX, (float)footerY, 80.0F, (float)btnH, 6.0F, 1.0F, applyAlpha(16777215, animAlpha * 0.8F), false);
      this.drawCenteredText(context, "SAVE", saveX, footerY, 80, btnH, applyAlpha(16777215, animAlpha));
      if (this.hoveredIndex >= 0 && this.hoveredIndex < this.filteredBlocks.size()) {
         class_2248 hoveredBlock = (class_2248)this.filteredBlocks.get(this.hoveredIndex);
         String displayName = this.setting.getDisplayName(hoveredBlock);
         context.method_51438(this.field_22793, class_2561.method_43470(displayName), mouseX, mouseY);
      }

   }

   private void renderTabButton(class_332 context, int x, int y, int w, int h, String text, boolean active, float alpha, int accent) {
      int bg = active ? applyAlpha(accent, alpha * 0.85F) : applyAlpha(1710628, alpha);
      int border = active ? applyAlpha(16777215, alpha * 0.9F) : applyAlpha(872415231, alpha);
      Render2DUtility.drawRoundedRect(context, (float)x, (float)y, (float)w, (float)h, 6.0F, bg, false);
      Render2DUtility.drawOutline(context, (float)x, (float)y, (float)w, (float)h, 6.0F, 1.0F, border, false);
      this.drawCenteredText(context, text, x, y, w, h, applyAlpha(active ? 16777215 : 11184810, alpha));
   }

   private void drawCenteredText(class_332 context, String text, int x, int y, int w, int h, int color) {
      int textW = this.field_22793.method_1727(text);
      context.method_51433(this.field_22793, text, x + (w - textW) / 2, y + (h - 8) / 2, color, false);
   }

   private boolean isMouseOver(int mx, int my, int x, int y, int w, int h) {
      return mx >= x && mx <= x + w && my >= y && my <= y + h;
   }

   public boolean method_25402(class_11909 click, boolean bl) {
      int mx = (int)click.comp_4798();
      int my = (int)click.comp_4799();
      int button = click.method_74245();
      int left = this.getLeft();
      int top = this.getTop();
      int contentLeft = left + 160 + 14;
      int tabY = top + 14;
      if (my >= tabY && my <= tabY + 22) {
         if (mx >= contentLeft && mx <= contentLeft + 160) {
            this.showOnlySelected = false;
            this.updateFilteredList(false);
            return true;
         }

         if (mx >= contentLeft + 170 && mx <= contentLeft + 330) {
            this.showOnlySelected = true;
            this.updateFilteredList(false);
            return true;
         }
      }

      if (this.hoveredIndex >= 0 && this.hoveredIndex < this.filteredBlocks.size()) {
         class_2248 block = (class_2248)this.filteredBlocks.get(this.hoveredIndex);
         if (button == 0) {
            if (this.selectedBlocks.contains(block)) {
               this.selectedBlocks.remove(block);
            } else {
               this.selectedBlocks.add(block);
            }

            this.updateFilteredList(true);
         }

         return true;
      } else {
         int footerY = top + 380 - 36;
         int btnH = 24;
         if (my >= footerY && my <= footerY + btnH) {
            if (this.isMouseOver(mx, my, left + 16, footerY, 90, btnH)) {
               this.selectedBlocks.clear();
               this.updateFilteredList(false);
               return true;
            }

            int saveX = left + 540 - 96;
            int cancelX = saveX - 96;
            if (this.isMouseOver(mx, my, cancelX, footerY, 86, btnH)) {
               this.field_22787.method_1507(this.parentScreen);
               return true;
            }

            if (this.isMouseOver(mx, my, saveX, footerY, 80, btnH)) {
               this.saveAndClose();
               return true;
            }
         }

         return super.method_25402(click, bl);
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (this.getTotalRows() > this.getVisibleRows()) {
         this.scrollOffset = Math.max(0, Math.min(this.getMaxScroll(), this.scrollOffset - (int)Math.signum(verticalAmount)));
         return true;
      } else {
         return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
      }
   }

   public boolean method_25400(class_11905 charInput) {
      String inputStr = charInput.method_74226();
      if (inputStr != null && !inputStr.isEmpty()) {
         this.searchQuery = this.searchQuery + inputStr;
         this.updateFilteredList(false);
         return true;
      } else {
         return super.method_25400(charInput);
      }
   }

   public boolean method_25404(class_11908 keyInput) {
      if (keyInput.method_74228() == 259 && !this.searchQuery.isEmpty()) {
         this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
         this.updateFilteredList(false);
         return true;
      } else if (keyInput.method_74231()) {
         this.saveAndClose();
         return true;
      } else {
         return super.method_25404(keyInput);
      }
   }

   public boolean method_25421() {
      return false;
   }

   private void saveAndClose() {
      this.setting.setValue(new LinkedHashSet(this.selectedBlocks));
      ModuleManager.INSTANCE.saveConfig();
      this.field_22787.method_1507(this.parentScreen);
   }

   private static int applyAlpha(int color, float alpha) {
      int a = Math.max(0, Math.min(255, (int)((color >> 24 & 255) == 0 ? 255.0F * alpha : (float)(color >> 24 & 255) * alpha)));
      return a << 24 | color & 16777215;
   }
}
