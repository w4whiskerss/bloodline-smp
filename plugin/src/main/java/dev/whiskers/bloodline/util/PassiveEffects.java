package dev.whiskers.bloodline.util;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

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
