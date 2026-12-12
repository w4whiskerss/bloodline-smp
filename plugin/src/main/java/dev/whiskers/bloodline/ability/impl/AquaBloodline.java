package dev.whiskers.bloodline.ability.impl;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.ability.AbstractBloodline;
import dev.whiskers.bloodline.model.BloodlineType;
import dev.whiskers.bloodline.util.PassiveEffects;
import dev.whiskers.bloodline.util.ServerCompat;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.Vector;

public final class AquaBloodline extends AbstractBloodline {
   private static final String WATER_DASH_KEY = "aqua.water_dash";
   private static final String SUFFOCATION_CURSE_KEY = "aqua.suffocation_curse";
   private static final String TIDAL_SURGE_KEY = "aqua.tidal_surge";

   public AquaBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.AQUA);
   }

   public void applyPassive(Player player) {
      if (player.isInWater()) {
         int strengthAmplifier = Math.max(0, this.level(player) - 1);
         int dolphinsGraceAmplifier = this.level(player) >= 5 ? this.plugin.getConfig().getInt("bloodlines.aqua.dolphins-grace-amplifier-at-level-5", 1) : 0;
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("WATER_BREATHING"), 40, 0, true, false, true));
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"), 40, strengthAmplifier, true, false, true));
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("DOLPHINS_GRACE"), 40, dolphinsGraceAmplifier, true, false, true));
         ServerCompat.spawnParticle(player.getWorld(), "BUBBLE|WATER_BUBBLE", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 4, 0.2, 0.3, 0.2, 0.01);
      } else {
         this.removePassive(player);
      }

   }

   public void removePassive(Player player) {
      PassiveEffects.remove(player, ServerCompat.effect("WATER_BREATHING"));
      PassiveEffects.remove(player, ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"));
      PassiveEffects.remove(player, ServerCompat.effect("DOLPHINS_GRACE"));
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "aqua.water_dash", this.configSeconds("water-dash.cooldown-seconds"), this.configSeconds("water-dash.cooldown-reduction-per-level"), 15L)) {
         this.cooldown(player, "aqua.water_dash");
      } else {
         double baseStrength = player.isInWater() ? this.plugin.getConfig().getDouble("bloodlines.aqua.water-dash.water-strength", 2.1) : this.plugin.getConfig().getDouble("bloodlines.aqua.water-dash.land-strength", (double)1.25F);
         double strength = baseStrength + (double)Math.max(0, this.level(player) - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.water-dash.strength-per-level", 0.12);
         Vector direction = player.getEyeLocation().getDirection().normalize().multiply(strength);
         direction.setY(player.isInWater() ? direction.getY() * 0.35 : Math.max(0.15, direction.getY() * 0.18));
         player.setVelocity(direction);
         this.manager().runAquaWaterDash(player);
         this.manager().fx().play("aqua_water_dash", player.getLocation(), player.getEyeLocation().getDirection(), 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "SPLASH|WATER_SPLASH", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 40, 0.45, 0.35, 0.45, 0.2));
         player.getWorld().playSound(player.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_2, SoundCategory.PLAYERS, 1.0F, 1.15F);
         this.activated(player, "Ability Activated");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "aqua.suffocation_curse", this.configSeconds("suffocation-curse.cooldown-seconds"), this.configSeconds("suffocation-curse.cooldown-reduction-per-level"), 40L)) {
         this.cooldown(player, "aqua.suffocation_curse");
      } else if (!this.manager().applyAquaSuffocationCurse(player)) {
         this.profile(player).clearCooldown("aqua.suffocation_curse");
         this.manager().showPopup(player, "No target in sight.", NamedTextColor.RED);
      } else {
         this.manager().fx().playVanillaOnly(player.getEyeLocation(), () -> ServerCompat.spawnParticle(player.getWorld(), "BUBBLE_POP", player.getEyeLocation(), 24, 0.2, 0.2, 0.2, 0.04));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GUARDIAN_ATTACK, SoundCategory.PLAYERS, 0.85F, 1.25F);
         this.activated(player, "Ability Activated");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "aqua.tidal_surge", this.configSeconds("tidal-surge.cooldown-seconds"), this.configSeconds("tidal-surge.cooldown-reduction-per-level"), 60L)) {
         this.cooldown(player, "aqua.tidal_surge");
      } else {
         this.manager().startAquaTidalSurge(player);
         this.manager().fx().play("aqua_tidal_surge", player.getLocation(), null, Math.max(0.5, this.plugin.getConfig().getDouble("bloodlines.aqua.tidal-surge.radius", 4.0) / 7.0), () -> {
            ServerCompat.spawnParticle(player.getWorld(), "SPLASH|WATER_SPLASH", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 90, 1.1, 0.6, 1.1, (double)0.25F);
            ServerCompat.spawnParticle(player.getWorld(), "FALLING_WATER", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 70, (double)1.0F, (double)0.5F, (double)1.0F, 0.08);
         });
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED, SoundCategory.PLAYERS, 1.0F, 0.9F);
         this.activated(player, "Ability Activated");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Passive: Water Breathing, Strength, and Dolphin's Grace while submerged", NamedTextColor.GRAY), Component.text("Primary: Water Dash", NamedTextColor.GRAY), Component.text("Secondary: Suffocation Curse", NamedTextColor.GRAY), Component.text("Special: Shift + Double Jump for Tidal Surge", NamedTextColor.GRAY));
   }
}
