package dev.whiskers.bloodline.manager;

import org.bukkit.entity.Player;

/**
 * What the HUD and cooldown tables need to know about a bloodline added after the original eight.
 * Slots are numbered 0 to 4 (primary, secondary, special, fourth, fifth).
 */
interface ExtraBloodlineHud {
   /** Cooldown key such as "verdant.bloom", or null if the slot has no ability. The part after the dot is the HUD icon name. */
   String key(int slot);

   /** Ability name shown on the HUD ("Locked" if the slot has no ability). */
   String name(int slot);

   /** Label for the timer bar (the longest-running ability). */
   String timerLabel();

   long timerRemaining(Player player);

   long timerTotal(Player player);
}
