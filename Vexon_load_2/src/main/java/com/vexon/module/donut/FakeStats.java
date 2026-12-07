package com.vexon.module.donut;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_274;
import net.minecraft.class_5250;
import net.minecraft.class_8646;
import net.minecraft.class_9011;
import net.minecraft.class_9014;
import net.minecraft.class_9015;
import net.minecraft.class_9020;
import net.minecraft.class_274.class_275;

public final class FakeStats extends Module {
   private static FakeStats instance;
   private final Setting<String> money = new Setting<String>("Money", "0");
   private final Setting<String> shards = new Setting<String>("Shards", "0");
   private final Setting<String> kills = new Setting<String>("Kills", "0");
   private final Setting<String> deaths = new Setting<String>("Deaths", "0");
   private final Setting<String> playtime = new Setting<String>("Playtime", "0m");
   private final Random random = new Random();
   private class_266 capturedSidebarObjective;
   private String capturedObjectiveName;
   private class_266 fakeObjective;
   private FakeValues cachedFakeValues;
   private Object trackedWorld;
   private String lastSignature = "";
   private boolean dirty;
   private long lastUpdateMillis;

   public static FakeStats getInstance() {
      return instance;
   }

   public FakeStats() {
      super("FakeStats", Category.VISUALS);
      instance = this;
      this.addSetting(this.money);
      this.addSetting(this.shards);
      this.addSetting(this.kills);
      this.addSetting(this.deaths);
      this.addSetting(this.playtime);
   }

   public final void onEnable() {
      this.trackedWorld = mc.field_1687;
      this.capturedSidebarObjective = null;
      this.capturedObjectiveName = null;
      this.fakeObjective = null;
      this.lastSignature = "";
      this.money.setValue(formatLongStat(this.randomInRange(10000L, 5000000000L)));
      this.shards.setValue(formatLongStat(this.randomInRange(0L, 2500000L)));
      this.kills.setValue(String.valueOf(this.randomInRange(0L, 2000L)));
      this.deaths.setValue(String.valueOf(this.randomInRange(0L, 1000L)));
      long playtimeSeconds = this.randomInRange(0L, 15552000L);
      long hours = playtimeSeconds / 3600L;
      long days = hours / 24L;
      long hoursInDay = hours % 24L;
      long minutes = playtimeSeconds % 3600L / 60L;
      this.playtime.setValue(days > 0L ? String.format(Locale.US, "%dd %dh", days, hoursInDay) : (hours > 0L ? String.format(Locale.US, "%dh %dm", hours, minutes) : String.format(Locale.US, "%dm", minutes)));
      this.cachedFakeValues = new FakeValues(defaultIfEmpty(this.money.getValue(), "0"), defaultIfEmpty(this.shards.getValue(), "0"), defaultIfEmpty(this.kills.getValue(), "0"), defaultIfEmpty(this.deaths.getValue(), "0"), defaultIfEmpty(this.playtime.getValue(), "0m"));
      this.dirty = true;
   }

   public final void onDisable() {
      this.trackedWorld = null;
      this.lastSignature = "";
      this.dirty = false;
      class_266 capturedObjective = this.capturedSidebarObjective;
      class_266 fakeObjectiveToRemove = this.fakeObjective;
      this.capturedSidebarObjective = null;
      this.capturedObjectiveName = null;
      this.fakeObjective = null;
      if (mc.field_1687 != null) {
         class_269 scoreboard = mc.field_1687.method_8428();

         try {
            if (fakeObjectiveToRemove != null) {
               scoreboard.method_1194(fakeObjectiveToRemove);
            }

            if (capturedObjective != null && scoreboard.method_1151().contains(capturedObjective)) {
               scoreboard.method_1158(class_8646.field_45157, capturedObjective);
            }

            return;
         } catch (Exception var5) {
         }
      }

   }

