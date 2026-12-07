package com.vexon.module.donut;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.vexon.VexonClient;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.client.Friends;
import com.vexon.module.setting.Setting;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_1268;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_3965;
import net.minecraft.class_642;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_7924;

public final class SpawnerProtect extends Module {
   private static final Duration HTTP_TIMEOUT = Duration.ofSeconds(8L);
   private static final DateTimeFormatter TIME_FORMATTER;
   private static final HttpClient HTTP_CLIENT;
   private final Setting<Integer> criticalDistance = new Setting<Integer>("Critical Distance", 5, 1, 20);
   private final Setting<String> webhook = new Setting<String>("Webhook", "") {
      public boolean matchesName(String name) {
         return super.matchesName(name) || "Webhook URL".equalsIgnoreCase(name);
      }
   };
   private class_2338 targetSpawnerPos;
   private boolean webhookInProgress;
   private int breakAttempts;

   public SpawnerProtect() {
      super("SpawnerProtect", Category.VISUALS);
      this.addSetting(this.criticalDistance);
      this.addSetting(this.webhook);
   }

   public void onEnable() {
      this.targetSpawnerPos = null;
      this.webhookInProgress = false;
      this.breakAttempts = 0;
      if (!hasSilkTouchPickaxeInHotbar()) {
         this.disconnectWithMessage("Need a Silk Touch pickaxe in hotbar");
      }

   }

