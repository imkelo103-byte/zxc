package com.vexon.module.client;

import com.vexon.gui.ClickGUI;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.ModuleManager;
import com.vexon.module.render.AdminList;
import com.vexon.module.render.SUSFinder;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.CustomFontRenderer;
import com.vexon.util.render.Render2DUtility;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1296;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1923;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_7923;

public final class HUD extends Module {
   public static HUD INSTANCE;
   private final Setting<Boolean> showVexonmark = new Setting<Boolean>("Vexonmark", true);
   private final Setting<Boolean> showModuleList = new Setting<Boolean>("Module List", true);
   private final Setting<Boolean> showCoordinates = new Setting<Boolean>("Coordinates", true);
   private final Setting<Boolean> showInfo = new Setting<Boolean>("Info", true);
   private final Setting<Boolean> showPotionEffects = new Setting<Boolean>("Potion Effects", true);
   private final Setting<Boolean> showArmor = new Setting<Boolean>("Armor", true);
   private final Setting<Boolean> showKeybinds = new Setting<Boolean>("Keybinds", true);
   private final Setting<Boolean> showNotifications = new Setting<Boolean>("Notifications", true);
   private final Setting<Boolean> showRadar = new Setting<Boolean>("Radar", true);
   private final Setting<Integer> radarSize = new Setting<Integer>("Radar Size", 110, 60, 200);
   private final Setting<Integer> radarRange = new Setting<Integer>("Radar Range", 64, 16, 128);
   private final Setting<Boolean> radarPlayers = new Setting<Boolean>("Radar Players", true);
   private final Setting<Boolean> radarHostile = new Setting<Boolean>("Radar Hostile", false);
   private final Setting<Boolean> radarPassive = new Setting<Boolean>("Radar Passive", false);
   private final Setting<Boolean> radarRotate = new Setting<Boolean>("Radar Rotate", true);
   private final Setting<Float> hudScale = new Setting<Float>("HUD Scale", 1.0F, 0.5F, 3.0F);
   private static final EnumMap<HudElement, int[]> elementPositions = new EnumMap(HudElement.class);

   public HUD() {
      super("Hud", Category.CLIENT);
      INSTANCE = this;
      this.addSetting(this.showVexonmark);
      this.addSetting(this.showCoordinates);
      this.addSetting(this.showInfo);
      this.addSetting(this.showModuleList);
      this.addSetting(this.showPotionEffects);
      this.addSetting(this.showArmor);
      this.addSetting(this.showKeybinds);
      this.addSetting(this.showNotifications);
      this.addSetting(this.showRadar);
      this.addSetting(this.radarSize);
      this.addSetting(this.radarRange);
      this.addSetting(this.radarPlayers);
      this.addSetting(this.radarHostile);
      this.addSetting(this.radarPassive);
      this.addSetting(this.radarRotate);
      this.addSetting(this.hudScale);
   }

