package com.vexon.gui;

import com.vexon.gui.screens.AdminListScreen;
import com.vexon.gui.screens.BlockESPScreen;
import com.vexon.gui.screens.BlockPickerScreen;
import com.vexon.gui.screens.ChatMacroScreen;
import com.vexon.module.ActivatableModule;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.ModuleManager;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.render.BlockESP;
import com.vexon.module.setting.BlockSetSetting;
import com.vexon.module.setting.EntityTypeSetSetting;
import com.vexon.module.setting.ModeSetting;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.CustomFontRenderer;
import com.vexon.util.render.Render2DUtility;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1826;
import net.minecraft.class_1935;
import net.minecraft.class_2248;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.joml.Matrix3x2fStack;
import org.lwjgl.glfw.GLFW;

public class ClickGUI extends class_437 {
   private static final Category[] CACHED_CATEGORIES = Category.values();
   private static final int SLIDER_TRACK_COLOR_ARGB = -15196373;
   private static final int PANEL_W = 155;
   private static final int PANEL_PAD = 10;
   private static final int PANEL_HEADER_H = 22;
   private static final int PANEL_GAP = 24;
   private static final int PANEL_HEADER_SPACING = 6;
   private static final int ROW_H = 17;
   private static final int ROW_STEP = 19;
   private static final int SEARCH_H = 20;
   private static final float PANEL_RADIUS = 12.0F;
   private static final float ROW_RADIUS = 6.0F;
   private static final int COLOR_PICKER_SV_SIZE = 80;
   private static final int COLOR_PICKER_HUE_W = 16;
   private static final int COLOR_PICKER_GAP = 6;
   private static final int COLOR_PICKER_PREVIEW_H = 14;
   private static final int COLOR_PICKER_BOTTOM_PAD = 6;
   private static final int COLOR_PICKER_FIELD_HEIGHT = 80;
   private static final int COLOR_PICKER_ALPHA_HEIGHT = 10;
   private static final int COLOR_PICKER_EXTRA_HEIGHT = 112;
   private static final int BLOCK_PICKER_SEARCH_H = 16;
   private static final int BLOCK_PICKER_ROW_H = 18;
   private static final int BLOCK_PICKER_VISIBLE_ROWS = 5;
   private static final int BLOCK_PICKER_GAP = 6;
   private static final int BLOCK_PICKER_CLEAR_W = 30;
   private static final int BLOCK_PICKER_BOTTOM_PAD = 6;
   private static final float BLOCK_PICKER_SCROLLBAR_W = 4.0F;
   private static final float BLOCK_PICKER_INDICATOR_SIZE = 6.0F;
   private static final float BLOCK_PICKER_TEXT_SCALE = 0.9F;
   private static final int COLOR_SCREEN_BG = -16052460;
   private static int COLOR_PANEL_BG = 1185831;
   private static final int COLOR_PANEL_OUTLINE = 0;
   private static final int COLOR_HEADER_BG = 0;
   private static final int COLOR_ROW_BG = 0;
   private static final int COLOR_ROW_HOVER = 872415231;
   private static final int COLOR_ROW_ACTIVE = 857419306;
   private static final int COLOR_TEXT = -1511950;
   private static final int COLOR_TEXT_MUTED = -6642510;
   private static int COLOR_ACCENT = -9710683;
   private static int COLOR_LINE = -9710683;
   private static int COLOR_ACCENT_DIM = -11620474;
   private static final int COLOR_DIVIDER = 0;
   private static final int COLOR_SEARCH_OUTLINE = -14274495;
   private static final int COLOR_ROW_OUTLINE = 0;
   private static final int COLOR_KEY_BG = -15195855;
   private static final int SCROLL_STEP = 24;
   private Module listeningBind = null;
   private ActivatableModule listeningActivationBind = null;
   private Setting<String> listeningString = null;
   private Setting<String> expandedStringListSetting = null;
   private boolean stringListAddActive = false;
   private String stringListAddBuffer = "";
   private Setting<Color> expandedColorSetting = null;
   private Setting<Color> activeColorSetting = null;
   private BlockSetSetting expandedBlocksSetting = null;
   private EntityTypeSetSetting expandedMobsSetting = null;
   private ColorDragMode colorDragMode;
   private boolean searchActive;
   private boolean blockSearchActive;
   private boolean mobSearchActive;
   private String searchQuery;
   private String blockSearchQuery;
   private String mobSearchQuery;
   private int mobPickerScroll;
   private int verticalScroll;
   private int blockPickerScroll;
   private float uiScale;
   private Setting<?> draggingNumericSetting;
   private Module draggingNumericModule;
   private int draggingNumericCatX;
   private final EnumMap<Category, int[]> categoryOffsets;
   private Category draggingCategory;
   private int dragGrabOffsetX;
   private int dragGrabOffsetY;
   private final HashMap<String, Float> animValues;
   private long lastAnimNanos;
   private float frameDt;
   private final HashMap<String, Long> moduleOpenTime;
   private static final long MODULE_STAGGER_MS = 35L;
   private static final long MODULE_SLIDE_DURATION_MS = 220L;
   public static ClickGUI INSTANCE;

   private void drawStyledText(class_332 drawContext, String string, int n2, int n3, int n4, boolean bl) {
      CustomFontRenderer.INSTANCE.drawString(drawContext, string, (float)n2, (float)n3, n4);
   }

   private int fontWidth(String string) {
      return CustomFontRenderer.INSTANCE.getWidth(string);
   }

   private String fontTrimToWidth(String string, int n2) {
      if (this.fontWidth(string) <= n2) {
         return string;
      } else {
         String string2 = "...";

         for(int n3 = this.fontWidth(string2); string.length() > 0 && this.fontWidth(string) + n3 > n2; string = string.substring(0, string.length() - 1)) {
         }

         return string + string2;
      }
   }

   private void updateAnimDt() {
      long l2 = System.nanoTime();
      if (this.lastAnimNanos != 0L) {
         this.frameDt = Math.min(0.1F, (float)(l2 - this.lastAnimNanos) / 1.0E9F);
      }

      this.lastAnimNanos = l2;
   }

   private float anim(String string, float f2, float f3) {
      if (!ClickGUIModule.animationsEnabled()) {
         this.animValues.put(string, f2);
         return f2;
      } else {
         float f4 = (Float)this.animValues.getOrDefault(string, f2);
         f3 = 1.0F - (float)Math.exp((double)(-f3 * this.frameDt));
         f2 = f4 + (f2 - f4) * f3;
         this.animValues.put(string, f2);
         return f2;
      }
   }

   private int getModuleExpandedHeight(Module module) {
      int n2 = 19;
      if (module instanceof ActivatableModule) {
         n2 += 19;
      }

      if ("Config Share".equals(module.getName().toUpperCase())) {
         n2 += 19;
      }

      for(Setting<?> setting : module.getSettings()) {
         n2 += 19;
         if (setting instanceof BlockSetSetting blockSetting) {
            if (this.expandedBlocksSetting == blockSetting) {
               n2 += this.getBlockPickerExtraHeight(blockSetting);
            }
         }

         if (setting instanceof EntityTypeSetSetting mobSetting) {
            if (this.expandedMobsSetting == mobSetting) {
               n2 += this.getMobPickerExtraHeight(mobSetting);
            }
         }

         if (setting.getValue() instanceof Color && this.expandedColorSetting == setting) {
            n2 += 112;
         }

         if (this.isStringListSetting(module, setting) && this.expandedStringListSetting == setting) {
            n2 += this.getStringListEditorExtraHeight(setting);
         }
      }

      return n2;
   }

   private boolean isStringListSetting(Module module, Setting<?> setting) {
      if (module != null && setting != null) {
         if (!(setting.getValue() instanceof String)) {
            return false;
         } else if ("Friends".equalsIgnoreCase(module.getName().toUpperCase()) && setting.matchesName("Names")) {
            return true;
         } else if ("Admin List".equalsIgnoreCase(module.getName().toUpperCase()) && setting.matchesName("Admins")) {
            return true;
         } else {
            return "TabDetector".equalsIgnoreCase(module.getName().toUpperCase()) && setting.matchesName("Target Players");
         }
      } else {
         return false;
      }
   }

   private int getStringListEditorExtraHeight(Setting<?> setting) {
      List<String> entries = this.parseStringList(setting);
      return (Math.min(6, entries.size()) + 1) * 19;
   }

   private List<String> parseStringList(Setting<?> setting) {
      if (setting != null && setting.getValue() instanceof String) {
         String raw = (String)setting.getValue();
         if (raw != null && !raw.isBlank()) {
            raw = raw.replace('\n', ',').replace('\r', ',');
            ArrayList<String> arrayList = new ArrayList();

            for(String string : raw.split(",")) {
               string = string == null ? "" : string.trim();
               if (!string.isEmpty()) {
                  arrayList.add(string);
               }
            }

            LinkedHashSet<String> seen = new LinkedHashSet();

            for(String string : arrayList) {
               seen.add(string.toLowerCase(Locale.ROOT));
            }

            return new ArrayList(seen);
         } else {
            return new ArrayList();
         }
      } else {
         return new ArrayList();
      }
   }

   private void setStringListFromLowerList(Setting<String> setting, List<String> values) {
      if (setting != null) {
         StringBuilder stringBuilder = new StringBuilder();

         for(String string : values) {
            string = string == null ? "" : string.trim();
            if (!string.isEmpty()) {
               if (!stringBuilder.isEmpty()) {
                  stringBuilder.append(", ");
               }

               stringBuilder.append(string);
            }
         }

         setting.setValue(stringBuilder.toString());
      }
   }

