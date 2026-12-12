package dev.whiskers.bloodline.util;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class ServerCompat {
   /** While set, particles go only to these players instead of everyone nearby (see FxService). */
   private static final ThreadLocal<List<Player>> AUDIENCE = new ThreadLocal<List<Player>>();
   private ServerCompat() {
   }

   // Blocks and items that only exist on newer servers. Each one lists the real thing first and a stand-in for
   // older servers after it, so the plugin still loads on 1.17 and up.
   /** The block Shrieker is themed on: sculk (1.19+), warped wart block on older servers. */
   public static final Material SCULK_BLOCK = material("SCULK", "WARPED_WART_BLOCK");
   /** The item the bloodline shards are made of: disc fragment (1.19+), amethyst shard on older servers. */
   public static final Material SHARD_ITEM = material("DISC_FRAGMENT_5", "AMETHYST_SHARD");
   /** Icon for the admin panel's "Set Max" button: smithing template (1.20+), netherite ingot on older servers. */
   public static final Material SET_MAX_ICON = material("NETHERITE_UPGRADE_SMITHING_TEMPLATE", "NETHERITE_INGOT");

   /** Puts a crafting recipe in the "misc" recipe-book tab. Recipe categories only exist on 1.19.4+, so older servers skip it. */
   public static void setMiscCategory(org.bukkit.inventory.ShapedRecipe recipe) {
      try {
         Class<?> category = Class.forName("org.bukkit.inventory.recipe.CraftingBookCategory");
         Object misc = Enum.valueOf(category.asSubclass(Enum.class), "MISC");
         recipe.getClass().getMethod("setCategory", category).invoke(recipe, misc);
      } catch (ReflectiveOperationException | RuntimeException var3) {
         // older server: no recipe categories
      }
   }

   /** Reads a true/false marker written with {@code set(key, PersistentDataType.BYTE, (byte)1)} (PersistentDataType.BOOLEAN only exists on 1.20+, and stores a byte too). */
   public static boolean hasFlag(org.bukkit.persistence.PersistentDataContainer container, org.bukkit.NamespacedKey key) {
      Byte value = (Byte)container.get(key, org.bukkit.persistence.PersistentDataType.BYTE);
      return value != null && value != 0;
   }

   /** The saved name of a Voider daily effect ("speed", "strength"...), the same on every server version. */
   public static String effectKey(PotionEffectType effect) {
      for(String key : new String[]{"speed", "strength", "night_vision", "jump_boost", "water_breathing", "fire_resistance"}) {
         if (effectByKey(key) == effect) {
            return key;
         }
      }

      return effect.getName().toLowerCase(Locale.ROOT);
   }

   /** Title fade times. Adventure renamed Times.of to Times.times, so use whichever this server has. */
   public static net.kyori.adventure.title.Title.Times titleTimes(java.time.Duration fadeIn, java.time.Duration stay, java.time.Duration fadeOut) {
      for(String name : new String[]{"times", "of"}) {
         try {
            return (net.kyori.adventure.title.Title.Times)net.kyori.adventure.title.Title.Times.class.getMethod(name, java.time.Duration.class, java.time.Duration.class, java.time.Duration.class).invoke((Object)null, fadeIn, stay, fadeOut);
         } catch (ReflectiveOperationException var6) {
         }
      }

      throw new IllegalStateException("No compatible Title.Times factory found");
   }

   /** Sets item lore. Older API only accepts a List<Component> exactly, so copy whatever list we are given into one. */
   public static void lore(org.bukkit.inventory.meta.ItemMeta meta, java.util.List<? extends net.kyori.adventure.text.Component> lines) {
      meta.lore(lines == null ? null : new java.util.ArrayList<net.kyori.adventure.text.Component>(lines));
   }

   /** The plugin's version: getPluginMeta() on 1.19.3+, the older plugin description before that. */
   public static String pluginVersion(org.bukkit.plugin.Plugin plugin) {
      try {
         Object meta = plugin.getClass().getMethod("getPluginMeta").invoke(plugin);
         return (String)meta.getClass().getMethod("getVersion").invoke(meta);
      } catch (ReflectiveOperationException | RuntimeException var3) {
         return plugin.getDescription().getVersion();
      }
   }

   /** The first material that exists on this server. */
   public static Material material(String... names) {
      for(String name : names) {
         Material found = Material.matchMaterial(name);
         if (found != null) {
            return found;
         }
      }

      throw new IllegalStateException("No compatible material found for " + String.join("/", names));
   }

   /** The first sound that exists on this server (Warden sounds only exist on 1.19+, so list a stand-in after them). */
   public static Sound sound(String... names) {
      for(String name : names) {
         try {
            Object value = Sound.class.getField(name).get((Object)null);
            if (value instanceof Sound found) {
               return found;
            }
         } catch (ReflectiveOperationException var5) {
         }
      }

      throw new IllegalStateException("No compatible sound found for " + String.join("/", names));
   }

   public static PotionEffectType effect(String... names) {
      for(String name : names) {
         PotionEffectType effect = effectByField(name);
         if (effect != null) {
            return effect;
         }
      }

      throw new IllegalStateException("No compatible potion effect found for " + String.join("/", names));
   }

   public static PotionEffectType effectByKey(String key) {
      if (key != null && !key.isBlank()) {
         PotionEffectType var10000;
         switch (key.trim().toLowerCase(Locale.ROOT)) {
            case "speed":
               var10000 = effect("SPEED");
               break;
            case "strength":
               var10000 = effect("STRENGTH", "INCREASE_DAMAGE");
               break;
            case "night_vision":
               var10000 = effect("NIGHT_VISION");
               break;
            case "jump_boost":
            case "jump":
               var10000 = effect("JUMP_BOOST", "JUMP");
               break;
            case "water_breathing":
               var10000 = effect("WATER_BREATHING");
               break;
            case "fire_resistance":
               var10000 = effect("FIRE_RESISTANCE");
               break;
            default:
               var10000 = null;
         }

         return var10000;
      } else {
         return null;
      }
   }

   /** Runs {@code action}; every ServerCompat.spawnParticle call inside it is sent only to {@code audience}. */
   public static void withAudience(List<Player> audience, Runnable action) {
      List<Player> previous = AUDIENCE.get();
      AUDIENCE.set(audience);

      try {
         action.run();
      } finally {
         if (previous == null) {
            AUDIENCE.remove();
         } else {
            AUDIENCE.set(previous);
         }

      }
   }

   private static boolean inAudience(Player player, Location location) {
      return player.getWorld().equals(location.getWorld()) && player.getLocation().distanceSquared(location) <= 1024.0;
   }

   public static void spawnParticle(World world, String names, Location location, int count) {
      Particle particle = particle(names);
      if (particle != null) {
         List<Player> audience = AUDIENCE.get();
         if (audience == null) {
            world.spawnParticle(particle, location, count);
         } else {
            for (Player player : audience) {
               if (inAudience(player, location)) {
                  player.spawnParticle(particle, location, count);
               }
            }
         }
      }

   }

   public static void spawnParticle(World world, String names, Location location, int count, double offsetX, double offsetY, double offsetZ, double extra) {
      Particle particle = particle(names);
      if (particle != null) {
         List<Player> audience = AUDIENCE.get();
         if (audience == null) {
            world.spawnParticle(particle, location, count, offsetX, offsetY, offsetZ, extra);
         } else {
            for (Player player : audience) {
               if (inAudience(player, location)) {
                  player.spawnParticle(particle, location, count, offsetX, offsetY, offsetZ, extra);
               }
            }
         }
      }

   }

   public static <T> void spawnParticle(World world, String names, Location location, int count, double offsetX, double offsetY, double offsetZ, T data) {
      Particle particle = particle(names);
      if (particle != null) {
         List<Player> audience = AUDIENCE.get();
         if (audience == null) {
            world.spawnParticle(particle, location, count, offsetX, offsetY, offsetZ, data);
         } else {
            for (Player player : audience) {
               if (inAudience(player, location)) {
                  player.spawnParticle(particle, location, count, offsetX, offsetY, offsetZ, data);
               }
            }
         }
      }

   }

   public static void setFireballAcceleration(Fireball fireball, Vector direction) {
      try {
         Fireball.class.getMethod("setAcceleration", Vector.class).invoke(fireball, direction);
      } catch (ReflectiveOperationException var3) {
         fireball.setDirection(direction);
         fireball.setVelocity(direction);
      }

   }

   private static PotionEffectType effectByField(String name) {
      try {
         Field field = PotionEffectType.class.getField(name);
         Object value = field.get((Object)null);
         PotionEffectType var10000;
         if (value instanceof PotionEffectType effect) {
            var10000 = effect;
         } else {
            var10000 = null;
         }

         return var10000;
      } catch (ReflectiveOperationException var4) {
         return null;
      }
   }

   private static Particle particle(String names) {
      for(String name : names.split("\\|")) {
         try {
            return Particle.valueOf(name);
         } catch (IllegalArgumentException var6) {
         }
      }

      return null;
   }
}