   public final void onTick() {
      if (mc.field_1687 == null) {
         this.capturedSidebarObjective = null;
         this.capturedObjectiveName = null;
         this.fakeObjective = null;
         this.trackedWorld = null;
         this.lastSignature = "";
      } else {
         if (mc.field_1687 != this.trackedWorld) {
            this.capturedSidebarObjective = null;
            this.capturedObjectiveName = null;
            this.fakeObjective = null;
            this.lastSignature = "";
            this.trackedWorld = mc.field_1687;
            this.dirty = true;
         }

         this.ensureSidebarCapture();
         if (this.capturedSidebarObjective != null) {
            class_269 scoreboard = mc.field_1687.method_8428();
            if (!scoreboard.method_1151().contains(this.capturedSidebarObjective)) {
               this.capturedSidebarObjective = null;
               this.ensureSidebarCapture();
               if (this.capturedSidebarObjective == null) {
                  return;
               }
            }

            class_266 sourceObjective = this.capturedSidebarObjective;
            ArrayList<SidebarLine> sidebarLines = new ArrayList();
            List<class_9011> entries = new ArrayList(scoreboard.method_1184(sourceObjective));
            entries.removeIf(class_9011::method_55385);
            entries.sort(Comparator.comparingInt(class_9011::comp_2128).reversed());
            if (entries.size() > 15) {
               entries = new ArrayList(entries.subList(0, 15));
            }

            for(class_9011 entry : entries) {
               int score = entry.comp_2128();
               class_2561 lineText;
               if (entry.comp_2129() != null) {
                  lineText = entry.comp_2129().method_27661();
               } else {
                  class_2561 nameText = entry.method_55387() != null ? entry.method_55387().method_27661() : class_2561.method_43470(entry.comp_2127());
                  lineText = class_268.method_1142(scoreboard.method_1164(entry.comp_2127()), nameText).method_27661();
               }

               sidebarLines.add(new SidebarLine(score, lineText));
            }

            class_5250 title = sourceObjective.method_1114() != null ? sourceObjective.method_1114().method_27661() : class_2561.method_43470("Donut SMP");
            StringBuilder signatureBuilder = new StringBuilder(title.getString());

            for(SidebarLine line : sidebarLines) {
               signatureBuilder.append('\n').append(line.score()).append(':').append(line.text().getString());
            }

            signatureBuilder.append('\n').append(this.cachedFakeValues != null ? this.cachedFakeValues.toKey() : "");
            SidebarSnapshot snapshot = new SidebarSnapshot(title, sidebarLines, signatureBuilder.toString());
            FakeValues fakeValues = new FakeValues(defaultIfEmpty(this.money.getValue(), "0"), defaultIfEmpty(this.shards.getValue(), "0"), defaultIfEmpty(this.kills.getValue(), "0"), defaultIfEmpty(this.deaths.getValue(), "0"), defaultIfEmpty(this.playtime.getValue(), "0m"));
            if (this.cachedFakeValues == null || !this.cachedFakeValues.toKey().equals(fakeValues.toKey())) {
               this.cachedFakeValues = fakeValues;
               this.dirty = true;
            }

            if (!snapshot.signature().equals(this.lastSignature) || this.fakeObjective == null) {
               this.dirty = true;
            }

            if (this.dirty && this.cachedFakeValues != null && System.currentTimeMillis() - this.lastUpdateMillis >= 500L) {
               this.lastUpdateMillis = System.currentTimeMillis();
               class_266 existingObjective = scoreboard.method_1170("vexon_fake_stats");
               if (existingObjective != null) {
                  scoreboard.method_1194(existingObjective);
               }

               this.fakeObjective = scoreboard.method_1168("vexon_fake_stats", class_274.field_1468, snapshot.title().method_27661(), class_275.field_1472, true, class_9020.field_47557);
               scoreboard.method_1158(class_8646.field_45157, this.fakeObjective);
               List<SidebarLine> snapshotLines = snapshot.lines();
               int statIndex = 0;
               String[] fakeStatValues = new String[]{this.cachedFakeValues.money(), this.cachedFakeValues.shards(), this.cachedFakeValues.kills(), this.cachedFakeValues.deaths(), this.cachedFakeValues.playtime()};

               for(int lineIndex = 0; lineIndex < snapshotLines.size(); ++lineIndex) {
                  SidebarLine line = (SidebarLine)snapshotLines.get(lineIndex);
                  class_9015 holder = class_9015.method_55422("fake_stats_line_" + lineIndex);
                  class_9014 scoreAccess = scoreboard.method_1180(holder, this.fakeObjective);
                  scoreAccess.method_55410(snapshotLines.size() - lineIndex);
                  class_2561 displayText;
                  if (line.text().getString().trim().matches(".*\\d.*") && statIndex < fakeStatValues.length) {
                     displayText = this.replaceFirstNumber(line.text(), fakeStatValues[statIndex], extractTextSegments(line.text()));
                     ++statIndex;
                  } else {
                     displayText = line.text().method_27661();
                  }

                  scoreAccess.method_55411(displayText);
                  scoreAccess.method_55412(class_9020.field_47557);
               }

               this.lastSignature = snapshot.signature();
               this.dirty = false;
            }

            if (this.fakeObjective != null && scoreboard.method_1189(class_8646.field_45157) != this.fakeObjective) {
               scoreboard.method_1158(class_8646.field_45157, this.fakeObjective);
            }

         }
      }
   }

