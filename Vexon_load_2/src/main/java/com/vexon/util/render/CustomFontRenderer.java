package com.vexon.util.render;

import com.vexon.util.render.shader.TextureShader;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.RectangularShape;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class CustomFontRenderer {
   public static final CustomFontRenderer INSTANCE = new CustomFontRenderer();
   private Font font;
   private boolean fontLoaded;
   private final AtomicInteger textureCounter = new AtomicInteger(0);
   private static volatile int clipBottom = -1;
   private final LinkedHashMap<String, CachedGlyph> glyphCache = new LinkedHashMap<String, CachedGlyph>() {
      protected boolean removeEldestEntry(Map.Entry<String, CachedGlyph> eldest) {
         if (this.size() <= 300) {
            return false;
         } else {
            class_310 client = class_310.method_1551();
            if (client != null) {
               try {
                  client.method_1531().method_4615(((CachedGlyph)eldest.getValue()).textureId);
               } catch (Exception var4) {
               }
            } else {
               ((CachedGlyph)eldest.getValue()).texture.close();
            }

            return true;
         }
      }
   };

   private CustomFontRenderer() {
   }

   public static void setClipBottom(int bottomY) {
      clipBottom = bottomY;
   }

   public static void clearClip() {
      clipBottom = -1;
   }

   private void ensureFontLoaded() {
      if (!this.fontLoaded) {
         this.fontLoaded = true;

         try {
            label53: {
               InputStream inputStream = CustomFontRenderer.class.getResourceAsStream("/assets/vexon/font/inter.ttf");

               label44: {
                  try {
                     if (inputStream != null) {
                        this.font = Font.createFont(0, inputStream).deriveFont(0, 16.0F);
                        break label44;
                     }
                  } catch (Throwable var5) {
                     if (inputStream != null) {
                        try {
                           inputStream.close();
                        } catch (Throwable var4) {
                           var5.addSuppressed(var4);
                        }
                     }

                     throw var5;
                  }

                  if (inputStream != null) {
                     inputStream.close();
                  }
                  break label53;
               }

               if (inputStream != null) {
                  inputStream.close();
               }

               return;
            }
         } catch (Exception var6) {
         }

         this.font = new Font("SansSerif", 0, 16);
      }
   }

   private CachedGlyph loadGlyph(String text) {
      this.ensureFontLoaded();
      Graphics2D measureGraphics = (new BufferedImage(1, 1, 2)).createGraphics();
      measureGraphics.setFont(this.font);
      FontRenderContext fontContext = measureGraphics.getFontRenderContext();
      RectangularShape bounds = this.font.getStringBounds(text, fontContext);
      measureGraphics.dispose();
      int width = Math.max(1, (int)Math.ceil(bounds.getWidth()) + 6);
      int height = Math.max(1, (int)Math.ceil((double)((float)this.font.getSize() * 1.3F)));
      BufferedImage image = new BufferedImage(width, height, 2);
      Graphics2D graphics = image.createGraphics();
      graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
      graphics.setFont(this.font);
      graphics.setColor(Color.WHITE);
      graphics.drawString(text, 1, this.font.getSize() - 1);
      graphics.dispose();

      class_1011 nativeImage;
      try {
         ByteArrayOutputStream output = new ByteArrayOutputStream();
         ImageIO.write(image, "PNG", output);
         nativeImage = class_1011.method_4309(new ByteArrayInputStream(output.toByteArray()));
      } catch (Exception var12) {
         return null;
      }

      class_2960 textureId = class_2960.method_60655("vexon", "awt_" + this.textureCounter.getAndIncrement());
      class_1043 texture = new class_1043(() -> "awt_font", nativeImage);
      class_310.method_1551().method_1531().method_4616(textureId, texture);
      return new CachedGlyph(texture, textureId, width / 2, height / 2);
   }

   public int getWidth(String text) {
      if (text != null && !text.isEmpty()) {
         this.ensureFontLoaded();
         Graphics2D graphics = (new BufferedImage(1, 1, 2)).createGraphics();
         graphics.setFont(this.font);
         int width = graphics.getFontMetrics().stringWidth(text) / 2;
         graphics.dispose();
         return width;
      } else {
         return 0;
      }
   }

   public void drawString(class_332 context, String text, float x, float y, int color) {
      if (text != null && !text.isEmpty()) {
         if (clipBottom < 0 || !(y >= (float)clipBottom)) {
            CachedGlyph glyph = (CachedGlyph)this.glyphCache.computeIfAbsent(text, this::loadGlyph);
            if (glyph != null && glyph.texture.method_71659() != null) {
               TextureShader.drawWH(Render2DUtility.createProjection(context), x, y, (float)glyph.drawWidth, (float)glyph.drawHeight, glyph.texture.method_71659(), color, 0.0F);
            }
         }
      }
   }

   private static final class CachedGlyph {
      private final class_1043 texture;
      private final class_2960 textureId;
      private final int drawWidth;
      private final int drawHeight;

      private CachedGlyph(class_1043 texture, class_2960 textureId, int drawWidth, int drawHeight) {
         this.texture = texture;
         this.textureId = textureId;
         this.drawWidth = drawWidth;
         this.drawHeight = drawHeight;
      }
   }
}
