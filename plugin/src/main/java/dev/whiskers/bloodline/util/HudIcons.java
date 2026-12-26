package dev.whiskers.bloodline.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class HudIcons {
   private static final int PROTOCOL_1_21_9 = 773;
   private static final int PROTOCOL_1_21_11 = 774;
   private static final boolean SERVER_SUPPORTED = isAtLeast1219(Bukkit.getMinecraftVersion());

   private HudIcons() {
   }

   public static Component abilityBar(Player player, String[] names, String[] cooldowns, Component fallback) {
      if (!SERVER_SUPPORTED) {
         return fallback;
      }

      int protocol = clientProtocol(player);
      if (protocol < PROTOCOL_1_21_9) {
         return fallback;
      }

      String atlas = protocol >= PROTOCOL_1_21_11 ? "items" : "blocks";
      Component bar = Component.empty();
      for (int slot = 0; slot < names.length; slot++) {
         if (names[slot].equals("Locked")) {
            continue;
         }

         Component icon = MiniMessage.miniMessage().deserialize("<sprite:" + atlas + ":item/" + texture(names[slot]) + ">").colorIfAbsent(NamedTextColor.WHITE);
         bar = bar.append(Component.text((slot == 0 ? "" : "  ") + (slot + 1) + " ", NamedTextColor.GRAY))
            .append(icon)
            .append(Component.text(" " + cooldowns[slot], NamedTextColor.YELLOW));
      }

      return bar;
   }

   private static String texture(String ability) {
      return switch (ability) {
         case "Void Blink" -> "ender_pearl";
         case "Rift Dash" -> "chorus_fruit";
         case "Water Dash" -> "prismarine_shard";
         case "Fireball" -> "fire_charge";
         case "Ground Slam" -> "mace";
         case "Lightning Strike" -> "trident";
         case "Freeze" -> "snowball";
         case "Updraft" -> "feather";
         case "Void Control" -> "ender_eye";
         case "Blood Fusion" -> "nether_star";
         case "Suffocation Curse" -> "pufferfish";
         case "Flaming Hands" -> "blaze_powder";
         case "Root Trap" -> "string";
         case "Dash" -> "sugar";
         case "Freezing Aura" -> "powder_snow_bucket";
         case "Flight" -> "elytra";
         case "Darkened" -> "ink_sac";
         case "Ascension" -> "totem_of_undying";
         case "Tidal Surge" -> "heart_of_the_sea";
         case "Hell Domain" -> "magma_cream";
         case "Worldbreaker" -> "netherite_pickaxe";
         case "Electric Shock" -> "glowstone_dust";
         case "Slippery Field" -> "slime_ball";
         case "Enderman Guard" -> "shulker_shell";
         case "Flame Barrier" -> "flint_and_steel";
         case "Obsidian Cage" -> "netherite_scrap";
         case "Electric Charges" -> "glow_ink_sac";
         case "Wind Control" -> "wind_charge";
         case "Void Collapse" -> "dragon_breath";
         case "Void Domain" -> "echo_shard";
         case "Inferno Rush" -> "lava_bucket";
         case "Crimson Domain" -> "nether_wart";
         case "Consume" -> "golden_apple";
         case "Electro Dash" -> "amethyst_shard";
         case "Gravity Pull" -> "phantom_membrane";
         case "Sonic Boom" -> "disc_fragment_5";
         case "Sculk Spread" -> "black_dye";
         case "Shriek" -> "goat_horn";
         case "Warden's Gaze" -> "spider_eye";
         case "Deep Dark" -> "coal";
         case "Blood Lash" -> "redstone";
         case "Crimson Pact" -> "beetroot";
         case "Hemorrhage" -> "fermented_spider_eye";
         case "Blood Pool" -> "red_dye";
         case "Crimson Rage" -> "netherite_axe";
         case "Bloom" -> "pink_petals";
         case "Thorn Lash" -> "sweet_berries";
         case "Spore Cloud" -> "wheat_seeds";
         case "Thornguard" -> "turtle_helmet";
         case "Verdant Grove" -> "glow_berries";
         default -> "barrier";
      };
   }

   private static int clientProtocol(Player player) {
      if (Bukkit.getPluginManager().getPlugin("ViaVersion") == null) {
         return player.getProtocolVersion();
      }

      try {
         Object api = Class.forName("com.viaversion.viaversion.api.Via").getMethod("getAPI").invoke(null);
         Class<?> apiType = Class.forName("com.viaversion.viaversion.api.ViaAPI");
         Object version = apiType.getMethod("getPlayerVersion", java.util.UUID.class).invoke(api, player.getUniqueId());
         return (Integer)version;
      } catch (ReflectiveOperationException | ClassCastException exception) {
         return 0;
      }
   }

   private static boolean isAtLeast1219(String version) {
      String[] parts = version.split("[.\\-]");
      try {
         int major = Integer.parseInt(parts[0]);
         if (major > 1) {
            return true;
         }

         int minor = Integer.parseInt(parts[1]);
         int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
         return minor > 21 || minor == 21 && patch >= 9;
      } catch (NumberFormatException | ArrayIndexOutOfBoundsException exception) {
         return false;
      }
   }
}
