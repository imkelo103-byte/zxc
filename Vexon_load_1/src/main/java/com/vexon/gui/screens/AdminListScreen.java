package com.vexon.gui.screens;

import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.render.AdminList;
import com.vexon.util.render.CustomFontRenderer;
import com.vexon.util.render.Render2DUtility;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class AdminListScreen extends class_437 {
   private final class_437 parent;
   private String inputName = "";
   private boolean typing = true;
   private String statusMessage = "";

   public AdminListScreen(class_437 parent) {
      super(class_2561.method_43470("Admin Manager"));
      this.parent = parent;
   }

   public void method_25394(class_332 drawContext, int mouseX, int mouseY, float delta) {
      this.method_25420(drawContext, mouseX, mouseY, delta);
      int cardW = 300;
      int cardH = 340;
      int cardX = (this.field_22789 - cardW) / 2;
      int cardY = (this.field_22790 - cardH) / 2;
      int accent = ClickGUIModule.getAccentARGB();
      int bgCol = -183495909;
      int panelBg = -15197402;
      Render2DUtility.drawRoundedRect(drawContext, (float)cardX, (float)cardY, (float)cardW, (float)cardH, 14.0F, bgCol, false);
      Render2DUtility.drawOutline(drawContext, (float)cardX, (float)cardY, (float)cardW, (float)cardH, 14.0F, 1.2F, accent, false);
      CustomFontRenderer.INSTANCE.drawString(drawContext, "ADMIN LIST MANAGER", (float)(cardX + 16), (float)(cardY + 14), -1);
      Render2DUtility.drawRoundedRect(drawContext, (float)(cardX + 16), (float)(cardY + 30), (float)(cardW - 32), 1.0F, 0.0F, 872415231, false);
      int inputX = cardX + 16;
      int inputY = cardY + 40;
      int inputW = cardW - 32 - 70;
      int inputH = 22;
      int inputBorder = this.typing ? accent : 1157627903;
      Render2DUtility.drawRoundedRect(drawContext, (float)inputX, (float)inputY, (float)inputW, (float)inputH, 6.0F, panelBg, false);
      Render2DUtility.drawOutline(drawContext, (float)inputX, (float)inputY, (float)inputW, (float)inputH, 6.0F, 1.0F, inputBorder, false);
      String textToDraw = this.inputName.isEmpty() ? (this.typing ? "_" : "Enter Player Name...") : this.inputName + (this.typing ? "_" : "");
      int textColor = this.inputName.isEmpty() && !this.typing ? -2002081110 : -1;
      drawContext.method_51433(this.field_22793, textToDraw, inputX + 8, inputY + 7, textColor, false);
      int addBtnX = inputX + inputW + 6;
      int addBtnW = 64;
      boolean hoverAdd = mouseX >= addBtnX && mouseX <= addBtnX + addBtnW && mouseY >= inputY && mouseY <= inputY + inputH;
      int addBg = hoverAdd ? accent : accent & 16777215 | -587202560;
      Render2DUtility.drawRoundedRect(drawContext, (float)addBtnX, (float)inputY, (float)addBtnW, (float)inputH, 6.0F, addBg, false);
      CustomFontRenderer.INSTANCE.drawString(drawContext, "+ ADD", (float)(addBtnX + 12), (float)(inputY + 6), -1);
      CustomFontRenderer.INSTANCE.drawString(drawContext, "CURRENT ADMINS", (float)(cardX + 16), (float)(cardY + 72), -1426063361);
      int listX = cardX + 16;
      int listY = cardY + 86;
      int listW = cardW - 32;
      int listH = cardH - 126;
      Render2DUtility.drawRoundedRect(drawContext, (float)listX, (float)listY, (float)listW, (float)listH, 8.0F, -15460574, false);
      Render2DUtility.drawOutline(drawContext, (float)listX, (float)listY, (float)listW, (float)listH, 8.0F, 1.0F, 587202559, false);
      AdminList adminModule = AdminList.INSTANCE;
      String[] admins = adminModule != null ? adminModule.getAdminArray() : new String[0];
      if (admins.length == 0) {
         drawContext.method_51433(this.field_22793, "No admins added yet.", listX + 12, listY + 12, 2007673514, false);
      } else {
         int itemY = listY + 8;

         for(String admin : admins) {
            if (itemY + 20 > listY + listH) {
               break;
            }

            Render2DUtility.drawRoundedRect(drawContext, (float)(listX + 8), (float)itemY, (float)(listW - 16), 20.0F, 5.0F, -14802384, false);
            drawContext.method_51433(this.field_22793, admin, listX + 16, itemY + 6, -1, false);
            int removeX = listX + listW - 32;
            int removeY = itemY + 2;
            boolean hoverRemove = mouseX >= removeX && mouseX <= removeX + 16 && mouseY >= removeY && mouseY <= removeY + 16;
            int removeColor = hoverRemove ? -48060 : -1426102682;
            CustomFontRenderer.INSTANCE.drawString(drawContext, "X", (float)(removeX + 4), (float)(removeY + 4), removeColor);
            itemY += 24;
         }
      }

      if (!this.statusMessage.isEmpty()) {
         drawContext.method_51433(this.field_22793, this.statusMessage, cardX + 16, cardY + cardH - 24, -11141291, false);
      } else {
         drawContext.method_51433(this.field_22793, "Press ESC or click outside to close", cardX + 16, cardY + cardH - 24, 1722460842, false);
      }

   }

   public boolean method_25402(class_11909 click, boolean bl) {
      double mx = click.comp_4798();
      double my = click.comp_4799();
      int cardW = 300;
      int cardH = 340;
      int cardX = (this.field_22789 - cardW) / 2;
      int cardY = (this.field_22790 - cardH) / 2;
      if (!(mx < (double)cardX) && !(mx > (double)(cardX + cardW)) && !(my < (double)cardY) && !(my > (double)(cardY + cardH))) {
         int inputX = cardX + 16;
         int inputY = cardY + 40;
         int inputW = cardW - 32 - 70;
         int inputH = 22;
         this.typing = mx >= (double)inputX && mx <= (double)(inputX + inputW) && my >= (double)inputY && my <= (double)(inputY + inputH);
         int addBtnX = inputX + inputW + 6;
         int addBtnW = 64;
         if (mx >= (double)addBtnX && mx <= (double)(addBtnX + addBtnW) && my >= (double)inputY && my <= (double)(inputY + inputH)) {
            this.executeAdd();
            return true;
         } else {
            int listX = cardX + 16;
            int listY = cardY + 86;
            int listW = cardW - 32;
            int listH = cardH - 126;
            AdminList adminModule = AdminList.INSTANCE;
            String[] admins = adminModule != null ? adminModule.getAdminArray() : new String[0];
            int itemY = listY + 8;

            for(String admin : admins) {
               if (itemY + 20 > listY + listH) {
                  break;
               }

               int removeX = listX + listW - 32;
               int removeY = itemY + 2;
               if (mx >= (double)removeX && mx <= (double)(removeX + 16) && my >= (double)removeY && my <= (double)(removeY + 16)) {
                  if (adminModule != null) {
                     adminModule.removeAdmin(admin);
                     this.statusMessage = "Removed " + admin;
                  }

                  return true;
               }

               itemY += 24;
            }

            return super.method_25402(click, bl);
         }
      } else {
         this.method_25419();
         return true;
      }
   }

   public boolean method_25400(class_11905 charInput) {
      if (this.typing) {
         String ch = charInput.method_74226();
         if (ch.matches("[a-zA-Z0-9_]")) {
            if (this.inputName.length() < 16) {
               this.inputName = this.inputName + ch;
            }

            return true;
         }
      }

      return super.method_25400(charInput);
   }

   public boolean method_25404(class_11908 keyInput) {
      int key = keyInput.comp_4795();
      if (this.typing) {
         if (key == 259) {
            if (!this.inputName.isEmpty()) {
               this.inputName = this.inputName.substring(0, this.inputName.length() - 1);
            }

            return true;
         }

         if (key == 257 || key == 335) {
            this.executeAdd();
            return true;
         }
      }

      if (key == 256) {
         this.method_25419();
         return true;
      } else {
         return super.method_25404(keyInput);
      }
   }

   private void executeAdd() {
      if (!this.inputName.trim().isEmpty()) {
         if (AdminList.INSTANCE != null) {
            AdminList.INSTANCE.addAdmin(this.inputName.trim());
            this.statusMessage = "Added " + this.inputName.trim();
            this.inputName = "";
         }

      }
   }

   public void method_25419() {
      if (this.parent != null) {
         class_310.method_1551().method_1507(this.parent);
      } else {
         super.method_25419();
      }

   }
}
