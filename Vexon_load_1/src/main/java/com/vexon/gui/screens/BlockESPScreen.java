package com.vexon.gui.screens;

import com.vexon.module.ModuleManager;
import com.vexon.module.render.BlockESP;
import com.vexon.util.render.Render2DUtility;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_7923;

public final class BlockESPScreen extends class_437 {
   private final BlockESP a;
   private final class_437 b;
   private final Set<class_2248> c = new LinkedHashSet();
   private final Map<class_2248, Color> d = new LinkedHashMap();
   private final List<class_2248> e = new ArrayList();
   private List<class_2248> f = new ArrayList();
   private String g = "";
   private boolean h = false;
   private int i = 0;
   private class_2248 j = null;
   private int k;
   private int l;
   private boolean m = false;
   private boolean n = false;
   private boolean o = false;
   private float p = 0.0F;
   private long q = 0L;
   private int r = -1;

   public BlockESPScreen(BlockESP object, class_437 object2) {
      super(class_2561.method_43470(""));
      this.a = object;
      this.b = object2;
      this.c.addAll(object.getSelectedBlocks());
      class_7923.field_41175.forEach((class_22482) -> {
         if (class_22482 != class_2246.field_10124 && !(new class_1799(class_22482)).method_7960()) {
            this.e.add(class_22482);
         }

      });
      this.e.sort(Comparator.comparing((class_22482) -> {
         try {
            return class_22482.method_9518().getString();
         } catch (Exception var2) {
            return "";
         }
      }));
      Map<class_2248, Color> blockColors = object.getBlockColors();

      for(class_2248 class_22483 : this.c) {
         this.d.put(class_22483, (Color)blockColors.getOrDefault(class_22483, h()));
      }

      this.a(false);
   }

   private void a(boolean bl) {
      List<class_2248> source = (List<class_2248>)(this.h ? new ArrayList(this.c) : this.e);
      if (this.g.isBlank()) {
         this.f = new ArrayList(source);
      } else {
         String string = this.g.trim().toLowerCase();
         this.f = new ArrayList();

         for(class_2248 class_22482 : source) {
            try {
               if (class_22482.method_9518().getString().toLowerCase().contains(string)) {
                  this.f.add(class_22482);
               }
            } catch (Exception var7) {
            }
         }
      }

      if (!bl) {
         this.i = 0;
      } else {
         this.i = Math.max(0, Math.min(this.g(), this.i));
      }
   }

   private int a() {
      return (this.field_22789 - 480) / 2;
   }

   private int b() {
      return (this.field_22790 - 360) / 2;
   }

   private int c() {
      return this.a() + 150 + 10;
   }

   private int d() {
      return this.b() + 36 + 24 + 22 + 8;
   }

   private static int e() {
      return (int)Math.floor(8.222222222222221);
   }

   private int f() {
      return (int)Math.ceil((double)this.f.size() / (double)10.0F);
   }

   private int g() {
      return Math.max(0, this.f() - e());
   }

   private Color a(class_2248 class_22483) {
      return (Color)this.d.computeIfAbsent(class_22483, (class_22482) -> (Color)this.a.getBlockColors().getOrDefault(class_22482, h()));
   }

