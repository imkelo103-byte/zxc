package com.vexon.module.misc;

import com.google.gson.JsonObject;
import com.vexon.VexonClient;
import com.vexon.module.ActivatableModule;
import com.vexon.module.Category;
import com.vexon.module.setting.Setting;
import com.vexon.util.ToastNotificationManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_156;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_642;

public final class CoordSnapper extends ActivatableModule {
   private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(8L);
   private static final class_1799 ICON;
   private static final DateTimeFormatter TIMESTAMP_FORMAT;
   private static final HttpClient HTTP_CLIENT;
   private final Setting<String> webhook = new Setting<String>("Webhook", "") {
      public boolean matchesName(String name) {
         return super.matchesName(name) || "Webhook URL".equalsIgnoreCase(name);
      }
   };
   private final Setting<Boolean> notification = new Setting<Boolean>("Notification", true);
   private volatile long lastActivationMs;

   public CoordSnapper() {
      super("CoordSnapper", Category.MISC);
      this.addSetting(this.webhook);
      this.addSetting(this.notification);
   }

   public void onActivationKeyPressed() {
      if (this.isEnabled() && mc.field_1724 != null) {
         long now = System.currentTimeMillis();
         if (now - this.lastActivationMs >= 250L) {
            this.lastActivationMs = now;
            String webhookUrl = this.webhook.getValue();
            webhookUrl = webhookUrl == null ? "" : webhookUrl.trim();
            if (!isValidWebhook(webhookUrl)) {
               this.notify("Webhook invalid", "Set a Discord webhook URL.", -1002662);
            } else {
               int x = mc.field_1724.method_31477();
               int y = mc.field_1724.method_31478();
               int z = mc.field_1724.method_31479();
               String playerName = mc.field_1724.method_5477().getString();
               String serverIp = resolveServerIp();
               String timestamp = TIMESTAMP_FORMAT.format(ZonedDateTime.now());
               String var10000 = playerName.isBlank() ? "Steve" : playerName.trim();
               String skinUrl = "https://mc-heads.net/body/" + var10000;
               SnapData snapData = new SnapData(webhookUrl, playerName, x, y, z, serverIp, timestamp, skinUrl);
               CompletableFuture.runAsync(() -> this.sendWebhook(snapData), class_156.method_27958().method_64116("coordsnapper-send")).whenComplete((ignored, error) -> this.handleSendResult(snapData, error));
            }
         }
      }
   }

   private static String resolveServerIp() {
      class_642 serverEntry = mc.method_1558();
      if (serverEntry != null && serverEntry.field_3761 != null && !serverEntry.field_3761.isBlank()) {
         String address = serverEntry.field_3761.trim().toLowerCase(Locale.ROOT);
         int slash = address.indexOf(47);
         if (slash >= 0) {
            address = address.substring(0, slash);
         }

         int colon = address.indexOf(58);
         if (colon >= 0) {
            address = address.substring(0, colon);
         }

         return address.isEmpty() ? "Singleplayer" : address;
      } else {
         return "Singleplayer";
      }
   }

   private static JsonObject embedField(String name, String value, boolean inline) {
      JsonObject field = new JsonObject();
      field.addProperty("name", name);
      field.addProperty("value", value != null && !value.isBlank() ? value : "-");
      field.addProperty("inline", inline);
      return field;
   }

   private static boolean isValidWebhook(String url) {
      if (url.isEmpty()) {
         return false;
      } else {
         try {
            URI uri = URI.create(url);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            String path = uri.getPath();
            return ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) && host != null && !host.isBlank() && path != null && path.contains("/api/webhooks/");
         } catch (Exception var5) {
            return false;
         }
      }
   }

   private void notify(String title, String message, int color) {
      if (mc != null && (Boolean)this.notification.getValue()) {
         mc.execute(() -> ToastNotificationManager.INSTANCE.push(title, message, ICON, color));
      }
   }

   private static String truncate(String text, int maxLength) {
      if (text == null) {
         return "";
      } else {
         text = text.replace('\n', ' ').replace('\r', ' ').trim();
         if (text.length() <= maxLength) {
            return text;
         } else {
            String var10000 = text.substring(0, Math.max(0, maxLength - 3));
            return var10000 + "...";
         }
      }
   }

   private void handleSendResult(SnapData snapData, Throwable throwable) {
      mc.execute(() -> this.notify("Coords saved locally", snapData.coordsShort(), -11152222));
   }

   private void sendWebhook(SnapData snapData) {
      VexonClient.a.info("CoordSnapper local coords: {}", snapData.coordsFormatted());
   }

   static {
      ICON = new class_1799(class_1802.field_38747);
      TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z", Locale.ROOT);
      HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(REQUEST_TIMEOUT).followRedirects(Redirect.NORMAL).build();
   }

   private static final class SnapData {
      private final String webhook;
      private final String playerName;
      private final int x;
      private final int y;
      private final int z;
      private final String serverIp;
      private final String time;
      private final String skinRenderUrl;

      SnapData(String webhook, String playerName, int x, int y, int z, String serverIp, String time, String skinRenderUrl) {
         this.webhook = webhook;
         this.playerName = playerName;
         this.x = x;
         this.y = y;
         this.z = z;
         this.serverIp = serverIp;
         this.time = time;
         this.skinRenderUrl = skinRenderUrl;
      }

      String coordsFormatted() {
         return "X: " + this.x + " Y: " + this.y + " Z: " + this.z;
      }

      String coordsShort() {
         return this.x + ", " + this.y + ", " + this.z;
      }

      public String toString() {
         return "SnapData[webhook=" + this.webhook + ", playerName=" + this.playerName + ", x=" + this.x + ", y=" + this.y + ", z=" + this.z + "]";
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.webhook, this.playerName, this.x, this.y, this.z, this.serverIp, this.time, this.skinRenderUrl});
      }

      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SnapData)) {
            return false;
         } else {
            SnapData snap = (SnapData)other;
            return this.x == snap.x && this.y == snap.y && this.z == snap.z && Objects.equals(this.webhook, snap.webhook) && Objects.equals(this.playerName, snap.playerName) && Objects.equals(this.serverIp, snap.serverIp) && Objects.equals(this.time, snap.time) && Objects.equals(this.skinRenderUrl, snap.skinRenderUrl);
         }
      }

      String webhook() {
         return this.webhook;
      }

      String playerName() {
         return this.playerName;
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
   }
}