   public static int[] getElementPos(HudElement element) {
      return (int[])elementPositions.computeIfAbsent(element, (key) -> {
         class_310 client = class_310.method_1551();
         int screenWidth = client != null ? client.method_22683().method_4486() : 800;
         int screenHeight = client != null ? client.method_22683().method_4502() : 480;
         int[] var10000;
         switch (key.ordinal()) {
            case 0 -> var10000 = new int[]{screenWidth / 2 - getElementW(HUD.HudElement.WATERMARK) / 2, 8};
            case 1 -> var10000 = new int[]{10, INSTANCE != null ? (Integer)INSTANCE.radarSize.getValue() + 15 : 125};
            case 2 -> var10000 = new int[]{screenWidth - 10, screenHeight / 2 + 30};
            case 3 -> var10000 = new int[]{screenWidth - 8, 8};
            case 4 -> var10000 = new int[]{8, 66};
            case 5 -> var10000 = new int[]{screenWidth - 90, screenHeight / 2 - 40};
            case 6 -> var10000 = new int[]{screenWidth - 130, screenHeight - 150};
            case 7 -> var10000 = new int[]{screenWidth - 270, screenHeight - 76};
            case 8 -> var10000 = new int[]{10, 10};
            case 9 -> var10000 = new int[]{10, 160};
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      });
   }

   public static void setElementPos(HudElement element, int x, int y) {
      elementPositions.put(element, new int[]{x, y});
      ModuleManager.INSTANCE.onSettingChanged();
   }

   public static int getElementW(HudElement element) {
      class_310 client = class_310.method_1551();
      if (client == null) {
         return 100;
      } else {
         int var10000;
         switch (element.ordinal()) {
            case 0 -> var10000 = CustomFontRenderer.INSTANCE.getWidth("VEXON - CLIENT") + 30;
            case 1 -> var10000 = CustomFontRenderer.INSTANCE.getWidth("XYZ: -00000.0 / -256.0 / -00000.0") + 14;
            case 2 -> var10000 = CustomFontRenderer.INSTANCE.getWidth("999 FPS | 999ms | 23:59:59") + 14;
            case 3 -> var10000 = 120;
            case 4 -> var10000 = 110;
            case 5 -> var10000 = CustomFontRenderer.INSTANCE.getWidth(" 100%") + 22;
            case 6 -> var10000 = 120;
            case 7 -> var10000 = Math.round((float)SpotifyHUD.getCardW() * SpotifyHUD.getScale());
            case 8 -> var10000 = INSTANCE != null ? (Integer)INSTANCE.radarSize.getValue() : 110;
            case 9 -> var10000 = Math.round((float)AdminList.getCardW() * AdminList.getScale());
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      }
   }

   public static int[] getElementBounds(HudElement element) {
      class_310 client = class_310.method_1551();
      if (client != null && client.field_1724 != null) {
         class_327 textRenderer = client.field_1772;
         int[] pos = getElementPos(element);
         int[] var10000;
         switch (element.ordinal()) {
            case 0:
               int nameW = CustomFontRenderer.INSTANCE.getWidth("VEXON");
               int dashW = CustomFontRenderer.INSTANCE.getWidth(" - ");
               int clientW = CustomFontRenderer.INSTANCE.getWidth("CLIENT");
               int boxWidth = nameW + dashW + clientW + 16;
               String fpsText = "FPS ";
               String fpsVal = String.valueOf(client.method_47599());
               int fpsTextW = CustomFontRenderer.INSTANCE.getWidth(fpsText);
               int fpsValW = CustomFontRenderer.INSTANCE.getWidth(fpsVal);
               int fpsBoxW = fpsTextW + fpsValW + 12;
               var10000 = new int[]{pos[0], pos[1], Math.max(boxWidth, fpsBoxW), 28};
               break;
            case 1:
               String prefix = "XYZ";
               String coordsText = String.format(" %.0f, %.0f, %.0f", client.field_1724.method_23317(), client.field_1724.method_23318(), client.field_1724.method_23321());
               int prefixW = CustomFontRenderer.INSTANCE.getWidth(prefix);
               int coordsW = CustomFontRenderer.INSTANCE.getWidth(coordsText);
               int boxWidth = prefixW + coordsW + 12;
               var10000 = new int[]{pos[0], pos[1], boxWidth, 14};
               break;
            case 2:
               String badgeText = "SUS ZONE";
               String dashText = getSusZoneDashText(client);
               String coordText = String.format("%.0f, %.0f", client.field_1724.method_23317(), client.field_1724.method_23321());
               int badgeW = CustomFontRenderer.INSTANCE.getWidth(badgeText);
               int dashW = CustomFontRenderer.INSTANCE.getWidth(dashText);
               int coordW = CustomFontRenderer.INSTANCE.getWidth(coordText);
               int boxWidth = badgeW + dashW + coordW + 12;
               String lmbRmb = "LMB 0 RMB 0";
               int lmbW = CustomFontRenderer.INSTANCE.getWidth(lmbRmb);
               String facingKey = "FACING ";
               String dir = client.field_1724.method_5735().method_15434().toUpperCase().substring(0, 1);
               String endz = " - Z";
               int totalFacW = CustomFontRenderer.INSTANCE.getWidth(facingKey) + CustomFontRenderer.INSTANCE.getWidth(dir) + CustomFontRenderer.INSTANCE.getWidth(endz);
               int maxWidth = Math.max(boxWidth, Math.max(lmbW, totalFacW));
               var10000 = new int[]{pos[0] - maxWidth, pos[1], maxWidth, 38};
               break;
            case 3:
               var10000 = getModuleListBounds();
               break;
            case 4:
               ArrayList<class_1293> effects = new ArrayList(client.field_1724.method_6026());
               if (effects.isEmpty()) {
                  var10000 = new int[]{pos[0], pos[1], getElementW(element), 14};
               } else {
                  int maxWidth = 0;

                  for(class_1293 effect : effects) {
                     int effectWidth = CustomFontRenderer.INSTANCE.getWidth(getEffectName(effect)) + 14;
                     if (effectWidth > maxWidth) {
                        maxWidth = effectWidth;
                     }
                  }

                  int height = effects.size() * 12 + (effects.size() - 1) * 2;
                  var10000 = new int[]{pos[0], pos[1], Math.max(1, maxWidth), Math.max(1, height)};
               }
               break;
            case 5:
               int maxWidth = 0;
               int height = 0;
               class_1304[] armorSlots = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};

               for(class_1304 slot : armorSlots) {
                  class_1799 stack = client.field_1724.method_6118(slot);
                  if (stack != null && !stack.method_7960()) {
                     int durability = stack.method_7963() && stack.method_7936() > 0 ? (int)Math.round(((double)1.0F - (double)stack.method_7919() / (double)stack.method_7936()) * (double)100.0F) : 100;
                     String durabilityText = durability + "%";
                     int rowWidth = 16 + CustomFontRenderer.INSTANCE.getWidth(durabilityText) + 8;
                     if (rowWidth > maxWidth) {
                        maxWidth = rowWidth;
                     }

                     height += 18;
                  }
               }

               var10000 = height == 0 ? new int[]{pos[0], pos[1], 60, 18} : new int[]{pos[0], pos[1], maxWidth, height};
               break;
            case 6:
               List<Module> boundModules = getBoundModules();
               if (boundModules.isEmpty()) {
                  var10000 = new int[]{pos[0], pos[1], getElementW(element), 14};
               } else {
                  int maxWidth = CustomFontRenderer.INSTANCE.getWidth("HOTKEYS") + 16;

                  for(Module module : boundModules) {
                     String moduleName = module.getName().toUpperCase();
                     String bindName = ClickGUI.getKeyDisplayNameStatic(module.getBind()).toUpperCase();
                     int rowWidth = CustomFontRenderer.INSTANCE.getWidth(moduleName) + CustomFontRenderer.INSTANCE.getWidth(bindName) + 24;
                     if (rowWidth > maxWidth) {
                        maxWidth = rowWidth;
                     }
                  }

                  int height = 16 + boundModules.size() * 14;
                  var10000 = new int[]{pos[0], pos[1], maxWidth, height};
               }
               break;
            case 7:
               var10000 = new int[]{pos[0], pos[1], Math.round((float)SpotifyHUD.getCardW() * SpotifyHUD.getScale()), Math.round((float)SpotifyHUD.getCardH() * SpotifyHUD.getScale())};
               break;
            case 8:
               int size = INSTANCE != null ? (Integer)INSTANCE.radarSize.getValue() : 110;
               var10000 = new int[]{pos[0], pos[1], size, size};
               break;
            case 9:
               var10000 = new int[]{pos[0], pos[1], Math.round((float)AdminList.getCardW() * AdminList.getScale()), Math.round((float)AdminList.getCardH() * AdminList.getScale())};
               break;
            default:
               throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      } else {
         int[] pos = getElementPos(element);
         return new int[]{pos[0], pos[1], getElementW(element), 14};
      }
   }

   private static List<Module> getBoundModules() {
      ArrayList<Module> boundModules = new ArrayList();

      for(Module module : ModuleManager.INSTANCE.getModules()) {
         if (module.getBind() != 0) {
            boundModules.add(module);
         }
      }

      boundModules.sort(Comparator.comparing(Module::getName));
      return boundModules;
   }

   public static boolean isElementVisible(HudElement element) {
      if (INSTANCE != null && INSTANCE.isEnabled()) {
         boolean var10000;
         switch (element.ordinal()) {
            case 0 -> var10000 = (Boolean)INSTANCE.showVexonmark.getValue();
            case 1 -> var10000 = (Boolean)INSTANCE.showCoordinates.getValue();
            case 2 -> var10000 = (Boolean)INSTANCE.showInfo.getValue();
            case 3 -> var10000 = (Boolean)INSTANCE.showModuleList.getValue();
            case 4 -> var10000 = (Boolean)INSTANCE.showPotionEffects.getValue();
            case 5 -> var10000 = (Boolean)INSTANCE.showArmor.getValue();
            case 6 -> var10000 = (Boolean)INSTANCE.showKeybinds.getValue();
            case 7 -> var10000 = SpotifyHUD.isActive();
            case 8 -> var10000 = (Boolean)INSTANCE.showRadar.getValue();
            case 9 -> var10000 = AdminList.isActive();
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      } else {
         return false;
      }
   }

   public static float getHudScale() {
      return INSTANCE == null ? 1.0F : (Float)INSTANCE.hudScale.getValue();
   }

   public static boolean showModuleList() {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.showModuleList.getValue();
   }

   public static boolean showNotifications() {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.showNotifications.getValue();
   }

   public static int[] getModuleListBounds() {
      class_310 client = class_310.method_1551();
      if (client == null) {
         return new int[]{0, 0, 120, 14};
      } else {
         class_327 textRenderer = client.field_1772;
         int[] pos = getElementPos(HUD.HudElement.MODULE_LIST);
         ArrayList<Module> enabledModules = new ArrayList();

         for(Module module : ModuleManager.INSTANCE.getModules()) {
            if (module.isEnabled() && module.getCategory() != Category.CLIENT) {
               enabledModules.add(module);
            }
         }

         if (enabledModules.isEmpty()) {
            return new int[]{pos[0], pos[1], 80, 12};
         } else {
            enabledModules.sort(Comparator.comparingInt((modulex) -> compareModuleNameWidth(textRenderer, modulex)).reversed());
            int width = CustomFontRenderer.INSTANCE.getWidth(((Module)enabledModules.get(0)).getName().toUpperCase()) + 8;
            int height = enabledModules.size() * 12;
            return new int[]{pos[0] - width, pos[1], width, height};
         }
      }
   }

   public static void renderHud(class_332 drawContext) {
      if (INSTANCE != null && INSTANCE.isEnabled()) {
         class_310 client = class_310.method_1551();
         if (client != null && client.field_1724 != null && client.field_1690 != null) {
            if (!(client.field_1755 instanceof ClickGUI)) {
               if (!client.method_53526().method_53536()) {
                  class_327 textRenderer = client.field_1772;
                  int accent = ClickGUIModule.getAccentARGB();
                  float scale = getHudScale();
                  drawContext.method_51448().pushMatrix();
                  drawContext.method_51448().scale(scale, scale);
                  if ((Boolean)INSTANCE.showVexonmark.getValue()) {
                     int[] pos = getElementPos(HUD.HudElement.WATERMARK);
                     String nameText = "VEXON";
                     String dashText = " - ";
                     String clientText = "CLIENT";
                     int nameW = CustomFontRenderer.INSTANCE.getWidth(nameText);
                     int dashW = CustomFontRenderer.INSTANCE.getWidth(dashText);
                     int clientW = CustomFontRenderer.INSTANCE.getWidth(clientText);
                     int boxWidth = nameW + dashW + clientW + 16;
                     int cardBg = -300936421;
                     Render2DUtility.drawRoundedRect(drawContext, (float)pos[0], (float)pos[1], (float)boxWidth, 16.0F, 8.0F, cardBg, false);
                     Render2DUtility.drawOutline(drawContext, (float)pos[0], (float)pos[1], (float)boxWidth, 16.0F, 8.0F, 1.2F, accent, false);
                     Render2DUtility.drawRoundedRect(drawContext, (float)(pos[0] + 2), (float)(pos[1] + 2), (float)(nameW + 6), 12.0F, 6.0F, accent, false);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, nameText, (float)(pos[0] + 5), (float)(pos[1] + 4), -1);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, dashText, (float)(pos[0] + nameW + 8), (float)(pos[1] + 4), -1);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, clientText, (float)(pos[0] + nameW + dashW + 8), (float)(pos[1] + 4), -1);
                     String fpsText = "FPS ";
                     String fpsVal = String.valueOf(client.method_47599());
                     int fpsTextW = CustomFontRenderer.INSTANCE.getWidth(fpsText);
                     int fpsValW = CustomFontRenderer.INSTANCE.getWidth(fpsVal);
                     int fpsTotalW = fpsTextW + fpsValW;
                     int fpsBoxW = fpsTotalW + 12;
                     int fpsX = pos[0] + boxWidth / 2 - fpsBoxW / 2;
                     Render2DUtility.drawRoundedRect(drawContext, (float)fpsX, (float)(pos[1] + 19), (float)fpsBoxW, 12.0F, 6.0F, cardBg, false);
                     Render2DUtility.drawOutline(drawContext, (float)fpsX, (float)(pos[1] + 19), (float)fpsBoxW, 12.0F, 6.0F, 1.0F, accent, false);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, fpsText, (float)(fpsX + 6), (float)(pos[1] + 21), accent);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, fpsVal, (float)(fpsX + 6 + fpsTextW), (float)(pos[1] + 21), -1);
                  }

                  if ((Boolean)INSTANCE.showCoordinates.getValue()) {
                     int[] pos = getElementPos(HUD.HudElement.COORDINATES);
                     String prefix = "XYZ";
                     String coordsText = String.format(" %.0f, %.0f, %.0f", client.field_1724.method_23317(), client.field_1724.method_23318(), client.field_1724.method_23321());
                     int prefixW = CustomFontRenderer.INSTANCE.getWidth(prefix);
                     int coordsW = CustomFontRenderer.INSTANCE.getWidth(coordsText);
                     int boxWidth = prefixW + coordsW + 12;
                     int cardBg = -300936421;
                     Render2DUtility.drawRoundedRect(drawContext, (float)pos[0], (float)pos[1], (float)boxWidth, 16.0F, 8.0F, cardBg, false);
                     Render2DUtility.drawOutline(drawContext, (float)pos[0], (float)pos[1], (float)boxWidth, 16.0F, 8.0F, 1.2F, accent, false);
                     Render2DUtility.drawRoundedRect(drawContext, (float)(pos[0] + 2), (float)(pos[1] + 2), (float)(prefixW + 6), 12.0F, 6.0F, accent, false);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, prefix, (float)(pos[0] + 5), (float)(pos[1] + 4), -1);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, coordsText, (float)(pos[0] + prefixW + 6), (float)(pos[1] + 4), -1);
                  }

                  if ((Boolean)INSTANCE.showInfo.getValue()) {
                     int[] pos = getElementPos(HUD.HudElement.INFO);
                     String badgeText = "SUS ZONE";
                     String dashText = getSusZoneDashText(client);
                     String coordText = String.format("%.0f, %.0f", client.field_1724.method_23317(), client.field_1724.method_23321());
                     int badgeW = CustomFontRenderer.INSTANCE.getWidth(badgeText);
                     int dashW = CustomFontRenderer.INSTANCE.getWidth(dashText);
                     int coordW = CustomFontRenderer.INSTANCE.getWidth(coordText);
                     int boxWidth = badgeW + dashW + coordW + 12;
                     int cardBg = -300936421;
                     int startX = pos[0] - boxWidth;
                     Render2DUtility.drawRoundedRect(drawContext, (float)startX, (float)pos[1], (float)boxWidth, 16.0F, 8.0F, cardBg, false);
                     Render2DUtility.drawOutline(drawContext, (float)startX, (float)pos[1], (float)boxWidth, 16.0F, 8.0F, 1.2F, accent, false);
                     Render2DUtility.drawRoundedRect(drawContext, (float)(startX + 2), (float)(pos[1] + 2), (float)(badgeW + 6), 12.0F, 6.0F, accent, false);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, badgeText, (float)(startX + 5), (float)(pos[1] + 4), -1);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, dashText, (float)(startX + badgeW + 6), (float)(pos[1] + 4), accent);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, coordText, (float)(startX + badgeW + dashW + 6), (float)(pos[1] + 4), -1);
                     String facingKey = "FACING ";
                     String dir = client.field_1724.method_5735().method_15434().toUpperCase().substring(0, 1);
                     String endz = " - Z";
                     int facingW = CustomFontRenderer.INSTANCE.getWidth(facingKey);
                     int dirW = CustomFontRenderer.INSTANCE.getWidth(dir);
                     int endzW = CustomFontRenderer.INSTANCE.getWidth(endz);
                     int totalFacW = facingW + dirW + endzW;
                     int facX = pos[0] - totalFacW;
                     CustomFontRenderer.INSTANCE.drawString(drawContext, facingKey, (float)facX, (float)(pos[1] + 20), -1);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, dir, (float)(facX + facingW), (float)(pos[1] + 20), accent);
                     CustomFontRenderer.INSTANCE.drawString(drawContext, endz, (float)(facX + facingW + dirW), (float)(pos[1] + 20), -1);
                  }

                  if ((Boolean)INSTANCE.showPotionEffects.getValue()) {
                     ArrayList<class_1293> effects = new ArrayList(client.field_1724.method_6026());
                     if (!effects.isEmpty()) {
                        effects.sort(Comparator.comparingInt((effectx) -> CustomFontRenderer.INSTANCE.getWidth(getEffectName(effectx))));
                        int[] effectPos = getElementPos(HUD.HudElement.POTION_EFFECTS);
                        int effectY = effectPos[1];

                        for(class_1293 effect : effects) {
                           String effectName = getEffectName(effect);
                           int effectWidth = CustomFontRenderer.INSTANCE.getWidth(effectName) + 16;
                           int effectColor = ((class_1291)effect.method_5579().comp_349()).method_5556();
                           int effectArgb = -16777216 | effectColor & 16777215;
                           Render2DUtility.drawRoundedRect(drawContext, (float)effectPos[0], (float)effectY, (float)effectWidth, 14.0F, 6.0F, -300936421, false);
                           Render2DUtility.drawRoundedRect(drawContext, (float)effectPos[0], (float)effectY, 3.0F, 14.0F, 3.0F, effectArgb, false);
                           CustomFontRenderer.INSTANCE.drawString(drawContext, effectName, (float)(effectPos[0] + 8), (float)(effectY + 3), -1);
                           effectY += 16;
                        }
                     }
                  }

                  if ((Boolean)INSTANCE.showArmor.getValue()) {
                     int[] armorPos = getElementPos(HUD.HudElement.ARMOR);
                     class_1304[] armorSlots = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
                     int armorY = armorPos[1];

                     for(class_1304 slot : armorSlots) {
                        class_1799 stack = client.field_1724.method_6118(slot);
                        if (stack != null && !stack.method_7960()) {
                           int durability = stack.method_7963() && stack.method_7936() > 0 ? (int)Math.round(((double)1.0F - (double)stack.method_7919() / (double)stack.method_7936()) * (double)100.0F) : 100;
                           int durabilityColor = durability >= 66 ? -11141291 : (durability >= 33 ? -171 : -43691);
                           String durabilityText = durability + "%";
                           int rowWidth = 16 + CustomFontRenderer.INSTANCE.getWidth(durabilityText) + 8;
                           Render2DUtility.drawRoundedRect(drawContext, (float)armorPos[0], (float)armorY, (float)rowWidth, 16.0F, 6.0F, -300936421, false);
                           drawContext.method_51427(stack, armorPos[0] + 3, armorY);
                           CustomFontRenderer.INSTANCE.drawString(drawContext, durabilityText, (float)(armorPos[0] + 21), (float)(armorY + 4), durabilityColor);
                           armorY += 18;
                        }
                     }
                  }

                  if ((Boolean)INSTANCE.showKeybinds.getValue()) {
                     List<Module> boundModules = getBoundModules();
                     if (!boundModules.isEmpty()) {
                        int[] keybindPos = getElementPos(HUD.HudElement.KEYBINDS);
                        String header = "HOTKEYS";
                        int headerWidth = CustomFontRenderer.INSTANCE.getWidth(header) + 16;
                        Render2DUtility.drawRoundedRect(drawContext, (float)keybindPos[0], (float)keybindPos[1], (float)headerWidth, 14.0F, 6.0F, -300936421, false);
                        Render2DUtility.drawOutline(drawContext, (float)keybindPos[0], (float)keybindPos[1], (float)headerWidth, 14.0F, 6.0F, 1.0F, accent, false);
                        CustomFontRenderer.INSTANCE.drawString(drawContext, header, (float)(keybindPos[0] + 7), (float)(keybindPos[1] + 3), accent);
                        int rowY = keybindPos[1] + 14 + 2;

                        for(Module module : boundModules) {
                           String moduleName = module.getName().toUpperCase();
                           String bindName = ClickGUI.getKeyDisplayNameStatic(module.getBind()).toUpperCase();
                           int nameWidth = CustomFontRenderer.INSTANCE.getWidth(moduleName);
                           int bindWidth = CustomFontRenderer.INSTANCE.getWidth(bindName);
                           int rowWidth = nameWidth + bindWidth + 24;
                           Render2DUtility.drawRoundedRect(drawContext, (float)keybindPos[0], (float)rowY, (float)rowWidth, 14.0F, 5.0F, -300936421, false);
                           CustomFontRenderer.INSTANCE.drawString(drawContext, moduleName, (float)(keybindPos[0] + 7), (float)(rowY + 3), -1);
                           CustomFontRenderer.INSTANCE.drawString(drawContext, bindName, (float)(keybindPos[0] + 7 + nameWidth + 10), (float)(rowY + 3), accent);
                           rowY += 16;
                        }
                     }
                  }

                  if ((Boolean)INSTANCE.showModuleList.getValue()) {
                     int[] pos = getElementPos(HUD.HudElement.MODULE_LIST);
                     ArrayList<Module> enabledModules = new ArrayList();

                     for(Module module : ModuleManager.INSTANCE.getModules()) {
                        if (module.isEnabled() && module.getCategory() != Category.CLIENT) {
                           enabledModules.add(module);
                        }
                     }

                     enabledModules.sort(Comparator.comparingInt((modulex) -> CustomFontRenderer.INSTANCE.getWidth(modulex.getName())).reversed());
                     int moduleY = pos[1];

                     for(Module module : enabledModules) {
                        String moduleName = module.getName().toUpperCase();
                        int moduleWidth = CustomFontRenderer.INSTANCE.getWidth(moduleName);
                        int moduleX = pos[0] - moduleWidth - 4;
                        Render2DUtility.drawRoundedRect(drawContext, (float)(moduleX - 4), (float)(moduleY - 2), (float)(moduleWidth + 8), 14.0F, 7.0F, -586149093, false);
                        CustomFontRenderer.INSTANCE.drawString(drawContext, moduleName, (float)moduleX, (float)moduleY, accent);
                        Render2DUtility.drawRoundedRect(drawContext, (float)(pos[0] - 2), (float)moduleY, 2.0F, 10.0F, 1.0F, accent, false);
                        moduleY += 12;
                     }
                  }

                  if ((Boolean)INSTANCE.showRadar.getValue() && client.field_1687 != null) {
                     int[] pos = getElementPos(HUD.HudElement.RADAR);
                     int size = (Integer)INSTANCE.radarSize.getValue();
                     int range = (Integer)INSTANCE.radarRange.getValue();
                     float halfSize = (float)size / 2.0F;
                     float centerX = (float)pos[0] + halfSize;
                     float centerY = (float)pos[1] + halfSize;
                     float playerYaw = (Boolean)INSTANCE.radarRotate.getValue() ? client.field_1724.method_36454() : 0.0F;
                     int ac = ClickGUIModule.getAccentARGB();
                     int acR = ac >> 16 & 255;
                     int acG = ac >> 8 & 255;
                     int acB = ac & 255;
                     int darkFill = -872415232 | acR * 30 / 100 << 16 | acG * 30 / 100 << 8 | acB * 30 / 100;
                     int outerGlow = 570425344 | acR * 60 / 100 << 16 | acG * 60 / 100 << 8 | acB * 60 / 100;
                     int innerGlow = 1426063360 | acR * 45 / 100 << 16 | acG * 45 / 100 << 8 | acB * 45 / 100;
                     int borderRing = -1442840576 | acR * 70 / 100 << 16 | acG * 70 / 100 << 8 | acB * 70 / 100;
                     int innerRingCol = 1140850688 | acR * 70 / 100 << 16 | acG * 70 / 100 << 8 | acB * 70 / 100;
                     int crosshairCol = 855638016 | acR * 80 / 100 << 16 | acG * 80 / 100 << 8 | acB * 80 / 100;
                     Render2DUtility.drawArc(drawContext, (float)pos[0] - 4.0F, (float)pos[1] - 4.0F, (float)size + 8.0F, (float)size + 8.0F, 360.0F, 0.0F, outerGlow, false);
                     Render2DUtility.drawArc(drawContext, (float)pos[0], (float)pos[1], (float)size, (float)size, 360.0F, 0.0F, darkFill, false);
                     float innerR = halfSize * 0.55F;
                     Render2DUtility.drawArc(drawContext, centerX - innerR, centerY - innerR, innerR * 2.0F, innerR * 2.0F, 360.0F, 0.0F, innerGlow, false);
                     Render2DUtility.arcOutline((class_332)drawContext, (float)pos[0] - 1.0F, (float)pos[1] - 1.0F, (float)size + 2.0F, (float)size + 2.0F, 360.0F, 0.0F, 2.0F, borderRing, 48, false);
                     Render2DUtility.arcOutline((class_332)drawContext, centerX - innerR, centerY - innerR, innerR * 2.0F, innerR * 2.0F, 360.0F, 0.0F, 1.0F, innerRingCol, 48, false);
                     drawContext.method_25294((int)(centerX - halfSize + 6.0F), (int)centerY, (int)(centerX + halfSize - 6.0F), (int)(centerY + 1.0F), crosshairCol);
                     drawContext.method_25294((int)centerX, (int)(centerY - halfSize + 6.0F), (int)(centerX + 1.0F), (int)(centerY + halfSize - 6.0F), crosshairCol);
                     String[] compassLabels = new String[]{"N", "E", "S", "W"};
                     float[] compassAngles = new float[]{0.0F, 90.0F, 180.0F, 270.0F};
                     int compassSubCol = -16777216 | acR * 80 / 100 << 16 | acG * 80 / 100 << 8 | acB * 80 / 100;
                     int[] compassColors = new int[]{-1, compassSubCol, compassSubCol, compassSubCol};

                     for(int i = 0; i < 4; ++i) {
                        float labelAngle = (float)Math.toRadians((double)(compassAngles[i] - playerYaw - 90.0F));
                        float labelX = (float)((double)centerX + (double)(halfSize - 8.0F) * Math.cos((double)labelAngle));
                        float labelY = (float)((double)centerY + (double)(halfSize - 8.0F) * Math.sin((double)labelAngle));
                        int labelWidth = CustomFontRenderer.INSTANCE.getWidth(compassLabels[i]);
                        CustomFontRenderer.INSTANCE.drawString(drawContext, compassLabels[i], (float)((int)(labelX - (float)labelWidth / 2.0F)), (float)((int)(labelY - 4.0F)), compassColors[i]);
                     }

                     float entityScale = (halfSize - 8.0F) / (float)range;

                     for(class_1297 entity : client.field_1687.method_8390(class_1297.class, client.field_1724.method_5829().method_1009((double)range, (double)range, (double)range), (candidate) -> candidate != client.field_1724)) {
                        boolean isPlayer = entity instanceof class_1657;
                        boolean isHostile = entity instanceof class_1588;
                        boolean isPassive = entity instanceof class_1296;
                        if ((!isPlayer || (Boolean)INSTANCE.radarPlayers.getValue()) && (!isHostile || (Boolean)INSTANCE.radarHostile.getValue()) && (!isPassive || (Boolean)INSTANCE.radarPassive.getValue()) && (isPlayer || isHostile || isPassive)) {
                           double deltaX = entity.method_23317() - client.field_1724.method_23317();
                           double deltaZ = entity.method_23321() - client.field_1724.method_23321();
                           if (!(Math.sqrt(deltaX * deltaX + deltaZ * deltaZ) > (double)range)) {
                              float yawRad = (float)Math.toRadians((double)playerYaw);
                              float dotX = (float)(deltaX * Math.cos((double)yawRad) - deltaZ * Math.sin((double)yawRad));
                              float dotZ = (float)(deltaX * Math.sin((double)yawRad) + deltaZ * Math.cos((double)yawRad));
                              dotX = centerX + dotX * entityScale;
                              dotZ = centerY + dotZ * entityScale;
                              float dist = (float)Math.sqrt((double)((dotX - centerX) * (dotX - centerX) + (dotZ - centerY) * (dotZ - centerY)));
                              if (dist > halfSize - 5.0F) {
                                 float clampScale = (halfSize - 5.0F) / dist;
                                 dotX = centerX + (dotX - centerX) * clampScale;
                                 dotZ = centerY + (dotZ - centerY) * clampScale;
                              }

                              if (isPlayer) {
                                 Render2DUtility.drawArc(drawContext, dotX - 3.0F, dotZ - 3.0F, 6.0F, 6.0F, 360.0F, 0.0F, -16711800, false);
                              } else {
                                 int dotColor = isHostile ? -52412 : -13278;
                                 Render2DUtility.drawArc(drawContext, dotX - 2.5F, dotZ - 2.5F, 5.0F, 5.0F, 360.0F, 0.0F, dotColor, false);
                              }
                           }
                        }
                     }

                     int selfCol = -16777216 | acR * 85 / 100 << 16 | acG * 85 / 100 << 8 | acB * 85 / 100;
                     Render2DUtility.drawArc(drawContext, centerX - 2.5F, centerY - 2.5F, 5.0F, 5.0F, 360.0F, 0.0F, selfCol, false);
                     drawContext.method_25294((int)(centerX - 1.0F), (int)(centerY - 7.0F), (int)(centerX + 1.0F), (int)(centerY - 3.0F), selfCol);
                  }

                  drawContext.method_51448().popMatrix();
                  AdminList.renderHud(drawContext);
               }
            }
         }
      }
   }

   public static String getEffectName(class_1293 effect) {
      class_2960 id = class_7923.field_41174.method_10221((class_1291)effect.method_5579().comp_349());
      String[] parts = id.method_12832().split("_");
      StringBuilder nameBuilder = new StringBuilder();

      for(String part : parts) {
         if (!part.isEmpty()) {
            nameBuilder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
               nameBuilder.append(part.substring(1));
            }

            nameBuilder.append(' ');
         }
      }

      String name = nameBuilder.toString().trim();
      int amplifier = effect.method_5578();
      if (amplifier > 0) {
         int level = amplifier + 1;
         String var10001;
         switch (level) {
            case 1 -> var10001 = "I";
            case 2 -> var10001 = "II";
            case 3 -> var10001 = "III";
            case 4 -> var10001 = "IV";
            case 5 -> var10001 = "V";
            case 6 -> var10001 = "VI";
            case 7 -> var10001 = "VII";
            case 8 -> var10001 = "VIII";
            case 9 -> var10001 = "IX";
            case 10 -> var10001 = "X";
            default -> var10001 = String.valueOf(level);
         }

         name = name + " " + var10001;
      }

      int duration = effect.method_5584();
      if (duration < 32767) {
         int seconds = duration / 20;
         name = name + " " + String.format("%d:%02d", seconds / 60, seconds % 60);
      }

      return name;
   }

   private static String getSusZoneDashText(class_310 client) {
      if (SUSFinder.instance != null && SUSFinder.instance.isEnabled()) {
         int closestDist = Integer.MAX_VALUE;
         class_1923 playerChunk = client.field_1724.method_31476();

         for(class_1923 pos : SUSFinder.instance.getSuspectChunks()) {
            int dx = pos.field_9181 - playerChunk.field_9181;
            int dz = pos.field_9180 - playerChunk.field_9180;
            int dist = (int)Math.sqrt((double)(dx * dx + dz * dz)) * 16;
            if (dist < closestDist) {
               closestDist = dist;
            }
         }

         if (closestDist != Integer.MAX_VALUE) {
            return " - " + closestDist + "M - ";
         }
      }

      return " - NONE - ";
   }

   private static int compareModuleNameWidth(class_327 textRenderer, Module module) {
      return CustomFontRenderer.INSTANCE.getWidth(module.getName());
   }

   public static enum HudElement {
      WATERMARK("Vexonmark"),
      COORDINATES("Coordinates"),
      INFO("Info"),
      MODULE_LIST("Module List"),
      POTION_EFFECTS("Potion Effects"),
      ARMOR("Armor"),
      KEYBINDS("Keybinds"),
      SPOTIFY_HUD("Spotify HUD"),
      RADAR("Radar"),
      ADMIN_LIST("Admin List");

      public final String label;

      private HudElement(String label) {
         this.label = label;
      }

      // $FF: synthetic method
      private static HudElement[] $values() {
         return new HudElement[]{WATERMARK, COORDINATES, INFO, MODULE_LIST, POTION_EFFECTS, ARMOR, KEYBINDS, SPOTIFY_HUD, RADAR, ADMIN_LIST};
      }
   }
}
