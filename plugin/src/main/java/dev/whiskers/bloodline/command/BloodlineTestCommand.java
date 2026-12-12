package dev.whiskers.bloodline.command;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.model.BloodlineType;
import dev.whiskers.bloodline.model.PlayerProfile;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class BloodlineTestCommand implements TabExecutor {
   private final BloodlinePlugin plugin;

   public BloodlineTestCommand(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (!this.plugin.getGameplaySettings().testCommandsEnabled()) {
         sender.sendMessage("Test commands are disabled in config.");
         return true;
      } else if (args.length == 0) {
         if (sender instanceof Player) {
            Player player = (Player)sender;
            this.plugin.getTestItemsGui().open(player);
            return true;
         } else {
            sender.sendMessage("/bloodlinetest set <player> <bloodline> <level>");
            sender.sendMessage("/bloodlinetest give <player> <bloodline> <level>");
            sender.sendMessage("/bloodlinetest active <player> <bloodline>");
            sender.sendMessage("/bloodlinetest maxall <player>");
            sender.sendMessage("/bloodlinetest reroll <player> [animate]");
            sender.sendMessage("/bloodlinetest rerollall [animate]");
            sender.sendMessage("/bloodlinetest grace <start|stop|set> [duration]");
            sender.sendMessage("/bloodlinetest debug <zero|restore|clear|sync> <player> [true|false]");
            sender.sendMessage("/bloodlinetest giveitem <player> <item> [bloodline] [level] [amount]");
            sender.sendMessage("/bloodlinetest get <item> [bloodline] [level] [amount]");
            sender.sendMessage("/bloodlinetest items");
            return true;
         }
      } else {
         switch (args[0].toLowerCase()) {
            case "items":
               if (sender instanceof Player) {
                  Player player = (Player)sender;
                  this.plugin.getTestItemsGui().open(player);
                  return true;
               }

               sender.sendMessage("Only players can open the test items panel.");
               return true;
            case "set":
               if (args.length < 4) {
                  return true;
               } else {
                  Player target = Bukkit.getPlayerExact(args[1]);
                  BloodlineType type = BloodlineType.fromKey(args[2]);
                  Integer level = this.parseLevel(args[3]);
                  if (target != null && type != null && level != null) {
                     this.plugin.getBloodlineManager().forceActiveBloodline(target, type, level);
                     String var40 = target.getName();
                     sender.sendMessage("Set " + var40 + " to " + type.displayName() + " level " + level + ".");
                     return true;
                  }

                  return true;
               }
            case "give":
               if (args.length < 4) {
                  return true;
               } else {
                  Player target = Bukkit.getPlayerExact(args[1]);
                  BloodlineType type = BloodlineType.fromKey(args[2]);
                  Integer level = this.parseLevel(args[3]);
                  if (target != null && type != null && level != null) {
                     this.plugin.getBloodlineManager().grantBloodline(target, type, level);
                     sender.sendMessage("Granted " + type.displayName() + " level " + level + " to " + target.getName() + ".");
                     return true;
                  }

                  return true;
               }
            case "active":
               if (args.length < 3) {
                  return true;
               } else {
                  Player target = Bukkit.getPlayerExact(args[1]);
                  BloodlineType type = BloodlineType.fromKey(args[2]);
                  if (target != null && type != null) {
                     PlayerProfile profile = this.plugin.getBloodlineManager().profile(target);
                     int level = Math.max(1, profile.level(type));
                     this.plugin.getBloodlineManager().forceActiveBloodline(target, type, level);
                     String var39 = target.getName();
                     sender.sendMessage("Switched " + var39 + " to " + type.displayName() + ".");
                     return true;
                  }

                  return true;
               }
            case "maxall":
               if (args.length < 2) {
                  return true;
               } else {
                  Player target = Bukkit.getPlayerExact(args[1]);
                  if (target == null) {
                     return true;
                  }

                  this.plugin.getBloodlineManager().maxAllBaseBloodlines(target);
                  sender.sendMessage("Maxed all base bloodlines for " + target.getName() + ".");
                  return true;
               }
            case "reroll":
               if (args.length < 2) {
                  return true;
               } else {
                  Player target = Bukkit.getPlayerExact(args[1]);
                  if (target == null) {
                     return true;
                  } else {
                     boolean animate = args.length < 3 || Boolean.parseBoolean(args[2]);
                     BloodlineType rolled = this.plugin.getBloodlineManager().rerollInitialBloodline(target, animate);
                     String var38 = target.getName();
                     sender.sendMessage("Rerolled " + var38 + " to " + rolled.displayName() + ".");
                     return true;
                  }
               }
            case "rerollall":
               boolean animate = args.length < 2 || Boolean.parseBoolean(args[1]);

               for(Player target : Bukkit.getOnlinePlayers()) {
                  BloodlineType rolled = this.plugin.getBloodlineManager().rerollInitialBloodline(target, animate);
                  String var10001 = target.getName();
                  sender.sendMessage("Rerolled " + var10001 + " to " + rolled.displayName() + ".");
               }

               return true;
            case "grace":
               if (args.length < 2) {
                  return true;
               } else {
                  switch (args[1].toLowerCase()) {
                     case "start":
                        this.plugin.getGracePeriodManager().startGracePeriod(sender);
                        break;
                     case "stop":
                        this.plugin.getGracePeriodManager().stopGracePeriod(sender, true);
                        break;
                     case "set":
                        if (args.length < 3) {
                           return true;
                        }

                        Long seconds = this.parseDurationSeconds(args[2]);
                        if (seconds != null) {
                           this.plugin.getGracePeriodManager().setConfiguredSeconds(sender, seconds);
                        }
                  }

                  return true;
               }
            case "debug":
               if (args.length < 3) {
                  return true;
               } else {
                  Player target = Bukkit.getPlayerExact(args[2]);
                  if (target == null) {
                     return true;
                  } else {
                     switch (args[1].toLowerCase()) {
                        case "zero":
                           boolean enabled = args.length < 4 || Boolean.parseBoolean(args[3]);
                           this.plugin.getBloodlineManager().setZeroCooldownMode(target, enabled);
                           sender.sendMessage((enabled ? "Enabled" : "Disabled") + " zero cooldown mode for " + target.getName() + ".");
                           break;
                        case "restore":
                           this.plugin.getBloodlineManager().setZeroCooldownMode(target, false);
                           sender.sendMessage("Restored normal cooldowns for " + target.getName() + ".");
                           break;
                        case "clear":
                           this.plugin.getBloodlineManager().clearCooldowns(target);
                           sender.sendMessage("Cleared cooldowns for " + target.getName() + ".");
                           break;
                        case "sync":
                           this.plugin.getBloodlineManager().pushClientState(target, true);
                           sender.sendMessage("Forced HUD sync for " + target.getName() + ".");
                           break;
                        default:
                           return true;
                     }

                     return true;
                  }
               }
            case "giveitem":
               if (args.length < 3) {
                  return true;
               } else {
                  Player target = Bukkit.getPlayerExact(args[1]);
                  if (target == null) {
                     sender.sendMessage("Player not found.");
                     return true;
                  } else {
                     ItemStack item = this.buildTestItem(args, 2);
                     if (item == null) {
                        sender.sendMessage("Unknown item or invalid args.");
                        return true;
                     }

                     this.giveItem(target, item);
                     sender.sendMessage("Gave " + args[2] + " to " + target.getName() + ".");
                     return true;
                  }
               }
            case "get":
               if (sender instanceof Player) {
                  Player player = (Player)sender;
                  if (args.length >= 2) {
                     ItemStack item = this.buildTestItem(args, 1);
                     if (item == null) {
                        sender.sendMessage("Unknown item or invalid args.");
                        return true;
                     }

                     this.giveItem(player, item);
                     sender.sendMessage("Given " + args[1] + ".");
                     return true;
                  }
               }

               return true;
            default:
               return true;
         }
      }
   }

   public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
      if (args.length == 1) {
         return List.of("items", "set", "give", "active", "maxall", "reroll", "rerollall", "grace", "debug", "giveitem", "get");
      } else if (args.length == 2 && List.of("set", "give", "active", "maxall", "reroll").contains(args[0].toLowerCase())) {
         return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
      } else if (args.length == 2 && args[0].equalsIgnoreCase("get")) {
         return this.itemNames();
      } else if (args.length == 3 && args[0].equalsIgnoreCase("giveitem")) {
         return this.itemNames();
      } else if (args.length == 2 && args[0].equalsIgnoreCase("debug")) {
         return List.of("zero", "restore", "clear", "sync");
      } else if (args.length == 2 && args[0].equalsIgnoreCase("grace")) {
         return List.of("start", "stop", "set");
      } else if (args.length == 3 && args[0].equalsIgnoreCase("debug")) {
         return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
      } else if (args.length == 3 && List.of("set", "give", "active").contains(args[0].toLowerCase())) {
         return Arrays.stream(BloodlineType.values()).map(BloodlineType::key).toList();
      } else if (args.length == 3 && args[0].equalsIgnoreCase("reroll")) {
         return List.of("true", "false");
      } else if (args.length == 2 && args[0].equalsIgnoreCase("rerollall")) {
         return List.of("true", "false");
      } else if (args.length == 3 && args[0].equalsIgnoreCase("grace") && args[1].equalsIgnoreCase("set")) {
         return List.of("5m", "10m", "300s");
      } else if (args.length == 2 && args[0].equalsIgnoreCase("mace")) {
         return List.of("model", "name", "lore");
      } else if (args.length == 3 && args[0].equalsIgnoreCase("mace") && args[1].equalsIgnoreCase("model")) {
         return List.of("0", "1", "10", "100");
      } else if (args.length == 3 && args[0].equalsIgnoreCase("mace") && args[1].equalsIgnoreCase("name")) {
         return List.of("reset");
      } else if (args.length == 3 && args[0].equalsIgnoreCase("mace") && args[1].equalsIgnoreCase("lore")) {
         return List.of("add", "set", "clear", "reset");
      } else if ((!args[0].equalsIgnoreCase("get") || args.length != 3) && (!args[0].equalsIgnoreCase("giveitem") || args.length != 4)) {
         if ((!args[0].equalsIgnoreCase("get") || args.length != 4) && (!args[0].equalsIgnoreCase("giveitem") || args.length != 5)) {
            if ((!args[0].equalsIgnoreCase("get") || args.length != 5) && (!args[0].equalsIgnoreCase("giveitem") || args.length != 6)) {
               if (args.length == 4 && List.of("set", "give").contains(args[0].toLowerCase())) {
                  return List.of("1", "2", "3", "4", "5");
               } else {
                  return args.length == 4 && args[0].equalsIgnoreCase("debug") && args[1].equalsIgnoreCase("zero") ? List.of("true", "false") : List.of();
               }
            } else {
               return List.of("1", "5", "16", "64");
            }
         } else {
            return List.of("1", "2", "3", "4", "5");
         }
      } else {
         return Arrays.stream(BloodlineType.values()).map(BloodlineType::key).toList();
      }
   }

   private Integer parseLevel(String input) {
      try {
         return Integer.parseInt(input);
      } catch (NumberFormatException var3) {
         return null;
      }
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

   private ItemStack buildTestItem(String[] args, int itemIndex) {
      String itemName = args[itemIndex].toLowerCase();
      BloodlineType type = args.length > itemIndex + 1 ? BloodlineType.fromKey(args[itemIndex + 1]) : BloodlineType.AQUA;
      int level = args.length > itemIndex + 2 ? this.parseLevelOrDefault(args[itemIndex + 2], 1) : 1;
      int amount = args.length > itemIndex + 3 ? this.parseLevelOrDefault(args[itemIndex + 3], 1) : 1;
      ItemStack var10000;
      switch (itemName) {
         case "blooddrop":
         case "blood_drop":
         case "blood":
            var10000 = this.plugin.getCustomItems().createBloodDrop();
            break;
         case "bloodblock":
         case "blood_block":
            var10000 = this.plugin.getCustomItems().createBloodBlock();
            break;
         case "upgrade":
         case "upgradepotion":
         case "upgrade_potion":
            var10000 = this.plugin.getCustomItems().createUpgradePotion();
            break;
         case "trait":
         case "traitpotion":
         case "trait_potion":
            var10000 = type == null ? null : this.plugin.getCustomItems().createTraitPotion(type, level);
            break;
         case "shard":
         case "bloodlineshard":
         case "bloodline_shard":
            var10000 = type == null ? null : this.plugin.getCustomItems().createBloodlineShard(type);
            break;
         case "omnistar":
         case "omni_star":
         case "universalcore":
         case "universal_core":
            var10000 = this.plugin.getCustomItems().createUniversalCore();
            break;
         case "voidelytra":
         case "void_elytra":
         case "voidflightelytra":
         case "void_flight_elytra":
            var10000 = this.plugin.getCustomItems().createVoidFlightElytra();
            break;
         case "domainwand":
         case "domain_wand":
            var10000 = this.plugin.getBloodlineManager().createDomainWand();
            break;
         default:
            var10000 = null;
      }

      ItemStack item = var10000;
      if (item == null) {
         return null;
      } else {
         item.setAmount(Math.max(1, Math.min(item.getMaxStackSize(), amount)));
         return item;
      }
   }

   private int parseLevelOrDefault(String input, int fallback) {
      Integer parsed = this.parseLevel(input);
      return parsed == null ? fallback : parsed;
   }

   private List<String> itemNames() {
      return List.of("blood_drop", "blood_block", "upgrade_potion", "trait_potion", "bloodline_shard", "universal_core", "void_flight_elytra", "domain_wand");
   }

   private void giveItem(Player player, ItemStack item) {
      player.getInventory().addItem(new ItemStack[]{item}).values().forEach((overflow) -> player.getWorld().dropItemNaturally(player.getLocation(), overflow));
   }

   private String joinArgs(String[] args, int startIndex) {
      return startIndex >= args.length ? "" : String.join(" ", (CharSequence[])Arrays.copyOfRange(args, startIndex, args.length)).trim();
   }
}
