package com.vexon.module.misc;

import com.vexon.gui.ClickGUI;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.render.Freecam;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.Render2DUtility;
import com.vexon.util.render.WitherRaidTracker;
import com.vexon.util.render.World3DRenderer;
import com.vexon.util.render.WorldToScreenProjector;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_10799;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2636;
import net.minecraft.class_2818;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_5250;
import net.minecraft.class_640;
import net.minecraft.class_9064;
import org.joml.Matrix3x2fStack;

public final class NameTags extends Module {
   private static final class_2960 HEART_CONTAINER = class_2960.method_60656("hud/heart/container");
   private static final class_2960 HEART_FULL = class_2960.method_60656("hud/heart/full");
   private static final class_2960 HEART_HALF = class_2960.method_60656("hud/heart/half");
   private static final class_2960 ABSORBING_HEART_FULL = class_2960.method_60656("hud/heart/absorbing_full");
   private static final class_2960 ABSORBING_HEART_HALF = class_2960.method_60656("hud/heart/absorbing_half");
   public static NameTags instance;
   private final Setting<Boolean> self = new Setting<Boolean>("Self", true);
   private final Setting<Boolean> name = new Setting<Boolean>("Name", true);
   private final Setting<Boolean> ping = new Setting<Boolean>("Ping", true);
   private final Setting<Boolean> health = new Setting<Boolean>("Health", true);
   private final Setting<Boolean> mainhand = new Setting<Boolean>("MainHand", true);
   private final Setting<Boolean> offhand = new Setting<Boolean>("OffHand", true);
   private final Setting<Boolean> armor = new Setting<Boolean>("Armor", true);
   private final Setting<Boolean> panel = new Setting<Boolean>("Panel", true);
   private final Setting<Boolean> items = new Setting<Boolean>("Dropped Items", true);
   private final Setting<Boolean> spawners = new Setting<Boolean>("Spawners", true);
   private final Map<UUID, NameTagCache> playerCache = new HashMap();
   private final WorldToScreenProjector.ScreenPoint screenProjection = new WorldToScreenProjector.ScreenPoint();
   private int cachedRenderFlags = Integer.MIN_VALUE;

   public NameTags() {
      super("NameTags", Category.MISC);
      instance = this;
      this.addSetting(this.self);
      this.addSetting(this.name);
      this.addSetting(this.ping);
      this.addSetting(this.health);
      this.addSetting(this.mainhand);
      this.addSetting(this.offhand);
      this.addSetting(this.armor);
      this.addSetting(this.panel);
      this.addSetting(this.items);
      this.addSetting(this.spawners);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled() && mc != null && mc.field_1724 != null;
   }

