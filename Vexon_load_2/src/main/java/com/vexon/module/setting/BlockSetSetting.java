package com.vexon.module.setting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class BlockSetSetting extends Setting<Set<class_2248>> {
   private final List<class_2248> availableBlocks;
   private long version;

   public BlockSetSetting(String name, class_2248... blocks) {
      super(name, buildInitialBlocks(blocks));
      this.availableBlocks = class_7923.field_41175.method_10220().filter((block) -> block != class_2246.field_10124).sorted(Comparator.comparing(this::getDisplayName, String.CASE_INSENSITIVE_ORDER)).toList();
   }

   private static LinkedHashSet<class_2248> buildInitialBlocks(class_2248[] blocks) {
      LinkedHashSet<class_2248> initial = new LinkedHashSet();
      if (blocks != null) {
         Collections.addAll(initial, blocks);
         initial.remove((Object)null);
         initial.remove(class_2246.field_10124);
      }

      return initial;
   }

   public void setValue(Set<class_2248> blocks) {
      LinkedHashSet<class_2248> sanitized = new LinkedHashSet();
      if (blocks != null) {
         for(class_2248 block : blocks) {
            if (block != null && block != class_2246.field_10124) {
               sanitized.add(block);
            }
         }
      }

      super.setValue(sanitized);
      ++this.version;
   }

   public boolean contains(class_2248 block) {
      return block != null && ((Set)this.getValue()).contains(block);
   }

   public void toggle(class_2248 block) {
      if (block != null && block != class_2246.field_10124) {
         LinkedHashSet<class_2248> updated = new LinkedHashSet((Collection)this.getValue());
         if (!updated.add(block)) {
            updated.remove(block);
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

   public Set<class_2248> getSelectedBlocks() {
      return Collections.unmodifiableSet((Set)this.getValue());
   }

   public List<class_2248> getAvailableBlocks() {
      return this.availableBlocks;
   }

   public List<class_2248> filter(String query) {
      query = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
      if (query.isEmpty()) {
         return this.availableBlocks;
      } else {
         ArrayList<class_2248> matches = new ArrayList();

         for(class_2248 block : this.availableBlocks) {
            String displayName = this.getDisplayName(block).toLowerCase(Locale.ROOT);
            class_2960 blockId = class_7923.field_41175.method_10221(block);
            String id = blockId == null ? "" : blockId.toString().toLowerCase(Locale.ROOT);
            if (displayName.contains(query) || id.contains(query)) {
               matches.add(block);
            }
         }

         return matches;
      }
   }

   public String getDisplayName(class_2248 block) {
      try {
         return block.method_9518().getString();
      } catch (Exception var4) {
         class_2960 blockId = class_7923.field_41175.method_10221(block);
         return blockId == null ? "Block" : blockId.method_12832();
      }
   }

   public String getSummary() {
      if (((Set)this.getValue()).isEmpty()) {
         return "None";
      } else {
         class_2248 first = (class_2248)((Set)this.getValue()).iterator().next();
         String summary = this.getDisplayName(first);
         int extra = ((Set)this.getValue()).size() - 1;
         return extra > 0 ? summary + " +" + extra : summary;
      }
   }
}
