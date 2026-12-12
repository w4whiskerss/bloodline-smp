package dev.whiskers.bloodline.util;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Passive bloodline effects are applied as short, ambient effects with no particles. When a passive stops
 * applying, only an effect that still looks like one of those is removed, so potions, beacons, food and
 * other abilities that gave the same effect type are left alone.
 */
public final class PassiveEffects {
   private static final int MAX_PASSIVE_TICKS = 400;

   private PassiveEffects() {
   }

   public static boolean looksLikePassive(PotionEffect effect) {
      return effect != null && effect.isAmbient() && !effect.hasParticles() && effect.getDuration() <= 400;
   }

   public static void remove(Player player, PotionEffectType type) {
      if (player != null && type != null) {
         if (looksLikePassive(player.getPotionEffect(type))) {
            player.removePotionEffect(type);
         }

      }
   }
}
