package dev.whiskers.bloodline.util;

import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.World;

public final class WorldRules {
   public static final String[] DAYLIGHT_CYCLE = {"advance_time", "doDaylightCycle"};
   public static final String[] WEATHER_CYCLE = {"advance_weather", "doWeatherCycle"};
   public static final String[] PVP = {"pvp"};

   private WorldRules() {
   }

   public static boolean set(Logger logger, World world, String[] ruleNames, boolean value) {
      String prefix = "execute in " + world.getKey().asString() + " run gamerule ";
      Exception last = null;
      for (String rule : ruleNames) {
         try {
            if (Bukkit.dispatchCommand(Bukkit.getConsoleSender(), prefix + rule + " " + value)) {
               return true;
            }
         } catch (Exception ex) {
            last = ex;
         }
      }
      if (logger != null) {
         logger.warning("Could not set game rule " + String.join("/", ruleNames) + " in world "
               + world.getName() + (last != null ? ": " + last.getMessage() : ""));
      }
      return false;
   }
}