   public static void renderHud(class_332 context, float tickDelta) {
      if (isActive() && mc.field_1687 != null && !mc.field_1690.field_1842 && !isClickGuiOpen()) {
         NameTags tags = instance;
         if (tags != null) {
            int renderFlags = 0;
            if ((Boolean)tags.self.getValue()) {
               renderFlags |= 1;
            }

            if ((Boolean)tags.name.getValue()) {
               renderFlags |= 2;
            }

            if ((Boolean)tags.ping.getValue()) {
               renderFlags |= 4;
            }

            if ((Boolean)tags.health.getValue()) {
               renderFlags |= 8;
            }

            if ((Boolean)tags.mainhand.getValue()) {
               renderFlags |= 16;
            }

            if ((Boolean)tags.offhand.getValue()) {
               renderFlags |= 32;
            }

            if ((Boolean)tags.armor.getValue()) {
               renderFlags |= 64;
            }

            if ((Boolean)tags.panel.getValue()) {
               renderFlags |= 128;
            }

            if ((Boolean)tags.items.getValue()) {
               renderFlags |= 256;
            }

            if ((Boolean)tags.spawners.getValue()) {
               renderFlags |= 512;
            }

            if (renderFlags != tags.cachedRenderFlags) {
               tags.cachedRenderFlags = renderFlags;
               tags.playerCache.clear();
            }

            if (tags.playerCache.size() > mc.field_1687.method_18456().size() + 8) {
               tags.playerCache.keySet().removeIf((uuid) -> mc.field_1687.method_18470(uuid) == null);
            }

            long now = System.currentTimeMillis();
            if (World3DRenderer.getCamera() != null) {
               class_243 cameraPos = World3DRenderer.getCameraPos(World3DRenderer.getCamera());
               double scaleX = (double)mc.method_22683().method_4486() * (double)0.5F * (double)Math.abs(WorldToScreenProjector.projectionMatrix.m00()) * (double)0.025F;
               double scaleY = (double)mc.method_22683().method_4502() * (double)0.5F * (double)Math.abs(WorldToScreenProjector.projectionMatrix.m11()) * (double)0.025F;
               Matrix3x2fStack matrices = context.method_51448();

               for(class_1657 player : mc.field_1687.method_18456()) {
                  if (tags.shouldRenderFor(player)) {
                     double x = class_3532.method_16436((double)tickDelta, player.field_6038, player.method_23317());
                     double y = class_3532.method_16436((double)tickDelta, player.field_5971, player.method_23318());
                     double z = class_3532.method_16436((double)tickDelta, player.field_5989, player.method_23321());
                     double dx = x - cameraPos.field_1352;
                     double dy = y - cameraPos.field_1351;
                     double dz = z - cameraPos.field_1350;
                     if (!(dx * dx + dy * dy + dz * dz > (double)65536.0F)) {
                        NameTagCache cacheEntry = (NameTagCache)tags.playerCache.get(player.method_5667());
                        if (cacheEntry == null || cacheEntry.expiresAtMs() <= now) {
                           class_2561 nameLabel = tags.buildNameLabel(player);
                           List<WitherRaidTracker.ItemEntry> itemsList = tags.buildItemEntries(player);
                           int nameWidth = nameLabel != null ? mc.field_1772.method_27525(nameLabel) : 0;
                           HealthData healthData = (Boolean)tags.health.getValue() ? buildHealthData(player) : null;
                           int itemRowWidth = itemsList.isEmpty() ? 0 : itemsList.size() * 16 + (itemsList.size() - 1) * 2;
                           cacheEntry = new NameTagCache(now + 125L, nameLabel, nameWidth, healthData, itemsList, itemRowWidth);
                           tags.playerCache.put(player.method_5667(), cacheEntry);
                        }

                        if (cacheEntry.nameLabel() != null || cacheEntry.healthData() != null || !cacheEntry.items().isEmpty()) {
                           double halfWidth = Math.max(0.35, (double)player.method_17681() * (double)0.5F);
                           if (World3DRenderer.isWorldBoxVisible(x - halfWidth, y, z - halfWidth, x + halfWidth, y + (double)player.method_17682() + (double)1.25F, z + halfWidth)) {
                              class_243 attachment = player.method_56072().method_55675(class_9064.field_47745, 0, player.method_61415(tickDelta));
                              double tagX = attachment == null ? x : x + attachment.field_1352;
                              double tagY = attachment == null ? y + (double)player.method_17682() + (double)0.5F + 0.62 : y + attachment.field_1351 + 0.62;
                              double tagZ = attachment == null ? z : z + attachment.field_1350;
                              if (WorldToScreenProjector.projectToScreen(WorldToScreenProjector.modelViewMatrix, WorldToScreenProjector.projectionMatrix, tagX, tagY, tagZ, tags.screenProjection) && tags.screenProjection.visible && !(tags.screenProjection.z < (double)0.0F) && !(tags.screenProjection.z > (double)1.0F) && !(tags.screenProjection.w <= (double)0.0F)) {
                                 float rawScale = (float)((scaleX / tags.screenProjection.w + scaleY / tags.screenProjection.w) * 0.45);
                                 float uiScale = rawScale < 0.625F ? 0.5F : (rawScale < 0.875F ? 0.75F : 1.0F);
                                 int projX = Math.round((float)tags.screenProjection.x);
                                 int projY = Math.round((float)tags.screenProjection.y);
                                 matrices.pushMatrix();
                                 matrices.translate((float)projX, (float)projY);
                                 matrices.scale(uiScale, uiScale);
                                 boolean hasName = cacheEntry.nameLabel() != null;
                                 boolean hasHealth = cacheEntry.healthData() != null;
                                 int nameW = hasName ? cacheEntry.nameWidth() : 0;
                                 int healthW = hasHealth ? cacheEntry.healthData().totalWidth() : 0;
                                 int contentW = Math.max(nameW, healthW);
                                 int panelWidth = contentW + 12;
                                 int panelHeight = 6 + (hasName ? 10 : 0) + (hasHealth ? 11 : 0);
                                 float panelX = -((float)panelWidth / 2.0F);
                                 float panelY = -((float)panelHeight / 2.0F);
                                 if ((Boolean)tags.panel.getValue()) {
                                    drawPanel(context, panelX, panelY, (float)panelWidth, (float)panelHeight);
                                 }

                                 int currentY = (int)panelY + 4;
                                 if (hasName) {
                                    int nameX = -(nameW / 2);
                                    context.method_51439(mc.field_1772, cacheEntry.nameLabel(), nameX, currentY, -1, true);
                                    currentY += 10;
                                 }

                                 if (hasHealth) {
                                    drawHealth(context, cacheEntry.healthData(), currentY);
                                 }

                                 if (!cacheEntry.items().isEmpty()) {
                                    int itemY = (int)panelY - 20;
                                    int itemX = -(cacheEntry.itemRowWidth() / 2);
                                    List<WitherRaidTracker.ItemEntry> itemsList = cacheEntry.items();

                                    for(int i = 0; i < itemsList.size(); ++i) {
                                       class_1799 stack = ((WitherRaidTracker.ItemEntry)itemsList.get(i)).stack();
                                       int slotX = itemX + i * 18;
                                       context.method_51427(stack, slotX, itemY);
                                       context.method_51432(mc.field_1772, stack, slotX, itemY, (String)null);
                                    }
                                 }

                                 matrices.popMatrix();
                              }
                           }
                        }
                     }
                  }
               }

               if ((Boolean)tags.items.getValue()) {
                  for(class_1542 itemEntity : mc.field_1687.method_8390(class_1542.class, mc.field_1724.method_5829().method_1014((double)48.0F), class_1297::method_5805)) {
                     class_1799 stack = itemEntity.method_6983();
                     if (stack != null && !stack.method_7960()) {
                        double ix = class_3532.method_16436((double)tickDelta, itemEntity.field_6038, itemEntity.method_23317());
                        double iy = class_3532.method_16436((double)tickDelta, itemEntity.field_5971, itemEntity.method_23318()) + 0.4;
                        double iz = class_3532.method_16436((double)tickDelta, itemEntity.field_5989, itemEntity.method_23321());
                        if (WorldToScreenProjector.projectToScreen(WorldToScreenProjector.modelViewMatrix, WorldToScreenProjector.projectionMatrix, ix, iy, iz, tags.screenProjection) && tags.screenProjection.visible && !(tags.screenProjection.w <= (double)0.0F)) {
                           float rawScale = (float)((scaleX / tags.screenProjection.w + scaleY / tags.screenProjection.w) * 0.4);
                           float uiScale = Math.max(0.75F, Math.min(1.0F, rawScale));
                           String var10000 = stack.method_7964().getString();
                           String labelText = var10000 + " x" + stack.method_7947();
                           int labelW = mc.field_1772.method_1727(labelText);
                           matrices.pushMatrix();
                           matrices.translate((float)tags.screenProjection.x, (float)tags.screenProjection.y);
                           matrices.scale(uiScale, uiScale);
                           float pW = (float)labelW + 12.0F;
                           float pH = 14.0F;
                           float pX = -(pW / 2.0F);
                           float pY = -7.0F;
                           int bg = -803727328;
                           int accent = ClickGUIModule.getAccentARGB();
                           Render2DUtility.drawRoundedRect(context, pX, pY, pW, pH, 6.0F, bg, false);
                           Render2DUtility.drawOutline(context, pX, pY, pW, pH, 6.0F, 1.0F, applyAlpha(accent, 160), false);
                           context.method_51433(mc.field_1772, labelText, (int)(pX + 6.0F), (int)(pY + 3.0F), -1, true);
                           matrices.popMatrix();
                        }
                     }
                  }
               }

               if ((Boolean)tags.spawners.getValue()) {
                  class_2338 pPos = mc.field_1724.method_24515();
                  int chunkX = pPos.method_10263() >> 4;
                  int chunkZ = pPos.method_10260() >> 4;
                  int viewRadius = mc.field_1690.method_38521();

                  for(int cx = chunkX - viewRadius; cx <= chunkX + viewRadius; ++cx) {
                     for(int cz = chunkZ - viewRadius; cz <= chunkZ + viewRadius; ++cz) {
                        class_2818 chunk = mc.field_1687.method_2935().method_12126(cx, cz, false);
                        if (chunk != null) {
                           for(Map.Entry<class_2338, class_2586> entry : chunk.method_12214().entrySet()) {
                              Object pos = entry.getValue();
                              if (pos instanceof class_2636) {
                                 class_2636 spawnerBE = (class_2636)pos;
                                 class_2338 pos = (class_2338)entry.getKey();
                                 double sx = (double)pos.method_10263() + (double)0.5F;
                                 double sy = (double)pos.method_10264() + 1.2;
                                 double sz = (double)pos.method_10260() + (double)0.5F;
                                 if (WorldToScreenProjector.projectToScreen(WorldToScreenProjector.modelViewMatrix, WorldToScreenProjector.projectionMatrix, sx, sy, sz, tags.screenProjection) && tags.screenProjection.visible && !(tags.screenProjection.w <= (double)0.0F)) {
                                    float rawScale = (float)((scaleX / tags.screenProjection.w + scaleY / tags.screenProjection.w) * 0.4);
                                    float uiScale = Math.max(0.75F, Math.min(1.0F, rawScale));
                                    String mobType = spawnerBE.method_11390().method_8283(mc.field_1687, pos) != null ? spawnerBE.method_11390().method_8283(mc.field_1687, pos).method_5477().getString() : "Mob";
                                    String labelText = mobType + " Spawner";
                                    int labelW = mc.field_1772.method_1727(labelText);
                                    matrices.pushMatrix();
                                    matrices.translate((float)tags.screenProjection.x, (float)tags.screenProjection.y);
                                    matrices.scale(uiScale, uiScale);
                                    float pW = (float)labelW + 14.0F;
                                    float pH = 14.0F;
                                    float pX = -(pW / 2.0F);
                                    float pY = -7.0F;
                                    int bg = -803597016;
                                    int accent = ClickGUIModule.getAccentARGB();
                                    Render2DUtility.drawRoundedRect(context, pX, pY, pW, pH, 6.0F, bg, false);
                                    Render2DUtility.drawOutline(context, pX, pY, pW, pH, 6.0F, 1.0F, applyAlpha(accent, 160), false);
                                    context.method_51433(mc.field_1772, labelText, (int)(pX + 7.0F), (int)(pY + 3.0F), -22016, true);
                                    matrices.popMatrix();
                                 }
                              }
                           }
                        }
                     }
                  }
               }

            }
         }
      }
   }

