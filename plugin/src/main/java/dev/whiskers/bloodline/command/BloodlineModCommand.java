package dev.whiskers.bloodline.command;

import dev.whiskers.bloodline.BloodlinePlugin;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

public final class BloodlineModCommand implements TabExecutor {
   private final BloodlinePlugin plugin;

   public BloodlineModCommand(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (sender instanceof Player player) {
         this.plugin.getBloodlineManager().markClientHotkeys(player);
      }

      return true;
   }

   public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
      return List.of();
   }
}