   private static int darkenColor(int argb, int amount) {
      int a = argb >> 24 & 255;
      int r = Math.max(0, (argb >> 16 & 255) - amount);
      int g = Math.max(0, (argb >> 8 & 255) - amount);
      int b = Math.max(0, (argb & 255) - amount);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private float computeUiScale() {
      int n2 = ClickGUIModule.menuSizePercent();
      n2 = Math.max(1, Math.min(10, n2));
      return 0.8F + (float)(n2 - 1) * 0.06666667F;
   }

   private double toUiX(double d2) {
      return d2 / (double)Math.max(1.0E-4F, this.uiScale);
   }

   private double toUiY(double d2) {
      return d2 / (double)Math.max(1.0E-4F, this.uiScale);
   }

   private int uiWidth() {
      return Math.round((float)this.field_22789 / Math.max(1.0E-4F, this.uiScale));
   }

   private int uiHeight() {
      return Math.round((float)this.field_22790 / Math.max(1.0E-4F, this.uiScale));
   }

   private float getExpandProgress(Module module, String string) {
      return this.anim(string + "/expand", module.isExpanded() ? 1.0F : 0.0F, 20.0F);
   }

   private static int lerpARGB(int n2, int n3, float f2) {
      if (f2 <= 0.0F) {
         return n2;
      } else if (f2 >= 1.0F) {
         return n3;
      } else {
         int n4 = n2 >>> 24 & 255;
         int n5 = n2 >>> 16 & 255;
         int n6 = n2 >>> 8 & 255;
         n2 &= 255;
         int n7 = n3 >>> 24 & 255;
         int n8 = n3 >>> 16 & 255;
         int n9 = n3 >>> 8 & 255;
         n4 = (int)((float)n4 + (float)(n7 - n4) * f2);
         n5 = (int)((float)n5 + (float)(n8 - n5) * f2);
         n6 = (int)((float)n6 + (float)(n9 - n6) * f2);
         int var11;
         n2 = (int)((float)n2 + (float)((var11 = n3 & 255) - n2) * f2);
         return n4 << 24 | n5 << 16 | n6 << 8 | n2;
      }
   }

   private int[] getCategoryOffset(Category category2) {
      return (int[])this.categoryOffsets.computeIfAbsent(category2, (category) -> new int[2]);
   }

   private int getCategoryX(Category category, int n2) {
      int n3 = CACHED_CATEGORIES.length * 155 + (CACHED_CATEGORIES.length - 1) * 24;
      return Math.max(10, (this.uiWidth() - n3) / 2) + n2 * 179 + this.getCategoryOffset(category)[0];
   }

   private int getCategoryY(Category category) {
      return this.getContentTop() + this.verticalScroll + this.getCategoryOffset(category)[1];
   }

   public static void open() {
      class_310 client = class_310.method_1551();
      if (client != null) {
         client.method_1507(new ClickGUI());
      }
   }

   public ClickGUI() {
      super(class_2561.method_43470("Vexon Menu"));
      this.colorDragMode = ClickGUI.ColorDragMode.NONE;
      this.searchActive = false;
      this.blockSearchActive = false;
      this.mobSearchActive = false;
      this.searchQuery = "";
      this.blockSearchQuery = "";
      this.mobSearchQuery = "";
      this.mobPickerScroll = 0;
      this.verticalScroll = 0;
      this.blockPickerScroll = 0;
      this.uiScale = 1.0F;
      this.draggingNumericSetting = null;
      this.draggingNumericModule = null;
      this.draggingNumericCatX = 0;
      this.categoryOffsets = new EnumMap(Category.class);
      this.draggingCategory = null;
      this.dragGrabOffsetX = 0;
      this.dragGrabOffsetY = 0;
      this.animValues = new HashMap();
      this.lastAnimNanos = 0L;
      this.frameDt = 0.016666668F;
      this.moduleOpenTime = new HashMap();
      INSTANCE = this;
   }

   public void method_25426() {
      super.method_25426();
      this.moduleOpenTime.clear();
   }

   public void method_25394(class_332 drawContext, int mouseX, int mouseY, float delta) {
      COLOR_ACCENT = ClickGUIModule.getAccentARGB();
      COLOR_LINE = ClickGUIModule.getLineARGB();
      COLOR_PANEL_BG = ClickGUIModule.getBackgroundARGB();
      Object accentColor = ClickGUIModule.getAccentColor();
      COLOR_ACCENT_DIM = -16777216 | Math.max(0, accentColor.getRed() - 30) << 16 | Math.max(0, accentColor.getGreen() - 35) << 8 | Math.max(0, accentColor.getBlue() - 20);
      this.updateAnimDt();
      this.uiScale = this.computeUiScale();
      int uiMouseX = Math.round((float)mouseX / this.uiScale);
      int uiMouseY = Math.round((float)mouseY / this.uiScale);
      drawContext.method_51448().pushMatrix();
      drawContext.method_51448().scale(this.uiScale, this.uiScale);
      this.verticalScroll = this.clampVerticalScroll(this.verticalScroll);
      int searchWidth = Math.min(260, this.uiWidth() - 60);
      int searchX = (this.uiWidth() - searchWidth) / 2;
      int searchY = this.getContentTop() - 20 - 10;
      int searchOutlineColor = this.searchActive ? COLOR_ACCENT : -14274495;
      Render2DUtility.drawRoundedRect(drawContext, (float)searchX, (float)searchY, (float)searchWidth, 20.0F, 10.0F, COLOR_PANEL_BG, false);
      Render2DUtility.drawOutline(drawContext, (float)searchX, (float)searchY, (float)searchWidth, 20.0F, 10.0F, 1.0F, searchOutlineColor, false);
      Object searchText = this.searchQuery.isEmpty() ? "Cracked by https://trillium.solutions" : this.searchQuery;
      int searchTextColor = this.searchQuery.isEmpty() && !this.searchActive ? -6642510 : -1511950;
      int showCursorBlink = System.currentTimeMillis() / 500L % 2L == 0L;
      if (this.searchActive && showCursorBlink) {
         searchText = searchText + "_";
      }

      CustomFontRenderer.INSTANCE.drawString(drawContext, "Q", (float)(searchX + 12), (float)(searchY + 6), searchTextColor);
      this.drawInputTextClipped(drawContext, (float)searchX, (float)searchY, (float)searchWidth, 20.0F, searchText, searchX + 24, searchY + 6, searchTextColor);
      Object categories = CACHED_CATEGORIES;

      for(int categoryIndex = 0; categoryIndex < categories.length; ++categoryIndex) {
         Object category = categories[categoryIndex];
         int panelX = this.getCategoryX(category, categoryIndex);
         int panelY = this.getCategoryY(category);
         int panelHeight = this.getPanelHeight(category);
         int glassBg = ClickGUIModule.getBackgroundARGB();
         Render2DUtility.drawRoundedRect(drawContext, (float)panelX, (float)panelY, 155.0F, (float)panelHeight, 12.0F, glassBg, false);
         Render2DUtility.drawOutline(drawContext, (float)panelX, (float)panelY, 155.0F, (float)panelHeight, 12.0F, 1.2F, COLOR_ACCENT, false);
         int headerBg = darkenColor(glassBg, 30);
         Render2DUtility.drawRoundedRect(drawContext, (float)(panelX + 4), (float)(panelY + 4), 147.0F, 20.0F, 8.0F, headerBg, false);
         Object categoryIcon = category.getIconTexture();
         if (categoryIcon != null) {
            Render2DUtility.drawTexture((class_332)drawContext, (float)(panelX + 10), (float)(panelY + 7), 14.0F, categoryIcon, -1, 1.0F, false);
            this.drawStyledText(drawContext, category.getName().toUpperCase(), panelX + 28, panelY + 9, COLOR_ACCENT, false);
         } else {
            this.drawStyledText(drawContext, category.getName().toUpperCase(), panelX + 10 + 2, panelY + 9, COLOR_ACCENT, false);
         }

         drawContext.method_44379(panelX, panelY, panelX + 155, panelY + panelHeight);
         int contentY = panelY + 22 + 6;
         Object categoryModules = ModuleManager.INSTANCE.getModulesInCategory(category);
         int visibleModuleCount = 0;
         long nowMillis = System.currentTimeMillis();
         int staggerIndex = 0;

         for(Object moduleStagger : categoryModules) {
            if (this.matchesQuery(moduleStagger)) {
               String var10000 = category.name();
               Object openTimeKey = var10000 + "/" + moduleStagger.getName() + "/openTime";
               if (!this.moduleOpenTime.containsKey(openTimeKey)) {
                  this.moduleOpenTime.put(openTimeKey, nowMillis + (long)staggerIndex * 35L);
               }

               ++staggerIndex;
            }
         }

         for(Object module : categoryModules) {
            if (this.matchesQuery(module)) {
               String var129 = category.name();
               Object var124 = var129 + "/" + module.getName().toUpperCase() + "/openTime";
               Object openTime = (Long)this.moduleOpenTime.get(var124);
               float openAlpha = 1.0F;
               if (openTime != null) {
                  long elapsedOpenMs = System.currentTimeMillis() - openTime;
                  if (elapsedOpenMs < 0L) {
                     openAlpha = 0.0F;
                  } else {
                     float openProgress = Math.min(1.0F, (float)elapsedOpenMs / 220.0F);
                     openAlpha = 1.0F - (float)Math.pow((double)(1.0F - openProgress), (double)3.0F);
                  }
               }

               int slideOffsetY = (int)((1.0F - openAlpha) * -14.0F);
               ++visibleModuleCount;
               int moduleHovered = uiMouseX >= panelX + 4 && uiMouseX <= panelX + 155 - 4 && uiMouseY >= contentY && uiMouseY <= contentY + 17;
               var129 = category.name();
               Object moduleAnimKey = var129 + "/" + module.getName().toUpperCase();
               float hoverAnim = this.anim(moduleAnimKey + "/hover", moduleHovered ? 1.0F : 0.0F, 14.0F);
               float enabledAnim = this.anim(moduleAnimKey + "/enabled", module.isEnabled() ? 1.0F : 0.0F, 12.0F);
               int rowBgColor = lerpARGB(0, 872415231, hoverAnim);
               if (module.isExpanded()) {
                  rowBgColor = this.multiplyAlpha(872415231, 0.5F);
               }

               int moduleTextColor = lerpARGB(lerpARGB(-6642510, -1511950, hoverAnim), -1, enabledAnim);
               drawContext.method_51448().pushMatrix();
               drawContext.method_51448().translate(0.0F, (float)slideOffsetY);
               Render2DUtility.drawRoundedRect(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, this.multiplyAlpha(rowBgColor, openAlpha), false);
               Render2DUtility.drawOutline(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, 1.0F, enabledAnim > 0.01F ? this.multiplyAlpha(COLOR_ACCENT, enabledAnim * openAlpha) : 0, false);
               Object bindLabel = this.getBindLabel(module);
               if (!bindLabel.isEmpty()) {
                  int badgeWidth = this.fontWidth(bindLabel) + 8;
                  int badgeX = panelX + 155 - 10 - badgeWidth - 12;
                  int badgeY = contentY + 3;
                  int badgeBgColor = COLOR_ACCENT & 16777215 | 1140850688;
                  Render2DUtility.drawRoundedRect(drawContext, (float)badgeX, (float)badgeY, (float)badgeWidth, 10.0F, 4.0F, badgeBgColor, false);
                  Render2DUtility.drawOutline(drawContext, (float)badgeX, (float)badgeY, (float)badgeWidth, 10.0F, 4.0F, 1.0F, COLOR_ACCENT & 16777215 | 1711276032, false);
                  this.drawStyledText(drawContext, bindLabel, badgeX + 4, badgeY + 2, COLOR_ACCENT, false);
               }

               this.drawStyledText(drawContext, module.getName().toUpperCase(), panelX + 10 + 4, contentY + 4, this.multiplyAlpha(moduleTextColor, openAlpha), false);
               if (module.isEnabled()) {
                  Render2DUtility.drawRoundedRect(drawContext, (float)(panelX + 155 - 10 - 6), (float)(contentY + 8 - 2), 4.0F, 4.0F, 2.0F, this.multiplyAlpha(COLOR_ACCENT, openAlpha), false);
               } else {
                  Render2DUtility.drawRoundedRect(drawContext, (float)(panelX + 155 - 10 - 6), (float)(contentY + 8 - 2), 4.0F, 4.0F, 2.0F, this.multiplyAlpha(-2009910477, openAlpha), false);
               }

               drawContext.method_51448().popMatrix();
               contentY += 19;
               float expandProgress = this.getExpandProgress(module, moduleAnimKey);
               int expandedHeight = this.getModuleExpandedHeight(module);
               int expandedHeightPx = Math.round(expandProgress * (float)expandedHeight);
               if (!(expandProgress <= 0.001F)) {
                  int expandStartY = contentY;
                  float expandEase = this.easeOutCubic(expandProgress);
                  float expandYOffset = -(1.0F - expandEase) * 4.0F;
                  if (!module.isExpanded()) {
                     for(int staggerCleanupIndex = 0; staggerCleanupIndex < module.getSettings().size() + 2; ++staggerCleanupIndex) {
                        this.animValues.remove(moduleAnimKey + "/stagger/" + staggerCleanupIndex);
                     }

                     this.animValues.remove(moduleAnimKey + "/stagger/bind");
                     this.animValues.remove(moduleAnimKey + "/stagger/act");
                  }

                  Object bindKeyName = this.getKeyDisplayName(module.getBind());
                  Object bindRowText = this.listeningBind == module ? "Bind: ..." : "Bind: " + bindKeyName;
                  float bindRowAlpha = this.clamp01((float)(expandedHeightPx - (contentY - contentY)) / 17.0F);
                  float bindRowFade = expandEase * bindRowAlpha;
                  float bindStaggerOffset = this.anim(moduleAnimKey + "/stagger/bind", module.isExpanded() ? 0.0F : -10.0F, 20.0F);
                  drawContext.method_51448().pushMatrix();
                  drawContext.method_51448().translate(0.0F, expandYOffset + bindStaggerOffset);
                  Render2DUtility.drawRoundedRect(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, this.multiplyAlpha(-15196373, bindRowFade), false);
                  Render2DUtility.drawOutline(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, 1.0F, this.multiplyAlpha(0, bindRowFade), false);
                  this.drawStyledText(drawContext, bindRowText, panelX + 10, contentY + 4, this.multiplyAlpha(-6642510, bindRowFade), false);
                  drawContext.method_51448().popMatrix();
                  contentY += 19;
                  if (module instanceof ActivatableModule) {
                     Object activatable = (ActivatableModule)module;
                     Object activationKeyName = this.getKeyDisplayName(activatable.getActivationKey());
                     Object activationRowText = this.listeningActivationBind == activatable ? "Activation: ..." : "Activation: " + activationKeyName;
                     float activationRowAlpha = this.clamp01((float)(expandedHeightPx - (contentY - contentY)) / 17.0F);
                     float activationRowFade = expandEase * activationRowAlpha;
                     float activationStaggerOffset = this.anim(moduleAnimKey + "/stagger/act", module.isExpanded() ? 0.0F : -10.0F, 18.0F);
                     drawContext.method_51448().pushMatrix();
                     drawContext.method_51448().translate(0.0F, expandYOffset + activationStaggerOffset);
                     Render2DUtility.drawRoundedRect(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, this.multiplyAlpha(-15196373, activationRowFade), false);
                     Render2DUtility.drawOutline(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, 1.0F, this.multiplyAlpha(0, activationRowFade), false);
                     this.drawStyledText(drawContext, activationRowText, panelX + 10, contentY + 4, this.multiplyAlpha(-6642510, activationRowFade), false);
                     drawContext.method_51448().popMatrix();
                     contentY += 19;
                  }

                  if ("Config Share".equals(module.getName().toUpperCase())) {
                     float configRowAlpha = this.clamp01((float)(expandedHeightPx - (contentY - contentY)) / 17.0F);
                     float configRowFade = expandEase * configRowAlpha;
                     int configRowBg = this.pointInRect((double)uiMouseX, (double)uiMouseY, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F) ? this.multiplyAlpha(COLOR_ACCENT, configRowFade) : this.multiplyAlpha(-15722464, configRowFade);
                     drawContext.method_51448().pushMatrix();
                     drawContext.method_51448().translate(0.0F, expandYOffset);
                     Render2DUtility.drawRoundedRect(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, configRowBg, false);
                     Render2DUtility.drawOutline(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, 1.0F, this.multiplyAlpha(COLOR_ACCENT, configRowFade * 0.6F), false);
                     this.drawStyledText(drawContext, "Open Config Manager", panelX + 10, contentY + 4, this.multiplyAlpha(-1, configRowFade), false);
                     drawContext.method_51448().popMatrix();
                     contentY += 19;
                  }

                  int settingStaggerIndex = 0;

                  for(Object setting : module.getSettings()) {
                     float settingRowAlpha = this.clamp01((float)(expandedHeightPx - (contentY - expandStartY)) / 17.0F);
                     float settingRowFade = expandEase * settingRowAlpha;
                     Object settingStaggerKey = moduleAnimKey + "/stagger/" + settingStaggerIndex;
                     float settingStaggerTarget = module.isExpanded() ? 0.0F : -8.0F;
                     float settingStaggerOffset = this.anim(settingStaggerKey, settingStaggerTarget, Math.max(2.0F, 18.0F - (float)settingStaggerIndex * 1.5F));
                     ++settingStaggerIndex;
                     drawContext.method_51448().pushMatrix();
                     drawContext.method_51448().translate(0.0F, expandYOffset + settingStaggerOffset);
                     Render2DUtility.drawRoundedRect(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, this.multiplyAlpha(0, settingRowFade), false);
                     Render2DUtility.drawOutline(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, 1.0F, this.multiplyAlpha(0, settingRowFade), false);
                     Object settingValue = setting.getValue();
                     if (setting instanceof ModeSetting) {
                        Object modeSetting = (ModeSetting)setting;
                        this.drawModeSetting(drawContext, modeSetting, panelX + 4, 147, contentY, settingRowFade);
                     } else if (settingValue instanceof Boolean) {
                        Object boolSettingValue = (Boolean)settingValue;
                        int toggleW = 20;
                        int toggleH = 10;
                        int toggleX = panelX + 155 - 10 - toggleW;
                        int toggleY = contentY + 4;
                        int var131 = System.identityHashCode(setting);
                        Object toggleAnimKey = var131 + "/tog";
                        float toggleAnim = this.anim(toggleAnimKey, boolSettingValue ? 1.0F : 0.0F, 16.0F);
                        int trackBg = lerpARGB(1144207429, COLOR_ACCENT, toggleAnim);
                        Render2DUtility.drawRoundedRect(drawContext, (float)toggleX, (float)toggleY, (float)toggleW, (float)toggleH, 5.0F, this.multiplyAlpha(trackBg, settingRowFade), false);
                        float thumbX = (float)toggleX + 2.0F + toggleAnim * 10.0F;
                        Render2DUtility.drawRoundedRect(drawContext, thumbX, (float)toggleY + 2.0F, 6.0F, 6.0F, 3.0F, this.multiplyAlpha(-1, settingRowFade), false);
                        int toggleTextColor = this.multiplyAlpha(lerpARGB(-6642510, -1511950, toggleAnim), settingRowFade);
                        this.drawStyledText(drawContext, setting.getName().toUpperCase(), panelX + 10, contentY + 4, toggleTextColor, false);
                     } else if (!(settingValue instanceof Float) && !(settingValue instanceof Double) && !(settingValue instanceof Integer)) {
                        if (settingValue instanceof String) {
                           String stringDisplay;
                           if (this.isStringListSetting(module, setting)) {
                              int stringListCount = this.parseStringList(setting).size();
                              var129 = setting.getName().toUpperCase();
                              stringDisplay = var129 + ": " + stringListCount + " entries";
                              if (this.expandedStringListSetting == setting) {
                                 stringDisplay = stringDisplay + " (edit)";
                              }
                           } else {
                              Object formattedStringValue = this.formatStringSettingValue(module, setting, (String)settingValue);
                              var129 = setting.getName().toUpperCase();
                              stringDisplay = var129 + ": " + formattedStringValue;
                              if (this.listeningString == setting) {
                                 stringDisplay = stringDisplay + "_";
                              }
                           }

                           this.drawInputTextClipped(drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, stringDisplay, panelX + 10, contentY + 4, this.multiplyAlpha(-1511950, settingRowFade));
                        } else if (setting instanceof BlockSetSetting) {
                           Object blockSetting = (BlockSetSetting)setting;
                           this.drawBlocksSettingSummary(drawContext, blockSetting, (float)(panelX + 4), 147.0F, (float)contentY, 17, settingRowFade);
                        } else if (setting instanceof EntityTypeSetSetting) {
                           Object mobSetting = (EntityTypeSetSetting)setting;
                           this.drawMobsSettingSummary(drawContext, mobSetting, (float)(panelX + 4), 147.0F, (float)contentY, 17, settingRowFade);
                        } else if (settingValue instanceof Color) {
                           int colorRowHovered = uiMouseX >= panelX + 4 && uiMouseX <= panelX + 155 - 4 && uiMouseY >= contentY && uiMouseY <= contentY + 17;
                           this.drawStyledText(drawContext, setting.getName().toUpperCase(), panelX + 10, contentY + 4, this.multiplyAlpha(-1511950, settingRowFade), false);
                           this.drawColorSetting(drawContext, setting, (float)(panelX + 4), 147.0F, (float)contentY, 17, colorRowHovered ? 1.0F : 0.0F, this.expandedColorSetting == setting ? 1.0F : 0.0F, settingRowFade);
                        }
                     } else {
                        int var132;
                        if (settingValue instanceof Integer) {
                           Object integerValue = (Integer)settingValue;
                           var132 = integerValue;
                        } else {
                           var132 = 0;
                        }

                        int intSliderValue = var132;
                        float sliderValue;
                        float sliderMin;
                        float sliderMax;
                        String sliderValueText;
                        if (setting.getMin() instanceof Integer && setting.getMax() instanceof Integer) {
                           sliderValue = (float)intSliderValue;
                           sliderMin = (float)(Integer)setting.getMin();
                           sliderMax = (float)(Integer)setting.getMax();
                           sliderValueText = Integer.toString(intSliderValue);
                        } else {
                           float var133;
                           if (settingValue instanceof Float) {
                              Object floatValue = (Float)settingValue;
                              var133 = floatValue;
                           } else {
                              var133 = (float)(Double)settingValue;
                           }

                           sliderValue = var133;
                           Object v73 = setting.getMax();
                           if (v73 instanceof Float) {
                              Object maxFloat = (Float)v73;
                              var133 = maxFloat;
                           } else {
                              var133 = (float)(Double)setting.getMax();
                           }

                           sliderMax = var133;
                           v73 = setting.getMin();
                           if (v73 instanceof Float) {
                              Object minFloat = (Float)v73;
                              var133 = minFloat;
                           } else {
                              var133 = (float)(Double)setting.getMin();
                           }

                           sliderMin = var133;
                           if (this.allowDecimalForModule(module)) {
                              sliderValueText = String.format("%.1f", sliderValue);
                           } else {
                              sliderValue = (float)Math.round(sliderValue);
                              sliderValueText = Integer.toString(Math.round(sliderValue));
                           }
                        }

                        float sliderT = (sliderValue - sliderMin) / (sliderMax - sliderMin);
                        int sliderTrackX = panelX + 10;
                        int sliderTrackY = contentY + 12;
                        int sliderFillWidth = (int)(135.0F * Math.max(0.0F, Math.min(1.0F, sliderT)));
                        Render2DUtility.drawRoundedRect(drawContext, (float)sliderTrackX, (float)sliderTrackY, 135.0F, 3.0F, 1.5F, this.multiplyAlpha(1157627903, settingRowFade), false);
                        Render2DUtility.drawRoundedRect(drawContext, (float)sliderTrackX, (float)sliderTrackY, (float)sliderFillWidth, 3.0F, 1.5F, this.multiplyAlpha(COLOR_ACCENT, settingRowFade), false);
                        float sliderThumbX = (float)(sliderTrackX + sliderFillWidth) - 3.0F;
                        float sliderThumbY = (float)sliderTrackY + 1.5F - 3.0F;
                        Render2DUtility.drawRoundedRect(drawContext, sliderThumbX, sliderThumbY, 6.0F, 6.0F, 3.0F, this.multiplyAlpha(-1, settingRowFade), false);
                        Render2DUtility.drawOutline(drawContext, sliderThumbX, sliderThumbY, 6.0F, 6.0F, 3.0F, 1.0F, this.multiplyAlpha(COLOR_ACCENT, settingRowFade), false);
                        this.drawStyledText(drawContext, setting.getName().toUpperCase(), panelX + 10, contentY + 2, this.multiplyAlpha(-6642510, settingRowFade), false);
                        int valWidth = this.fontWidth(sliderValueText);
                        this.drawStyledText(drawContext, sliderValueText, panelX + 155 - 10 - valWidth, contentY + 2, this.multiplyAlpha(COLOR_ACCENT, settingRowFade), false);
                     }

                     drawContext.method_51448().popMatrix();
                     contentY += 19;
                     if (this.isStringListSetting(module, setting) && this.expandedStringListSetting == setting) {
                        float stringListExpandAlpha = this.clamp01((float)(expandedHeightPx - (contentY - expandStartY)) / 17.0F);
                        float stringListFade = expandEase * stringListExpandAlpha;
                        if (stringListFade > 0.01F) {
                           drawContext.method_51448().pushMatrix();
                           drawContext.method_51448().translate(0.0F, expandYOffset);
                           this.drawStringListEditor(drawContext, setting, panelX + 4, contentY, 147, stringListFade);
                           drawContext.method_51448().popMatrix();
                        }

                        contentY += this.getStringListEditorExtraHeight(setting);
                     }

                     if (setting instanceof BlockSetSetting) {
                        Object blockSetting2 = (BlockSetSetting)setting;
                        if (this.expandedBlocksSetting == blockSetting2) {
                           float blockPickerFade = this.clamp01((float)(expandedHeightPx - (contentY - expandStartY)) / 17.0F);
                           blockPickerFade = expandEase * blockPickerFade;
                           drawContext.method_51448().pushMatrix();
                           drawContext.method_51448().translate(0.0F, expandYOffset);
                           if (blockPickerFade > 0.01F) {
                              this.drawBlocksPicker(drawContext, blockSetting2, (float)(panelX + 4), 147.0F, (float)contentY, mouseX, mouseY);
                           }

                           drawContext.method_51448().popMatrix();
                           contentY += this.getBlockPickerExtraHeight(blockSetting2);
                        }
                     }

                     if (setting instanceof EntityTypeSetSetting) {
                        Object mobSetting2 = (EntityTypeSetSetting)setting;
                        if (this.expandedMobsSetting == mobSetting2) {
                           float mobPickerFade = this.clamp01((float)(expandedHeightPx - (contentY - expandStartY)) / 17.0F);
                           mobPickerFade = expandEase * mobPickerFade;
                           drawContext.method_51448().pushMatrix();
                           drawContext.method_51448().translate(0.0F, expandYOffset);
                           if (mobPickerFade > 0.01F) {
                              this.drawMobsPicker(drawContext, mobSetting2, (float)(panelX + 4), 147.0F, (float)contentY, mouseX, mouseY);
                           }

                           drawContext.method_51448().popMatrix();
                           contentY += this.getMobPickerExtraHeight(mobSetting2);
                        }
                     }

                     if (setting.getValue() instanceof Color && this.expandedColorSetting == setting) {
                        contentY += 112;
                     }
                  }

                  contentY = expandStartY + expandedHeightPx;
               }
            }
         }

         if (visibleModuleCount == 0) {
            Render2DUtility.drawRoundedRect((class_332)drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, 0, false);
            Render2DUtility.drawOutline((class_332)drawContext, (float)(panelX + 4), (float)contentY, 147.0F, 17.0F, 6.0F, 1.0F, 0, false);
            this.drawStyledText(drawContext, "NO RESULTS", panelX + 10, contentY + 4, -6642510, false);
         }

         drawContext.method_44380();
      }

      drawContext.method_51448().popMatrix();
      if (this.listeningBind != null) {
         for(int keyCode = 32; keyCode <= 348; ++keyCode) {
            if (keyCode != 256 && keyCode != 259 && GLFW.glfwGetKey(class_310.method_1551().method_22683().method_4490(), keyCode) == 1) {
               this.listeningBind.setBind(keyCode);
               this.listeningBind = null;
               break;
            }
         }

         if (this.listeningBind != null && GLFW.glfwGetKey(class_310.method_1551().method_22683().method_4490(), 259) == 1) {
            this.listeningBind.setBind(0);
            this.listeningBind = null;
         }

         if (GLFW.glfwGetKey(class_310.method_1551().method_22683().method_4490(), 256) == 1) {
            this.listeningBind = null;
         }
      }

      if (this.listeningActivationBind != null) {
         for(int var128 = 32; var128 <= 348; ++var128) {
            if (var128 != 256 && var128 != 259 && GLFW.glfwGetKey(class_310.method_1551().method_22683().method_4490(), var128) == 1) {
               this.listeningActivationBind.setActivationKey(var128);
               this.listeningActivationBind = null;
               break;
            }
         }

         if (this.listeningActivationBind != null && GLFW.glfwGetKey(class_310.method_1551().method_22683().method_4490(), 259) == 1) {
            this.listeningActivationBind.setActivationKey(0);
            this.listeningActivationBind = null;
         }

         if (GLFW.glfwGetKey(class_310.method_1551().method_22683().method_4490(), 256) == 1) {
            this.listeningActivationBind = null;
         }
      }

   }

   private void drawBlocksSettingSummary(class_332 drawContext, BlockSetSetting blockSetting, float f2, float f3, float f4, int n2, float f5) {
      String string = this.expandedBlocksSetting == blockSetting ? "v" : ">";
      int n3 = this.fontWidth(string);
      int n4 = Math.round(f2 + f3 - 6.0F - (float)n3);
      n3 = Math.max(30, n4 - (Math.round(f2) + 10 + this.fontWidth(blockSetting.getName()) + 14));
      int n5 = this.multiplyAlpha(this.expandedBlocksSetting != blockSetting && blockSetting.size() <= 0 ? -6642510 : -1511950, f5);
      String string2 = blockSetting.size() == 0 ? "Choose" : this.buildBlocksPreviewText(blockSetting);
      string2 = this.trimWithEllipsis(string2, Math.round((float)(n3 - 18) / 0.9F));
      n3 = Math.max(34, Math.min(n3, this.fontWidth(string2) + 22));
      int n6 = n4 - n3 - 6;
      int n7 = this.multiplyAlpha(blockSetting.size() > 0 ? COLOR_ACCENT_DIM : -15195855, f5);
      class_1799 previewStack = this.getPreviewBlockStack(blockSetting);
      this.drawStyledText(drawContext, blockSetting.getName(), Math.round(f2) + 10, Math.round(f4) + 4, n5, false);
      Render2DUtility.drawRoundedRect(drawContext, (float)n6, f4 + 2.0F, (float)n3, 12.0F, 5.0F, n7, false);
      Render2DUtility.drawOutline(drawContext, (float)n6, f4 + 2.0F, (float)n3, 12.0F, 5.0F, 1.0F, this.multiplyAlpha(0, f5), false);
      if (!previewStack.method_7960()) {
         drawContext.method_51427(previewStack, n6 + 2, Math.round(f4) + 1);
      }

      int n8 = n6 + (previewStack.method_7960() ? 6 : 16);
      this.drawScaledText(drawContext, string2, (float)n8, f4 + 4.0F, 0.9F, this.multiplyAlpha(-1511950, f5));
      this.drawStyledText(drawContext, string, n4, Math.round(f4) + 4, this.multiplyAlpha(-6642510, f5), false);
   }

   private void drawBlocksPicker(class_332 drawContext, BlockSetSetting blockSetting, float f2, float f3, float f4, int n2, int n3) {
      LayoutData b2 = this.buildBlockPickerLayout(f2, f3, f4, blockSetting);
      List<class_2248> list = this.getFilteredBlocks(blockSetting);
      this.blockPickerScroll = this.clampBlockPickerScroll(list.size(), this.blockPickerScroll);
      Render2DUtility.drawRoundedRect(drawContext, b2.panelX, b2.panelY, b2.panelWidth, b2.panelHeight, 6.0F, -15195855, false);
      Render2DUtility.drawOutline((class_332)drawContext, b2.panelX, b2.panelY, b2.panelWidth, b2.panelHeight, 6.0F, 1.0F, 0, false);
      int n6 = this.blockSearchActive && this.expandedBlocksSetting == blockSetting ? COLOR_ACCENT : -14274495;
      Render2DUtility.drawRoundedRect(drawContext, b2.searchX, b2.searchY, b2.searchWidth, b2.searchHeight, 5.0F, COLOR_PANEL_BG, false);
      Render2DUtility.drawOutline(drawContext, b2.searchX, b2.searchY, b2.searchWidth, b2.searchHeight, 5.0F, 1.0F, n6, false);
      Render2DUtility.drawRoundedRect((class_332)drawContext, b2.clearX, b2.clearY, b2.clearWidth, b2.clearHeight, 5.0F, 0, false);
      Render2DUtility.drawOutline((class_332)drawContext, b2.clearX, b2.clearY, b2.clearWidth, b2.clearHeight, 5.0F, 1.0F, 0, false);
      Object object = this.blockSearchQuery.isEmpty() ? "Search blocks..." : this.blockSearchQuery;
      if (this.blockSearchActive && this.expandedBlocksSetting == blockSetting && System.currentTimeMillis() / 500L % 2L == 0L) {
         object = (String)object + "_";
      }

      int n7 = this.blockSearchQuery.isEmpty() && !this.blockSearchActive ? -6642510 : -1511950;
      this.drawInputTextClipped(drawContext, b2.searchX, b2.searchY, Math.max(0.0F, b2.searchWidth), Math.max(0.0F, b2.searchHeight), (String)object, Math.round(b2.searchX) + 6, Math.round(b2.searchY) + 4, n7);
      this.drawStyledText(drawContext, "Clear", Math.round(b2.clearX) + 4, Math.round(b2.clearY) + 4, -6642510, false);
      if (list.isEmpty()) {
         Render2DUtility.drawRoundedRect((class_332)drawContext, b2.listX, b2.listY, b2.listWidth, 16.0F, 5.0F, 0, false);
         Render2DUtility.drawOutline((class_332)drawContext, b2.listX, b2.listY, b2.listWidth, 16.0F, 5.0F, 1.0F, 0, false);
         this.drawStyledText(drawContext, "No blocks found", Math.round(b2.listX) + 6, Math.round(b2.listY) + 4, -6642510, false);
      } else {
         int n8 = Math.min(5, list.size());
         n7 = list.size() > n8;
         float f6 = b2.listWidth;

         int n4;
         for(int n5 = 0; n5 < n8 && (n4 = this.blockPickerScroll + n5) < list.size(); ++n5) {
            Object object3 = list.get(n4);
            float f5 = b2.listY + (float)(n5 * 18);
            int n9 = (float)n2 >= b2.listX && (float)n2 <= b2.listX + b2.listWidth && (float)n3 >= f5 && (float)n3 <= f5 + 18.0F - 2.0F ? 1 : 0;
            boolean bl = blockSetting.contains((class_2248)object3);
            n4 = bl ? 857419306 : (n9 != 0 ? 872415231 : 0);
            n9 = bl ? COLOR_ACCENT : -1511950;
            Render2DUtility.drawRoundedRect(drawContext, b2.listX, f5, f6, 16.0F, 5.0F, n4, false);
            Render2DUtility.drawOutline((class_332)drawContext, b2.listX, f5, f6, 16.0F, 5.0F, 1.0F, 0, false);
            class_1799 previewStack = new class_1799((class_1935)object3);
            int n10 = Math.round(b2.listX) + 5;
            if (!previewStack.method_7960()) {
               drawContext.method_51427(previewStack, Math.round(b2.listX) + 2, Math.round(f5) + 1);
               n10 += 16;
            }

            float f7 = b2.listX + f6 - 10.0F;
            int n11 = Math.max(20, Math.round(f7) - n10 - 4);
            Object f8 = this.trimWithEllipsis(blockSetting.getDisplayName((class_2248)object3), Math.round((float)n11 / 0.9F));
            this.drawScaledText(drawContext, f8, (float)n10, f5 + 4.0F, 0.9F, n9);
            int n12 = bl ? COLOR_ACCENT : -14274495;
            Render2DUtility.drawRoundedRect(drawContext, f7, f5 + 5.0F, 6.0F, 6.0F, 2.5F, bl ? COLOR_ACCENT : -15195855, false);
            Render2DUtility.drawOutline(drawContext, f7, f5 + 5.0F, 6.0F, 6.0F, 2.5F, 1.0F, n12, false);
         }

         if (n7) {
            int var29 = Math.max(1, list.size() - n8);
            float f8 = b2.listX + b2.listWidth - 4.0F;
            float f9 = b2.listY + 1.0F;
            float f5 = b2.listContentHeight - 2.0F;
            float f10 = Math.max(12.0F, f5 * ((float)n8 / (float)list.size()));
            float f11 = (f5 - f10) * ((float)this.blockPickerScroll / (float)var29);
            Render2DUtility.drawRoundedRect(drawContext, f8, f9, 4.0F, f5, 2.0F, COLOR_PANEL_BG, false);
            Render2DUtility.drawRoundedRect(drawContext, f8, f9 + f11, 4.0F, f10, 2.0F, COLOR_ACCENT_DIM, false);
         }

      }
   }

   private void drawColorSetting(class_332 drawContext, Setting<Color> setting, float f2, float f3, float f4, int n2, float f5, float f6, float f7) {
      Color color = setting.getValue();
      f3 = f2 + f3 - 5.0F - 12.0F;
      float f9 = f4 + ((float)n2 - 4.0F - 12.0F) / 2.0F;
      Render2DUtility.drawRoundedRect(drawContext, f3, f9 + 2.0F, 12.0F, 12.0F, 4.0F, this.multiplyAlpha(setting.getValue(), f7), false);
      Render2DUtility.drawOutline(drawContext, f3, f9 + 2.0F, 12.0F, 12.0F, 4.0F, 1.0F, this.multiplyAlpha(-1427114245, f7), false);
      if (!(f6 <= 0.01F)) {
         float f10 = this.easeOutCubic(f6) * f7;
         f3 = f4 + (float)n2 + 6.0F;
         f4 = Math.max(1.0F, 80.0F * f10);
         float f11 = Math.max(1.0F, 16.0F * f10);
         float var23;
         f6 = (var23 = f2 + 4.0F) + f4 + 6.0F;
         f7 = this.getHue(color);
         f9 = this.getSaturation(color);
         float f12 = this.getBrightness(color);
         float f13 = f4 / 12.0F;

         for(int i2 = 0; i2 < 12; ++i2) {
            float f8 = 1.0F - (float)i2 / 12.0F;

            for(int n3 = 0; n3 < 12; ++n3) {
               float f14 = (float)n3 / 12.0F;
               int n4 = this.withAlpha(Color.HSBtoRGB(f7, f14, f8), f10);
               drawContext.method_25294((int)(var23 + (float)n3 * f13), (int)(f3 + (float)i2 * f13), (int)(var23 + (float)(n3 + 1) * f13), (int)(f3 + (float)(i2 + 1) * f13), n4);
            }
         }

         Render2DUtility.drawOutline(drawContext, var23, f3, f4, f4, 3.0F, 1.0F, this.withAlpha(1728053247, f10), false);
         float f16 = var23 + f9 * f4;
         float f8 = f3 + (1.0F - f12) * f4;
         Render2DUtility.drawRoundedRect(drawContext, f16 - 4.0F, f8 - 4.0F, 8.0F, 8.0F, 4.0F, this.withAlpha(-2013265920, f10), false);
         Render2DUtility.drawOutline(drawContext, f16 - 4.0F, f8 - 4.0F, 8.0F, 8.0F, 4.0F, 2.0F, this.withAlpha(-1, f10), false);
         int n3 = (int)f4;

         for(int i3 = 0; i3 < n3; ++i3) {
            float f17 = (float)i3 / (float)n3;
            int n5 = this.withAlpha(-16777216 | Color.HSBtoRGB(f17, 1.0F, 1.0F) & 16777215, f10);
            drawContext.method_25294((int)f6, (int)(f3 + (float)i3), (int)(f6 + f11), (int)(f3 + (float)i3 + 1.0F), n5);
         }

         Render2DUtility.drawOutline(drawContext, f6, f3, f11, f4, 2.0F, 1.0F, this.withAlpha(1728053247, f10), false);
         float f18 = f3 + f7 * f4;
         Render2DUtility.drawRoundedRect(drawContext, f6 - 2.0F, f18 - 1.0F, f11 + 4.0F, 3.0F, 1.5F, this.withAlpha(-1, f10), false);
         float f19 = f3 + f4 + 6.0F;
         f9 = (f4 + 6.0F + f11) / 2.0F - 2.0F;
         f3 = Math.max(1.0F, 14.0F * f10);
         int n6 = this.multiplyAlpha(color, f10);
         Render2DUtility.drawRoundedRect(drawContext, var23, f19, f9, f3, 3.0F, n6, false);
         Render2DUtility.drawRoundedRect(drawContext, var23 + f9 + 4.0F, f19, f9, f3, 3.0F, n6, false);
         Render2DUtility.drawOutline(drawContext, var23, f19, f9, f3, 3.0F, 1.0F, this.withAlpha(1442840575, f10), false);
         Render2DUtility.drawOutline(drawContext, var23 + f9 + 4.0F, f19, f9, f3, 3.0F, 1.0F, this.withAlpha(1442840575, f10), false);
         this.drawStyledText(drawContext, "ORIGINAL", (int)(var23 + 2.0F), (int)(f19 + f3 + 2.0F), this.withAlpha(-6642510, f10), false);
         this.drawStyledText(drawContext, "NEW", (int)(var23 + f9 + 6.0F), (int)(f19 + f3 + 2.0F), this.withAlpha(-6642510, f10), false);
      }
   }

   public float getHue(Color color) {
      return Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), (float[])null)[0];
   }

   public float getSaturation(Color color) {
      return Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), (float[])null)[1];
   }

   public float getBrightness(Color color) {
      return Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), (float[])null)[2];
   }

   public float getAlphaFloat(Color color) {
      return (float)color.getAlpha() / 255.0F;
   }

   private void drawStripBar(class_332 drawContext, float f2, float f3, float f4, float f5, float f6, int n2, IntFunction<Integer> intFunction) {
      if (!(f5 <= 0.0F)) {
         float f7 = Math.max(1.0F, f4 / (float)n2);

         for(int i2 = 0; i2 < n2; ++i2) {
            float f8 = f2 + f7 * (float)i2;
            float f9 = i2 == n2 - 1 ? f2 + f4 - f8 : f7 + 1.0F;
            float f10 = i2 == 0 ? f6 : 0.0F;
            float f11 = i2 == n2 - 1 ? f6 : 0.0F;
            int n3 = (Integer)intFunction.apply(i2);
            Render2DUtility.drawRoundedRect(drawContext, f8, f3, f9, f5, f10, f11, f11, f10, false, n3);
         }

      }
   }

   public boolean method_25402(class_11909 click, boolean n2) {
      this.uiScale = this.computeUiScale();
      double d2 = this.toUiX(click.comp_4798());
      double d3 = this.toUiY(click.comp_4799());
      int n4 = click.method_74245();
      this.activeColorSetting = null;
      this.colorDragMode = ClickGUI.ColorDragMode.NONE;
      this.draggingNumericSetting = null;
      this.draggingNumericModule = null;
      int n5 = Math.min(260, this.uiWidth() - 60);
      int n6 = (this.uiWidth() - n5) / 2;
      int n7 = this.getContentTop() - 20 - 10;
      if (d2 >= (double)n6 && d2 <= (double)(n6 + n5) && d3 >= (double)n7 && d3 <= (double)(n7 + 20)) {
         this.searchActive = true;
         this.blockSearchActive = false;
         this.listeningBind = null;
         this.listeningActivationBind = null;
         this.listeningString = null;
         return true;
      } else {
         this.searchActive = false;
         if (n4 == 0) {
            Category[] categoryArray = CACHED_CATEGORIES;

            for(int var37 = 0; var37 < categoryArray.length; ++var37) {
               n7 = this.getCategoryX(categoryArray[var37], var37);
               int n3 = this.getCategoryY(categoryArray[var37]);
               if (d2 >= (double)n7 && d2 <= (double)(n7 + 155) && d3 >= (double)n3 && d3 <= (double)(n3 + 22)) {
                  this.draggingCategory = categoryArray[var37];
                  this.dragGrabOffsetX = (int)(d2 - (double)n7);
                  this.dragGrabOffsetY = (int)(d3 - (double)n3);
                  return true;
               }
            }
         }

         Category[] categories = CACHED_CATEGORIES;

         for(n6 = 0; n6 < categories.length; ++n6) {
            Category category = categories[n6];
            int n3 = this.getCategoryX(category, n6);
            int n8 = this.getCategoryY(category) + 22 + 6;

            for(Module module : ModuleManager.INSTANCE.getModulesInCategory(category)) {
               if (this.matchesQuery(module)) {
                  if (d2 >= (double)(n3 + 4) && d2 <= (double)(n3 + 155 - 4) && d3 >= (double)n8 && d3 <= (double)(n8 + 17)) {
                     if (n4 == 1 && module.getName().toUpperCase().equals("Chat Macro")) {
                        class_310.method_1551().method_1507(new ChatMacroScreen(this));
                        return true;
                     }

                     if (n4 == 1 && module.getName().toUpperCase().equals("Chat Macro")) {
                        class_310.method_1551().method_1507(new ChatMacroScreen(this));
                        return true;
                     }

                     if (n4 == 1 && module.getName().toUpperCase().equals("ADMIN LIST")) {
                        class_310.method_1551().method_1507(new AdminListScreen(this));
                        return true;
                     }

                     if (n4 == 1 && module.getName().toUpperCase().equals("BLOCK ESP")) {
                        for(Module blockEspModule : ModuleManager.INSTANCE.getModules()) {
                           if (blockEspModule instanceof BlockESP) {
                              BlockESP blockEsp = (BlockESP)blockEspModule;
                              class_310.method_1551().method_1507(new BlockESPScreen(blockEsp, this));
                              return true;
                           }
                        }
                     }

                     if (n4 == 0) {
                        module.toggle();
                     } else if (n4 == 1) {
                        module.setExpanded(!module.isExpanded());
                     }

                     return true;
                  }

                  n8 += 19;
                  if (module.isExpanded()) {
                     if (d2 >= (double)(n3 + 4) && d2 <= (double)(n3 + 155 - 4) && d3 >= (double)n8 && d3 <= (double)(n8 + 17)) {
                        if (n4 == 1) {
                           module.setBind(0);
                           this.listeningBind = null;
                           this.listeningActivationBind = null;
                        } else if (n4 == 0) {
                           this.listeningBind = module;
                           this.listeningActivationBind = null;
                        }

                        return true;
                     }

                     n8 += 19;
                     if ("Config Share".equals(module.getName().toUpperCase())) {
                        if (d2 >= (double)(n3 + 4) && d2 <= (double)(n3 + 155 - 4) && d3 >= (double)n8 && d3 <= (double)(n8 + 17)) {
                           if (n4 == 0) {
                              class_310.method_1551().method_1507(new ConfigShareScreen());
                           }

                           return true;
                        }

                        n8 += 19;
                     }

                     if (module instanceof ActivatableModule) {
                        ActivatableModule activatable = (ActivatableModule)module;
                        if (d2 >= (double)(n3 + 4) && d2 <= (double)(n3 + 155 - 4) && d3 >= (double)n8 && d3 <= (double)(n8 + 17)) {
                           if (n4 == 1) {
                              activatable.setActivationKey(0);
                              this.listeningActivationBind = null;
                              this.listeningBind = null;
                           } else if (n4 == 0) {
                              this.listeningActivationBind = activatable;
                              this.listeningBind = null;
                           }

                           return true;
                        }

                        n8 += 19;
                     }

                     for(Setting object2 : module.getSettings()) {
                        if (d2 >= (double)(n3 + 4) && d2 <= (double)(n3 + 155 - 4) && d3 >= (double)n8 && d3 <= (double)(n8 + 17)) {
                           if (object2 instanceof ModeSetting) {
                              ModeSetting an3 = (ModeSetting)object2;
                              if (n4 == 1) {
                                 an3.cyclePrevious();
                              } else {
                                 an3.cycleNext();
                              }
                           } else if (object2.getValue() instanceof Boolean) {
                              object2.setValue(!(Boolean)object2.getValue());
                           } else if (object2.getValue() instanceof String) {
                              if (this.isStringListSetting(module, object2)) {
                                 if (n4 == 0) {
                                    this.expandedStringListSetting = this.expandedStringListSetting == object2 ? null : object2;
                                    this.stringListAddActive = this.expandedStringListSetting == object2;
                                    this.stringListAddBuffer = "";
                                    this.listeningString = null;
                                 } else if (n4 == 1) {
                                    this.expandedStringListSetting = null;
                                    this.stringListAddActive = false;
                                    this.stringListAddBuffer = "";
                                 }
                              } else {
                                 this.expandedStringListSetting = null;
                                 this.stringListAddActive = false;
                                 this.stringListAddBuffer = "";
                                 this.listeningString = object2;
                              }
                           } else if (!(object2.getValue() instanceof Float) && !(object2.getValue() instanceof Double) && !(object2.getValue() instanceof Integer)) {
                              if (object2 instanceof BlockSetSetting) {
                                 BlockSetSetting b2 = (BlockSetSetting)object2;
                                 if (n4 == 1) {
                                    class_310.method_1551().method_1507(new BlockPickerScreen(this, module, b2));
                                    this.blockSearchActive = false;
                                    this.searchActive = false;
                                    this.mobSearchActive = false;
                                    this.listeningString = null;
                                    this.expandedBlocksSetting = null;
                                    return true;
                                 }

                                 if (n4 == 2) {
                                    b2.clear();
                                    this.blockPickerScroll = 0;
                                 }
                              } else if (object2 instanceof EntityTypeSetSetting) {
                                 EntityTypeSetSetting list2 = (EntityTypeSetSetting)object2;
                                 if (n4 == 0) {
                                    if (this.expandedMobsSetting != list2) {
                                       this.mobSearchQuery = "";
                                       this.mobPickerScroll = 0;
                                    }

                                    this.expandedMobsSetting = this.expandedMobsSetting == list2 ? null : list2;
                                    this.mobSearchActive = this.expandedMobsSetting == list2;
                                 } else if (n4 == 1) {
                                    list2.clear();
                                    this.mobPickerScroll = 0;
                                 }
                              } else if (object2.getValue() instanceof Color) {
                                 if (n4 == 0) {
                                    this.expandedColorSetting = this.expandedColorSetting == object2 ? null : object2;
                                 } else if (n4 == 1) {
                                    this.expandedColorSetting = null;
                                 }
                              }
                           } else if (n4 == 0) {
                              this.draggingNumericSetting = object2;
                              this.draggingNumericModule = module;
                              this.draggingNumericCatX = n3;
                              this.updateNumericSetting(module, object2, d2, n3);
                           }

                           return true;
                        }

                        int ao3;
                        int list;
                        if (this.isStringListSetting(module, object2) && this.expandedStringListSetting == object2 && this.pointInRect(d2, d3, (float)(list = n3 + 4), (float)(ao3 = n8 + 19), 147.0F, (float)this.getStringListEditorExtraHeight(object2))) {
                           List<String> stringListEntries = this.parseStringList(object2);
                           n6 = Math.min(6, stringListEntries.size());

                           for(int n12 = 0; n12 < n6; ++n12) {
                              int n13 = ao3 + n12 * 19;
                              n3 = list + 147 - 10 - 12;
                              float var10003 = (float)n3;
                              n13 += 2;
                              if (this.pointInRect(d2, d3, var10003, (float)n13, 12.0F, 12.0F) && n4 == 0) {
                                 String string = (String)stringListEntries.get(n12);
                                 stringListEntries.removeIf((string2) -> string2.equalsIgnoreCase(string));
                                 this.setStringListFromLowerList(object2, stringListEntries);
                                 return true;
                              }
                           }

                           int b2 = ao3 + n6 * 19;
                           n6 = list + 147 - 10 - 12;
                           n3 = b2 + 2;
                           if (n4 == 0 && this.pointInRect(d2, d3, (float)n6, (float)n3, 12.0F, 12.0F)) {
                              String string = this.stringListAddBuffer == null ? "" : this.stringListAddBuffer.trim();
                              if (!string.isEmpty()) {
                                 String string3 = string.toLowerCase(Locale.ROOT);
                                 boolean bl = false;

                                 for(String entry : stringListEntries) {
                                    if (entry.equalsIgnoreCase(string3)) {
                                       bl = true;
                                       break;
                                    }
                                 }

                                 if (!bl) {
                                    stringListEntries.add(string3);
                                    this.setStringListFromLowerList(object2, stringListEntries);
                                 }
                              }

                              this.stringListAddBuffer = "";
                              this.stringListAddActive = true;
                              this.listeningString = null;
                              return true;
                           }

                           if (n4 == 0 && this.pointInRect(d2, d3, (float)list, (float)b2, 147.0F, 17.0F)) {
                              this.stringListAddActive = true;
                              this.listeningString = null;
                              return true;
                           }

                           return true;
                        }

                        BlockSetSetting d4;
                        if (object2 instanceof BlockSetSetting && this.expandedBlocksSetting == (d4 = (BlockSetSetting)object2)) {
                           LayoutData b2 = this.buildBlockPickerLayout((float)(n3 + 4), 147.0F, (float)(n8 + 19), d4);
                           if (this.pointInRect(d2, d3, b2.clearX, b2.clearY, b2.clearWidth, b2.clearHeight)) {
                              d4.clear();
                              this.blockPickerScroll = 0;
                              this.blockSearchQuery = "";
                              return true;
                           }

                           if (this.pointInRect(d2, d3, b2.searchX, b2.searchY, b2.searchWidth, b2.searchHeight)) {
                              this.blockSearchActive = true;
                              this.searchActive = false;
                              this.listeningString = null;
                              return true;
                           }

                           if (this.pointInRect(d2, d3, b2.panelX, b2.panelY, b2.panelWidth, b2.panelHeight)) {
                              this.blockSearchActive = false;
                              List<class_2248> list3 = this.getFilteredBlocks(d4);
                              int n15 = Math.min(5, Math.max(1, list3.size()));

                              int n14;
                              for(int pickRow = 0; pickRow < n15 && (n14 = this.clampBlockPickerScroll(list3.size(), this.blockPickerScroll) + pickRow) < list3.size(); ++pickRow) {
                                 float f2 = b2.listY + (float)(pickRow * 18);
                                 if (this.pointInRect(d2, d3, b2.listX, f2, b2.listWidth, 16.0F)) {
                                    d4.toggle((class_2248)list3.get(n14));
                                    return true;
                                 }
                              }

                              return true;
                           }
                        }

                        EntityTypeSetSetting an22;
                        if (object2 instanceof EntityTypeSetSetting && this.expandedMobsSetting == (an22 = (EntityTypeSetSetting)object2)) {
                           LayoutData b4 = this.buildMobPickerLayout((float)(n3 + 4), 147.0F, (float)(n8 + 19), an22);
                           if (this.pointInRect(d2, d3, b4.clearX, b4.clearY, b4.clearWidth, b4.clearHeight)) {
                              an22.clear();
                              this.mobPickerScroll = 0;
                              this.mobSearchQuery = "";
                              return true;
                           }

                           if (this.pointInRect(d2, d3, b4.searchX, b4.searchY, b4.searchWidth, b4.searchHeight)) {
                              this.mobSearchActive = true;
                              this.searchActive = false;
                              this.listeningString = null;
                              return true;
                           }

                           if (this.pointInRect(d2, d3, b4.panelX, b4.panelY, b4.panelWidth, b4.panelHeight)) {
                              this.mobSearchActive = false;
                              List<class_1299<?>> list4 = this.getFilteredMobs(an22);
                              int n17 = Math.min(5, Math.max(1, list4.size()));

                              int n16;
                              for(int pickRow = 0; pickRow < n17 && (n16 = this.clampMobPickerScroll(list4.size(), this.mobPickerScroll) + pickRow) < list4.size(); ++pickRow) {
                                 float f3 = b4.listY + (float)(pickRow * 18);
                                 if (this.pointInRect(d2, d3, b4.listX, f3, b4.listWidth, 16.0F)) {
                                    an22.toggle((class_1299)list4.get(n16));
                                    return true;
                                 }
                              }

                              return true;
                           }
                        }

                        if (n4 == 0 && object2.getValue() instanceof Color && this.expandedColorSetting == object2) {
                           ColorPickerLayout colorLayout = this.buildColorPickerLayout((float)(n3 + 4), 147.0F, (float)n8, 17);
                           if (this.pointInRect(d2, d3, colorLayout.fieldX, colorLayout.fieldY, colorLayout.fieldWidth, colorLayout.fieldHeight)) {
                              this.updateColorFromField(object2, colorLayout, d2, d3);
                              this.activeColorSetting = object2;
                              this.colorDragMode = ClickGUI.ColorDragMode.FIELD;
                              return true;
                           }

                           if (this.pointInRect(d2, d3, colorLayout.hueX - 6.0F, colorLayout.fieldY - 4.0F, colorLayout.alphaWidth + 12.0F, colorLayout.fieldHeight + 8.0F)) {
                              this.updateColorFromAlpha(object2, colorLayout, d3);
                              this.activeColorSetting = object2;
                              this.colorDragMode = ClickGUI.ColorDragMode.ALPHA;
                              return true;
                           }
                        }

                        n8 += 19;
                        if (this.isStringListSetting(module, object2) && this.expandedStringListSetting == object2) {
                           n8 += this.getStringListEditorExtraHeight(object2);
                        }

                        BlockSetSetting an2;
                        if (object2 instanceof BlockSetSetting && this.expandedBlocksSetting == (an2 = (BlockSetSetting)object2)) {
                           n8 += this.getBlockPickerExtraHeight(an2);
                        }

                        EntityTypeSetSetting ao2;
                        if (object2 instanceof EntityTypeSetSetting && this.expandedMobsSetting == (ao2 = (EntityTypeSetSetting)object2)) {
                           n8 += this.getMobPickerExtraHeight(ao2);
                        }

                        if (object2.getValue() instanceof Color && this.expandedColorSetting == object2) {
                           n8 += 112;
                        }
                     }
                  }
               }
            }
         }

         this.listeningBind = null;
         this.listeningActivationBind = null;
         this.listeningString = null;
         this.stringListAddActive = false;
         this.blockSearchActive = false;
         return super.method_25402(click, n2);
      }
   }

   public boolean method_25403(class_11909 click, double d2, double d3) {
      this.uiScale = this.computeUiScale();
      double d4 = this.toUiX(click.comp_4798());
      double d5 = this.toUiY(click.comp_4799());
      if (click.method_74245() != 0) {
         return super.method_25403(click, d2, d3);
      } else if (this.colorDragMode != ClickGUI.ColorDragMode.NONE && this.activeColorSetting != null && this.updateActiveColorDrag(d4, d5)) {
         return true;
      } else if (this.draggingNumericSetting != null && this.draggingNumericModule != null) {
         this.updateNumericSetting(this.draggingNumericModule, this.draggingNumericSetting, d4, this.draggingNumericCatX);
         return true;
      } else if (this.draggingCategory != null) {
         Category[] categoryArray = CACHED_CATEGORIES;
         int n3 = 0;

         for(int n2 = 0; n2 < categoryArray.length; ++n2) {
            if (categoryArray[n2] == this.draggingCategory) {
               n3 = n2;
               break;
            }
         }

         int var21 = CACHED_CATEGORIES.length * 155 + (CACHED_CATEGORIES.length - 1) * 12;
         int n4 = Math.max(10, (this.uiWidth() - var21) / 2) + n3 * 167;
         int n5 = this.getContentTop() + this.verticalScroll;
         var21 = (int)(d4 - (double)this.dragGrabOffsetX);
         int n6 = (int)(d5 - (double)this.dragGrabOffsetY);
         int[] nArray = this.getCategoryOffset(this.draggingCategory);
         nArray[0] = var21 - n4;
         nArray[1] = n6 - n5;
         return true;
      } else {
         Category[] categoryArray = CACHED_CATEGORIES;

         for(int i2 = 0; i2 < categoryArray.length; ++i2) {
            Category category = categoryArray[i2];
            int n7 = this.getCategoryX(category, i2);
            int n8 = this.getCategoryY(category) + 22 + 6;

            for(Module module : ModuleManager.INSTANCE.getModulesInCategory(category)) {
               if (this.matchesQuery(module)) {
                  n8 += 19;
                  if (module.isExpanded()) {
                     n8 += 19;
                     n8 += 19;

                     for(Setting<?> setting : module.getSettings()) {
                        if (d4 >= (double)(n7 + 4) && d4 <= (double)(n7 + 155 - 4) && d5 >= (double)n8 && d5 <= (double)(n8 + 17) && (setting.getValue() instanceof Float || setting.getValue() instanceof Double || setting.getValue() instanceof Integer)) {
                           this.updateNumericSetting(module, setting, d4, n7);
                        }

                        n8 += 19;
                        if (setting instanceof BlockSetSetting) {
                           BlockSetSetting blockSetting = (BlockSetSetting)setting;
                           if (this.expandedBlocksSetting == blockSetting) {
                              n8 += this.getBlockPickerExtraHeight(blockSetting);
                           }
                        }

                        if (setting instanceof EntityTypeSetSetting) {
                           EntityTypeSetSetting mobSetting = (EntityTypeSetSetting)setting;
                           if (this.expandedMobsSetting == mobSetting) {
                              n8 += this.getMobPickerExtraHeight(mobSetting);
                           }
                        }

                        if (setting.getValue() instanceof Color && this.expandedColorSetting == setting) {
                           n8 += 112;
                        }
                     }
                  }
               }
            }
         }

         return super.method_25403(click, d2, d3);
      }
   }

   public boolean method_25406(class_11909 click) {
      this.activeColorSetting = null;
      this.colorDragMode = ClickGUI.ColorDragMode.NONE;
      this.draggingCategory = null;
      this.draggingNumericSetting = null;
      this.draggingNumericModule = null;
      return super.method_25406(click);
   }

   public boolean method_25401(double d2, double d3, double d4, double d5) {
      this.uiScale = this.computeUiScale();
      d2 = this.toUiX(d2);
      d3 = this.toUiY(d3);
      double d6 = d5 != (double)0.0F ? d5 : d4;
      if (d6 == (double)0.0F) {
         return super.method_25401(d2, d3, d4, d5);
      } else {
         BlockPickerContext blockContext = this.getExpandedBlocksPickerContext();
         if (blockContext != null && this.pointInRect(d2, d3, blockContext.layout.panelX, blockContext.layout.panelY, blockContext.layout.panelWidth, blockContext.layout.panelHeight)) {
            int n2 = d6 > (double)0.0F ? -1 : 1;
            this.blockPickerScroll = this.clampBlockPickerScroll(this.getFilteredBlocks(blockContext.setting).size(), this.blockPickerScroll + n2);
            return true;
         } else {
            MobPickerContext mobContext = this.getExpandedMobsPickerContext();
            if (mobContext != null && this.pointInRect(d2, d3, mobContext.layout.panelX, mobContext.layout.panelY, mobContext.layout.panelWidth, mobContext.layout.panelHeight)) {
               int n3 = d6 > (double)0.0F ? -1 : 1;
               this.mobPickerScroll = this.clampMobPickerScroll(this.getFilteredMobs(mobContext.setting).size(), this.mobPickerScroll + n3);
               return true;
            } else {
               this.verticalScroll = this.clampVerticalScroll(this.verticalScroll + (int)Math.round(d6 * (double)24.0F));
               return true;
            }
         }
      }
   }

   public boolean method_25400(class_11905 charInput) {
      String string = this.sanitizeTextInput(charInput.method_74226());
      if (string.isEmpty()) {
         return super.method_25400(charInput);
      } else if (this.blockSearchActive && this.expandedBlocksSetting != null) {
         this.blockSearchQuery = this.blockSearchQuery + string;
         this.blockPickerScroll = 0;
         return true;
      } else if (this.mobSearchActive && this.expandedMobsSetting != null) {
         this.mobSearchQuery = this.mobSearchQuery + string;
         this.mobPickerScroll = 0;
         return true;
      } else if (this.searchActive && this.listeningString == null) {
         this.searchQuery = this.searchQuery + string;
         return true;
      } else if (this.stringListAddActive && this.expandedStringListSetting != null) {
         String var3 = this.stringListAddBuffer == null ? "" : this.stringListAddBuffer;
         this.stringListAddBuffer = var3 + string;
         return true;
      } else if (this.listeningString != null) {
         Setting var10000 = this.listeningString;
         String var10001 = this.listeningString.getValue();
         var10000.setValue(var10001 + string);
         return true;
      } else {
         return super.method_25400(charInput);
      }
   }

   public boolean method_25421() {
      return false;
   }

   public boolean method_25404(class_11908 keyInput) {
      if (this.blockSearchActive && this.expandedBlocksSetting != null && this.handleBlockSearchKeyInput(keyInput)) {
         return true;
      } else if (this.mobSearchActive && this.expandedMobsSetting != null && this.handleMobSearchKeyInput(keyInput)) {
         return true;
      } else if (this.searchActive) {
         if (this.handleSearchKeyInput(keyInput)) {
            this.searchActive = false;
            return true;
         } else if (keyInput.method_74228() == 259) {
            this.searchQuery = this.removeLastCodePoint(this.searchQuery);
            return true;
         } else if (keyInput.method_74243()) {
            String var10001 = this.searchQuery;
            this.searchQuery = var10001 + this.getClipboardText();
            return true;
         } else {
            return true;
         }
      } else if (this.listeningString != null && this.handleStringKeyInput(keyInput)) {
         return true;
      } else {
         return this.stringListAddActive && this.expandedStringListSetting != null && this.handleFriendsAddKeyInput(keyInput) ? true : super.method_25404(keyInput);
      }
   }

   private boolean handleFriendsAddKeyInput(class_11908 keyInput) {
      if (keyInput.method_74228() == 259) {
         this.stringListAddBuffer = this.removeLastCodePoint(this.stringListAddBuffer == null ? "" : this.stringListAddBuffer);
         return true;
      } else if (keyInput.method_74243()) {
         String var10001 = this.stringListAddBuffer == null ? "" : this.stringListAddBuffer;
         this.stringListAddBuffer = var10001 + this.getClipboardText();
         return true;
      } else if (keyInput.method_74231()) {
         this.stringListAddActive = false;
         this.stringListAddBuffer = "";
         return true;
      } else if (!keyInput.method_74230()) {
         return true;
      } else {
         if (this.expandedStringListSetting != null) {
            List<String> entries = this.parseStringList(this.expandedStringListSetting);
            String string = this.stringListAddBuffer == null ? "" : this.stringListAddBuffer.trim();
            if (!string.isEmpty()) {
               string = string.toLowerCase(Locale.ROOT);
               boolean bl = false;

               for(String entry : entries) {
                  if (entry.equalsIgnoreCase(string)) {
                     bl = true;
                     break;
                  }
               }

               if (!bl) {
                  entries.add(string);
                  this.setStringListFromLowerList(this.expandedStringListSetting, entries);
               }
            }
         }

         this.stringListAddBuffer = "";
         return true;
      }
   }

   private boolean matchesQuery(Module module) {
      return this.searchQuery.isBlank() ? true : module.getName().toUpperCase().toLowerCase().contains(this.searchQuery.trim().toLowerCase());
   }

   private String getBindLabel(Module module) {
      String display = this.getKeyDisplayName(module.getBind());
      return "None".equals(display) ? "" : display;
   }

   private String getKeyDisplayName(int n2) {
      return getKeyDisplayNameStatic(n2);
   }

   public static String getKeyDisplayNameStatic(int n2) {
      if (n2 == 0) {
         return "None";
      } else {
         String string = GLFW.glfwGetKeyName(n2, 0);
         if (string != null && !string.isBlank()) {
            return normalizeKeyName(string);
         } else {
            switch (n2) {
               case 32 -> {
                  return "Space";
               }
               case 256 -> {
                  return "Esc";
               }
               case 257 -> {
                  return "Enter";
               }
               case 258 -> {
                  return "Tab";
               }
               case 259 -> {
                  return "Backspace";
               }
               case 260 -> {
                  return "Insert";
               }
               case 261 -> {
                  return "Delete";
               }
               case 262 -> {
                  return "Right";
               }
               case 263 -> {
                  return "Left";
               }
               case 264 -> {
                  return "Down";
               }
               case 265 -> {
                  return "Up";
               }
               case 266 -> {
                  return "Page Up";
               }
               case 267 -> {
                  return "Page Down";
               }
               case 268 -> {
                  return "Home";
               }
               case 269 -> {
                  return "End";
               }
               case 280 -> {
                  return "Caps";
               }
               case 340 -> {
                  return "LShift";
               }
               case 341 -> {
                  return "LCtrl";
               }
               case 342 -> {
                  return "LAlt";
               }
               case 344 -> {
                  return "RShift";
               }
               case 345 -> {
                  return "RCtrl";
               }
               case 346 -> {
                  return "RAlt";
               }
               default -> {
                  return "Key " + n2;
               }
            }
         }
      }
   }

   private static String normalizeKeyName(String string) {
      if (string == null) {
         return "";
      } else if ((string = string.trim()).isEmpty()) {
         return "";
      } else {
         switch (string.toLowerCase()) {
            case "right shift":
               return "RShift";
            case "left shift":
               return "LShift";
            case "right control":
            case "right ctrl":
               return "RCtrl";
            case "left control":
            case "left ctrl":
               return "LCtrl";
            case "right alt":
               return "RAlt";
            case "left alt":
               return "LAlt";
            case "escape":
               return "Esc";
            case "caps lock":
               return "Caps";
            case "page up":
               return "Page Up";
            case "page down":
               return "Page Down";
            default:
               return string.length() == 1 ? string.toUpperCase() : string;
         }
      }
   }

   private void drawModeSetting(class_332 drawContext, ModeSetting modeSetting, int n2, int n3, int n4, float f2) {
      String label = modeSetting.getName();
      String value = (String)modeSetting.getValue();
      int n5 = this.fontWidth(value) + 12;
      n3 = n2 + n3 - 10 - n5;
      int n6 = n4 + 4;
      int var10001 = n3 - 4;
      n2 += 10;
      int n7 = Math.max(0, var10001 - n2);
      if (this.fontWidth(label) > n7) {
         String string = "...";

         for(int n8 = this.fontWidth(string); label.length() > 0 && this.fontWidth(label) + n8 > n7; label = label.substring(0, label.length() - 1)) {
         }

         label = label + string;
      }

      this.drawStyledText(drawContext, label, n2, n6, this.multiplyAlpha(-1511950, f2), false);
      Render2DUtility.drawRoundedRect(drawContext, (float)n3, (float)(n4 + 2), (float)n5, 12.0F, 5.0F, this.multiplyAlpha(-15195855, f2), false);
      Render2DUtility.drawOutline(drawContext, (float)n3, (float)(n4 + 2), (float)n5, 12.0F, 5.0F, 1.0F, this.multiplyAlpha(0, f2), false);
      this.drawStyledText(drawContext, value, n3 + 6, n6, this.multiplyAlpha(COLOR_ACCENT, f2), false);
   }

   private void drawStringListEditor(class_332 drawContext, Setting<String> setting, int n2, int n3, int n4, float f2) {
      List<String> list = this.parseStringList(setting);
      int n7 = Math.min(6, list.size());
      int n8 = this.getStringListEditorExtraHeight(setting);
      Render2DUtility.drawRoundedRect(drawContext, (float)n2, (float)n3, (float)n4, (float)n8, 5.0F, this.multiplyAlpha(0, f2), false);
      Render2DUtility.drawOutline(drawContext, (float)n2, (float)n3, (float)n4, (float)n8, 5.0F, 1.0F, this.multiplyAlpha(0, f2), false);

      for(int var16 = 0; var16 < n7; ++var16) {
         String string = (String)list.get(var16);
         this.drawStyledText(drawContext, string, n2 + 10, n3 + 4, this.multiplyAlpha(-1511950, f2), false);
         int n6 = n2 + n4 - 10 - 12;
         int n5 = n3 + 2;
         Render2DUtility.drawRoundedRect(drawContext, (float)n6, (float)n5, 12.0F, 12.0F, 4.0F, this.multiplyAlpha(-14011323, f2), false);
         Render2DUtility.drawOutline(drawContext, (float)n6, (float)n5, 12.0F, 12.0F, 4.0F, 1.0F, this.multiplyAlpha(0, f2), false);
         this.drawStyledText(drawContext, "x", n6 + 4, n3 + 4, this.multiplyAlpha(-1938838, f2), false);
         n3 += 19;
      }

      String var10000 = this.stringListAddBuffer == null ? "" : this.stringListAddBuffer;
      String string = "Add: " + var10000;
      if (this.stringListAddActive && this.expandedStringListSetting == setting) {
         string = string + "_";
      }

      int n6 = n2 + 10;
      this.drawInputTextClipped(drawContext, (float)n2, (float)n3, (float)n4, 17.0F, string, n6, n3 + 4, this.multiplyAlpha(-6642510, f2));
      n6 = n2 + n4 - 10 - 12;
      int n5 = n3 + 2;
      Render2DUtility.drawRoundedRect(drawContext, (float)n6, (float)n5, 12.0F, 12.0F, 4.0F, this.multiplyAlpha(-15195855, f2), false);
      Render2DUtility.drawOutline(drawContext, (float)n6, (float)n5, 12.0F, 12.0F, 4.0F, 1.0F, this.multiplyAlpha(0, f2), false);
      this.drawStyledText(drawContext, "+", n6 + 4, n3 + 4, this.multiplyAlpha(COLOR_ACCENT, f2), false);
   }

   private int getPanelHeight(Category category) {
      int n2 = 38;
      int n3 = 0;

      for(Module module : ModuleManager.INSTANCE.getModulesInCategory(category)) {
         if (this.matchesQuery(module)) {
            ++n3;
            n2 += 19;
            String var10000 = category.name();
            String string = var10000 + "/" + module.getName().toUpperCase();
            float f3 = (Float)this.animValues.getOrDefault(string + "/expand", module.isExpanded() ? 1.0F : 0.0F);
            if (f3 > 0.001F) {
               n2 += Math.round((float)this.getModuleExpandedHeight(module) * f3);
            }
         }
      }

      if (n3 == 0) {
         n2 += 19;
      }

      return n2;
   }

   private LayoutData buildBlockPickerLayout(float f2, float f3, float f4, BlockSetSetting blockSetting) {
      int n2 = this.getFilteredBlocks(blockSetting).size();
      n2 = Math.min(5, Math.max(1, n2));
      float f5 = f2 + 6.0F;
      float f6 = f4 + 6.0F;
      float f7 = f2 + f3 - 30.0F - 6.0F;
      float f8 = Math.max(24.0F, f7 - f5 - 4.0F);
      float f9 = f6 + 16.0F + 6.0F;
      float f10 = f3 - 12.0F;
      float f11 = (float)(n2 * 18);
      float f12 = 28.0F + f11 + 6.0F;
      return new LayoutData(f2, f4, f3, f12, f5, f6, f8, f7, f6, f5, f9, f10, f11);
   }

   private List<class_2248> getFilteredBlocks(BlockSetSetting blockSetting) {
      ArrayList<class_2248> arrayList = new ArrayList(blockSetting.filter(this.blockSearchQuery));
      Comparator var10001 = Comparator.comparing((block) -> !blockSetting.contains(block));
      Objects.requireNonNull(blockSetting);
      arrayList.sort(var10001.thenComparing(blockSetting::getDisplayName, String.CASE_INSENSITIVE_ORDER));
      return arrayList;
   }

   private String buildBlocksPreviewText(BlockSetSetting blockSetting) {
      class_2248 block = (class_2248)blockSetting.getSelectedBlocks().stream().findFirst().orElse((Object)null);
      if (block == null) {
         return "Choose";
      } else {
         String preview = blockSetting.getDisplayName(block);
         int n2 = blockSetting.size() - 1;
         return n2 > 0 ? preview + " +" + n2 : preview;
      }
   }

   private class_1799 getPreviewBlockStack(BlockSetSetting setting) {
      class_2248 block = (class_2248)setting.getSelectedBlocks().stream().findFirst().orElse((Object)null);
      if (block == null) {
         return class_1799.field_8037;
      } else {
         class_1799 stack = new class_1799(block);
         return stack.method_7960() ? class_1799.field_8037 : stack;
      }
   }

   private String trimWithEllipsis(String string, int n2) {
      if (string != null && !string.isEmpty() && n2 > 0) {
         if (this.fontWidth(string) <= n2) {
            return string;
         } else {
            String string2 = "...";
            int n3 = this.fontWidth(string2);
            if (n3 >= n2) {
               return this.fontTrimToWidth(string, n2);
            } else {
               String var10000 = this.fontTrimToWidth(string, n2 - n3);
               return var10000 + string2;
            }
         }
      } else {
         return "";
      }
   }

   private String formatStringSettingValue(Module module, Setting<?> setting, String string) {
      if (string != null && !string.isEmpty()) {
         return this.isCoordSnapperWebhookSetting(module, setting) ? this.abbreviateSensitiveSuffix(string, 10) : string;
      } else {
         return "";
      }
   }

   private boolean isCoordSnapperWebhookSetting(Module module, Setting<?> setting) {
      return module != null && setting != null && "CoordSnapper".equalsIgnoreCase(module.getName().toUpperCase()) && setting.matchesName("Webhook");
   }

   private String abbreviateSensitiveSuffix(String string, int n2) {
      if ((string = string == null ? "" : string.trim()).isEmpty()) {
         return "";
      } else {
         int n3 = Math.max(string.lastIndexOf(47), string.lastIndexOf(92));
         String var10000 = n3 >= 0 && n3 < string.length() - 1 ? string.substring(n3 + 1) : string;
         string = var10000;
         if (var10000.length() <= n2) {
            return "..." + string;
         } else {
            var10000 = string.substring(string.length() - n2);
            return "..." + var10000;
         }
      }
   }

   private void drawScaledText(class_332 drawContext, String string, float f2, float f3, float f4, int n2) {
      if (string != null && !string.isEmpty()) {
         Matrix3x2fStack matrix3x2fStack = drawContext.method_51448();
         matrix3x2fStack.pushMatrix();
         matrix3x2fStack.translate(f2, f3);
         matrix3x2fStack.scale(f4, f4);
         this.drawStyledText(drawContext, string, 0, 0, n2, false);
         matrix3x2fStack.popMatrix();
      }
   }

   private void drawInputTextClipped(class_332 drawContext, float f2, float f3, float f4, float f5, String string, int n2, int n3, int n4) {
      if (string == null) {
         string = "";
      }

      int n5;
      String string2 = (n5 = (int)Math.max(0.0F, f4) - (n2 - (int)f2) - 4) > 0 ? this.fontTrimToWidth(string, n5) : string;
      this.drawStyledText(drawContext, string2, n2, n3, n4, false);
   }

   private int getBlockPickerExtraHeight(BlockSetSetting blockSetting) {
      return Math.round(this.buildBlockPickerLayout(0.0F, 147.0F, 0.0F, blockSetting).panelHeight);
   }

   private int clampBlockPickerScroll(int n2, int n3) {
      n2 = Math.max(0, n2 - 5);
      return Math.max(0, Math.min(n2, n3));
   }

   private LayoutData buildMobPickerLayout(float f2, float f3, float f4, EntityTypeSetSetting mobSetting) {
      int n2 = this.getFilteredMobs(mobSetting).size();
      n2 = Math.min(5, Math.max(1, n2));
      float f5 = f2 + 6.0F;
      float f6 = f4 + 6.0F;
      float f7 = f2 + f3 - 30.0F - 6.0F;
      float f8 = Math.max(24.0F, f7 - f5 - 4.0F);
      float f9 = f6 + 16.0F + 6.0F;
      float f10 = f3 - 12.0F;
      float f11 = (float)(n2 * 18);
      float f12 = 28.0F + f11 + 6.0F;
      return new LayoutData(f2, f4, f3, f12, f5, f6, f8, f7, f6, f5, f9, f10, f11);
   }

   private List<class_1299<?>> getFilteredMobs(EntityTypeSetSetting mobSetting) {
      ArrayList<class_1299<?>> arrayList = new ArrayList(mobSetting.filter(this.mobSearchQuery));
      Comparator var10001 = Comparator.comparing((key) -> !mobSetting.contains(key));
      Objects.requireNonNull(mobSetting);
      arrayList.sort(var10001.thenComparing(mobSetting::getDisplayName, String.CASE_INSENSITIVE_ORDER));
      return arrayList;
   }

   private int getMobPickerExtraHeight(EntityTypeSetSetting mobSetting) {
      return Math.round(this.buildMobPickerLayout(0.0F, 147.0F, 0.0F, mobSetting).panelHeight);
   }

   private int clampMobPickerScroll(int n2, int n3) {
      n2 = Math.max(0, n2 - 5);
      return Math.max(0, Math.min(n2, n3));
   }

   private String buildMobsPreviewText(EntityTypeSetSetting mobSetting) {
      class_1299<?> type = (class_1299)mobSetting.getSelectedMobs().stream().findFirst().orElse((Object)null);
      if (type == null) {
         return "Choose";
      } else {
         String preview = mobSetting.getDisplayName(type);
         int n2 = mobSetting.size() - 1;
         return n2 > 0 ? preview + " +" + n2 : preview;
      }
   }

   private class_1799 getPreviewMobStack(EntityTypeSetSetting setting) {
      class_1299<?> type = (class_1299)setting.getSelectedMobs().stream().findFirst().orElse((Object)null);
      return type == null ? class_1799.field_8037 : this.getMobStack(type);
   }

   private class_1799 getMobStack(class_1299<?> entityType) {
      try {
         class_1792 item = class_1826.method_8019(entityType);
         if (item != null) {
            return new class_1799(item);
         }
      } catch (Throwable var3) {
      }

      return new class_1799(class_1802.field_8803);
   }

   private void drawMobsSettingSummary(class_332 drawContext, EntityTypeSetSetting mobSetting, float f2, float f3, float f4, int n2, float f5) {
      String string = this.expandedMobsSetting == mobSetting ? "v" : ">";
      int n3 = this.fontWidth(string);
      int n4 = Math.round(f2 + f3 - 6.0F - (float)n3);
      n3 = Math.max(30, n4 - (Math.round(f2) + 10 + this.fontWidth(mobSetting.getName()) + 14));
      int n5 = this.multiplyAlpha(this.expandedMobsSetting != mobSetting && mobSetting.size() <= 0 ? -6642510 : -1511950, f5);
      String string2 = mobSetting.size() == 0 ? "Choose" : this.buildMobsPreviewText(mobSetting);
      string2 = this.trimWithEllipsis(string2, Math.round((float)(n3 - 18) / 0.9F));
      n3 = Math.max(34, Math.min(n3, this.fontWidth(string2) + 22));
      int n6 = n4 - n3 - 6;
      int n7 = this.multiplyAlpha(mobSetting.size() > 0 ? COLOR_ACCENT_DIM : -15195855, f5);
      class_1799 previewStack = this.getPreviewMobStack(mobSetting);
      this.drawStyledText(drawContext, mobSetting.getName(), Math.round(f2) + 10, Math.round(f4) + 4, n5, false);
      Render2DUtility.drawRoundedRect(drawContext, (float)n6, f4 + 2.0F, (float)n3, 12.0F, 5.0F, n7, false);
      Render2DUtility.drawOutline(drawContext, (float)n6, f4 + 2.0F, (float)n3, 12.0F, 5.0F, 1.0F, this.multiplyAlpha(0, f5), false);
      if (!previewStack.method_7960()) {
         drawContext.method_51427(previewStack, n6 + 2, Math.round(f4) + 1);
      }

      int n8 = n6 + (previewStack.method_7960() ? 6 : 16);
      this.drawScaledText(drawContext, string2, (float)n8, f4 + 4.0F, 0.9F, this.multiplyAlpha(-1511950, f5));
      this.drawStyledText(drawContext, string, n4, Math.round(f4) + 4, this.multiplyAlpha(-6642510, f5), false);
   }

   private void drawMobsPicker(class_332 drawContext, EntityTypeSetSetting mobSetting, float f2, float f3, float f4, int n2, int n3) {
      LayoutData b2 = this.buildMobPickerLayout(f2, f3, f4, mobSetting);
      List<class_1299<?>> list = this.getFilteredMobs(mobSetting);
      this.mobPickerScroll = this.clampMobPickerScroll(list.size(), this.mobPickerScroll);
      Render2DUtility.drawRoundedRect(drawContext, b2.panelX, b2.panelY, b2.panelWidth, b2.panelHeight, 6.0F, -15195855, false);
      Render2DUtility.drawOutline((class_332)drawContext, b2.panelX, b2.panelY, b2.panelWidth, b2.panelHeight, 6.0F, 1.0F, 0, false);
      int n6 = this.mobSearchActive && this.expandedMobsSetting == mobSetting ? COLOR_ACCENT : -14274495;
      Render2DUtility.drawRoundedRect(drawContext, b2.searchX, b2.searchY, b2.searchWidth, b2.searchHeight, 5.0F, COLOR_PANEL_BG, false);
      Render2DUtility.drawOutline(drawContext, b2.searchX, b2.searchY, b2.searchWidth, b2.searchHeight, 5.0F, 1.0F, n6, false);
      Render2DUtility.drawRoundedRect((class_332)drawContext, b2.clearX, b2.clearY, b2.clearWidth, b2.clearHeight, 5.0F, 0, false);
      Render2DUtility.drawOutline((class_332)drawContext, b2.clearX, b2.clearY, b2.clearWidth, b2.clearHeight, 5.0F, 1.0F, 0, false);
      Object object = this.mobSearchQuery.isEmpty() ? "Search mobs..." : this.mobSearchQuery;
      if (this.mobSearchActive && this.expandedMobsSetting == mobSetting && System.currentTimeMillis() / 500L % 2L == 0L) {
         object = (String)object + "_";
      }

      int n7 = this.mobSearchQuery.isEmpty() && !this.mobSearchActive ? -6642510 : -1511950;
      this.drawInputTextClipped(drawContext, b2.searchX, b2.searchY, Math.max(0.0F, b2.searchWidth), Math.max(0.0F, b2.searchHeight), (String)object, Math.round(b2.searchX) + 6, Math.round(b2.searchY) + 4, n7);
      this.drawStyledText(drawContext, "Clear", Math.round(b2.clearX) + 4, Math.round(b2.clearY) + 4, -6642510, false);
      if (list.isEmpty()) {
         Render2DUtility.drawRoundedRect((class_332)drawContext, b2.listX, b2.listY, b2.listWidth, 16.0F, 5.0F, 0, false);
         Render2DUtility.drawOutline((class_332)drawContext, b2.listX, b2.listY, b2.listWidth, 16.0F, 5.0F, 1.0F, 0, false);
         this.drawStyledText(drawContext, "No mobs found", Math.round(b2.listX) + 6, Math.round(b2.listY) + 4, -6642510, false);
      } else {
         int n8 = Math.min(5, list.size());
         n7 = list.size() > n8;
         float f6 = b2.listWidth;

         int n4;
         for(int n5 = 0; n5 < n8 && (n4 = this.mobPickerScroll + n5) < list.size(); ++n5) {
            Object object3 = list.get(n4);
            float f5 = b2.listY + (float)(n5 * 18);
            int n9 = (float)n2 >= b2.listX && (float)n2 <= b2.listX + b2.listWidth && (float)n3 >= f5 && (float)n3 <= f5 + 18.0F - 2.0F ? 1 : 0;
            boolean bl = mobSetting.contains((class_1299)object3);
            n4 = bl ? 857419306 : (n9 != 0 ? 872415231 : 0);
            n9 = bl ? COLOR_ACCENT : -1511950;
            Render2DUtility.drawRoundedRect(drawContext, b2.listX, f5, f6, 16.0F, 5.0F, n4, false);
            Render2DUtility.drawOutline((class_332)drawContext, b2.listX, f5, f6, 16.0F, 5.0F, 1.0F, 0, false);
            class_1799 previewStack = this.getMobStack((class_1299)object3);
            int n10 = Math.round(b2.listX) + 5;
            if (!previewStack.method_7960()) {
               drawContext.method_51427(previewStack, Math.round(b2.listX) + 2, Math.round(f5) + 1);
               n10 += 16;
            }

            float f7 = b2.listX + f6 - 10.0F;
            int n11 = Math.max(20, Math.round(f7) - n10 - 4);
            Object f8 = this.trimWithEllipsis(mobSetting.getDisplayName((class_1299)object3), Math.round((float)n11 / 0.9F));
            this.drawScaledText(drawContext, f8, (float)n10, f5 + 4.0F, 0.9F, n9);
            int n12 = bl ? COLOR_ACCENT : -14274495;
            Render2DUtility.drawRoundedRect(drawContext, f7, f5 + 5.0F, 6.0F, 6.0F, 2.5F, bl ? COLOR_ACCENT : -15195855, false);
            Render2DUtility.drawOutline(drawContext, f7, f5 + 5.0F, 6.0F, 6.0F, 2.5F, 1.0F, n12, false);
         }

         if (n7) {
            int var29 = Math.max(1, list.size() - n8);
            float f8 = b2.listX + b2.listWidth - 4.0F;
            float f9 = b2.listY + 1.0F;
            float f5 = b2.listContentHeight - 2.0F;
            float f10 = Math.max(12.0F, f5 * ((float)n8 / (float)list.size()));
            float f11 = (f5 - f10) * ((float)this.mobPickerScroll / (float)var29);
            Render2DUtility.drawRoundedRect(drawContext, f8, f9, 4.0F, f5, 2.0F, COLOR_PANEL_BG, false);
            Render2DUtility.drawRoundedRect(drawContext, f8, f9 + f11, 4.0F, f10, 2.0F, COLOR_ACCENT_DIM, false);
         }

      }
   }

   private ColorPickerLayout buildColorPickerLayout(float f2, float f3, float f4, int n2) {
      f3 = f4 + (float)n2 + 6.0F;
      float var5;
      f4 = (var5 = f2 + 4.0F) + 80.0F + 6.0F;
      return new ColorPickerLayout(var5, f3, f4);
   }

   private boolean updateActiveColorDrag(double d2, double d3) {
      int n2 = this.getContentTop() + this.verticalScroll;
      Category[] categoryArray = CACHED_CATEGORIES;

      for(int i2 = 0; i2 < categoryArray.length; ++i2) {
         Category category = categoryArray[i2];
         int n3 = this.getCategoryX(category, i2);
         int n4 = n2 + 22 + 6;

         for(Module module : ModuleManager.INSTANCE.getModulesInCategory(category)) {
            if (this.matchesQuery(module)) {
               n4 += 19;
               if (module.isExpanded()) {
                  n4 += 19;
                  n4 += 19;

                  for(Setting<?> setting : module.getSettings()) {
                     if (setting == this.activeColorSetting && setting.getValue() instanceof Color) {
                        ColorPickerLayout colorLayout = this.buildColorPickerLayout((float)(n3 + 4), 147.0F, (float)n4, 17);
                        if (this.colorDragMode == ClickGUI.ColorDragMode.FIELD) {
                           this.updateColorFromField(setting, colorLayout, d2, d3);
                        } else if (this.colorDragMode == ClickGUI.ColorDragMode.ALPHA) {
                           this.updateColorFromAlpha(setting, colorLayout, d3);
                        }

                        return true;
                     }

                     n4 += 19;
                     if (setting instanceof BlockSetSetting) {
                        BlockSetSetting blockSetting = (BlockSetSetting)setting;
                        if (this.expandedBlocksSetting == blockSetting) {
                           n4 += this.getBlockPickerExtraHeight(blockSetting);
                        }
                     }

                     if (setting instanceof EntityTypeSetSetting) {
                        EntityTypeSetSetting mobSetting = (EntityTypeSetSetting)setting;
                        if (this.expandedMobsSetting == mobSetting) {
                           n4 += this.getMobPickerExtraHeight(mobSetting);
                        }
                     }

                     if (setting.getValue() instanceof Color && this.expandedColorSetting == setting) {
                        n4 += 112;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private MobPickerContext getExpandedMobsPickerContext() {
      if (this.expandedMobsSetting == null) {
         return null;
      } else {
         int n2 = this.getContentTop() + this.verticalScroll;
         Category[] categoryArray = CACHED_CATEGORIES;

         for(int i2 = 0; i2 < categoryArray.length; ++i2) {
            Category category = categoryArray[i2];
            int n3 = this.getCategoryX(category, i2);
            int n4 = n2 + 22 + 6;

            for(Module module : ModuleManager.INSTANCE.getModulesInCategory(category)) {
               if (this.matchesQuery(module)) {
                  n4 += 19;
                  if (module.isExpanded()) {
                     n4 += 19;
                     n4 += 19;

                     for(Setting<?> setting : module.getSettings()) {
                        if (setting == this.expandedMobsSetting) {
                           return new MobPickerContext(this.expandedMobsSetting, this.buildMobPickerLayout((float)(n3 + 4), 147.0F, (float)(n4 + 19), this.expandedMobsSetting));
                        }

                        n4 += 19;
                        if (setting instanceof BlockSetSetting) {
                           BlockSetSetting blockSetting = (BlockSetSetting)setting;
                           if (this.expandedBlocksSetting == blockSetting) {
                              n4 += this.getBlockPickerExtraHeight(blockSetting);
                           }
                        }

                        if (setting instanceof EntityTypeSetSetting) {
                           EntityTypeSetSetting mobSetting = (EntityTypeSetSetting)setting;
                           if (this.expandedMobsSetting == mobSetting) {
                              n4 += this.getMobPickerExtraHeight(mobSetting);
                           }
                        }

                        if (setting.getValue() instanceof Color && this.expandedColorSetting == setting) {
                           n4 += 112;
                        }
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   private BlockPickerContext getExpandedBlocksPickerContext() {
      if (this.expandedBlocksSetting == null) {
         return null;
      } else {
         int n2 = this.getContentTop() + this.verticalScroll;
         Category[] categoryArray = CACHED_CATEGORIES;

         for(int i2 = 0; i2 < categoryArray.length; ++i2) {
            Category category = categoryArray[i2];
            int n3 = this.getCategoryX(category, i2);
            int n4 = n2 + 22 + 6;

            for(Module module : ModuleManager.INSTANCE.getModulesInCategory(category)) {
               if (this.matchesQuery(module)) {
                  n4 += 19;
                  if (module.isExpanded()) {
                     n4 += 19;
                     n4 += 19;

                     for(Setting<?> setting : module.getSettings()) {
                        if (setting == this.expandedBlocksSetting) {
                           return new BlockPickerContext(this.expandedBlocksSetting, this.buildBlockPickerLayout((float)(n3 + 4), 147.0F, (float)(n4 + 19), this.expandedBlocksSetting));
                        }

                        n4 += 19;
                        if (setting instanceof BlockSetSetting) {
                           BlockSetSetting blockSetting = (BlockSetSetting)setting;
                           if (this.expandedBlocksSetting == blockSetting) {
                              n4 += this.getBlockPickerExtraHeight(blockSetting);
                           }
                        }

                        if (setting instanceof EntityTypeSetSetting) {
                           EntityTypeSetSetting mobSetting = (EntityTypeSetSetting)setting;
                           if (this.expandedMobsSetting == mobSetting) {
                              n4 += this.getMobPickerExtraHeight(mobSetting);
                           }
                        }

                        if (setting.getValue() instanceof Color && this.expandedColorSetting == setting) {
                           n4 += 112;
                        }
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   private boolean handleSearchKeyInput(class_11908 keyInput) {
      return keyInput.method_74231() || keyInput.method_74230();
   }

   private boolean handleBlockSearchKeyInput(class_11908 keyInput) {
      if (keyInput.method_74228() == 259) {
         this.blockSearchQuery = this.removeLastCodePoint(this.blockSearchQuery);
         this.blockPickerScroll = 0;
         return true;
      } else if (keyInput.method_74243()) {
         String var10001 = this.blockSearchQuery;
         this.blockSearchQuery = var10001 + this.getClipboardText();
         this.blockPickerScroll = 0;
         return true;
      } else if (!keyInput.method_74231() && !keyInput.method_74230()) {
         return true;
      } else {
         this.blockSearchActive = false;
         return true;
      }
   }

   private boolean handleMobSearchKeyInput(class_11908 keyInput) {
      if (keyInput.method_74228() == 259) {
         this.mobSearchQuery = this.removeLastCodePoint(this.mobSearchQuery);
         this.mobPickerScroll = 0;
         return true;
      } else if (keyInput.method_74243()) {
         String var10001 = this.mobSearchQuery;
         this.mobSearchQuery = var10001 + this.getClipboardText();
         this.mobPickerScroll = 0;
         return true;
      } else if (!keyInput.method_74231() && !keyInput.method_74230()) {
         return true;
      } else {
         this.mobSearchActive = false;
         return true;
      }
   }

   private boolean handleStringKeyInput(class_11908 keyInput) {
      if (keyInput.method_74228() == 259) {
         this.listeningString.setValue(this.removeLastCodePoint(this.listeningString.getValue()));
         return true;
      } else if (keyInput.method_74243()) {
         Setting var10000 = this.listeningString;
         String var10001 = this.listeningString.getValue();
         var10000.setValue(var10001 + this.getClipboardText());
         return true;
      } else if (!keyInput.method_74231() && !keyInput.method_74230()) {
         return true;
      } else {
         this.listeningString = null;
         return true;
      }
   }

   private int getContentTop() {
      return 40;
   }

   private int getTallestPanelHeight() {
      int n2 = 0;

      for(Category category : CACHED_CATEGORIES) {
         n2 = Math.max(n2, this.getPanelHeight(category));
      }

      return n2;
   }

   private int clampVerticalScroll(int n2) {
      int n3 = Math.max(0, this.uiHeight() - this.getContentTop() - 16);
      return Math.max(Math.min(0, n3 - this.getTallestPanelHeight()), Math.min(0, n2));
   }

   private String getClipboardText() {
      return this.sanitizeTextInput(class_310.method_1551().field_1774.method_1460());
   }

   private String sanitizeTextInput(String string) {
      if (string != null && !string.isEmpty()) {
         StringBuilder stringBuilder = new StringBuilder(string.length());
         IntStream var10000 = string.codePoints().filter((n2) -> !Character.isISOControl(n2));
         Objects.requireNonNull(stringBuilder);
         var10000.forEach(stringBuilder::appendCodePoint);
         return stringBuilder.toString();
      } else {
         return "";
      }
   }

   private String removeLastCodePoint(String string) {
      if (string != null && !string.isEmpty()) {
         int n2 = string.offsetByCodePoints(string.length(), -1);
         return string.substring(0, n2);
      } else {
         return "";
      }
   }

   private void updateColorFromField(Setting<Color> setting, ColorPickerLayout layout, double d3, double d4) {
      Color color = setting.getValue();
      float f2 = this.getHue(color);
      float f3 = this.clamp01((float)((d3 - (double)layout.fieldX) / (double)layout.fieldWidth));
      float f4 = 1.0F - this.clamp01((float)((d4 - (double)layout.fieldY) / (double)layout.fieldHeight));
      int n2 = Color.HSBtoRGB(f2, f3, f4);
      int n3 = color.getAlpha();
      setting.setValue(new Color(n2 >> 16 & 255, n2 >> 8 & 255, n2 & 255, n3));
   }

   private void updateColorFromAlpha(Setting<Color> setting, ColorPickerLayout layout, double d3) {
      float f2 = this.clamp01((float)((d3 - (double)layout.fieldY) / (double)layout.fieldHeight));
      Color color = setting.getValue();
      float f3 = this.getSaturation(color);
      float f4 = this.getBrightness(color);
      int n2 = Color.HSBtoRGB(f2, f3, f4);
      int n3 = color.getAlpha();
      setting.setValue(new Color(n2 >> 16 & 255, n2 >> 8 & 255, n2 & 255, n3));
   }

   private boolean pointInRect(double d2, double d3, float f2, float f3, float f4, float f5) {
      return d2 >= (double)f2 && d2 <= (double)(f2 + f4) && d3 >= (double)f3 && d3 <= (double)(f3 + f5);
   }

   private boolean allowDecimalForModule(Module module) {
      if (module == null) {
         return false;
      } else {
         String name = module.getName().toUpperCase() == null ? "" : module.getName().toUpperCase().toLowerCase().replace(" ", "");
         return name.equals("swingspeed") || name.equals("freelook") || name.equals("fastplace") || name.equals("playeresp") || name.equals("storageesp") || name.equals("freecam") || name.equals("holeesp") || name.equals("jumpcircles") || name.equals("autototem") || name.equals("autoinvtotem") || name.equals("hitbox") || name.equals("anchormacro") || name.equals("autocrystal") || name.equals("doubleanchor") || name.equals("triggerbot") || name.equals("shieldbreaker") || name.equals("spotifyhud") || name.equals("vexon+") || name.equals("hud") || name.equals("spawnernotifier");
      }
   }

   private void updateNumericSetting(Module module, Setting<?> setting, double d2, int n2) {
      double d3 = (d2 - (double)(n2 + 10)) / (double)135.0F;
      double d4 = Math.max((double)0.0F, Math.min((double)1.0F, d3));
      boolean bl = this.allowDecimalForModule(module);
      if (setting.getValue() instanceof Float && setting.getMin() instanceof Float && setting.getMax() instanceof Float) {
         float f2 = (Float)setting.getMin();
         float f3 = (Float)setting.getMax();
         float f4 = (float)((double)f2 + (double)(f3 - f2) * d4);
         if (!bl) {
            f4 = (float)Math.round(f4);
         }

         setting.setValue(f4);
      } else if (setting.getValue() instanceof Integer && setting.getMin() instanceof Integer && setting.getMax() instanceof Integer) {
         int n3 = (Integer)setting.getMin();
         int n4 = (Integer)setting.getMax();
         int n5 = (int)Math.round((double)n3 + (double)(n4 - n3) * d4);
         setting.setValue(Math.max(n3, Math.min(n4, n5)));
      } else {
         if (setting.getValue() instanceof Double && setting.getMin() instanceof Double && setting.getMax() instanceof Double) {
            double d5 = (Double)setting.getMin();
            double d6 = (Double)setting.getMax();
            double d7 = d5 + (d6 - d5) * d4;
            if (!bl) {
               d7 = (double)Math.round(d7);
            }

            setting.setValue(d7);
         }

      }
   }

   private float clamp01(float f2) {
      return Math.max(0.0F, Math.min(1.0F, f2));
   }

   private int withAlpha(int n2, float f2) {
      int n3 = Math.max(0, Math.min(255, Math.round(f2 * 255.0F)));
      return n2 & 16777215 | n3 << 24;
   }

   private int multiplyAlpha(int n2, float f2) {
      int n3 = n2 >> 24 & 255;
      int n4 = Math.max(0, Math.min(255, Math.round((float)n3 * f2)));
      return n2 & 16777215 | n4 << 24;
   }

   private int multiplyAlpha(Color color, float f2) {
      return Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * f2))) << 24 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
   }

   private int lerpColor(int n2, int n3, float f2) {
      f2 = this.clamp01(f2);
      int n4 = n2 >> 24 & 255;
      int n5 = n2 >> 16 & 255;
      int n6 = n2 >> 8 & 255;
      n2 &= 255;
      int n7 = n3 >> 24 & 255;
      int n8 = n3 >> 16 & 255;
      int n9 = n3 >> 8 & 255;
      n4 = (int)((float)n4 + (float)(n7 - n4) * f2);
      n5 = (int)((float)n5 + (float)(n8 - n5) * f2);
      n6 = (int)((float)n6 + (float)(n9 - n6) * f2);
      int var12;
      n2 = (int)((float)n2 + (float)((var12 = n3 & 255) - n2) * f2);
      return n4 << 24 | n5 << 16 | n6 << 8 | n2;
   }

   private float easeOutCubic(float f2) {
      f2 = this.clamp01(f2);
      return 1.0F - (float)Math.pow((double)(1.0F - f2), (double)3.0F);
   }

   public void method_25420(class_332 drawContext, int n2, int n3, float f2) {
   }

   private static enum ColorDragMode {
      NONE,
      FIELD,
      ALPHA;

      // $FF: synthetic method
      private static ColorDragMode[] $values() {
         return new ColorDragMode[]{NONE, FIELD, ALPHA};
      }
   }

   static final class LayoutData {
      final float panelX;
      final float panelY;
      final float panelWidth;
      final float panelHeight;
      final float searchX;
      final float searchY;
      final float searchWidth;
      final float searchHeight;
      final float clearX;
      final float clearY;
      final float clearWidth;
      final float clearHeight;
      final float listX;
      final float listY;
      final float listWidth;
      final float listContentHeight;

      LayoutData(float panelX, float panelY, float panelWidth, float panelHeight, float searchX, float searchY, float searchWidth, float clearX, float clearY, float listX, float listYPos, float listWidth, float listContentHeight) {
         this.panelX = panelX;
         this.panelY = panelY;
         this.panelWidth = panelWidth;
         this.panelHeight = panelHeight;
         this.searchX = searchX;
         this.searchY = searchY;
         this.searchWidth = searchWidth;
         this.searchHeight = 16.0F;
         this.clearX = clearX;
         this.clearY = clearY;
         this.clearWidth = 30.0F;
         this.clearHeight = 16.0F;
         this.listX = listX;
         this.listY = listYPos;
         this.listWidth = listWidth;
         this.listContentHeight = listContentHeight;
      }
   }

   static final class ColorPickerLayout {
      final float fieldX;
      final float fieldY;
      final float fieldWidth;
      final float fieldHeight;
      final float hueX;
      final float alphaWidth;

      ColorPickerLayout(float fieldX, float fieldY, float hueX) {
         this.fieldX = fieldX;
         this.fieldY = fieldY;
         this.fieldWidth = 80.0F;
         this.fieldHeight = 80.0F;
         this.hueX = hueX;
         this.alphaWidth = 24.0F;
      }
   }

   static final class BlockPickerContext {
      final BlockSetSetting setting;
      final LayoutData layout;

      BlockPickerContext(BlockSetSetting setting, LayoutData layout) {
         this.setting = setting;
         this.layout = layout;
      }
   }

   static final class MobPickerContext {
      final EntityTypeSetSetting setting;
      final LayoutData layout;

      MobPickerContext(EntityTypeSetSetting setting, LayoutData layout) {
         this.setting = setting;
         this.layout = layout;
      }
   }
}
