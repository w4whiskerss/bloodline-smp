package dev.whiskers.bloodlinehotkeys.common;

import java.util.ArrayList;
import java.util.List;

public final class BridgeSelector {
   public static final String BASE_PACKAGE = "dev.whiskers.bloodlinehotkeys";

   public static final class Bridge {
      public final String id;
      private final int[] from;
      private final int[] until;
      private final String label;

      Bridge(String id, String from, String until, String label) {
         this.id = id;
         this.from = parse(from);
         this.until = parse(until);
         this.label = label;
      }

      public String entryClass() {
         return BASE_PACKAGE + "." + this.id + ".BloodlineHotkeysClient";
      }

      public String label() {
         return this.label;
      }

      boolean supports(int[] version) {
         return compare(version, this.from) >= 0 && compare(version, this.until) < 0;
      }
   }

   private static final Bridge[] BRIDGES = new Bridge[]{
      new Bridge("v1_16_5", "1.16", "1.17", "1.16.x"),
      new Bridge("v1_18_2", "1.17", "1.19", "1.17-1.18.x"),
      new Bridge("v1_19_2", "1.19.1", "1.19.3", "1.19.1-1.19.2"),
      new Bridge("v1_19_4", "1.19.3", "1.20", "1.19.3-1.19.4"),
      new Bridge("v1_20_1", "1.20", "1.20.5", "1.20-1.20.4"),
      new Bridge("v1_20_6", "1.20.5", "1.21", "1.20.5-1.20.6"),
      new Bridge("v1_21_1", "1.21", "1.21.2", "1.21-1.21.1"),
      new Bridge("v1_21_5", "1.21.2", "1.21.6", "1.21.2-1.21.5"),
      new Bridge("v1_21_8", "1.21.6", "1.21.9", "1.21.6-1.21.8"),
      new Bridge("v1_21_10", "1.21.9", "1.21.11", "1.21.9-1.21.10"),
      new Bridge("v1_21_11", "1.21.11", "1.21.12", "1.21.11"),
      new Bridge("v26_2", "26.2", "26.3", "26.2.x"),
      new Bridge("v26_3", "26.3", "26.4", "26.3.x"),
      new Bridge("v26_4", "26.4", "26.5", "26.4.x")
   };

   private BridgeSelector() {
   }

   public static Bridge select(String minecraftVersion) {
      int[] version = parse(minecraftVersion);
      if (version.length == 0) {
         return null;
      }

      for(Bridge bridge : BRIDGES) {
         if (bridge.supports(version)) {
            return bridge;
         }
      }

      return null;
   }

   public static String supportedVersions() {
      StringBuilder out = new StringBuilder();
      for(Bridge bridge : BRIDGES) {
         if (out.length() > 0) {
            out.append(", ");
         }

         out.append(bridge.label);
      }

      return out.toString();
   }

   public static List<String> bridgeIds() {
      List<String> ids = new ArrayList<String>();
      for(Bridge bridge : BRIDGES) {
         ids.add(bridge.id);
      }

      return ids;
   }

   static int[] parse(String text) {
      if (text == null) {
         return new int[0];
      }

      String trimmed = text.trim();
      int cut = trimmed.length();
      for(int i = 0; i < trimmed.length(); ++i) {
         char c = trimmed.charAt(i);
         if (c == '-' || c == '+') {
            cut = i;
            break;
         }
      }

      List<Integer> numbers = new ArrayList<Integer>();
      for(String piece : trimmed.substring(0, cut).split("\\.")) {
         if (piece.length() == 0 || piece.length() > 6) {
            break;
         }

         boolean digits = true;
         for(int i = 0; i < piece.length(); ++i) {
            if (!Character.isDigit(piece.charAt(i))) {
               digits = false;
               break;
            }
         }

         if (!digits) {
            break;
         }

         numbers.add(Integer.valueOf(Integer.parseInt(piece)));
      }

      int[] result = new int[numbers.size()];
      for(int i = 0; i < result.length; ++i) {
         result[i] = numbers.get(i).intValue();
      }

      return result;
   }

   static int compare(int[] a, int[] b) {
      int length = Math.max(a.length, b.length);
      for(int i = 0; i < length; ++i) {
         int x = i < a.length ? a[i] : 0;
         int y = i < b.length ? b[i] : 0;
         if (x != y) {
            return x < y ? -1 : 1;
         }
      }

      return 0;
   }
}
