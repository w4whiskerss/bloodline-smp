package dev.whiskers.bloodline.ability;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.manager.BloodlineManager;
import dev.whiskers.bloodline.model.BloodlineType;
import dev.whiskers.bloodline.model.PlayerProfile;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public abstract class AbstractBloodline implements Bloodline {
   protected final BloodlinePlugin plugin;
   private final BloodlineType type;

   protected AbstractBloodline(BloodlinePlugin plugin, BloodlineType type) {
      this.plugin = plugin;
      this.type = type;
   }

   protected BloodlineType type() {
      return this.type;
   }

   protected PlayerProfile profile(Player player) {
      return this.manager().profile(player);
   }

   protected int level(Player player) {
      return this.profile(player).level(this.type);
   }

   protected long configSeconds(String path) {
      FileConfiguration var10000 = this.plugin.getConfig();
      String var10001 = this.type.key();
      return var10000.getLong("bloodlines." + var10001 + "." + path);
   }

   protected long remaining(Player player, String key) {
      return this.manager().remainingCooldown(this.profile(player), key);
   }

   protected boolean startCooldown(Player player, String key, long baseSeconds, long reductionPerLevel, long minSeconds) {
      return this.manager().startCooldown(player, key, baseSeconds, reductionPerLevel, minSeconds);
   }

   protected BloodlineManager manager() {
      return this.plugin.getBloodlineManager();
   }

   protected void activated(Player player, String message) {
      this.manager().showPopup(player, message, NamedTextColor.GREEN);
      player.playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 1.0F, 1.2F);
   }

   protected void cooldown(Player player, String key) {
      this.manager().showPopup(player, "Ability on cooldown: " + this.manager().formatCooldown(this.profile(player), key), NamedTextColor.RED);
      player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, SoundCategory.PLAYERS, 1.0F, 0.7F);
   }

   protected List<Component> passiveLines(String... text) {
      List<Component> lines = new ArrayList();

      for(String line : text) {
         lines.add(Component.text(line, NamedTextColor.GRAY));
      }

      return lines;
   }
}
