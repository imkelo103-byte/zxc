package com.vexon.module.misc;

import com.vexon.module.ActivatableModule;
import com.vexon.module.Category;
import com.vexon.module.client.Friends;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_3966;
import net.minecraft.class_412;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_639;
import net.minecraft.class_642;
import net.minecraft.class_8646;
import net.minecraft.class_9011;
import net.minecraft.class_9112;
import net.minecraft.class_239.class_240;
import net.minecraft.class_642.class_8678;

public final class AutoLog extends ActivatableModule {
   private long lastDamageTime;
   private long lastCombatActionTime;
   private long lastCombatHudTime;
   private float previousHealth = -1.0F;
   private int lastAttackedTick = -1;
   private int lastAttackTick = -1;
   private String serverAddress;
   private int serverPort;
   private String serverName;
   private boolean reconnectPending;
   private long reconnectAt;

   public AutoLog() {
      super("AutoLog", Category.MISC);
   }

   public void onActivationKeyPressed() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.saveServerInfo();
         if (mc.method_1562() != null && mc.method_1562().method_48296() != null) {
            mc.method_1562().method_48296().method_10747(class_2561.method_43470("[AutoLog] Manual leave"));
         }

         this.reconnectPending = true;
         this.reconnectAt = System.currentTimeMillis() + 3000L;
      }
   }

   public void onEnable() {
      this.lastDamageTime = 0L;
      this.lastCombatActionTime = 0L;
      this.lastCombatHudTime = 0L;
      this.previousHealth = getTotalHealth();
      this.lastAttackedTick = getLastAttackedTick();
      this.lastAttackTick = getLastAttackTick();
      if (mc.field_1724 != null && mc.field_1687 != null && (this.isInCombatContext() || isInCombat() || this.isCombatHudVisible())) {
         long now = System.currentTimeMillis();
         this.lastDamageTime = now;
         this.lastCombatActionTime = now;
         this.lastCombatHudTime = now;
      }

   }

   public void onTick() {
      if (this.reconnectPending && mc.field_1724 == null && mc.field_1687 == null) {
         if (System.currentTimeMillis() >= this.reconnectAt && this.serverAddress != null) {
            this.reconnectPending = false;
            class_642 info = new class_642(this.serverName != null ? this.serverName : this.serverAddress, this.serverAddress + ":" + this.serverPort, class_8678.field_45611);
            class_412.method_36877(new class_500(new class_442()), mc, class_639.method_2950(info.field_3761), info, false, (class_9112)null);
         }

      } else if (mc.field_1724 != null && mc.field_1687 != null) {
         long now = System.currentTimeMillis();
         float health = getTotalHealth();
         boolean healthDropped = this.previousHealth >= 0.0F && health + 0.001F < this.previousHealth;
         this.previousHealth = health;
         if (mc.field_1724.field_6235 <= 0 && !healthDropped) {
            int attackedTick = getLastAttackedTick();
            if (attackedTick > 0 && attackedTick != this.lastAttackedTick) {
               this.lastAttackedTick = attackedTick;
               if (wasRecentlyAttackedByPlayer()) {
                  this.lastDamageTime = now;
               }
            }
         } else {
            this.lastDamageTime = now;
         }

         if (this.isCombatHudVisible()) {
            this.lastCombatHudTime = now;
         }

         if (mc.field_1690.field_1886.method_1434() && mc.field_1765 != null && mc.field_1765.method_17783() == class_240.field_1331) {
            class_239 var7 = mc.field_1765;
            if (var7 instanceof class_3966) {
               class_3966 entityHit = (class_3966)var7;
               class_1297 var12 = entityHit.method_17782();
               if (var12 instanceof class_1657) {
                  class_1657 target = (class_1657)var12;
                  if (target != mc.field_1724) {
                     this.lastCombatActionTime = now;
                  }
               }
            }
         }

         int attackTick = getLastAttackTick();
         if (attackTick > 0 && attackTick != this.lastAttackTick) {
            this.lastAttackTick = attackTick;
            if (isAttackingPlayer()) {
               this.lastCombatActionTime = now;
            }
         }

         if (!this.isCombatHudVisible() && !isInCombat() && now - this.lastCombatHudTime >= 1500L && (this.lastDamageTime <= 0L && this.lastCombatActionTime <= 0L || now - Math.max(this.lastDamageTime, this.lastCombatActionTime) >= 20000L)) {
            for(class_1657 player : mc.field_1687.method_18456()) {
               if (player != mc.field_1724 && !player.method_7325() && (!Friends.isAutoLog() || !Friends.isFriend(player.method_5477().getString()))) {
                  if (mc.method_1562() != null && mc.method_1562().method_48296() != null) {
                     this.saveServerInfo();
                     mc.method_1562().method_48296().method_10747(class_2561.method_43470("[AutoLog] Player detected: " + player.method_5477().getString()));
                     this.toggle();
                  }

                  return;
               }
            }

         }
      }
   }

   private void saveServerInfo() {
      if (mc.method_1558() != null) {
         class_642 entry = mc.method_1558();
         class_639 parsed = class_639.method_2950(entry.field_3761);
         this.serverAddress = parsed.method_2952();
         this.serverPort = parsed.method_2954();
         this.serverName = entry.field_3752;
      }

   }

   private boolean isInCombatContext() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (mc.field_1724.field_6235 <= 0 && !isInCombat()) {
            if (mc.field_1765 != null && mc.field_1765.method_17783() == class_240.field_1331) {
               class_239 var3 = mc.field_1765;
               if (var3 instanceof class_3966) {
                  class_3966 entityHit = (class_3966)var3;
                  class_1297 var6 = entityHit.method_17782();
                  if (var6 instanceof class_1657) {
                     class_1657 target = (class_1657)var6;
                     if (target != mc.field_1724 && !target.method_7325()) {
                        return true;
                     }
                  }
               }
            }

            for(class_1657 player : mc.field_1687.method_18456()) {
               if (player != mc.field_1724 && !player.method_7325() && mc.field_1724.method_5858(player) <= (double)64.0F) {
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private static boolean isInCombat() {
      return wasRecentlyAttackedByPlayer() || isAttackingPlayer();
   }

   private static boolean wasRecentlyAttackedByPlayer() {
      if (mc.field_1724 == null) {
         return false;
      } else {
         class_1309 attacker = mc.field_1724.method_49107();
         if (attacker instanceof class_1657) {
            class_1657 player = (class_1657)attacker;
            if (player != mc.field_1724 && !player.method_7325()) {
               return isRecentCombatTick(mc.field_1724.method_6117());
            }
         }

         return false;
      }
   }

   private static boolean isAttackingPlayer() {
      if (mc.field_1724 == null) {
         return false;
      } else {
         class_1309 target = mc.field_1724.method_6052();
         if (target instanceof class_1657) {
            class_1657 player = (class_1657)target;
            if (player != mc.field_1724 && !player.method_7325()) {
               return isRecentCombatTick(mc.field_1724.method_6083());
            }
         }

         return false;
      }
   }

   private static boolean isRecentCombatTick(int tick) {
      if (mc.field_1724 != null && tick > 0) {
         int age = mc.field_1724.field_6012 - tick;
         return age >= 0 && age < 400;
      } else {
         return false;
      }
   }

   private static int getLastAttackedTick() {
      return mc.field_1724 != null ? mc.field_1724.method_6117() : -1;
   }

   private static int getLastAttackTick() {
      return mc.field_1724 != null ? mc.field_1724.method_6083() : -1;
   }

   private boolean isCombatHudVisible() {
      if (mc.field_1687 != null && scoreboardShowsCombat(mc.field_1687.method_8428())) {
         return true;
      } else {
         Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap());
         return mc.field_1705 != null && this.searchForCombatText(mc.field_1705, 0, visited);
      }
   }

   private static boolean scoreboardShowsCombat(class_269 scoreboard) {
      if (scoreboard == null) {
         return false;
      } else {
         for(class_266 objective : scoreboard.method_1151()) {
            if (containsCombatText(objective.method_1113()) || containsCombatText(objective.method_1114())) {
               return true;
            }
         }

         for(class_8646 slot : class_8646.values()) {
            class_266 objective = scoreboard.method_1189(slot);
            if (objective != null) {
               if (containsCombatText(objective.method_1113()) || containsCombatText(objective.method_1114())) {
                  return true;
               }

               for(class_9011 entry : scoreboard.method_1184(objective)) {
                  if (containsCombatText(entry.comp_2127()) || containsCombatText(entry.method_55387()) || containsCombatText(entry.comp_2129())) {
                     return true;
                  }

                  if (containsCombatTeam(scoreboard.method_1164(entry.comp_2127()))) {
                     return true;
                  }
               }
            }
         }

         Iterator<class_268> teams = scoreboard.method_1159().iterator();

         while(teams.hasNext()) {
            if (containsCombatTeam((class_268)teams.next())) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean containsCombatTeam(class_268 team) {
      return team != null && (containsCombatText(team.method_1197()) || containsCombatText(team.method_1140()) || containsCombatText(team.method_1144()) || containsCombatText(team.method_1136()));
   }

   private boolean searchForCombatText(Object object, int depth, Set<Object> visited) {
      if (object != null && depth <= 4) {
         if (object instanceof class_2561) {
            class_2561 text = (class_2561)object;
            return containsCombatText(text.getString());
         } else if (object instanceof String) {
            String string = (String)object;
            return containsCombatText(string);
         } else if (!visited.add(object)) {
            return false;
         } else if (object instanceof Map) {
            Map<?, ?> map = (Map)object;

            for(Map.Entry<?, ?> entry : map.entrySet()) {
               if (this.searchForCombatText(entry.getKey(), depth + 1, visited) || this.searchForCombatText(entry.getValue(), depth + 1, visited)) {
                  return true;
               }
            }

            return false;
         } else if (object instanceof Collection) {
            for(Object element : (Collection)object) {
               if (this.searchForCombatText(element, depth + 1, visited)) {
                  return true;
               }
            }

            return false;
         } else {
            String className = object.getClass().getName();
            if (!className.startsWith("net.minecraft.scoreboard.") && !className.startsWith("net.minecraft.text.") && !className.startsWith("net.minecraft.client.gui.hud.") && !className.startsWith("net.minecraft.client.network.") && !className.startsWith("java.util.")) {
               return false;
            } else {
               for(Class<?> clazz = object.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
                  for(Field field : clazz.getDeclaredFields()) {
                     if (!Modifier.isStatic(field.getModifiers()) && !field.getType().isPrimitive() && !field.getDeclaringClass().getName().startsWith("java.lang")) {
                        try {
                           field.setAccessible(true);
                           if (this.searchForCombatText(field.get(object), depth + 1, visited)) {
                              return true;
                           }
                        } catch (Exception var11) {
                        }
                     }
                  }
               }

               return false;
            }
         }
      } else {
         return false;
      }
   }

   private static boolean containsCombatText(String text) {
      return text != null && text.toLowerCase().contains("combat");
   }

   private static boolean containsCombatText(class_2561 text) {
      return text != null && containsCombatText(text.getString());
   }

   private static float getTotalHealth() {
      return mc.field_1724 != null ? mc.field_1724.method_6032() + mc.field_1724.method_6067() : -1.0F;
   }
}