   public void onDisable() {
      this.stopMining();
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null) {
         if (!this.webhookInProgress) {
            if (!hasSilkTouchPickaxeInHotbar()) {
               this.disconnectWithMessage("Need a Silk Touch pickaxe in hotbar");
            } else {
               int criticalDist = (Integer)this.criticalDistance.getValue();
               double criticalDistSquared = (double)criticalDist * (double)2.0F;
               boolean hasAnyEnemy = false;
               boolean hasCriticalThreat = false;
               class_1657 threatPlayer = null;
               double threatDistance = (double)-1.0F;

               for(class_1657 player : mc.field_1687.method_18456()) {
                  if (player != mc.field_1724 && !player.method_7325() && !player.method_5722(mc.field_1724) && (!Friends.isSpawnerProtect() || !Friends.isFriend(player.method_5477().getString()))) {
                     hasAnyEnemy = true;
                     double distSquared = mc.field_1724.method_5858(player);
                     if (!(distSquared > criticalDistSquared)) {
                        hasCriticalThreat = true;
                        threatDistance = Math.sqrt(distSquared);
                        threatPlayer = player;
                        break;
                     }
                  }
               }

               ThreatState threatState = new ThreatState(hasAnyEnemy, hasCriticalThreat, threatPlayer, threatDistance);
               if (threatState.hasCriticalThreat()) {
                  double distance = threatState.distance();
                  class_1657 threat = threatState.threat();
                  String webhookUrl = trimWebhookUrl(this.webhook.getValue());
                  String threatName = threat != null ? threat.method_5477().getString() : "Unknown";
                  this.sendWebhookAndDisconnect(new WebhookPayload(webhookUrl, "[SpawnerProtect]", threatName + " came too close.", 14838378, mc.field_1724.method_5477().getString(), threatName, String.format(Locale.ROOT, "%.1f", distance), countSpawnersInInventory(), false, getServerHost(), TIME_FORMATTER.format(LocalTime.now()), "https://mc-heads.net/body/" + sanitizePlayerName(threatName), "Enemy within critical distance"));
               } else if (!threatState.hasAnyEnemy()) {
                  this.stopMining();
               } else {
                  int pickaxeSlot = findSilkTouchPickaxeSlot();
                  if (pickaxeSlot == -1) {
                     this.disconnectWithMessage("Need a Silk Touch pickaxe in hotbar");
                  } else {
                     if (pickaxeSlot >= 0 && pickaxeSlot < 9 && mc.field_1724.method_31548().method_67532() != pickaxeSlot) {
                        mc.field_1724.method_31548().method_61496(pickaxeSlot);
                     }

                     mc.field_1690.field_1832.method_23481(true);
                     mc.field_1724.method_5660(true);
                     if (this.targetSpawnerPos == null || !isSpawnerBlock(this.targetSpawnerPos) || !mc.field_1724.method_56093(this.targetSpawnerPos, (double)5.0F)) {
                        ArrayList<class_2338> spawnerCandidates = new ArrayList();
                        class_2338 playerPos = mc.field_1724.method_24515();

                        for(int dx = -32; dx <= 32; ++dx) {
                           for(int dy = -32; dy <= 32; ++dy) {
                              for(int dz = -32; dz <= 32; ++dz) {
                                 if (dx * dx + dy * dy + dz * dz <= 1024) {
                                    class_2338 candidate = playerPos.method_10069(dx, dy, dz);
                                    if (isSpawnerBlock(candidate) && mc.field_1724.method_56093(candidate, (double)5.0F)) {
                                       spawnerCandidates.add(candidate.method_10062());
                                    }
                                 }
                              }
                           }
                        }

                        this.targetSpawnerPos = (class_2338)spawnerCandidates.stream().min(Comparator.comparingDouble(this::distanceSquaredToSpawner)).orElse((Object)null);
                        if (this.targetSpawnerPos == null) {
                           String webhookUrl = trimWebhookUrl(this.webhook.getValue());
                           this.sendWebhookAndDisconnect(new WebhookPayload(webhookUrl, "[SpawnerProtect]", "All your spawners have been collected.", 5624994, mc.field_1724.method_5477().getString(), "", "", countSpawnersInInventory(), true, getServerHost(), TIME_FORMATTER.format(LocalTime.now()), "https://mc-heads.net/body/" + sanitizePlayerName(mc.field_1724.method_5477().getString()), "SpawnerProtect finished"));
                           return;
                        }
                     }

                     class_2338 spawnerPos = this.targetSpawnerPos;
                     class_243 lookVec = mc.field_1724.method_33571().method_1020(class_243.method_24953(spawnerPos));
                     class_2350 facing = class_2350.method_10142(lookVec.field_1352, lookVec.field_1351, lookVec.field_1350);
                     class_243 eyePos = mc.field_1724.method_33571();
                     class_243 spawnerCenter = class_243.method_24953(spawnerPos);
                     double offsetX = spawnerCenter.field_1352 - eyePos.field_1352;
                     double offsetY = spawnerCenter.field_1351 - eyePos.field_1351;
                     double offsetZ = spawnerCenter.field_1350 - eyePos.field_1350;
                     double horizontalDist = Math.sqrt(offsetX * offsetX + offsetZ * offsetZ);
                     float yaw = (float)(Math.toDegrees(Math.atan2(offsetZ, offsetX)) - (double)90.0F);
                     float pitch = (float)(-Math.toDegrees(Math.atan2(offsetY, horizontalDist)));
                     mc.field_1724.method_36456(yaw);
                     mc.field_1724.method_36457(pitch);
                     mc.field_1765 = new class_3965(spawnerCenter, facing, spawnerPos, false);
                     mc.field_1761.method_2902(this.targetSpawnerPos, facing);
                     mc.field_1687.method_74254(this.targetSpawnerPos, facing);
                     mc.field_1724.method_6104(class_1268.field_5808);
                     if (!isSpawnerBlock(this.targetSpawnerPos)) {
                        ++this.breakAttempts;
                        this.targetSpawnerPos = null;
                     }

                  }
               }
            }
         }
      }
   }

   private static boolean hasSilkTouchPickaxeInHotbar() {
      return findSilkTouchPickaxeSlot() != -1;
   }

   private static int findSilkTouchPickaxeSlot() {
      for(int slot = 0; slot < 9; ++slot) {
         if (isSilkTouchPickaxe(mc.field_1724.method_31548().method_5438(slot))) {
            return slot;
         }
      }

      return -1;
   }

   private static boolean isSilkTouchPickaxe(class_1799 stack) {
      if (stack != null && !stack.method_7960()) {
         if (!class_7923.field_41178.method_10221(stack.method_7909()).method_12832().endsWith("_pickaxe")) {
            return false;
         } else {
            class_6880<class_1887> silkTouch = mc.field_1687.method_30349().method_30530(class_7924.field_41265).method_46747(class_1893.field_9099);
            return class_1890.method_8225(silkTouch, stack) > 0;
         }
      } else {
         return false;
      }
   }

   private static boolean isSpawnerBlock(class_2338 pos) {
      return mc.field_1687 != null && mc.field_1687.method_8320(pos).method_27852(class_2246.field_10260);
   }

   private void stopMining() {
      this.targetSpawnerPos = null;
      if (mc.field_1761 != null && mc.field_1761.method_2923()) {
         mc.field_1761.method_2925();
      }

      if (mc.field_1724 != null) {
         mc.field_1690.field_1832.method_23481(false);
         mc.field_1724.method_5660(false);
      }

   }

   private void sendWebhookAndDisconnect(WebhookPayload payload) {
      this.stopMining();
      if (!isValidDiscordWebhook(trimWebhookUrl(this.webhook.getValue()))) {
         this.webhookInProgress = false;
         this.disconnectWithMessage(payload.disconnectReason());
      } else {
         this.webhookInProgress = true;
         CompletableFuture.runAsync(() -> {
            JsonObject root = new JsonObject();
            root.addProperty("username", "SpawnerProtect");
            JsonObject embed = new JsonObject();
            embed.addProperty("title", payload.title());
            embed.addProperty("description", payload.description());
            embed.addProperty("color", payload.color());
            JsonArray fields = new JsonArray();
            fields.add(createEmbedField("Player", payload.playerName(), false));
            fields.add(createEmbedField("Time", payload.time(), true));
            fields.add(createEmbedField("Server", payload.serverIp(), true));
            fields.add(createEmbedField("All spawners mined", payload.allMined() ? "✅ Yes" : "❌ No", false));
            fields.add(createEmbedField("Spawners in bag", payload.spawnersInInventory() + " spawners", false));
            if (!payload.threatName().isBlank()) {
               fields.add(createEmbedField("Threat", payload.threatName() + " (" + payload.distance() + " blocks)", false));
            }

            embed.add("fields", fields);
            JsonObject thumbnail = new JsonObject();
            thumbnail.addProperty("url", payload.skinRenderUrl());
            embed.add("thumbnail", thumbnail);
            JsonArray embeds = new JsonArray();
            embeds.add(embed);
            root.add("embeds", embeds);
            String webhookUrl = payload.webhook();
            URI uri = URI.create(webhookUrl);
            String query = uri.getQuery();
            URI requestUri = query != null && !query.isBlank() ? (query.contains("wait=") ? uri : URI.create(webhookUrl + "&wait=true")) : URI.create(webhookUrl + "?wait=true");
            HttpRequest request = HttpRequest.newBuilder(requestUri).timeout(HTTP_TIMEOUT).header("Content-Type", "application/json").header("Accept", "application/json").header("User-Agent", "Vexon-CoordSnapper").POST(BodyPublishers.ofString(root.toString())).build();

            try {
               HttpResponse<String> response = HTTP_CLIENT.send(request, BodyHandlers.ofString());
               int statusCode = response.statusCode();
               if (statusCode >= 200 && statusCode < 300) {
                  VexonClient.a.info("SpawnerProtect webhook sent");
               } else {
                  String body = (String)response.body();
                  if (body != null && !body.isBlank()) {
                     VexonClient.a.warn("SpawnerProtect webhook rejected with status {} and body {}", statusCode, truncate(body, 240));
                     throw new IllegalStateException("HTTP " + statusCode + ": " + truncate(body, 120));
                  } else {
                     VexonClient.a.warn("SpawnerProtect webhook rejected with status {}", statusCode);
                     throw new IllegalStateException("HTTP " + statusCode);
                  }
               }
            } catch (Exception exception) {
               VexonClient.a.error("SpawnerProtect webhook request failed", exception);
               throw new IllegalStateException("Webhook request failed", exception);
            }
         }, class_156.method_27958().method_64116("coordsnapper-send")).whenComplete((void_, throwable) -> mc.execute(() -> {
               if (throwable != null) {
                  VexonClient.a.error("SpawnerProtect webhook failed", throwable);
               }

               this.webhookInProgress = false;
               this.disconnectWithMessage(payload.disconnectReason());
               mc.method_1592();
            }));
      }
   }

   private static JsonObject createEmbedField(String name, String value, boolean inline) {
      JsonObject field = new JsonObject();
      field.addProperty("name", name);
      field.addProperty("value", value != null && !value.isBlank() ? value : "-");
      field.addProperty("inline", inline);
      return field;
   }

   private static String getServerHost() {
      class_642 server = mc.method_1558();
      if (server != null && server.field_3761 != null && !server.field_3761.isBlank()) {
         String host = stripServerPort(server.field_3761);
         return host.isEmpty() ? "Singleplayer" : host;
      } else {
         return "Singleplayer";
      }
   }

   private static String stripServerPort(String address) {
      String normalized = address == null ? "" : address.trim().toLowerCase(Locale.ROOT);
      int slashIndex = normalized.indexOf(47);
      if (slashIndex >= 0) {
         normalized = normalized.substring(0, slashIndex);
      }

      int colonIndex = normalized.indexOf(58);
      if (colonIndex >= 0) {
         normalized = normalized.substring(0, colonIndex);
      }

      return normalized;
   }

   private static String trimWebhookUrl(String url) {
      return url == null ? "" : url.trim();
   }

   private static String sanitizePlayerName(String name) {
      return name != null && !name.isBlank() ? name.trim() : "Steve";
   }

   private static boolean isValidDiscordWebhook(String webhookUrl) {
      if (webhookUrl.isEmpty()) {
         return false;
      } else {
         try {
            URI uri = URI.create(webhookUrl);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            String path = uri.getPath();
            return ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) && host != null && !host.isBlank() && path != null && path.contains("/api/webhooks/");
         } catch (Exception var5) {
            return false;
         }
      }
   }

   private static String truncate(String text, int maxLength) {
      if (text == null) {
         return "";
      } else {
         String trimmed = text.replace('\n', ' ').replace('\r', ' ').trim();
         if (trimmed.length() <= maxLength) {
            return trimmed;
         } else {
            String var10000 = trimmed.substring(0, Math.max(0, maxLength - 3));
            return var10000 + "...";
         }
      }
   }

   private static int countSpawnersInInventory() {
      int count = 0;

      for(int slot = 0; slot < mc.field_1724.method_31548().method_5439(); ++slot) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (!stack.method_7960() && stack.method_31574(class_2246.field_10260.method_8389())) {
            count += stack.method_7947();
         }
      }

      return count;
   }

   private void disconnectWithMessage(String message) {
      if (mc.method_1562() != null && mc.method_1562().method_48296() != null) {
         mc.method_1562().method_48296().method_10747(class_2561.method_43470(message));
      }

      this.setEnabled(false);
   }

   private double distanceSquaredToSpawner(class_2338 pos) {
      return mc.field_1724.method_5707(class_243.method_24953(pos));
   }

   static {
      TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
      HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(HTTP_TIMEOUT).followRedirects(Redirect.NORMAL).build();
   }

   static final class ThreatState {
      private final boolean hasAnyEnemy;
      private final boolean hasCriticalThreat;
      private final class_1657 threat;
      private final double distance;

      ThreatState(boolean hasAnyEnemy, boolean hasCriticalThreat, class_1657 threat, double distance) {
         this.hasAnyEnemy = hasAnyEnemy;
         this.hasCriticalThreat = hasCriticalThreat;
         this.threat = threat;
         this.distance = distance;
      }

      public String toString() {
         return "ThreatState{hasAnyEnemy=" + this.hasAnyEnemy + ", hasCriticalThreat=" + this.hasCriticalThreat + ", distance=" + this.distance + "}";
      }

      public int hashCode() {
         return Boolean.hashCode(this.hasAnyEnemy) * 31 + Boolean.hashCode(this.hasCriticalThreat);
      }

      public boolean equals(Object other) {
         if (!(other instanceof ThreatState that)) {
            return false;
         } else {
            return this.hasAnyEnemy == that.hasAnyEnemy && this.hasCriticalThreat == that.hasCriticalThreat && this.distance == that.distance && this.threat == that.threat;
         }
      }

      boolean hasAnyEnemy() {
         return this.hasAnyEnemy;
      }

      boolean hasCriticalThreat() {
         return this.hasCriticalThreat;
      }

      class_1657 threat() {
         return this.threat;
      }

      double distance() {
         return this.distance;
      }
   }

   static final class WebhookPayload {
      private final String webhook;
      private final String title;
      private final String description;
      private final int color;
      private final String playerName;
      private final String threatName;
      private final String distance;
      private final int spawnersInInventory;
      private final boolean allMined;
      private final String serverIp;
      private final String time;
      private final String skinRenderUrl;
      private final String disconnectReason;

      WebhookPayload(String webhook, String title, String description, int color, String playerName, String threatName, String distance, int spawnersInInventory, boolean allMined, String serverIp, String time, String skinRenderUrl, String disconnectReason) {
         this.webhook = webhook;
         this.title = title;
         this.description = description;
         this.color = color;
         this.playerName = playerName;
         this.threatName = threatName;
         this.distance = distance;
         this.spawnersInInventory = spawnersInInventory;
         this.allMined = allMined;
         this.serverIp = serverIp;
         this.time = time;
         this.skinRenderUrl = skinRenderUrl;
         this.disconnectReason = disconnectReason;
      }

      public String toString() {
         return this.description;
      }

      public int hashCode() {
         return this.webhook.hashCode();
      }

      public boolean equals(Object other) {
         if (!(other instanceof WebhookPayload that)) {
            return false;
         } else {
            return this.webhook.equals(that.webhook) && this.description.equals(that.description);
         }
      }

      String webhook() {
         return this.webhook;
      }

      String title() {
         return this.title;
      }

      String description() {
         return this.description;
      }

      int color() {
         return this.color;
      }

      String playerName() {
         return this.playerName;
      }

      String threatName() {
         return this.threatName;
      }

      String distance() {
         return this.distance;
      }

      int spawnersInInventory() {
         return this.spawnersInInventory;
      }

      boolean allMined() {
         return this.allMined;
      }

      String serverIp() {
         return this.serverIp;
      }

      String time() {
         return this.time;
      }

      String skinRenderUrl() {
         return this.skinRenderUrl;
      }

      String disconnectReason() {
         return this.disconnectReason;
      }
   }
}