   public final class_2561 fakeFooterText(class_2561 text) {
      if (this.cachedFakeValues == null) {
         return text;
      } else {
         String sourceText = text.getString();
         Matcher matcher = Pattern.compile("(\\$\\s*)([0-9][0-9.,]*[KkMmBbTt]?)").matcher(sourceText);
         if (!matcher.find()) {
            return text;
         } else {
            String var10000 = text.getString().substring(0, matcher.start(2));
            String updated = var10000 + this.cachedFakeValues.money() + text.getString().substring(matcher.end(2));
            List<TextSegment> segments = extractTextSegments(text);
            class_2583 style = segments.isEmpty() ? class_2583.field_24360 : ((TextSegment)segments.get(0)).style();
            return class_2561.method_43470(updated).method_10862(style);
         }
      }
   }

   private class_2561 replaceFirstNumber(class_2561 source, String replacement, List<TextSegment> segments) {
      String sourceText = source.getString();
      int digitIndex = -1;

      for(int i = 0; i < sourceText.length(); ++i) {
         char ch = sourceText.charAt(i);
         if (Character.isDigit(ch) || ch == '-' && i + 1 < sourceText.length() && Character.isDigit(sourceText.charAt(i + 1))) {
            digitIndex = i;
            break;
         }
      }

      if (digitIndex < 0) {
         class_5250 rebuilt = class_2561.method_43473();

         for(TextSegment segment : segments) {
            rebuilt.method_10852(class_2561.method_43470(segment.value()).method_10862(segment.style()));
         }

         return rebuilt;
      } else {
         class_5250 prefix = class_2561.method_43473();
         int remaining = digitIndex;

         for(TextSegment segment : segments) {
            if (remaining <= 0) {
               break;
            }

            String value = segment.value();
            int take = Math.min(value.length(), remaining);
            prefix.method_10852(class_2561.method_43470(value.substring(0, take)).method_10862(segment.style()));
            remaining -= take;
         }

         class_2583 replacementStyle = class_2583.field_24360;
         int stylePos = digitIndex;

         for(TextSegment segment : segments) {
            if (!segment.value().isEmpty()) {
               replacementStyle = segment.style();
            }

            if (stylePos < segment.value().length()) {
               replacementStyle = segment.style();
               break;
            }

            stylePos -= segment.value().length();
         }

         prefix.method_10852(class_2561.method_43470(replacement).method_10862(replacementStyle));
         return prefix;
      }
   }

   private void ensureSidebarCapture() {
      if (mc.field_1687 != null) {
         class_269 scoreboard = mc.field_1687.method_8428();
         class_266 sidebarObjective = scoreboard.method_1189(class_8646.field_45157);
         if (sidebarObjective != null && !"vexon_fake_stats".equals(sidebarObjective.method_1113())) {
            this.capturedSidebarObjective = sidebarObjective;
            this.capturedObjectiveName = sidebarObjective.method_1113();
         } else if (this.capturedSidebarObjective == null || !scoreboard.method_1151().contains(this.capturedSidebarObjective)) {
            if (this.capturedObjectiveName != null && (sidebarObjective = scoreboard.method_1170(this.capturedObjectiveName)) != null && !"vexon_fake_stats".equals(sidebarObjective.method_1113())) {
               this.capturedSidebarObjective = sidebarObjective;
            } else {
               for(class_266 objective : scoreboard.method_1151()) {
                  if (!"vexon_fake_stats".equals(objective.method_1113())) {
                     this.capturedSidebarObjective = objective;
                     this.capturedObjectiveName = objective.method_1113();
                     return;
                  }
               }

            }
         }
      }
   }