   private static HealthData buildHealthData(class_1309 entity) {
      float maxHealth = Math.max(1.0F, entity.method_6063());
      float health = class_3532.method_15363(entity.method_6032(), 0.0F, maxHealth);
      float absorption = Math.max(0.0F, entity.method_6067());
      int baseHeartCount = Math.max(1, class_3532.method_15386(maxHealth / 2.0F));
      if (baseHeartCount > 10) {
         float scale = 10.0F / (float)baseHeartCount;
         health *= scale;
         absorption *= scale;
         baseHeartCount = 10;
      }

      int clampedHealth = class_3532.method_15340(Math.round(health), 0, baseHeartCount * 2);
      int fullHearts = clampedHealth / 2;
      boolean halfHeart = (clampedHealth & 1) != 0;
      int emptyHearts = Math.max(0, baseHeartCount - fullHearts - (halfHeart ? 1 : 0));
      int absorptionRounded = Math.max(0, Math.round(absorption));
      int absorptionFull = absorptionRounded / 2;
      boolean absorptionHalf = (absorptionRounded & 1) != 0;
      if (fullHearts <= 0 && !halfHeart && absorptionFull <= 0 && !absorptionHalf && emptyHearts <= 0) {
         return null;
      } else {
         int totalSlots = baseHeartCount + absorptionFull + (absorptionHalf ? 1 : 0);
         int totalWidth = (totalSlots - 1) * 8 + 9;
         return new HealthData(baseHeartCount, fullHearts, halfHeart, emptyHearts, absorptionFull, absorptionHalf, totalWidth);
      }
   }

