package dev.whiskers.bloodline.manager;

import dev.whiskers.bloodline.util.ServerCompat;
import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.util.TimeUtil;
import java.time.Duration;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar.Color;
import net.kyori.adventure.bossbar.BossBar.Overlay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import dev.whiskers.bloodline.util.WorldRules;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class GracePeriodManager {
   private final BloodlinePlugin plugin;
   private BossBar bossBar;
   private long configuredSeconds;
   private long graceEndsAt;
   private boolean fiveSecondCountdownShown;

   public GracePeriodManager(BloodlinePlugin plugin) {
      this.plugin = plugin;
      this.configuredSeconds = plugin.getConfig().getLong("grace.default-seconds", 300L);
   }

   public void start() {
      this.bossBar = BossBar.bossBar(Component.text("Grace Period", NamedTextColor.AQUA), 1.0F, Color.BLUE, Overlay.PROGRESS);
      this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, this::tick, 1L, 20L);
      this.applyPvpRule(true);
   }

   public void shutdown() {
      if (this.bossBar != null) {
         for(Player player : Bukkit.getOnlinePlayers()) {
            player.hideBossBar(this.bossBar);
         }
      }

      this.applyPvpRule(true);
   }

   public boolean isGraceActive() {
      return this.graceEndsAt > System.currentTimeMillis();
   }

   public void startGracePeriod(CommandSender sender) {
      this.graceEndsAt = System.currentTimeMillis() + this.configuredSeconds * 1000L;
      this.fiveSecondCountdownShown = false;
      this.applyPvpRule(false);
      this.showBossBarToAll();
      Bukkit.broadcast(Component.text("Grace period started. PvP is disabled.", NamedTextColor.GREEN));
      sender.sendMessage("Grace period started for " + this.configuredSeconds + " seconds.");
   }

   public void stopGracePeriod(CommandSender sender, boolean announce) {
      boolean wasActive = this.isGraceActive();
      this.graceEndsAt = 0L;
      this.fiveSecondCountdownShown = false;
      this.applyPvpRule(true);
      this.hideBossBarFromAll();
      if (announce && wasActive) {
         Bukkit.broadcast(Component.text("Grace period ended. PvP is enabled.", NamedTextColor.RED));
      }

      sender.sendMessage("Grace period stopped.");
   }

   public void setConfiguredSeconds(CommandSender sender, long seconds) {
      this.configuredSeconds = seconds;
      this.plugin.getConfig().set("grace.default-seconds", seconds);
      this.plugin.saveConfig();
      sender.sendMessage("Grace time set to " + seconds + " seconds.");
   }

   public void reloadFromConfig() {
      this.configuredSeconds = this.plugin.getConfig().getLong("grace.default-seconds", 300L);
   }

   private void tick() {
      if (!this.isGraceActive()) {
         this.hideBossBarFromAll();
      } else {
         long remaining = this.graceEndsAt - System.currentTimeMillis();
         if (remaining <= 0L) {
            this.stopGracePeriod(Bukkit.getConsoleSender(), true);
         } else {
            long fiveSecondsMillis = 5000L;
            if (!this.fiveSecondCountdownShown && remaining <= fiveSecondsMillis) {
               this.fiveSecondCountdownShown = true;
               this.startFiveSecondCountdown();
            }

            float progress = Math.max(0.0F, Math.min(1.0F, (float)remaining / ((float)this.configuredSeconds * 1000.0F)));
            this.bossBar.name(Component.text("Grace Period: " + TimeUtil.formatMillis(remaining), NamedTextColor.AQUA));
            this.bossBar.progress(progress);
            this.showBossBarToAll();
         }
      }
   }

   private void startFiveSecondCountdown() {
      for(int i = 5; i >= 1; --i) {
         final int count = i;
         this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
            NamedTextColor var10000;
            switch (count) {
               case 2 -> var10000 = NamedTextColor.RED;
               case 3 -> var10000 = NamedTextColor.GOLD;
               case 4 -> var10000 = NamedTextColor.YELLOW;
               case 5 -> var10000 = NamedTextColor.GREEN;
               default -> var10000 = NamedTextColor.DARK_RED;
            }

            NamedTextColor color = var10000;

            for(Player player : Bukkit.getOnlinePlayers()) {
               player.showTitle(Title.title(Component.text(String.valueOf(count), color), Component.text("PvP returning", color), ServerCompat.titleTimes(Duration.ZERO, Duration.ofMillis(800L), Duration.ofMillis(200L))));
            }

         }, (long)(5 - i) * 20L);
      }

   }

   private void showBossBarToAll() {
      for(Player player : Bukkit.getOnlinePlayers()) {
         player.showBossBar(this.bossBar);
      }

   }

   private void hideBossBarFromAll() {
      for(Player player : Bukkit.getOnlinePlayers()) {
         player.hideBossBar(this.bossBar);
      }

   }

   private void applyPvpRule(boolean enabled) {
      Bukkit.getWorlds().forEach((world) -> WorldRules.set(this.plugin.getLogger(), world, WorldRules.PVP, enabled));
   }
}
