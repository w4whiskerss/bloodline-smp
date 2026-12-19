package dev.whiskers.bloodline.manager;

import org.bukkit.entity.Player;

interface ExtraBloodlineHud {
   String key(int slot);

   String name(int slot);

   String timerLabel();

   long timerRemaining(Player player);

   long timerTotal(Player player);
}
