package dev.whiskers.bloodline.command;

import dev.whiskers.bloodline.BloodlinePlugin;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

public final class BloodlineReloadCommand implements TabExecutor {
   private final BloodlinePlugin plugin;

   public BloodlineReloadCommand(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      this.plugin.reloadConfig();
      this.plugin.reloadGameplaySettings();
      this.plugin.initializeSpecialWorlds();
      this.plugin.getGracePeriodManager().reloadFromConfig();
      this.plugin.getBloodlineManager().registerRecipes();
      this.plugin.getBloodlineManager().refreshRecipeBookOverrideForOnlinePlayers();
      sender.sendMessage("BloodlineSMP config reloaded.");
      return true;
   }

   public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
      return List.of();
   }
}