   private static List<TextSegment> extractTextSegments(class_2561 text) {
      ArrayList<TextSegment> segments = new ArrayList();
      text.method_27658((style, string) -> {
         if (!string.isEmpty()) {
            segments.add(new TextSegment(string, style));
         }

         return Optional.empty();
      }, class_2583.field_24360);
      return segments;
   }

   private long randomInRange(long min, long max) {
      return min >= max ? min : min + (long)Math.floor(this.random.nextDouble() * (double)(max - min + 1L));
   }

   private static String formatLongStat(long value) {
      long absValue = Math.abs(value);
      if (absValue < 1000L) {
         return Long.toString(value);
      } else if (absValue < 1000000L) {
         return formatScaled((double)value / (double)1000.0F, "K");
      } else {
         return absValue < 1000000000L ? formatScaled((double)value / (double)1000000.0F, "M") : formatScaled((double)value / (double)1.0E9F, "B");
      }
   }

   private static String formatScaled(double value, String suffix) {
      String format = value >= (double)100.0F ? "%.0f%s" : (value >= (double)10.0F ? "%.1f%s" : "%.2f%s");
      return String.format(Locale.US, format, value, suffix);
   }

   private static String defaultIfEmpty(String value, String fallback) {
      if (value == null) {
         return fallback;
      } else {
         value = value.trim();
         return value.isEmpty() ? fallback : value;
      }
   }

   static final class FakeValues {
      private final String money;
      private final String shards;
      private final String kills;
      private final String deaths;
      private final String playtime;

      FakeValues(String money, String shards, String kills, String deaths, String playtime) {
         this.money = money;
         this.shards = shards;
         this.kills = kills;
         this.deaths = deaths;
         this.playtime = playtime;
      }

      String money() {
         return this.money;
      }

      String shards() {
         return this.shards;
      }

      String kills() {
         return this.kills;
      }

      String deaths() {
         return this.deaths;
      }

      String playtime() {
         return this.playtime;
      }

      String toKey() {
         return this.money + "|" + this.shards + "|" + this.kills + "|" + this.deaths + "|" + this.playtime;
      }
   }

   static final class SidebarSnapshot {
      private final class_2561 title;
      private final List<SidebarLine> lines;
      private final String signature;

      SidebarSnapshot(class_2561 title, List<SidebarLine> lines, String signature) {
         this.title = title;
         this.lines = lines;
         this.signature = signature;
      }

      public final String toString() {
         String var10000 = String.valueOf(this.title);
         return "SidebarSnapshot{title=" + var10000 + ", signature=" + this.signature + "}";
      }

      public final int hashCode() {
         return this.title.hashCode() * 31 + this.signature.hashCode();
      }

      public final boolean equals(Object object) {
         if (!(object instanceof SidebarSnapshot other)) {
            return false;
         } else {
            return this.title.equals(other.title) && this.lines.equals(other.lines) && this.signature.equals(other.signature);
         }
      }

      public final class_2561 title() {
         return this.title;
      }

      public final List<SidebarLine> lines() {
         return this.lines;
      }

      public final String signature() {
         return this.signature;
      }
   }

   static final class SidebarLine {
      private final int score;
      private final class_2561 text;

      SidebarLine(int score, class_2561 text) {
         this.score = score;
         this.text = text;
      }

      public final String toString() {
         int var10000 = this.score;
         return "SidebarLine{score=" + var10000 + ", text=" + String.valueOf(this.text) + "}";
      }

      public final int hashCode() {
         return this.score * 31 + this.text.hashCode();
      }

      public final boolean equals(Object object) {
         if (!(object instanceof SidebarLine other)) {
            return false;
         } else {
            return this.score == other.score && this.text.equals(other.text);
         }
      }

      public final int score() {
         return this.score;
      }

      public final class_2561 text() {
         return this.text;
      }
   }

   static final class TextSegment {
      private final String value;
      private final class_2583 style;

      TextSegment(String value, class_2583 style) {
         this.value = value;
         this.style = style;
      }

      public final String toString() {
         return "TextSegment{value=" + this.value + "}";
      }

      public final int hashCode() {
         return this.value.hashCode() * 31 + this.style.hashCode();
      }

      public final boolean equals(Object object) {
         if (!(object instanceof TextSegment other)) {
            return false;
         } else {
            return this.value.equals(other.value) && this.style.equals(other.style);
         }
      }

      public final String value() {
         return this.value;
      }

      public final class_2583 style() {
         return this.style;
      }
   }
}
