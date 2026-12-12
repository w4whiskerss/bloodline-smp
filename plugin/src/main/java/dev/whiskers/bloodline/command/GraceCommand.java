package dev.whiskers.bloodline.command;

import dev.whiskers.bloodline.BloodlinePlugin;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

public final class GraceCommand implements TabExecutor {
   private final BloodlinePlugin plugin;

   public GraceCommand(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      label47: {
         if (!(sender instanceof ConsoleCommandSender)) {
            if (!(sender instanceof Player)) {
               break label47;
            }

            Player player = (Player)sender;
            if (!player.isOp()) {
               break label47;
            }
         }

         boolean var10000;
         switch (command.getName().toLowerCase()) {
            case "gracestart":
               this.plugin.getGracePeriodManager().startGracePeriod(sender);
               var10000 = true;
               break;
            case "gracestop":
               this.plugin.getGracePeriodManager().stopGracePeriod(sender, true);
               var10000 = true;
               break;
            case "gracetimeset":
               if (args.length != 1) {
                  sender.sendMessage("Usage: /gracetimeset <duration>");
                  sender.sendMessage("Examples: /gracetimeset 300, /gracetimeset 5m, /gracetimeset 90s");
                  var10000 = true;
               } else {
                  Long seconds = this.parseDurationSeconds(args[0]);
                  if (seconds != null && seconds > 0L) {
                     this.plugin.getGracePeriodManager().setConfiguredSeconds(sender, seconds);
                     var10000 = true;
                  } else {
                     sender.sendMessage("Invalid duration.");
                     var10000 = true;
                  }
               }
               break;
            default:
               var10000 = true;
         }

         return var10000;
      }

      sender.sendMessage("Operators or console only.");
      return true;
   }

   public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
      return command.getName().equalsIgnoreCase("gracetimeset") && args.length == 1 ? List.of("5m", "10m", "300s", "600") : List.of();
   }

   private Long parseDurationSeconds(String input) {
      String lower = input.trim().toLowerCase();

      try {
         if (lower.endsWith("m")) {
            return Long.parseLong(lower.substring(0, lower.length() - 1)) * 60L;
         } else {
            return lower.endsWith("s") ? Long.parseLong(lower.substring(0, lower.length() - 1)) : Long.parseLong(lower);
         }
      } catch (NumberFormatException var4) {
         return null;
      }
   }
}
