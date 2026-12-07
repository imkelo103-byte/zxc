package com.vexon.module.misc;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_10538;
import net.minecraft.class_12079;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_7920;
import net.minecraft.class_8685;

public final class SkinChanger extends Module {
   private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10L);
   private static final HttpClient HTTP_CLIENT;
   private static volatile class_8685 overrideSkin;
   private static volatile class_12079.class_12081 overrideTexture;
   private final Setting<String> playerName = new Setting<String>("Player Name", "");
   private final AtomicInteger requestGeneration = new AtomicInteger();
   private class_10538 textureDownloader;
   private String normalizedName = "";
   private String appliedName = "";
   private long nameChangedAt;

   public SkinChanger() {
      super("SkinChanger", Category.MISC);
      this.addSetting(this.playerName);
   }

   public void onEnable() {
      super.onEnable();
      this.normalizedName = normalizeName(this.playerName.getValue());
      this.appliedName = "";
      this.nameChangedAt = System.currentTimeMillis();
      if (this.normalizedName.isEmpty()) {
         clearOverride();
      } else {
         this.applySkin(this.normalizedName);
      }
   }

   public void onDisable() {
      super.onDisable();
      this.requestGeneration.incrementAndGet();
      this.appliedName = "";
      clearOverride();
   }

   public void onTick() {
      String name = normalizeName(this.playerName.getValue());
      if (!Objects.equals(name, this.normalizedName)) {
         this.normalizedName = name;
         this.nameChangedAt = System.currentTimeMillis();
      } else if (!name.isEmpty()) {
         if (!Objects.equals(name, this.appliedName) && System.currentTimeMillis() - this.nameChangedAt >= 600L) {
            this.applySkin(name);
         }

      } else {
         if (overrideSkin != null || overrideTexture != null) {
            this.appliedName = "";
            clearOverride();
         }

      }
   }

   public static class_8685 getOverrideSkin(UUID uuid) {
      if (overrideSkin != null && uuid != null && mc != null) {
         UUID localUuid;
         if (mc.field_1724 != null) {
            localUuid = mc.field_1724.method_5667();
         } else {
            if (mc.method_1548() == null) {
               return null;
            }

            localUuid = mc.method_1548().method_44717();
         }

         return localUuid != null && localUuid.equals(uuid) ? overrideSkin : null;
      } else {
         return null;
      }
   }

   private void applySkin(String name) {
      this.appliedName = name;
      int generation = this.requestGeneration.incrementAndGet();
      CompletableFuture.supplyAsync(() -> lookupSkin(name), class_156.method_27958().method_64116("skinchanger-lookup")).thenCompose((lookup) -> {
         if (this.textureDownloader == null) {
            this.textureDownloader = new class_10538(mc.method_1487(), mc.method_1531(), (task) -> mc.execute(task));
         }

         String safeName = lookup.playerName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "");
         if (safeName.isEmpty()) {
            safeName = "player";
         }

         String var10001 = name.toLowerCase();
         class_2960 textureId = class_2960.method_60655("vexon", "skins/" + var10001 + "_" + lookup.uuid().toString().replace("-", ""));
         Path var10000 = mc.field_1697.toPath().resolve("vexon-cache").resolve("skins");
         var10001 = lookup.uuid().toString();
         Path skinPath = var10000.resolve(var10001.replace("-", "") + ".png");

         try {
            Files.createDirectories(skinPath.getParent());
         } catch (IOException var7) {
         }

         return this.textureDownloader.method_65861(textureId, skinPath, lookup.textureUrl(), true).thenApply((texture) -> new AppliedSkin(lookup, texture));
      }).whenComplete((result, throwable) -> mc.execute(() -> {
            if (generation == this.requestGeneration.get() && this.isEnabled()) {
               if (throwable == null) {
                  setOverride(result.textureAsset(), result.lookup().skinType());
                  chat("Applied skin from " + result.lookup().playerName() + ".");
               } else {
                  Throwable cause;
                  for(cause = throwable; cause.getCause() != null; cause = cause.getCause()) {
                  }

                  String message = cause.getMessage();
                  String error = message != null && !message.isBlank() ? message : cause.getClass().getSimpleName();
                  chat("Failed to apply skin for " + name + ": " + error);
               }
            } else {
               if (result != null) {
                  destroyTexture(result.textureAsset());
               }

            }
         }));
   }

   private static SkinLookup lookupSkin(String playerName) {
      try {
         JsonObject profile = fetchJson("https://api.ashcon.app/mojang/v2/user/" + URLEncoder.encode(playerName, StandardCharsets.UTF_8));
         if (profile != null && profile.has("uuid") && profile.has("textures")) {
            UUID uuid = UUID.fromString(profile.get("uuid").getAsString().replaceFirst("(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}+)", "$1-$2-$3-$4-$5"));
            JsonObject textures = profile.getAsJsonObject("textures");
            JsonObject skin = textures.getAsJsonObject("skin");
            if (skin != null && skin.has("url")) {
               String textureUrl = skin.get("url").getAsString();
               boolean slim = textures.has("slim") && textures.get("slim").getAsBoolean();
               class_7920 skinType = slim ? class_7920.field_41122 : class_7920.field_41123;
               return new SkinLookup(playerName, uuid, textureUrl, skinType);
            }
         }

         throw new IOException("Skin not found or invalid response");
      } catch (InterruptedException interrupted) {
         Thread.currentThread().interrupt();
         throw new IllegalStateException("Request interrupted", interrupted);
      } catch (IOException exception) {
         throw new IllegalStateException(exception.getMessage(), exception);
      }
   }

   private static JsonObject fetchJson(String url) throws IOException, InterruptedException {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(REQUEST_TIMEOUT).header("Accept", "application/json").header("User-Agent", "Vexon-SkinChanger").GET().build();
      HttpResponse<String> response = HTTP_CLIENT.send(request, BodyHandlers.ofString());
      int status = response.statusCode();
      if (status != 404 && status != 204) {
         if (status >= 200 && status < 300) {
            String body = (String)response.body();
            return body != null && !body.isBlank() ? JsonParser.parseString(body).getAsJsonObject() : null;
         } else {
            throw new IOException("HTTP " + status);
         }
      } else {
         return null;
      }
   }

   private static synchronized void setOverride(class_12079.class_12081 texture, class_7920 skinType) {
      destroyTexture(overrideTexture);
      overrideTexture = texture;
      overrideSkin = class_8685.method_74884(texture, (class_12079.class_12081)null, (class_12079.class_12081)null, skinType);
   }

   private static synchronized void clearOverride() {
      destroyTexture(overrideTexture);
      overrideTexture = null;
      overrideSkin = null;
   }

   private static void destroyTexture(class_12079.class_12081 texture) {
      if (texture != null && mc != null) {
         try {
            mc.method_1531().method_4615(texture.comp_3627());
         } catch (Throwable var3) {
         }

         try {
            if (!texture.comp_3626().equals(texture.comp_3627())) {
               mc.method_1531().method_4615(texture.comp_3626());
            }
         } catch (Throwable var2) {
         }

      }
   }

   private static void chat(String message) {
      if (mc != null && mc.field_1705 != null) {
         try {
            mc.field_1705.method_1743().method_1812(class_2561.method_43470("[SkinChanger] " + message));
         } catch (Throwable var2) {
         }

      }
   }

   private static String normalizeName(String name) {
      return name == null ? "" : name.trim();
   }

   static {
      HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(REQUEST_TIMEOUT).followRedirects(Redirect.NORMAL).build();
   }

   private static final class SkinLookup {
      private final String name;
      private final UUID uuid;
      private final String textureUrl;
      private final class_7920 skinType;

      SkinLookup(String name, UUID uuid, String textureUrl, class_7920 skinType) {
         this.name = name;
         this.uuid = uuid;
         this.textureUrl = textureUrl;
         this.skinType = skinType;
      }

      String playerName() {
         return this.name;
      }

      UUID uuid() {
         return this.uuid;
      }

      String textureUrl() {
         return this.textureUrl;
      }

      class_7920 skinType() {
         return this.skinType;
      }
   }

   private static final class AppliedSkin {
      private final SkinLookup lookup;
      private final class_12079.class_12081 textureAsset;

      AppliedSkin(SkinLookup lookup, class_12079.class_12081 textureAsset) {
         this.lookup = lookup;
         this.textureAsset = textureAsset;
      }

      SkinLookup lookup() {
         return this.lookup;
      }

      class_12079.class_12081 textureAsset() {
         return this.textureAsset;
      }
   }
}
