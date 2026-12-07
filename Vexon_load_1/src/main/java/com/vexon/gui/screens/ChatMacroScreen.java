package com.vexon.gui.screens;

import com.vexon.gui.ClickGUI;
import com.vexon.module.Module;
import com.vexon.module.ModuleManager;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.misc.ChatMacro;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.Render2DUtility;
import java.util.List;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;

public final class ChatMacroScreen extends class_437 {
   private final class_437 a;
   private final ChatMacro b;
   private final String[] c = new String[5];
   private final int[] d = new int[5];
   private int e = -1;
   private int f = -1;
   private int g;
   private int h;

   public ChatMacroScreen(class_437 class_4372) {
      super(class_2561.method_43470(""));
      this.a = class_4372;
      this.b = a();
      this.b();
   }

   private static ChatMacro a() {
      for(Module g2 : ModuleManager.INSTANCE.getModules()) {
         if (g2 instanceof ChatMacro) {
            return (ChatMacro)g2;
         }
      }

      return null;
   }

   private void b() {
      if (this.b == null) {
         for(int i2 = 0; i2 < 5; ++i2) {
            this.c[i2] = "";
            this.d[i2] = 0;
         }

      } else {
         List<Setting<?>> list = this.b.getSettings();

         for(int i3 = 0; i3 < 5; ++i3) {
            this.c[i3] = (String)((Setting)list.get(i3 * 2)).getValue();
            this.d[i3] = (Integer)((Setting)list.get(i3 * 2 + 1)).getValue();
         }

      }
   }

   protected final void method_25426() {
      this.g = (this.field_22789 - 440) / 2;
      this.h = (this.field_22790 - 390) / 2;
   }

   public final void method_25420(class_332 DrawContext, int n2, int n3, float f2) {
      DrawContext.method_25294(0, 0, this.field_22789, this.field_22790, -2013265920);
   }

