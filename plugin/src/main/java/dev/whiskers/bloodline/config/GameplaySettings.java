package dev.whiskers.bloodline.config;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

public final class GameplaySettings {
   private final GameplayMode gameplayMode;
   private final boolean worldsEnabled;
   private final Set<String> disabledWorlds;
   private final boolean testCommandsEnabled;
   private final boolean adminMode;
   private final boolean forceDiscoverAllRecipes;
   private final long recipeBookJoinDelayTicks;
   private final long recipeBookReloadDelayTicks;

   private GameplaySettings(GameplayMode gameplayMode, boolean worldsEnabled, Set<String> disabledWorlds, boolean testCommandsEnabled, boolean adminMode, boolean forceDiscoverAllRecipes, long recipeBookJoinDelayTicks, long recipeBookReloadDelayTicks) {
      this.gameplayMode = gameplayMode;
      this.worldsEnabled = worldsEnabled;
      this.disabledWorlds = Set.copyOf(disabledWorlds);
      this.testCommandsEnabled = testCommandsEnabled;
      this.adminMode = adminMode;
      this.forceDiscoverAllRecipes = forceDiscoverAllRecipes;
      this.recipeBookJoinDelayTicks = Math.max(0L, recipeBookJoinDelayTicks);
      this.recipeBookReloadDelayTicks = Math.max(0L, recipeBookReloadDelayTicks);
   }

   public static GameplaySettings fromConfig(FileConfiguration config) {
      Set<String> disabledWorlds = new HashSet();

      for(String worldName : config.getStringList("worlds.disabled")) {
         if (worldName != null && !worldName.isBlank()) {
            disabledWorlds.add(normalize(worldName));
         }
      }

      return new GameplaySettings(GameplayMode.fromConfig(config.getString("mode", "public")), config.getBoolean("worlds.enabled", false), disabledWorlds, config.getBoolean("testing.enable-test-commands", false), config.getBoolean("admin-mode", false), config.getBoolean("recipe-book.force-discover-all.enabled", false), config.getLong("recipe-book.force-discover-all.join-delay-ticks", 40L), config.getLong("recipe-book.force-discover-all.reload-delay-ticks", 20L));
   }

   public GameplayMode gameplayMode() {
      return this.gameplayMode;
   }

   public boolean isPublicMode() {
      return this.gameplayMode == GameplayMode.PUBLIC;
   }

   public boolean isScriptedMode() {
      return this.gameplayMode == GameplayMode.SCRIPTED;
   }

   public boolean testCommandsEnabled() {
      return this.testCommandsEnabled;
   }

   public boolean adminMode() {
      return this.adminMode;
   }

   public boolean forceDiscoverAllRecipes() {
      return this.forceDiscoverAllRecipes;
   }

   public long recipeBookJoinDelayTicks() {
      return this.recipeBookJoinDelayTicks;
   }

   public long recipeBookReloadDelayTicks() {
      return this.recipeBookReloadDelayTicks;
   }

   public boolean isBloodlineGameplayDisabled(World world) {
      return this.worldsEnabled && world != null ? this.disabledWorlds.contains(normalize(world.getName())) : false;
   }

   public boolean isBloodlineGameplayDisabled(String worldName) {
      return this.worldsEnabled && worldName != null && !worldName.isBlank() ? this.disabledWorlds.contains(normalize(worldName)) : false;
   }

   private static String normalize(String value) {
      return value.trim().toLowerCase(Locale.ROOT);
   }
}
