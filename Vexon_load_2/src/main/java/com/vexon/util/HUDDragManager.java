package com.vexon.util;

import com.vexon.gui.ClickGUI;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.ModuleManager;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.client.HUD;
import com.vexon.module.client.SpotifyHUD;
import com.vexon.util.render.CustomFontRenderer;
import com.vexon.util.render.Render2DUtility;
import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.class_1293;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.lwjgl.glfw.GLFW;

public final class HUDDragManager {
   public static final HUDDragManager INSTANCE = new HUDDragManager();
   private String a = null;
   private int b;
   private int c;
   private boolean d = false;

   private HUDDragManager() {
   }

   public final boolean onMouseClick(double d2, double d3, int n2) {
      if (n2 != 0) {
         this.a = null;
         this.d = false;
         return false;
      } else {
         for(HUD.HudElement a2 : HUD.HudElement.values()) {
            if (HUD.isElementVisible(a2)) {
               int[] nArray = getDragPos(a2);
               int n3 = getDragWidth(a2);
               int n4 = getDragHeight(a2);
               if (d2 >= (double)nArray[0] && d2 <= (double)(nArray[0] + n3) && d3 >= (double)nArray[1] && d3 <= (double)(nArray[1] + n4)) {
                  this.a = a2.name();
                  this.b = (int)(d2 - (double)nArray[0]);
                  this.c = (int)(d3 - (double)nArray[1]);
                  this.d = true;
                  return true;
               }
            }
         }

         this.a = null;
         this.d = false;
         return false;
      }
   }

   public final boolean isDragging() {
      return this.a != null && this.d;
   }

   public final void onMouseDrag(double d2, double d3) {
      if (this.a != null && this.d) {
         class_310 class_3102 = class_310.method_1551();
         long l2;
         if (class_3102 != null && class_3102.method_22683() != null && (l2 = class_3102.method_22683().method_4490()) != 0L && GLFW.glfwGetMouseButton(l2, 0) != 1) {
            this.onMouseRelease();
         } else {
            try {
               HUD.HudElement element = HUD.HudElement.valueOf(this.a);
               int n2 = (int)Math.round(d2 - (double)this.b);
               int n3 = (int)Math.round(d3 - (double)this.c);
               if (class_3102 != null && class_3102.method_22683() != null) {
                  int n4 = class_3102.method_22683().method_4486();
                  int n5 = class_3102.method_22683().method_4502();
                  int n6 = getDragWidth(element);
                  int n7 = getDragHeight(element);
                  if (n6 <= 0) {
                     n6 = 1;
                  }

                  if (n7 <= 0) {
                     n7 = 1;
                  }

                  if (n4 > 0) {
                     n4 = Math.max(0, n4 - n6);
                     if (n2 < 0) {
                        n2 = 0;
                     } else if (n2 > n4) {
                        n2 = n4;
                     }
                  }

                  if (n5 > 0) {
                     n4 = Math.max(0, n5 - n7);
                     if (n3 < 0) {
                        n3 = 0;
                     } else if (n3 > n4) {
                        n3 = n4;
                     }
                  }
               }

               if (element == HUD.HudElement.MODULE_LIST) {
                  HUD.setElementPos(element, n2 + getDragWidth(element), n3);
               } else {
                  HUD.setElementPos(element, n2, n3);
               }
            } catch (Exception var15) {
            }
         }
      }
   }

   public final void onMouseRelease() {
      this.a = null;
      this.d = false;
   }

   public final boolean onMouseScroll(double d2, double d3, double d4) {
      if (d4 == (double)0.0F) {
         return false;
      } else if (!HUD.isElementVisible(HUD.HudElement.SPOTIFY_HUD)) {
         return false;
      } else {
         int[] nArray = HUD.getElementPos(HUD.HudElement.SPOTIFY_HUD);
         int n2 = SpotifyHUD.getCardW();
         int n3 = SpotifyHUD.getCardH();
         if (!(d2 < (double)nArray[0]) && !(d2 > (double)(nArray[0] + n2)) && !(d3 < (double)nArray[1]) && !(d3 > (double)(nArray[1] + n3))) {
            float f2 = (float)(d4 * 0.08);
            SpotifyHUD.setScale(SpotifyHUD.getScale() + f2);
            return true;
         } else {
            return false;
         }
      }
   }

   private static int[] getDragPos(HUD.HudElement element) {
      float scale = element == HUD.HudElement.SPOTIFY_HUD ? 1.0F : HUD.getHudScale();
      if (element == HUD.HudElement.MODULE_LIST) {
         int[] bounds = HUD.getModuleListBounds();
         int[] pos = HUD.getElementPos(HUD.HudElement.MODULE_LIST);
         int width = Math.round((float)bounds[2] * scale);
         return new int[]{pos[0] - width, Math.round((float)pos[1] * 1.0F)};
      } else {
         int[] bounds = HUD.getElementBounds(element);
         return new int[]{Math.round((float)bounds[0] * scale), Math.round((float)bounds[1] * scale)};
      }
   }

