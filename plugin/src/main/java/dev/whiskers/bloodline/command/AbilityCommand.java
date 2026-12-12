package dev.whiskers.bloodline.command;

import dev.whiskers.bloodline.BloodlinePlugin;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

public final class AbilityCommand implements TabExecutor {
   private final BloodlinePlugin plugin;

   public AbilityCommand(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (sender instanceof Player player) {
         if (this.plugin.getBloodlineManager().denyIfGameplayDisabled(player)) {
            return true;
         } else {
            switch (command.getName().toLowerCase()) {
               case "ability1":
               case "primary":
                  this.plugin.getBloodlineManager().triggerPrimary(player);
                  break;
               case "ability2":
               case "secondary":
                  this.plugin.getBloodlineManager().triggerSecondary(player);
                  break;
               case "ability3":
               case "special":
                  this.plugin.getBloodlineManager().triggerSpecial(player);
                  break;
               case "ability4":
               case "abilityfour":
                  this.plugin.getBloodlineManager().triggerFourth(player);
                  break;
               case "ability5":
               case "abilityfive":
                  this.plugin.getBloodlineManager().triggerFifth(player);
            }

            return true;
         }
      } else {
         sender.sendMessage("Players only.");
         return true;
      }
   }

   public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
      return List.of();
   }
}
