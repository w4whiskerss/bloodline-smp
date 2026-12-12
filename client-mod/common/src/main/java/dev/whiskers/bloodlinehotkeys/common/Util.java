package dev.whiskers.bloodlinehotkeys.common;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Properties;

/** Small helpers shared by every version of the mod. No Minecraft classes in here. */
public final class Util {
   private Util() {
   }

   public static boolean blank(String value) {
      return value == null || value.trim().isEmpty();
   }

   public static String trim(String value, int maxLength) {
      return value.length() <= maxLength ? value : value.substring(0, maxLength - 1) + ".";
   }

   public static String normalizeServerAddress(String value) {
      return value == null ? "" : value.trim().toLowerCase();
   }

   public static String formatMillis(long millis) {
      long totalSeconds = Math.max(0L, millis / 1000L);
      long minutes = totalSeconds / 60L;
      long seconds = totalSeconds % 60L;
      return minutes > 0L ? minutes + "m " + seconds + "s" : seconds + "s";
   }

   public static int parseInt(String value, int fallback) {
      try {
         return value == null ? fallback : Integer.parseInt(value);
      } catch (NumberFormatException exception) {
         return fallback;
      }
   }

   public static long parseLong(String value, long fallback) {
      try {
         return value == null ? fallback : Long.parseLong(value);
      } catch (NumberFormatException exception) {
         return fallback;
      }
   }

   public static float parseFloat(String value, float fallback) {
      try {
         if (value == null) {
            return fallback;
         }

         float parsed = Float.parseFloat(value.trim());
         return Float.isNaN(parsed) || Float.isInfinite(parsed) ? fallback : parsed;
      } catch (NumberFormatException exception) {
         return fallback;
      }
   }

   public static double parseDouble(String value, double fallback) {
      try {
         if (value == null) {
            return fallback;
         }

         double parsed = Double.parseDouble(value.trim());
         return Double.isNaN(parsed) || Double.isInfinite(parsed) ? fallback : parsed;
      } catch (NumberFormatException exception) {
         return fallback;
      }
   }

   public static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   /** Converts a stored 0..1 fraction into a pixel position for the current screen size, keeping the element fully on screen. */
   public static int absolutePos(float normalized, int screenSize, int elementSize) {
      int free = Math.max(0, screenSize - elementSize);
      return clamp(Math.round(Math.max(0.0F, Math.min(1.0F, normalized)) * (float)free), 0, free);
   }

   /** Converts a pixel position into a 0..1 fraction of the free space on the current screen size. */
   public static float normalizedPos(int position, int screenSize, int elementSize) {
      int free = Math.max(0, screenSize - elementSize);
      return free <= 0 ? 0.0F : Math.max(0.0F, Math.min(1.0F, (float)position / (float)free));
   }

   public static Properties loadProperties(Path path) {
      Properties properties = new Properties();
      if (!Files.exists(path, new LinkOption[0])) {
         return properties;
      }

      try (InputStream input = Files.newInputStream(path)) {
         properties.load(input);
      } catch (IOException ignored) {
      }

      return properties;
   }

   public static void saveProperties(Path path, Properties properties) {
      try {
         Files.createDirectories(path.getParent());

         try (OutputStream output = Files.newOutputStream(path)) {
            properties.store(output, "Bloodline Hotkeys");
         }
      } catch (IOException ignored) {
      }
   }

   /** ARGB colour for a popup colour name sent by the server. Always fully opaque. */
   public static int popupColor(String colorName) {
      String name = colorName == null ? "" : colorName.toLowerCase();
      if (name.equals("red")) {
         return -34953;
      } else if (name.equals("green")) {
         return -7340145;
      } else if (name.equals("yellow")) {
         return -7558;
      } else if (name.equals("light_purple")) {
         return -1987841;
      } else if (name.equals("aqua")) {
         return -7475457;
      } else if (name.equals("gold")) {
         return 0xFFFFC04D;
      } else if (name.equals("gray")) {
         return 0xFFBBBBBB;
      } else if (name.equals("blue")) {
         return 0xFF8C8CFF;
      } else if (name.equals("dark_red")) {
         return 0xFFE04040;
      } else if (name.equals("dark_green")) {
         return 0xFF4CC24C;
      } else if (name.equals("dark_aqua")) {
         return 0xFF4CC2C2;
      } else if (name.equals("dark_blue")) {
         return 0xFF6F6FFF;
      } else if (name.equals("dark_purple")) {
         return 0xFFC25CC2;
      } else if (name.equals("dark_gray")) {
         return 0xFF8C8C8C;
      } else {
         return -1;
      }
   }
}