   private static void drawPanel(class_332 context, float panelX, float panelY, float panelWidth, float panelHeight) {
      int bg = applyAlpha(ClickGUIModule.getBackgroundARGB(), 200);
      int outline = applyAlpha(ClickGUIModule.getAccentARGB(), 160);
      Render2DUtility.drawRoundedRect(context, panelX, panelY, panelWidth, panelHeight, 6.0F, bg, false);
      Render2DUtility.drawOutline(context, panelX, panelY, panelWidth, panelHeight, 6.0F, 1.2F, outline, false);
   }

   private static void drawHealth(class_332 context, HealthData health, int heartY) {
      int startX = -(health.totalWidth() / 2);

      for(int i = 0; i < health.baseHeartCount(); ++i) {
         drawHeartTexture(context, HEART_CONTAINER, startX + i * 8, heartY);
      }

      for(int i = 0; i < health.fullHearts(); ++i) {
         drawHeartTexture(context, HEART_FULL, startX + i * 8, heartY);
      }

      if (health.halfHeart()) {
         drawHeartTexture(context, HEART_HALF, startX + health.fullHearts() * 8, heartY);
      }

      int absorptionStart = startX + health.baseHeartCount() * 8;
      int absorptionSlots = health.absorptionFullHearts() + (health.absorptionHalfHeart() ? 1 : 0);

      for(int i = 0; i < absorptionSlots; ++i) {
         drawHeartTexture(context, HEART_CONTAINER, absorptionStart + i * 8, heartY);
      }

      for(int i = 0; i < health.absorptionFullHearts(); ++i) {
         drawHeartTexture(context, ABSORBING_HEART_FULL, absorptionStart + i * 8, heartY);
      }

      if (health.absorptionHalfHeart()) {
         drawHeartTexture(context, ABSORBING_HEART_HALF, absorptionStart + health.absorptionFullHearts() * 8, heartY);
      }

   }

