package dev.whiskers.bloodline.util;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class ServerCompat {
   private static final ThreadLocal<List<Player>> AUDIENCE = new ThreadLocal<List<Player>>();
   private ServerCompat() {
   }

   public static final Material SET_MAX_ICON = material("NETHERITE_UPGRADE_SMITHING_TEMPLATE", "NETHERITE_INGOT");

   public static void setMiscCategory(org.bukkit.inventory.ShapedRecipe recipe) {
      try {
         Class<?> category = Class.forName("org.bukkit.inventory.recipe.CraftingBookCategory");
         Object misc = Enum.valueOf(category.asSubclass(Enum.class), "MISC");
         recipe.getClass().getMethod("setCategory", category).invoke(recipe, misc);
      } catch (ReflectiveOperationException | RuntimeException var3) {
      }
   }

   public static boolean hasFlag(org.bukkit.persistence.PersistentDataContainer container, org.bukkit.NamespacedKey key) {
      Byte value = (Byte)container.get(key, org.bukkit.persistence.PersistentDataType.BYTE);
      return value != null && value != 0;
   }

   public static String effectKey(PotionEffectType effect) {
      for(String key : new String[]{"speed", "strength", "night_vision", "jump_boost", "water_breathing", "fire_resistance"}) {
         if (effectByKey(key) == effect) {
            return key;
         }
      }

      return effect.getName().toLowerCase(Locale.ROOT);
   }

   public static net.kyori.adventure.title.Title.Times titleTimes(java.time.Duration fadeIn, java.time.Duration stay, java.time.Duration fadeOut) {
      for(String name : new String[]{"times", "of"}) {
         try {
            return (net.kyori.adventure.title.Title.Times)net.kyori.adventure.title.Title.Times.class.getMethod(name, java.time.Duration.class, java.time.Duration.class, java.time.Duration.class).invoke((Object)null, fadeIn, stay, fadeOut);
         } catch (ReflectiveOperationException var6) {
         }
      }

      throw new IllegalStateException("No compatible Title.Times factory found");
   }

   public static void lore(org.bukkit.inventory.meta.ItemMeta meta, java.util.List<? extends net.kyori.adventure.text.Component> lines) {
      meta.lore(lines == null ? null : new java.util.ArrayList<net.kyori.adventure.text.Component>(lines));
   }

   public static String pluginVersion(org.bukkit.plugin.Plugin plugin) {
      try {
         Object meta = plugin.getClass().getMethod("getPluginMeta").invoke(plugin);
         return (String)meta.getClass().getMethod("getVersion").invoke(meta);
      } catch (ReflectiveOperationException | RuntimeException var3) {
         return plugin.getDescription().getVersion();
      }
   }

   public static Material material(String... names) {
      for(String name : names) {
         Material found = Material.matchMaterial(name);
         if (found != null) {
            return found;
         }
      }

      throw new IllegalStateException("No compatible material found for " + String.join("/", names));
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
