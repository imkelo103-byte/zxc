package com.vexon.module.client;

import com.vexon.gui.ConfigShareScreen;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.ModuleManager;
import com.vexon.module.setting.Setting;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.class_310;

public final class ConfigShare extends Module {
   private static ConfigShare instance;
   public volatile String lastCode = "";
   public volatile String lastError = "";
   public volatile boolean uploading = false;
   public volatile boolean downloading = false;

   public ConfigShare() {
      super("Config Share", Category.CLIENT);
      instance = this;
   }

   public void onEnable() {
      class_310 client = class_310.method_1551();
      if (client != null) {
         client.execute(() -> {
            client.method_1507(new ConfigShareScreen());
            this.setEnabled(false);
         });
      }

   }

   public static ConfigShare getInstance() {
      return instance;
   }

   public void uploadConfig(Runnable onComplete) {
      this.uploading = true;
      this.lastCode = "";
      this.lastError = "";
      (new Thread(() -> {
         try {
            String payload = serializeModules();
            ByteArrayOutputStream compressed = new ByteArrayOutputStream();
            GZIPOutputStream gzip = new GZIPOutputStream(compressed);

            try {
               gzip.write(payload.getBytes(StandardCharsets.UTF_8));
            } catch (Throwable var20) {
               try {
                  gzip.close();
               } catch (Throwable var19) {
                  var20.addSuppressed(var19);
               }

               throw var20;
            }

            gzip.close();
            String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(compressed.toByteArray());
            HttpURLConnection connection = (HttpURLConnection)(new URI("https://dpaste.com/api/v2/")).toURL().openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setConnectTimeout(6000);
            connection.setReadTimeout(6000);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            String form = "content=" + URLEncoder.encode(encoded, StandardCharsets.UTF_8) + "&syntax=text&expiry_days=365";
            OutputStream output = connection.getOutputStream();

            try {
               output.write(form.getBytes(StandardCharsets.UTF_8));
            } catch (Throwable var21) {
               if (output != null) {
                  try {
                     output.close();
                  } catch (Throwable var18) {
                     var21.addSuppressed(var18);
                  }
               }

               throw var21;
            }

            if (output != null) {
               output.close();
            }

            String response = (new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8)).trim();
            connection.disconnect();
            String pasteCode = response.replaceAll("https?://dpaste\\.com/", "").replace("/", "").trim();
            this.lastCode = pasteCode;
            class_310 client = class_310.method_1551();
            if (client != null) {
               client.execute(() -> copyToClipboard(client, pasteCode));
            }
         } catch (Exception exception) {
            this.lastError = "Upload failed: " + exception.getMessage();
         } finally {
            this.uploading = false;
            class_310 client = class_310.method_1551();
            if (onComplete != null && client != null) {
               client.execute(onComplete);
            }

         }

      }, "vexon-config-export")).start();
   }

   public void downloadConfig(String code, Runnable onComplete) {
      this.downloading = true;
      this.lastError = "";
      (new Thread(() -> {
         try {
            String pasteId = code.trim().replaceAll("\\s+", "");
            if (!pasteId.isEmpty()) {
               HttpURLConnection connection = (HttpURLConnection)(new URI("https://dpaste.com/" + pasteId + ".txt")).toURL().openConnection();
               connection.setConnectTimeout(6000);
               connection.setReadTimeout(6000);
               String content = (new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8)).trim();
               connection.disconnect();
               byte[] compressed = decodeBase64(content);
               if (compressed == null) {
                  this.lastError = "Invalid code!";
                  return;
               }

               String configData = decompress(compressed);
               if (configData == null) {
                  this.lastError = "Invalid code!";
                  return;
               }

               applyConfigData(configData);
               ModuleManager.INSTANCE.saveConfig();
               return;
            }

            this.lastError = "Enter a code first!";
         } catch (Exception exception) {
            this.lastError = "Load error: " + exception.getMessage();
            return;
         } finally {
            this.downloading = false;
            class_310 clientxx = class_310.method_1551();
            if (onComplete != null && clientxx != null) {
               clientxx.execute(onComplete);
            }

         }

      }, "vexon-config-import")).start();
   }

   private static String serializeModules() {
      StringBuilder builder = new StringBuilder();

      for(Module module : ModuleManager.INSTANCE.getModules()) {
         if (!(module instanceof ConfigShare)) {
            builder.append(encodeB64(module.getName())).append(':').append(module.isEnabled() ? "1" : "0").append(':').append(module.getBind()).append(':');
            StringBuilder settingsStr = new StringBuilder();

            for(Setting<?> setting : module.getSettings()) {
               String val = ModuleManager.serializeSetting(setting);
               if (val != null) {
                  if (!settingsStr.isEmpty()) {
                     settingsStr.append(';');
                  }

                  settingsStr.append(encodeB64(setting.getName())).append('=').append(encodeB64(val));
               }
            }

            builder.append(settingsStr.toString());
            builder.append('\n');
         }
      }

      return builder.toString();
   }

   private static void applyConfigData(String configData) {
      for(String line : configData.split("\n")) {
         if (!line.isBlank()) {
            String[] parts = line.split(":", 4);
            if (parts.length >= 3) {
               String moduleName = decodeB64(parts[0]);
               Module module = ModuleManager.INSTANCE.getModuleByName(moduleName);
               if (module != null) {
                  boolean enabled = parts[1].equals("1");
                  if (enabled != module.isEnabled()) {
                     module.setEnabled(enabled);
                  }

                  try {
                     module.setBind(Integer.parseInt(parts[2]));
                  } catch (Exception var19) {
                  }

                  if (parts.length >= 4 && !parts[3].isEmpty()) {
                     String[] settings = parts[3].split(";");

                     for(String sPair : settings) {
                        String[] kv = sPair.split("=", 2);
                        if (kv.length == 2) {
                           String sName = decodeB64(kv[0]);
                           String sVal = decodeB64(kv[1]);

                           for(Setting<?> setting : module.getSettings()) {
                              if (setting.matchesName(sName)) {
                                 ModuleManager.applySettingValue(setting, sVal);
                                 break;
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

   private static String encodeB64(String val) {
      return Base64.getUrlEncoder().withoutPadding().encodeToString(val.getBytes(StandardCharsets.UTF_8));
   }

   private static String decodeB64(String val) {
      try {
         return new String(Base64.getUrlDecoder().decode(val), StandardCharsets.UTF_8);
      } catch (Exception var2) {
         return val;
      }
   }

   private static byte[] decodeBase64(String content) {
      try {
         return Base64.getUrlDecoder().decode(content);
      } catch (Exception var3) {
         try {
            return Base64.getDecoder().decode(content);
         } catch (Exception var2) {
            return null;
         }
      }
   }

   private static String decompress(byte[] compressed) {
      try {
         GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(compressed));

         String var2;
         try {
            var2 = new String(gzip.readAllBytes(), StandardCharsets.UTF_8);
         } catch (Throwable var5) {
            try {
               gzip.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }

            throw var5;
         }

         gzip.close();
         return var2;
      } catch (Exception var6) {
         return null;
      }
   }

   private static void copyToClipboard(class_310 client, String text) {
      client.field_1774.method_1455(text);
   }
}