   private static int applyAlpha(int rgb, int alpha) {
      return (alpha & 255) << 24 | rgb & 16777215;
   }

   public boolean shouldRenderFor(class_1309 entity) {
      if (entity.method_5805() && !(entity instanceof class_1531) && entity instanceof class_1657) {
         if (entity != mc.field_1724 && entity.method_5756(mc.field_1724)) {
            return false;
         } else if (entity != mc.field_1724) {
            return true;
         } else {
            return (Boolean)this.self.getValue() && (!mc.field_1690.method_31044().method_31034() || Freecam.instance != null && Freecam.instance.isEnabled());
         }
      } else {
         return false;
      }
   }

   public boolean shouldRenderForState(class_1309 entity, double distanceSq) {
      return this.shouldRenderFor(entity) && !isClickGuiOpen() && distanceSq <= (double)4096.0F;
   }

   public void onEnable() {
      this.playerCache.clear();
      this.cachedRenderFlags = Integer.MIN_VALUE;
   }

   public void onDisable() {
      this.playerCache.clear();
   }

   public class_2561 buildNameLabel(class_1309 entity) {
      class_5250 label = class_2561.method_43473();
      boolean hasContent = false;
      if ((Boolean)this.name.getValue()) {
         label.method_10852(entity.method_5476().method_27661());
         hasContent = true;
      }

      if ((Boolean)this.ping.getValue() && entity instanceof class_1657 player) {
         int latency = -1;
         if (mc.method_1562() != null) {
            class_640 entry = mc.method_1562().method_2871(player.method_5667());
            if (entry != null) {
               latency = entry.method_2959();
            }
         }

         if (latency >= 0) {
            if (hasContent) {
               label.method_10852(class_2561.method_43470(" ").method_27692(class_124.field_1080));
            }

            label.method_10852(class_2561.method_43470("[").method_27692(class_124.field_1063));
            label.method_10852(class_2561.method_43470(latency + "ms").method_27692(latency < 75 ? class_124.field_1060 : (latency < 150 ? class_124.field_1054 : class_124.field_1061)));
            label.method_10852(class_2561.method_43470("]").method_27692(class_124.field_1063));
            hasContent = true;
         }
      }

      if ((Boolean)this.health.getValue()) {
         float hp = entity.method_6032();
         float abs = entity.method_6067();
         int totalHpInt = Math.round(hp + abs);
         class_124 hpColor = totalHpInt > 15 ? class_124.field_1060 : (totalHpInt > 8 ? class_124.field_1054 : class_124.field_1061);
         if (hasContent) {
            label.method_10852(class_2561.method_43470(" ").method_27692(class_124.field_1080));
         }

         label.method_10852(class_2561.method_43470(String.valueOf(totalHpInt)).method_27692(hpColor));
         if (abs > 0.0F) {
            label.method_10852(class_2561.method_43470(" (+" + Math.round(abs) + ")").method_27692(class_124.field_1065));
         }

         hasContent = true;
      }

      return hasContent ? label : null;
   }

