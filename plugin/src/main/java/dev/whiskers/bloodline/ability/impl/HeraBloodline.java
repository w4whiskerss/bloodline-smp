package dev.whiskers.bloodline.ability.impl;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.ability.AbstractBloodline;
import dev.whiskers.bloodline.model.BloodlineType;
import dev.whiskers.bloodline.util.ServerCompat;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class HeraBloodline extends AbstractBloodline {
   private static final String UPDRAFT_KEY = "hera.updraft";
   private static final String FLIGHT_KEY = "hera.flight";
   private static final String DASH_KEY = "hera.dash";
   private static final String CONTROL_KEY = "hera.control";
   private static final String ATTRACT_KEY = "hera.attract";

   public HeraBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.HERA);
   }

   public void applyPassive(Player player) {
      this.manager().enableHeraDoubleJump(player);
   }

   public void removePassive(Player player) {
      this.manager().disableHeraDoubleJump(player);
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "hera.updraft", this.configSeconds("updraft.cooldown-seconds"), this.configSeconds("updraft.cooldown-reduction-per-level"), 30L)) {
         this.cooldown(player, "hera.updraft");
      } else {
         this.manager().heraUpdraft(player);
         this.activated(player, "Updraft");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "hera.flight", this.configSeconds("flight.cooldown-seconds"), this.configSeconds("flight.cooldown-reduction-per-level"), 90L)) {
         this.cooldown(player, "hera.flight");
      } else {
         this.manager().startHeraFlight(player);
         this.activated(player, "Flight");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "hera.dash", this.configSeconds("dash.cooldown-seconds"), this.configSeconds("dash.cooldown-reduction-per-level"), 15L)) {
         this.cooldown(player, "hera.dash");
      } else {
         Vector velocity = player.getEyeLocation().getDirection().normalize().multiply(this.plugin.getConfig().getDouble("bloodlines.hera.dash.strength", 2.2));
         velocity.setY(Math.max(0.12, velocity.getY() * 0.2));
         player.setVelocity(velocity);
         this.manager().startDashSweep(player, "hera.dash", 14, "CLOUD");
         this.manager().fx().play("hera_dash", player.getLocation(), player.getEyeLocation().getDirection(), 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "CLOUD", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 35, 0.45, 0.45, 0.45, 0.08));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PHANTOM_FLAP, SoundCategory.PLAYERS, 0.9F, 1.35F);
         this.activated(player, "Dash");
      }
   }

   public boolean supportsFourthAbility() {
      return true;
   }

   public void handleFourthAbility(Player player) {
      if (!this.startCooldown(player, "hera.control", this.configSeconds("control.cooldown-seconds"), this.configSeconds("control.cooldown-reduction-per-level"), 75L)) {
         this.cooldown(player, "hera.control");
      } else if (!this.manager().startHeraControl(player)) {
         this.profile(player).clearCooldown("hera.control");
         this.manager().showPopup(player, "No target in sight.", NamedTextColor.RED);
      } else {
         this.activated(player, "Wind Control: your target moves where you look");
      }
   }

   public boolean supportsFifthAbility() {
      return true;
   }

   public void handleFifthAbility(Player player) {
      if (!this.startCooldown(player, "hera.attract", this.configSeconds("attract.cooldown-seconds"), this.configSeconds("attract.cooldown-reduction-per-level"), 75L)) {
         this.cooldown(player, "hera.attract");
      } else {
         this.manager().heraAttract(player);
         this.activated(player, "Gravity Pull");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Passive: Double jump", NamedTextColor.GRAY), Component.text("Passive: Ignore up to 10 blocks of fall damage", NamedTextColor.GRAY), Component.text("Primary: Updraft", NamedTextColor.GRAY), Component.text("Secondary: Fly for 30 seconds", NamedTextColor.GRAY), Component.text("Special: Dash - damages whoever you dash through", NamedTextColor.GRAY), Component.text("Level 4: Wind Control - steer the player or mob you look at by aiming", NamedTextColor.GRAY), Component.text("Level 5: Pull and fatigue", NamedTextColor.GRAY));
   }
}