   public final void method_25394(class_332 DrawContext, int n2, int n3, float f2) {
      if (this.q == 0L) {
         this.q = System.nanoTime();
      }

      f2 = (float)(System.nanoTime() - this.q) / 1.0E9F;
      float f3 = this.p = Math.min(1.0F, f2 / 0.18F);
      f2 = 1.0F - (float)Math.pow((double)(1.0F - Math.min(1.0F, f3)), (double)3.0F);
      int n9 = this.a();
      int n10 = this.b();
      Render2DUtility.drawRoundedRect(DrawContext, (float)n9, (float)n10, 480.0F, 360.0F, 12.0F, a(-267908078, f2), false);
      Render2DUtility.drawOutline(DrawContext, (float)n9, (float)n10, 480.0F, 360.0F, 12.0F, 1.0F, a(872415231, f2), false);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n9, (float)n10, 150.0F, 360.0F, 12.0F, a(-871558889, f2), false);
      Render2DUtility.drawRoundedRect(DrawContext, (float)(n9 + 150 - 1), (float)n10, 1.0F, 360.0F, 0.0F, a(587202559, f2), false);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n9, (float)n10, 480.0F, 36.0F, 12.0F, 12.0F, 0.0F, 0.0F, false, a(-301330922, f2));
      Render2DUtility.drawRoundedRect(DrawContext, (float)n9, (float)n10, 3.0F, 36.0F, 1.5F, a(-10754352, f2), false);
      DrawContext.method_51439(this.field_22793, class_2561.method_43470("BLOCK ESP"), n9 + 10 + 8, n10 + 10, a(-2235153, f2), false);
      int var10000 = this.c.size();
      Object object = var10000 + " selected";
      DrawContext.method_51433(this.field_22793, (String)object, n9 + 10 + 8, n10 + 22, a(-11905688, f2), false);
      int n13 = n9 + 10;
      int n11 = n10 + 36 + 12;
      DrawContext.method_51439(this.field_22793, class_2561.method_43470("SETTINGS"), n13, n11, a(-10754352, f2), false);
      n11 += 18;
      DrawContext.method_25294(n13, n11, n9 + 150 - 10, n11 + 1, a(587202559, f2));
      n11 += 8;
      this.a(DrawContext, n13, n11, "Tracers", this.a.isTracersEnabled(), f2);
      n11 += 26;
      this.a(DrawContext, n13, n11, "Notify", this.a.isNotifyEnabled(), f2);
      int n14 = n9 + 150;
      int n15 = n10 + 36;
      int cfr_ignored_0 = 150;
      int n12 = n14 + 10;
      n11 = n12 + 150 + 10;
      this.b(DrawContext, n12, n15 + 4, "ALL BLOCKS", !this.h, f2);
      this.b(DrawContext, n11, n15 + 4, "SELECTED (" + this.c.size() + ")", this.h, f2);
      n15 = n10 + 36 + 24;
      n14 += 10;
      Render2DUtility.drawRoundedRect(DrawContext, (float)n14, (float)(n15 + 2), 310.0F, 18.0F, 6.0F, a(-15920096, f2), false);
      Render2DUtility.drawOutline(DrawContext, (float)n14, (float)(n15 + 2), 310.0F, 18.0F, 6.0F, 1.0F, a(872415231, f2), false);
      String string = this.g.isEmpty() ? "⌕ Search blocks..." : "⌕ " + this.g + "_";
      n11 = this.g.isEmpty() ? a(-11905688, f2) : a(-2235153, f2);
      DrawContext.method_51433(this.field_22793, string, n14 + 8, n15 + 9 - 3, n11, false);
      Render2DUtility.drawRoundedRect(DrawContext, (float)(this.c() - 4), (float)(this.d() - 4), 318.0F, 230.0F, 8.0F, a(-872019441, f2), false);
      class_332 PlayerManager = DrawContext;
      BlockESPScreen a2 = this;
      int n16 = this.c();
      int n17 = this.d();
      n13 = this.i;
      n11 = Math.min(n13 + e() + 1, this.f());
      this.r = -1;

      int n6;
      for(int n8 = n13; n8 < n11; ++n8) {
         for(int n7 = 0; n7 < 10 && (n6 = n8 * 10 + n7) < a2.f.size(); ++n7) {
            class_2248 class_22482 = (class_2248)a2.f.get(n6);
            int n5 = n16 + n7 * 27;
            int n4 = n17 + (n8 - n13) * 27;
            if (n4 + 24 >= n17 && n4 <= n17 + 222) {
               boolean bl = a2.c.contains(class_22482);
               int n18 = n2 >= n5 && n2 < n5 + 24 && n3 >= n4 && n3 < n4 + 24 ? 1 : 0;
               if (n18 != 0) {
                  a2.r = n6;
               }

               n6 = bl ? a(-15065040, f2) : (n18 != 0 ? a(-15065040, f2) : a(-15657440, f2));
               Render2DUtility.drawRoundedRect(PlayerManager, (float)n5, (float)n4, 24.0F, 24.0F, 5.0F, n6, false);
               if (bl) {
                  Color color = a2.a(class_22482);
                  n18 = 838860800 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
                  Render2DUtility.drawRoundedRect(PlayerManager, (float)n5, (float)n4, 24.0F, 24.0F, 5.0F, n18, false);
                  n6 = -16777216 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
                  Render2DUtility.drawOutline(PlayerManager, (float)n5, (float)n4, 24.0F, 24.0F, 5.0F, class_22482 == a2.j ? 2.5F : 1.5F, n6, false);
               } else if (n18 != 0) {
                  Render2DUtility.drawOutline(PlayerManager, (float)n5, (float)n4, 24.0F, 24.0F, 5.0F, 1.0F, a(1728053247, f2), false);
               }

               class_1799 class_17992 = new class_1799(class_22482);
               if (!class_17992.method_7960()) {
                  int cfr_ignored_1 = 4;
                  PlayerManager.method_51448().pushMatrix();
                  PlayerManager.method_51448().translate((float)(n5 + 4), (float)(n4 + 4));
                  PlayerManager.method_51448().scale(1.0F, 1.0F);
                  PlayerManager.method_51427(class_17992, 0, 0);
                  PlayerManager.method_51448().popMatrix();
               }

               if (bl) {
                  Color color = a2.a(class_22482);
                  int n19 = -16777216 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
                  Render2DUtility.drawRoundedRect(PlayerManager, (float)(n5 + 24 - 8), (float)(n4 + 24 - 8), 6.0F, 6.0F, 3.0F, -16777216, false);
                  Render2DUtility.drawRoundedRect(PlayerManager, (float)(n5 + 24 - 7), (float)(n4 + 24 - 7), 4.0F, 4.0F, 2.0F, n19, false);
               }
            }
         }
      }

      if (this.f() > e()) {
         n11 = this.c() + 310 + 6;
         n16 = this.d();
         float f4 = Math.max(20.0F, 222.0F * ((float)e() / (float)this.f()));
         float f5 = (float)n16 + (222.0F - f4) * ((float)this.i / (float)Math.max(1, this.g()));
         Render2DUtility.drawRoundedRect(DrawContext, (float)n11, (float)n16, 3.0F, 222.0F, 1.5F, a(587202559, f2), false);
         Render2DUtility.drawRoundedRect(DrawContext, (float)n11, (float)((int)f5), 3.0F, (float)((int)f4), 1.5F, a(-10754352, f2), false);
      }

      int n20 = n10 + 360 - 40;
      Render2DUtility.drawRoundedRect(DrawContext, (float)n9, (float)n20, 480.0F, 40.0F, 0.0F, 0.0F, 12.0F, 12.0F, false, a(-301330922, f2));
      DrawContext.method_25294(n9, n20, n9 + 480, n20 + 1, a(587202559, f2));
      n11 = n20 + 7;
      int var40 = n9 + 10;
      int n7 = a(n2, n3, var40, n11, 90) ? 1 : 0;
      Render2DUtility.drawRoundedRect(DrawContext, (float)var40, (float)n11, 90.0F, 26.0F, 5.0F, n7 != 0 ? a(-2076576, f2) : a(870338656, f2), false);
      Render2DUtility.drawOutline(DrawContext, (float)var40, (float)n11, 90.0F, 26.0F, 5.0F, 1.0F, a(-2076576, f2 * 0.6F), false);
      this.a(DrawContext, "CLEAR ALL", var40, n11, 90, a(-2235153, f2));
      n6 = n9 + 480 - 10 - 80 - 10 - 80;
      boolean bl = a(n2, n3, n6, n11, 80);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n6, (float)n11, 80.0F, 26.0F, 5.0F, bl ? a(872415231, f2) : a(301989887, f2), false);
      Render2DUtility.drawOutline(DrawContext, (float)n6, (float)n11, 80.0F, 26.0F, 5.0F, 1.0F, a(872415231, f2), false);
      this.a(DrawContext, "CANCEL", n6, n11, 80, a(-2235153, f2));
      int n5 = n9 + 480 - 10 - 80;
      int n4 = a(n2, n3, n5, n11, 80) ? 1 : 0;
      Render2DUtility.drawRoundedRect(DrawContext, (float)n5, (float)n11, 80.0F, 26.0F, 5.0F, n4 != 0 ? a(-10754352, f2) : a(872415231, f2 * 0.8F), false);
      Render2DUtility.drawOutline(DrawContext, (float)n5, (float)n11, 80.0F, 26.0F, 5.0F, 1.0F, a(-10754352, f2 * 0.8F), false);
      this.a(DrawContext, "SAVE", n5, n11, 80, a(n4 != 0 ? -16777216 : -10754352, f2));
      if (this.j != null) {
         this.a(DrawContext, f2);
      }

   }

   private void a(class_332 DrawContext, int n2, int n3, String string, boolean bl, float f2) {
      int n4 = n2 + 130 - 22;
      int n5 = bl ? a(-10754352, f2 * 0.8F) : a(-14011323, f2);
      int n6 = bl ? n4 + 12 : n4 + 2;
      Render2DUtility.drawRoundedRect(DrawContext, (float)n4, (float)(n3 + 2), 20.0F, 8.0F, 4.0F, n5, false);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n6, (float)(n3 + 3), 6.0F, 6.0F, 3.0F, bl ? a(-2235153, f2) : a(-11905688, f2), false);
      DrawContext.method_51433(this.field_22793, string, n2, n3 + 2, a(bl ? -2235153 : -11905688, f2), false);
   }

   private void b(class_332 DrawContext, int n2, int n3, String string, boolean bl, float f2) {
      int n4 = bl ? a(-10754352, f2 * 0.18F) : a(301989887, f2);
      int n5 = bl ? a(-10754352, f2 * 0.7F) : a(872415231, f2);
      int n6 = bl ? a(-10754352, f2) : a(-11905688, f2);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n2, (float)n3, 150.0F, 16.0F, 5.0F, n4, false);
      Render2DUtility.drawOutline(DrawContext, (float)n2, (float)n3, 150.0F, 16.0F, 5.0F, 1.0F, n5, false);
      DrawContext.method_51433(this.field_22793, string, n2 + (150 - this.field_22793.method_1727(string)) / 2, n3 + 8 - 4, n6, false);
   }

   private void a(class_332 DrawContext, float f2) {
      int n4 = this.k;
      int n5 = this.l;
      if (n4 + 128 + 8 > this.a() + 480) {
         n4 = this.a() + 480 - 128 - 8;
      }

      if (n5 + 136 + 8 > this.b() + 360) {
         n5 = this.b() + 360 - 136 - 8;
      }

      Color color = this.a(this.j);
      float f4 = a(color)[0];
      float f5 = a(color)[1];
      float f6 = a(color)[2];
      Render2DUtility.drawRoundedRect(DrawContext, (float)(n4 - 4), (float)(n5 - 4), 144.0F, 152.0F, 8.0F, a(-16381424, f2), false);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n4, (float)n5, 136.0F, 144.0F, 6.0F, a(-15919840, f2), false);
      Render2DUtility.drawOutline(DrawContext, (float)n4, (float)n5, 136.0F, 144.0F, 6.0F, 1.0F, a(-10754352, f2 * 0.5F), false);
      int n6 = n4 + 4;
      n4 = n5 + 4;
      n5 = n6 + 100 + 6;
      float cfr_ignored_0 = 7.142857F;
      float cfr_ignored_1 = 7.142857F;

      for(int n3 = 0; n3 < 14; ++n3) {
         float f7 = 1.0F - (float)n3 / 14.0F;

         for(int n2 = 0; n2 < 14; ++n2) {
            float f3 = (float)n2 / 14.0F;
            DrawContext.method_25294((int)((float)n6 + (float)n2 * 7.142857F), (int)((float)n4 + (float)n3 * 7.142857F), (int)((float)n6 + (float)(n2 + 1) * 7.142857F), (int)((float)n4 + (float)(n3 + 1) * 7.142857F), -16777216 | Color.HSBtoRGB(f4, f3, f7) & 16777215);
         }
      }

      Render2DUtility.drawOutline(DrawContext, (float)n6, (float)n4, 100.0F, 100.0F, 2.0F, 1.0F, 1157627903, false);
      int var22 = n6 + (int)(f5 * 100.0F);
      int n7 = n4 + (int)((1.0F - f6) * 100.0F);
      Render2DUtility.drawRoundedRect(DrawContext, (float)(var22 - 4), (float)(n7 - 4), 8.0F, 8.0F, 4.0F, -2013265920, false);
      Render2DUtility.drawOutline((class_332)DrawContext, (float)(var22 - 4), (float)(n7 - 4), 8.0F, 8.0F, 4.0F, 2.0F, -1, false);

      for(int n2 = 0; n2 < 100; ++n2) {
         float f3 = (float)n2 / 100.0F;
         DrawContext.method_25294(n5, n4 + n2, n5 + 14, n4 + n2 + 1, -16777216 | Color.HSBtoRGB(f3, 1.0F, 1.0F) & 16777215);
      }

      Render2DUtility.drawOutline(DrawContext, (float)n5, (float)n4, 14.0F, 100.0F, 2.0F, 1.0F, 1157627903, false);
      int var21 = n4 + (int)(f4 * 100.0F);
      Render2DUtility.drawRoundedRect((class_332)DrawContext, (float)(n5 - 2), (float)(var21 - 1), 18.0F, 3.0F, 1.5F, -1, false);
      int n8 = n4 + 100 + 6;

      for(int var26 = 0; var26 < 120; ++var26) {
         float f8 = (float)var26 / 120.0F;
         var22 = Color.HSBtoRGB(f4, f5, f6) & 16777215;
         DrawContext.method_25294(n6 + var26, n8, n6 + var26 + 1, n8 + 8, (int)(f8 * 255.0F) << 24 | var22);
      }

      Render2DUtility.drawOutline(DrawContext, (float)n6, (float)n8, 120.0F, 8.0F, 2.0F, 1.0F, 1157627903, false);
      n4 = n6 + (int)((float)color.getAlpha() / 255.0F * 120.0F);
      Render2DUtility.drawRoundedRect((class_332)DrawContext, (float)(n4 - 2), (float)(n8 - 2), 4.0F, 12.0F, 2.0F, -1, false);
      var22 = n8 + 12;
      int var30 = -16777216 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
      Render2DUtility.drawRoundedRect(DrawContext, (float)n6, (float)var22, 120.0F, 6.0F, 2.0F, var30, false);
      Render2DUtility.drawOutline(DrawContext, (float)n6, (float)var22, 120.0F, 6.0F, 2.0F, 1.0F, 872415231, false);
   }

   public final boolean method_25402(class_11909 class_119092, boolean shift) {
      int n4 = (int)class_119092.comp_4798();
      int n5 = (int)class_119092.comp_4799();
      int n6 = class_119092.method_74245();
      int n7 = this.a();
      int n8 = this.b();
      if (this.j != null) {
         int n9 = this.k;
         int n10 = this.l;
         if (n9 + 128 + 8 > n7 + 480) {
            n9 = n7 + 480 - 128 - 8;
         }

         if (n10 + 136 + 8 > n8 + 360) {
            n10 = n8 + 360 - 136 - 8;
         }

         int n11 = n9 + 4;
         int n12 = n10 + 4;
         int n13 = n11 + 100 + 6;
         int alphaBarY = n12 + 100 + 6;
         if (n4 >= n11 && n4 < n11 + 100 && n5 >= n12 && n5 < n12 + 100) {
            this.a(n4, n5, n11, n12);
            this.m = true;
            return true;
         } else if (n4 >= n13 && n4 < n13 + 14 && n5 >= n12 && n5 < n12 + 100) {
            this.a(n5, n12);
            this.n = true;
            return true;
         } else if (n4 >= n11 && n4 < n11 + 120 && n5 >= alphaBarY && n5 < alphaBarY + 8) {
            this.b(n4, n11);
            this.o = true;
            return true;
         } else {
            if (n4 < n9 - 4 || n4 > n9 + 128 + 12 || n5 < n10 - 4 || n5 > n10 + 136 + 12) {
               this.j = null;
            }

            return true;
         }
      } else {
         int n14 = n7 + 10;
         int n15 = n8 + 36 + 38;
         int n16 = n8 + 36 + 64;
         if (n5 >= n15 && n5 <= n15 + 14 && n4 >= n14 && n4 <= n14 + 130) {
            this.a.setTracersEnabled(!this.a.isTracersEnabled());
            return true;
         } else if (n5 >= n16 && n5 <= n16 + 14 && n4 >= n14 && n4 <= n14 + 130) {
            this.a.setNotifyEnabled(!this.a.isNotifyEnabled());
            return true;
         } else {
            int n17 = n7 + 150;
            n14 = n8 + 36;
            int cfr_ignored_0 = 150;
            n15 = n17 + 10;
            n16 = n15 + 150 + 10;
            if (n5 >= n14 + 4 && n5 <= n14 + 24 - 4) {
               if (n4 >= n15 && n4 <= n15 + 150) {
                  this.h = false;
                  this.a(false);
                  return true;
               }

               if (n4 >= n16 && n4 <= n16 + 150) {
                  this.h = true;
                  this.a(false);
                  return true;
               }
            }

            n14 = this.c();
            n15 = this.d();
            if (n4 >= n14 && n4 < n14 + 310 && n5 >= n15 && n5 < n15 + 222) {
               n16 = (n4 - n14) / 27;
               n17 = (n5 - n15) / 27 + this.i;
               int n3 = n17 * 10 + n16;
               if (n16 < 10 && n3 >= 0 && n3 < this.f.size()) {
                  class_2248 class_22482 = (class_2248)this.f.get(n3);
                  if (n6 == 0) {
                     if (this.c.contains(class_22482)) {
                        this.c.remove(class_22482);
                     } else {
                        this.c.add(class_22482);
                        this.d.putIfAbsent(class_22482, h());
                     }

                     this.a(true);
                  } else if (n6 == 1) {
                     if (!this.c.contains(class_22482)) {
                        this.c.add(class_22482);
                        this.d.putIfAbsent(class_22482, h());
                        this.a(true);
                     }

                     n6 = n14 + n16 * 27;
                     int n18 = n15 + (n17 - this.i) * 27;
                     this.k = n6 + 24 + 6;
                     this.l = n18 - 4;
                     this.j = class_22482;
                  }

                  return true;
               }
            }

            if (n5 >= (n17 = n8 + 360 - 40 + 7) && n5 <= n17 + 26) {
               int n3 = n7 + 10;
               n8 = n7 + 480 - 10 - 80 - 10 - 80;
               n6 = n7 + 480 - 10 - 80;
               if (a(n4, n5, n3, n17, 90)) {
                  this.c.clear();
                  this.d.clear();
                  this.a(false);
                  return true;
               }

               if (a(n4, n5, n8, n17, 80)) {
                  this.field_22787.method_1507(this.b);
                  return true;
               }

               if (a(n4, n5, n6, n17, 80)) {
                  this.i();
                  return true;
               }
            }

            return super.method_25402(class_119092, shift);
         }
      }
   }

   public final boolean method_25403(class_11909 class_119092, double d2, double d3) {
      int n2 = (int)class_119092.comp_4798();
      int n3 = (int)class_119092.comp_4799();
      if (this.j != null) {
         int n4 = this.k;
         int n5 = this.l;
         if (n4 + 128 + 8 > this.a() + 480) {
            n4 = this.a() + 480 - 128 - 8;
         }

         if (n5 + 136 + 8 > this.b() + 360) {
            n5 = this.b() + 360 - 136 - 8;
         }

         n4 += 4;
         n5 += 4;
         if (this.m) {
            this.a(n2, n3, n4, n5);
            return true;
         }

         if (this.n) {
            this.a(n3, n5);
            return true;
         }

         if (this.o) {
            this.b(n2, n4);
            return true;
         }
      }

      return super.method_25403(class_119092, d2, d3);
   }

   public final boolean method_25406(class_11909 class_119092) {
      this.m = false;
      this.n = false;
      this.o = false;
      return super.method_25406(class_119092);
   }

   public final boolean method_25401(double d2, double d3, double d4, double d5) {
      int n2 = this.c();
      int n3 = this.d();
      if (d2 >= (double)n2 && d2 < (double)(n2 + 310) && d3 >= (double)n3 && d3 < (double)(n3 + 222)) {
         this.i = Math.max(0, Math.min(this.g(), this.i + (d5 > (double)0.0F ? -1 : 1)));
         return true;
      } else {
         return super.method_25401(d2, d3, d4, d5);
      }
   }

   public final boolean method_25400(class_11905 class_119052) {
      String string = class_119052.method_74226();
      if (string != null && !string.isEmpty()) {
         this.g = this.g + string;
         this.a(false);
         return true;
      } else {
         return super.method_25400(class_119052);
      }
   }

   public final boolean method_25404(class_11908 class_119082) {
      if (class_119082.method_74228() == 259 && !this.g.isEmpty()) {
         this.g = this.g.substring(0, this.g.length() - 1);
         this.a(false);
         return true;
      } else if (class_119082.method_74231()) {
         if (this.j != null) {
            this.j = null;
            return true;
         } else {
            this.i();
            return true;
         }
      } else {
         return super.method_25404(class_119082);
      }
   }

   public final boolean method_25421() {
      return false;
   }

   public final void method_25420(class_332 DrawContext, int n2, int n3, float f2) {
   }

   private void a(int n2, int n3, int n4, int n5) {
      if (this.j != null) {
         Color color = this.a(this.j);
         float f2 = Math.max(0.0F, Math.min(1.0F, (float)(n2 - n4) / 100.0F));
         float f3 = 1.0F - Math.max(0.0F, Math.min(1.0F, (float)(n3 - n5) / 100.0F));
         int n6 = Color.HSBtoRGB(a(color)[0], f2, f3);
         this.d.put(this.j, new Color(n6 >> 16 & 255, n6 >> 8 & 255, n6 & 255, color.getAlpha()));
      }
   }

   private void a(int n2, int n3) {
      if (this.j != null) {
         Color color = this.a(this.j);
         n2 = Color.HSBtoRGB(Math.max(0.0F, Math.min(1.0F, (float)(n2 - n3) / 100.0F)), a(color)[1], a(color)[2]);
         this.d.put(this.j, new Color(n2 >> 16 & 255, n2 >> 8 & 255, n2 & 255, color.getAlpha()));
      }
   }

   private void b(int n2, int n3) {
      if (this.j != null) {
         Color color = this.a(this.j);
         n2 = (int)(Math.max(0.0F, Math.min(1.0F, (float)(n2 - n3) / 120.0F)) * 255.0F);
         this.d.put(this.j, new Color(color.getRed(), color.getGreen(), color.getBlue(), n2));
      }
   }

   private static float[] a(Color color) {
      return Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), (float[])null);
   }

   private static Color h() {
      int n2 = Color.HSBtoRGB((float)Math.random(), 0.8F, 1.0F);
      return new Color(n2 >> 16 & 255, n2 >> 8 & 255, n2 & 255, 180);
   }

   private static int a(int n2, float f2) {
      return Math.max(0, Math.min(255, (int)((float)(n2 >> 24 & 255) * f2))) << 24 | n2 & 16777215;
   }

   private static boolean a(int n2, int n3, int n4, int n5, int n6) {
      return n2 >= n4 && n2 <= n4 + n6 && n3 >= n5 && n3 <= n5 + 26;
   }

   private void a(class_332 DrawContext, String string, int n2, int n3, int n4, int n5) {
      DrawContext.method_51433(this.field_22793, string, n2 + (n4 - this.field_22793.method_1727(string)) / 2, n3 + 9, n5, false);
   }

   private void i() {
      this.a.setSelectedBlocks(this.c);
      this.a.setBlockColors(this.d);
      ModuleManager.INSTANCE.saveConfig();
      this.field_22787.method_1507(this.b);
   }
}