   public List<WitherRaidTracker.ItemEntry> buildItemEntries(class_1309 entity) {
      ArrayList<WitherRaidTracker.ItemEntry> itemsList = new ArrayList(6);
      if ((Boolean)this.offhand.getValue()) {
         addItemEntry(itemsList, entity.method_6079());
      }

      if ((Boolean)this.armor.getValue()) {
         addItemEntry(itemsList, entity.method_6118(class_1304.field_6166));
         addItemEntry(itemsList, entity.method_6118(class_1304.field_6172));
         addItemEntry(itemsList, entity.method_6118(class_1304.field_6174));
         addItemEntry(itemsList, entity.method_6118(class_1304.field_6169));
      }

      if ((Boolean)this.mainhand.getValue()) {
         addItemEntry(itemsList, entity.method_6047());
      }

      return itemsList;
   }

   private static void addItemEntry(List<WitherRaidTracker.ItemEntry> list, class_1799 stack) {
      if (stack != null && !stack.method_7960()) {
         list.add(new WitherRaidTracker.ItemEntry(stack.method_7972()));
      }
   }

   private static void drawHeartTexture(class_332 context, class_2960 texture, int x, int y) {
      context.method_52706(class_10799.field_56883, texture, x, y, 9, 9);
   }

   private static boolean isClickGuiOpen() {
      return mc.field_1755 instanceof ClickGUI;
   }

   private static final class NameTagCache {
      private final long expiresAtMs;
      private final class_2561 nameLabel;
      private final int nameWidth;
      private final HealthData healthData;
      private final List<WitherRaidTracker.ItemEntry> items;
      private final int itemRowWidth;

      NameTagCache(long expiresAtMs, class_2561 nameLabel, int nameWidth, HealthData healthData, List<WitherRaidTracker.ItemEntry> items, int itemRowWidth) {
         this.expiresAtMs = expiresAtMs;
         this.nameLabel = nameLabel;
         this.nameWidth = nameWidth;
         this.healthData = healthData;
         this.items = items;
         this.itemRowWidth = itemRowWidth;
      }

      long expiresAtMs() {
         return this.expiresAtMs;
      }

      class_2561 nameLabel() {
         return this.nameLabel;
      }

      int nameWidth() {
         return this.nameWidth;
      }

      HealthData healthData() {
         return this.healthData;
      }

      List<WitherRaidTracker.ItemEntry> items() {
         return this.items;
      }

      int itemRowWidth() {
         return this.itemRowWidth;
      }
   }

   private static final class HealthData {
      private final int baseHeartCount;
      private final int fullHearts;
      private final boolean halfHeart;
      private final int emptyHearts;
      private final int absorptionFullHearts;
      private final boolean absorptionHalfHeart;
      private final int totalWidth;

      HealthData(int baseHeartCount, int fullHearts, boolean halfHeart, int emptyHearts, int absorptionFullHearts, boolean absorptionHalfHeart, int totalWidth) {
         this.baseHeartCount = baseHeartCount;
         this.fullHearts = fullHearts;
         this.halfHeart = halfHeart;
         this.emptyHearts = emptyHearts;
         this.absorptionFullHearts = absorptionFullHearts;
         this.absorptionHalfHeart = absorptionHalfHeart;
         this.totalWidth = totalWidth;
      }

      int baseHeartCount() {
         return this.baseHeartCount;
      }

      int fullHearts() {
         return this.fullHearts;
      }

      boolean halfHeart() {
         return this.halfHeart;
      }

      int emptyHearts() {
         return this.emptyHearts;
      }

      int absorptionFullHearts() {
         return this.absorptionFullHearts;
      }

      boolean absorptionHalfHeart() {
         return this.absorptionHalfHeart;
      }

      int totalWidth() {
         return this.totalWidth;
      }
   }
}
