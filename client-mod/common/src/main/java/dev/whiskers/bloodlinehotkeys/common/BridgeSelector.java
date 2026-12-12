package dev.whiskers.bloodlinehotkeys.common;

import java.util.ArrayList;
import java.util.List;

/**
 * Decides which version-specific "bridge" to load for a Minecraft version. Pure Java (no Fabric, no Minecraft) so it
 * can be tested and used from the one entrypoint that every build shares.
 *
 * <p>To support a new Minecraft version: add its module, put the module's classes in their own package
 * ({@code dev.whiskers.bloodlinehotkeys.<id>}) and add one line to {@link #BRIDGES}.
 */
public final class BridgeSelector {
   public static final String BASE_PACKAGE = "dev.whiskers.bloodlinehotkeys";

   /** One version-specific implementation: the package its classes live in and the versions it supports. */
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

      /** Fully qualified name of the bridge's client entry class (it implements ClientModInitializer). */
      public String entryClass() {
         return BASE_PACKAGE + "." + this.id + ".BloodlineHotkeysClient";
      }

      /** Human readable range, e.g. "1.16.x". */
      public String label() {
         return this.label;
      }

      boolean supports(int[] version) {
         return compare(version, this.from) >= 0 && compare(version, this.until) < 0;
      }
   }

   // from (inclusive), until (exclusive). Ranges are kept to what each module was actually built against.
   private static final Bridge[] BRIDGES = new Bridge[]{
      new Bridge("v1_16_5", "1.16", "1.17", "1.16.x"),
      new Bridge("v1_21_11", "1.21.11", "1.21.12", "1.21.11"),
      new Bridge("v26_2", "26.2", "26.3", "26.2.x")
   };

   private BridgeSelector() {
   }

   /** The bridge for this Minecraft version string (e.g. "1.21.11", "26.2", "26.2-snapshot-1"), or null if none fits. */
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

   /** The supported ranges, for messages: "1.16.x, 1.21.11, 26.2.x". */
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

   /** Ids of every known bridge, in table order. */
   public static List<String> bridgeIds() {
      List<String> ids = new ArrayList<String>();
      for(Bridge bridge : BRIDGES) {
         ids.add(bridge.id);
      }

      return ids;
   }

   /**
    * Leading numbers of a version string: "1.21.11" gives [1,21,11]; anything after a '-' or '+' is ignored and a
    * non-numeric piece ends the number list ("24w14a" gives []). Returns an empty array for null or nonsense.
    */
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

   /** Compares two number lists, treating missing trailing numbers as 0 ("1.21" equals "1.21.0"). */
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
