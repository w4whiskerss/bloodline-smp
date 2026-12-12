package dev.whiskers.bloodline;

import dev.whiskers.bloodline.command.AbilityCommand;
import dev.whiskers.bloodline.command.BloodDomainWandCommand;
import dev.whiskers.bloodline.command.BloodlineAdminCommand;
import dev.whiskers.bloodline.command.BloodlineCommand;
import dev.whiskers.bloodline.command.BloodlineModCommand;
import dev.whiskers.bloodline.command.BloodlineReloadCommand;
import dev.whiskers.bloodline.command.BloodlineTestCommand;
import dev.whiskers.bloodline.command.GraceCommand;
import dev.whiskers.bloodline.command.RemoveAreaCommand;
import dev.whiskers.bloodline.config.GameplaySettings;
import dev.whiskers.bloodline.data.PlayerDataManager;
import dev.whiskers.bloodline.gui.AdminPanelGui;
import dev.whiskers.bloodline.gui.BloodlineGui;
import dev.whiskers.bloodline.gui.TestItemsGui;
import dev.whiskers.bloodline.item.CustomItems;
import dev.whiskers.bloodline.listener.BloodlineListener;
import dev.whiskers.bloodline.manager.BloodlineManager;
import dev.whiskers.bloodline.manager.GracePeriodManager;
import dev.whiskers.bloodline.network.ClientChannelBridge;
import dev.whiskers.bloodline.placeholder.PlaceholderHook;
import dev.whiskers.bloodline.update.PluginUpdater;
import dev.whiskers.bloodline.util.WorldRules;
import dev.whiskers.bloodline.world.WaterWorldGenerator;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.World.Environment;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class BloodlinePlugin extends JavaPlugin {
   private PlayerDataManager playerDataManager;
   private BloodlineManager bloodlineManager;
   private GracePeriodManager gracePeriodManager;
   private BloodlineGui bloodlineGui;
   private AdminPanelGui adminPanelGui;
   private TestItemsGui testItemsGui;
   private CustomItems customItems;
   private PluginUpdater pluginUpdater;
   private GameplaySettings gameplaySettings;
   private ClientChannelBridge clientChannelBridge;
   private PlaceholderHook placeholderHook;

   public void onEnable() {
      this.saveDefaultConfig();
      this.getConfig().options().copyDefaults(true);
      this.saveConfig();
      this.reloadGameplaySettings();
      this.initializeSpecialWorlds();
      this.customItems = new CustomItems(this);
      this.playerDataManager = new PlayerDataManager(this);
      this.bloodlineGui = new BloodlineGui(this);
      this.adminPanelGui = new AdminPanelGui(this);
      this.testItemsGui = new TestItemsGui(this);
      this.gracePeriodManager = new GracePeriodManager(this);
      this.bloodlineManager = new BloodlineManager(this);
      this.pluginUpdater = new PluginUpdater(this);
      this.clientChannelBridge = new ClientChannelBridge(this);
      this.clientChannelBridge.register();
      this.placeholderHook = new PlaceholderHook(this);
      this.placeholderHook.register();
      BloodlineListener listener = new BloodlineListener(this);
      this.getServer().getPluginManager().registerEvents(listener, this);
      listener.registerCrafterGuard();
      PluginCommand command = this.getCommand("bloodline");
      if (command != null) {
         BloodlineCommand executor = new BloodlineCommand(this);
         command.setExecutor(executor);
         command.setTabCompleter(executor);
      }

      GraceCommand graceCommand = new GraceCommand(this);
      PluginCommand graceStart = this.getCommand("gracestart");
      if (graceStart != null) {
         graceStart.setExecutor(graceCommand);
         graceStart.setTabCompleter(graceCommand);
      }

      PluginCommand graceStop = this.getCommand("gracestop");
      if (graceStop != null) {
         graceStop.setExecutor(graceCommand);
         graceStop.setTabCompleter(graceCommand);
      }

      PluginCommand graceTimeSet = this.getCommand("gracetimeset");
      if (graceTimeSet != null) {
         graceTimeSet.setExecutor(graceCommand);
         graceTimeSet.setTabCompleter(graceCommand);
      }

      PluginCommand testCommand = this.getCommand("bloodlinetest");
      if (testCommand != null) {
         BloodlineTestCommand executor = new BloodlineTestCommand(this);
         testCommand.setExecutor(executor);
         testCommand.setTabCompleter(executor);
      }

      PluginCommand adminCommand = this.getCommand("bloodlineadmin");
      if (adminCommand != null) {
         BloodlineAdminCommand executor = new BloodlineAdminCommand(this);
         adminCommand.setExecutor(executor);
         adminCommand.setTabCompleter(executor);
      }

      PluginCommand reloadCommand = this.getCommand("bloodlinereload");
      if (reloadCommand != null) {
         BloodlineReloadCommand executor = new BloodlineReloadCommand(this);
         reloadCommand.setExecutor(executor);
         reloadCommand.setTabCompleter(executor);
      }

      PluginCommand modCommand = this.getCommand("bloodlinehandshake");
      if (modCommand != null) {
         BloodlineModCommand executor = new BloodlineModCommand(this);
         modCommand.setExecutor(executor);
         modCommand.setTabCompleter(executor);
      }

      PluginCommand domainWandCommand = this.getCommand("blooddomainwand");
      if (domainWandCommand != null) {
         BloodDomainWandCommand executor = new BloodDomainWandCommand(this);
         domainWandCommand.setExecutor(executor);
         domainWandCommand.setTabCompleter(executor);
      }

      PluginCommand removeAreaCommand = this.getCommand("removearea");
      if (removeAreaCommand != null) {
         RemoveAreaCommand executor = new RemoveAreaCommand(this);
         removeAreaCommand.setExecutor(executor);
         removeAreaCommand.setTabCompleter(executor);
      }

      AbilityCommand abilityCommand = new AbilityCommand(this);

      for(String commandName : List.of("ability1", "ability2", "ability3", "ability4", "ability5", "primary", "secondary", "special", "abilityfour", "abilityfive")) {
         PluginCommand ability = this.getCommand(commandName);
         if (ability != null) {
            ability.setExecutor(abilityCommand);
            ability.setTabCompleter(abilityCommand);
         }
      }

      this.bloodlineManager.startSchedulers();
      this.bloodlineManager.registerRecipes();
      this.gracePeriodManager.start();
      this.pluginUpdater.checkForUpdatesAsync();
   }

   public void onDisable() {
      if (this.placeholderHook != null) {
         this.placeholderHook.unregister();
      }

      if (this.clientChannelBridge != null) {
         this.clientChannelBridge.unregister();
      }

      if (this.bloodlineManager != null) {
         this.bloodlineManager.shutdown();
      }

      if (this.gracePeriodManager != null) {
         this.gracePeriodManager.shutdown();
      }

      if (this.playerDataManager != null) {
         this.playerDataManager.saveAllSync();
      }

   }

   public PlayerDataManager getPlayerDataManager() {
      return this.playerDataManager;
   }

   public BloodlineManager getBloodlineManager() {
      return this.bloodlineManager;
   }

   public BloodlineGui getBloodlineGui() {
      return this.bloodlineGui;
   }

   public AdminPanelGui getAdminPanelGui() {
      return this.adminPanelGui;
   }

   public TestItemsGui getTestItemsGui() {
      return this.testItemsGui;
   }

   public GracePeriodManager getGracePeriodManager() {
      return this.gracePeriodManager;
   }

   public CustomItems getCustomItems() {
      return this.customItems;
   }

   public GameplaySettings getGameplaySettings() {
      return this.gameplaySettings;
   }

   public void reloadGameplaySettings() {
      this.gameplaySettings = GameplaySettings.fromConfig(this.getConfig());
   }

   public boolean isBloodlineGameplayDisabled(World world) {
      return this.gameplaySettings != null && this.gameplaySettings.isBloodlineGameplayDisabled(world);
   }

   public void initializeSpecialWorlds() {
      if (this.getConfig().getBoolean("bloodlines.aqua.tidal-surge.teleport-water-world.enabled", false)) {
         String worldName = this.getConfig().getString("bloodlines.aqua.tidal-surge.teleport-water-world.world-name", "bloodline_aqua_realm");
         if (worldName != null && !worldName.isBlank()) {
            World world = Bukkit.getWorld(worldName);
            if (world == null) {
               world = (new WorldCreator(worldName)).generator(new WaterWorldGenerator()).environment(Environment.NORMAL).createWorld();
            }

            if (world != null) {
               WorldRules.set(this.getLogger(), world, WorldRules.WEATHER_CYCLE, false);
               WorldRules.set(this.getLogger(), world, WorldRules.DAYLIGHT_CYCLE, false);
               world.setStorm(false);
               world.setTime(6000L);
               world.setSpawnLocation(0, this.getConfig().getInt("bloodlines.aqua.tidal-surge.teleport-water-world.spawn-y", 65), 0);
            }
         }
      }

      if (this.getConfig().getBoolean("bloodlines.spartan.hell-dominion.teleport-fire-world.enabled", false)) {
         String worldName = this.getConfig().getString("bloodlines.spartan.hell-dominion.teleport-fire-world.world-name", "bloodline_spartan_realm");
         if (worldName != null && !worldName.isBlank()) {
            World world = Bukkit.getWorld(worldName);
            if (world == null) {
               world = (new WorldCreator(worldName)).environment(Environment.NETHER).createWorld();
            }

            if (world != null) {
               WorldRules.set(this.getLogger(), world, WorldRules.WEATHER_CYCLE, false);
               world.setStorm(false);
               world.setTime(18000L);
               world.setSpawnLocation(0, this.getConfig().getInt("bloodlines.spartan.hell-dominion.teleport-fire-world.spawn-y", 80), 0);
            }
         }
      }

   }
}