   public final void method_25394(class_332 DrawContext, int n2, int n3, float f2) {
      this.g = (this.field_22789 - 440) / 2;
      this.h = (this.field_22790 - 390) / 2;
      int n8 = ClickGUIModule.getAccentARGB();
      int n9 = ClickGUIModule.getBackgroundARGB();
      if ((n9 >> 24 & 255) < 204) {
         n9 = n9 & 16777215 | -587202560;
      }

      Render2DUtility.drawRoundedRect(DrawContext, (float)this.g, (float)this.h, 440.0F, 390.0F, 8.0F, n9, false);
      Render2DUtility.drawOutline(DrawContext, (float)this.g, (float)this.h, 440.0F, 390.0F, 8.0F, 1.5F, n8 & 16777215 | -2013265920, false);
      Render2DUtility.drawRoundedRect(DrawContext, (float)this.g, (float)this.h, 440.0F, 32.0F, 8.0F, 8.0F, 0.0F, 0.0F, false, -871887596);
      Render2DUtility.drawRoundedRect(DrawContext, (float)this.g, (float)this.h, 3.0F, 32.0F, 1.5F, n8, false);
      DrawContext.method_27534(this.field_22793, class_2561.method_43470("CHAT MACROS"), this.g + 220, this.h + 10, -1118482);
      n9 = this.h + 32 + 14;

      for(int n7 = 0; n7 < 5; ++n7) {
         int n6 = n9 + n7 * 58;
         int n5 = this.e != n7 && this.f != n7 ? 0 : 1;
         int n4 = n5 != 0 ? n8 & 16777215 | 402653184 : 419430399;
         int n11 = n5 != 0 ? n8 & 16777215 | 1711276032 : 587202559;
         Render2DUtility.drawRoundedRect(DrawContext, (float)(this.g + 14), (float)n6, 412.0F, 52.0F, 6.0F, n4, false);
         Render2DUtility.drawOutline(DrawContext, (float)(this.g + 14), (float)n6, 412.0F, 52.0F, 6.0F, 1.0F, n11, false);
         n11 = n5 != 0 ? n8 : -10061944;
         DrawContext.method_27535(this.field_22793, class_2561.method_43470("Macro " + (n7 + 1)), this.g + 14 + 10, n6 + 8, n11);
         n5 = this.g + 14 + 10;
         n4 = this.e == n7;
         n11 = n4 && System.currentTimeMillis() / 500L % 2L == 0L;
         String var10000 = this.c[n7];
         Object object = var10000 + (n11 ? "|" : "");
         if (((String)object).isEmpty()) {
            object = n4 ? "|" : "";
         }

         int n12 = n4 ? n8 & 16777215 | 570425344 : 570425344;
         int n13 = n4 ? n8 & 16777215 | -1728053248 : 872415231;
         Render2DUtility.drawRoundedRect(DrawContext, (float)(n5 - 4), (float)(n6 + 24), 312.0F, 18.0F, 4.0F, n12, false);
         Render2DUtility.drawOutline(DrawContext, (float)(n5 - 4), (float)(n6 + 24), 312.0F, 18.0F, 4.0F, 1.0F, n13, false);
         String string = "Type message or /command...";
         n13 = this.c[n7].isEmpty() && !n4 ? -12955809 : -2236963;
         Object object2 = this.c[n7].isEmpty() && !n4 ? string : object;
         DrawContext.method_27535(this.field_22793, class_2561.method_43470((String)object2), n5, n6 + 29, n13);
         n5 = this.g + 440 - 14 - 80 - 10;
         n4 = this.f == n7;
         int n10;
         Object object3 = n4 ? "Press..." : (this.d[n7] <= 0 ? "No key" : ((n10 = this.d[n7]) <= 0 ? "None" : ((string = GLFW.glfwGetKeyName(n10, 0)) != null && !string.isBlank() ? string.toUpperCase() : ClickGUI.getKeyDisplayNameStatic(n10))));
         if (n4) {
            int var38 = n8 & 16777215 | 1426063360;
         } else {
            n12 = this.d[n7] > 0 ? n8 & 16777215 | 855638016 : 570425344;
         }

         n13 = n4 ? n8 : (this.d[n7] > 0 ? n8 & 16777215 | -2013265920 : 872415231);
         Render2DUtility.drawRoundedRect(DrawContext, (float)n5, (float)(n6 + 24), 80.0F, 18.0F, 4.0F, n12, false);
         Render2DUtility.drawOutline(DrawContext, (float)n5, (float)(n6 + 24), 80.0F, 18.0F, 4.0F, 1.0F, n13, false);
         n4 = n4 ? n8 : (this.d[n7] > 0 ? -2236963 : -11180425);
         DrawContext.method_27534(this.field_22793, class_2561.method_43470((String)object3), n5 + 40, n6 + 29, n4);
      }

      int var29 = this.h + 390 - 46;
      int n15 = this.g;
      DrawContext.method_25294(n15, var29, n15 + 440, var29 + 1, 587202559);
      Render2DUtility.drawRoundedRect(DrawContext, (float)this.g, (float)var29, 440.0F, 46.0F, 0.0F, 0.0F, 8.0F, 8.0F, false, -1727657456);
      int n6 = var29 + 12;
      int n5 = this.g + 220 - 94;
      int n4 = this.g + 220 + 10;
      boolean bl = a(n2, n3, n5, n6, 84, 22);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n5, (float)n6, 84.0F, 22.0F, 5.0F, bl ? 1157627903 : 587202559, false);
      Render2DUtility.drawOutline(DrawContext, (float)n5, (float)n6, 84.0F, 22.0F, 5.0F, 1.0F, 872415231, false);
      DrawContext.method_27534(this.field_22793, class_2561.method_43470("CANCEL"), n5 + 42, n6 + 7, -5592406);
      n5 = a(n2, n3, n4, n6, 84, 22);
      Render2DUtility.drawRoundedRect(DrawContext, (float)n4, (float)n6, 84.0F, 22.0F, 5.0F, n5 ? n8 : n8 & 16777215 | -872415232, false);
      DrawContext.method_27534(this.field_22793, class_2561.method_43470("SAVE"), n4 + 42, n6 + 7, -1);
      super.method_25394(DrawContext, n2, n3, f2);
   }

   public final boolean method_25402(class_11909 object, boolean bl) {
      int n4 = (int)object.comp_4798();
      int n2;
      int n3;
      if (a(n4, n3 = (int)object.comp_4799(), this.g + 220 - 94, n2 = this.h + 390 - 46 + 12, 84, 22)) {
         class_310.method_1551().method_1507(this.a);
         return true;
      } else if (!a(n4, n3, this.g + 220 + 10, n2, 84, 22)) {
         this.f = -1;
         this.e = -1;
         n2 = this.h + 32 + 14;

         for(int i2 = 0; i2 < 5; ++i2) {
            int n5 = n2 + i2 * 58;
            int n6 = this.g + 14 + 10;
            int n7 = this.g + 440 - 14 - 80 - 10;
            if (a(n4, n3, n6 - 4, n5 + 24, 312, 18)) {
               this.e = i2;
               return true;
            }

            if (a(n4, n3, n7, n5 + 24, 80, 18)) {
               this.f = i2;
               return true;
            }
         }

         return super.method_25402(object, bl);
      } else {
         ChatMacroScreen screen = this;
         if (this.b != null) {
            List<Setting<?>> list = this.b.getSettings();

            for(int i4 = 0; i4 < 5; ++i4) {
               ((Setting)list.get(i4 * 2)).setValue(screen.c[i4]);
               ((Setting)list.get(i4 * 2 + 1)).setValue(screen.d[i4]);
            }
         }

         class_310.method_1551().method_1507(this.a);
         return true;
      }
   }

   public final boolean method_25404(class_11908 class_119082) {
      int n2 = class_119082.method_74228();
      if (this.f < 0) {
         if (this.e >= 0) {
            if (n2 != 256 && n2 != 257) {
               if (n2 == 259 && !this.c[this.e].isEmpty()) {
                  this.c[this.e] = this.c[this.e].substring(0, this.c[this.e].length() - 1);
                  return true;
               } else if (class_119082.method_74243()) {
                  int n3 = this.e;
                  String var10002 = this.c[n3];
                  this.c[n3] = var10002 + class_310.method_1551().field_1774.method_1460().trim();
                  return true;
               } else {
                  return true;
               }
            } else {
               this.e = -1;
               return true;
            }
         } else if (n2 == 256) {
            class_310.method_1551().method_1507(this.a);
            return true;
         } else {
            return super.method_25404(class_119082);
         }
      } else {
         this.d[this.f] = n2 != 256 && n2 != 259 ? n2 : 0;
         this.f = -1;
         return true;
      }
   }

   public final boolean method_25400(class_11905 class_119052) {
      if (this.e >= 0) {
         int n2 = this.e;
         String var10002 = this.c[n2];
         this.c[n2] = var10002 + class_119052.method_74226();
         return true;
      } else {
         return super.method_25400(class_119052);
      }
   }

   private static boolean a(int n2, int n3, int n4, int n5, int n6, int n7) {
      return n2 >= n4 && n2 <= n4 + n6 && n3 >= n5 && n3 <= n5 + n7;
   }

   public final boolean method_25421() {
      return false;
   }
}