   private static int getDragWidth(HUD.HudElement element) {
      float scale = element == HUD.HudElement.SPOTIFY_HUD ? SpotifyHUD.getScale() : HUD.getHudScale();
      if (element == HUD.HudElement.MODULE_LIST) {
         return Math.round((float)HUD.getModuleListBounds()[2] * scale);
      } else if (element == HUD.HudElement.SPOTIFY_HUD) {
         return Math.round((float)SpotifyHUD.getCardW() * SpotifyHUD.getScale());
      } else {
         return class_310.method_1551() == null ? 80 : Math.round((float)HUD.getElementBounds(element)[2] * scale);
      }
   }

   private static int getDragHeight(HUD.HudElement element) {
      float scale = element == HUD.HudElement.SPOTIFY_HUD ? SpotifyHUD.getScale() : HUD.getHudScale();
      if (element == HUD.HudElement.MODULE_LIST) {
         return Math.round((float)HUD.getModuleListBounds()[3] * scale);
      } else {
         return element == HUD.HudElement.SPOTIFY_HUD ? Math.round((float)SpotifyHUD.getCardH() * SpotifyHUD.getScale()) : Math.round((float)HUD.getElementBounds(element)[3] * scale);
      }
   }

   public final void render(class_332 drawContext, int mouseX, int mouseY) {
      class_310 client = class_310.method_1551();
      if (client != null && client.field_1755 instanceof ClickGUI) {
         int accent = ClickGUIModule.getAccentARGB();

         for(HUD.HudElement element : HUD.HudElement.values()) {
            if (HUD.isElementVisible(element)) {
               int[] pos = getDragPos(element);
               int width = getDragWidth(element);
               int height = getDragHeight(element);
               boolean selected = element.name().equals(this.a);
               if (element != HUD.HudElement.MODULE_LIST) {
                  if (element == HUD.HudElement.POTION_EFFECTS) {
                     ArrayList<class_1293> effects = new ArrayList(client.field_1724.method_6026());
                     if (!effects.isEmpty()) {
                        effects.sort(Comparator.comparingInt((e) -> CustomFontRenderer.INSTANCE.getWidth(HUD.getEffectName(e))));
                        int[] effectPos = HUD.getElementPos(HUD.HudElement.POTION_EFFECTS);
                        int rowY = effectPos[1];

                        for(class_1293 effect : effects) {
                           String name = HUD.getEffectName(effect);
                           int rowWidth = CustomFontRenderer.INSTANCE.getWidth(name) + 16;
                           Render2DUtility.drawOutline(drawContext, (float)effectPos[0], (float)rowY, (float)rowWidth, 14.0F, 3.0F, 1.0F, accent, false);
                           rowY += 16;
                        }
                     }
                  } else {
                     float radius = element == HUD.HudElement.WATERMARK ? 6.0F : 8.0F;
                     if (element == HUD.HudElement.SPOTIFY_HUD) {
                        radius = 12.0F * SpotifyHUD.getScale();
                     }

                     Render2DUtility.drawOutline(drawContext, (float)pos[0], (float)pos[1], (float)width, (float)height, radius, 1.0F, accent, false);
                  }
               } else {
                  ArrayList<Module> modules = new ArrayList();

                  for(Module module : ModuleManager.INSTANCE.getModules()) {
                     if (module.isEnabled() && module.getCategory() != Category.CLIENT) {
                        modules.add(module);
                     }
                  }

                  if (modules.isEmpty()) {
                     if (selected) {
                        Render2DUtility.drawOutline(drawContext, (float)pos[0], (float)pos[1], (float)width, (float)height, 6.0F, 1.0F, accent, false);
                     }
                  } else {
                     modules.sort(Comparator.comparingInt((mod) -> CustomFontRenderer.INSTANCE.getWidth(mod.getName().toUpperCase())).reversed());
                     int[] anchor = HUD.getElementPos(HUD.HudElement.MODULE_LIST);
                     int rowY = anchor[1];

                     for(Module module : modules) {
                        String name = module.getName().toUpperCase();
                        int moduleWidth = CustomFontRenderer.INSTANCE.getWidth(name);
                        int moduleX = anchor[0] - moduleWidth - 4;
                        Render2DUtility.drawOutline(drawContext, (float)(moduleX - 4), (float)(rowY - 2), (float)(moduleWidth + 8), 14.0F, 7.0F, 1.0F, accent, false);
                        rowY += 12;
                     }
                  }
               }
            }
         }

      }
   }
}
