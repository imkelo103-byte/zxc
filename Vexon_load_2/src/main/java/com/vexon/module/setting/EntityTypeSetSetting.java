package com.vexon.module.setting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.class_1299;
import net.minecraft.class_1311;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class EntityTypeSetSetting extends Setting<Set<class_1299<?>>> {
   private final List<class_1299<?>> availableMobs;
   private long version;

   public EntityTypeSetSetting(String name, class_1299<?>... defaults) {
      super(name, new LinkedHashSet());
      if (defaults != null) {
         ((Set)this.getValue()).addAll(List.of(defaults));
         ((Set)this.getValue()).remove((Object)null);
      }

      this.availableMobs = class_7923.field_41177.method_10220().filter(EntityTypeSetSetting::isSelectable).sorted(Comparator.comparing(this::getDisplayName, String.CASE_INSENSITIVE_ORDER)).toList();
   }

   private static boolean isSelectable(class_1299<?> entityType) {
      class_1311 group = entityType.method_5891();
      return group == class_1311.field_6302 || group == class_1311.field_6294 || group == class_1311.field_6303 || group == class_1311.field_34447 || group == class_1311.field_30092 || group == class_1311.field_6300 || group == class_1311.field_24460;
   }

   public void setValue(Set<class_1299<?>> value) {
      LinkedHashSet<class_1299<?>> sanitized = new LinkedHashSet();
      if (value != null) {
         for(class_1299<?> entityType : value) {
            if (entityType != null) {
               sanitized.add(entityType);
            }
         }
      }

      super.setValue(sanitized);
      ++this.version;
   }

   public boolean contains(class_1299<?> entityType) {
      return entityType != null && ((Set)this.getValue()).contains(entityType);
   }

   public void toggle(class_1299<?> entityType) {
      if (entityType != null) {
         LinkedHashSet<class_1299<?>> updated = new LinkedHashSet((Collection)this.getValue());
         if (!updated.add(entityType)) {
            updated.remove(entityType);
         }

         this.setValue(updated);
      }
   }

   public void clear() {
      if (!((Set)this.getValue()).isEmpty()) {
         this.setValue(Collections.emptySet());
      }
   }

   public int size() {
      return ((Set)this.getValue()).size();
   }

   public long getVersion() {
      return this.version;
   }

   public Set<class_1299<?>> getSelectedMobs() {
      return Collections.unmodifiableSet((Set)this.getValue());
   }

   public List<class_1299<?>> getAvailableMobs() {
      return this.availableMobs;
   }

   public List<class_1299<?>> filter(String query) {
      query = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
      if (query.isEmpty()) {
         return this.availableMobs;
      } else {
         ArrayList<class_1299<?>> matches = new ArrayList();

         for(class_1299<?> entityType : this.availableMobs) {
            String displayName = this.getDisplayName(entityType).toLowerCase(Locale.ROOT);
            class_2960 id = class_7923.field_41177.method_10221(entityType);
            String idString = id == null ? "" : id.toString().toLowerCase(Locale.ROOT);
            if (displayName.contains(query) || idString.contains(query)) {
               matches.add(entityType);
            }
         }

         return matches;
      }
   }

   public String getDisplayName(class_1299<?> entityType) {
      try {
         return entityType.method_5897().getString();
      } catch (Exception var4) {
         class_2960 id = class_7923.field_41177.method_10221(entityType);
         return id == null ? "Mob" : id.method_12832();
      }
   }

   public String getSummary() {
      if (((Set)this.getValue()).isEmpty()) {
         return "None";
      } else {
         class_1299<?> first = (class_1299)((Set)this.getValue()).iterator().next();
         String summary = this.getDisplayName(first);
         int extra = ((Set)this.getValue()).size() - 1;
         return extra > 0 ? summary + " +" + extra : summary;
      }
   }
}
