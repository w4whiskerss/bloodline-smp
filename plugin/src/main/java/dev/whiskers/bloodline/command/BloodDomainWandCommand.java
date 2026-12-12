package dev.whiskers.bloodline.command;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.model.BloodlineType;
import java.util.Arrays;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class BloodDomainWandCommand implements TabExecutor {
   private final BloodlinePlugin plugin;

   public BloodDomainWandCommand(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (sender instanceof Player player) {
         if (!player.isOp() && !this.plugin.getAdminPanelGui().canAccess(player)) {
            player.sendMessage("You are not allowed to use the domain wand.");
            return true;
         } else if (args.length == 0) {
            player.getInventory().addItem(new ItemStack[]{this.plugin.getBloodlineManager().createDomainWand()});
            player.sendMessage("Blood Domain Wand granted. Left click = Pos 1, right click = Pos 2, then /blooddomainwand save <bloodline>.");
            return true;
         } else if (args[0].equalsIgnoreCase("save") && args.length >= 2) {
            BloodlineType type = BloodlineType.fromKey(args[1]);
            if (type == null) {
               player.sendMessage("Unknown bloodline.");
               return true;
            } else {
               if (this.plugin.getBloodlineManager().saveSelectedDomain(player, type)) {
                  player.sendMessage("Saved custom domain for " + type.displayName() + ".");
               } else {
                  player.sendMessage("You need two positions in the same world first.");
               }

               return true;
            }
         } else if (args[0].equalsIgnoreCase("clear") && args.length >= 2) {
            BloodlineType type = BloodlineType.fromKey(args[1]);
            if (type == null) {
               player.sendMessage("Unknown bloodline.");
               return true;
            } else {
               if (this.plugin.getBloodlineManager().clearCustomDomain(type)) {
                  player.sendMessage("Cleared custom domain for " + type.displayName() + ".");
               } else {
                  player.sendMessage("No custom domain saved for that bloodline.");
               }

               return true;
            }
         } else {
            player.sendMessage("/blooddomainwand");
            player.sendMessage("/blooddomainwand save <bloodline>");
            player.sendMessage("/blooddomainwand clear <bloodline>");
            return true;
         }
      } else {
         sender.sendMessage("Players only.");
         return true;
      }
   }

   public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
      if (args.length == 1) {
         return List.of("save", "clear");
      } else {
         return args.length != 2 || !args[0].equalsIgnoreCase("save") && !args[0].equalsIgnoreCase("clear") ? List.of() : Arrays.stream(BloodlineType.values()).map(BloodlineType::key).toList();
      }
   }
}
