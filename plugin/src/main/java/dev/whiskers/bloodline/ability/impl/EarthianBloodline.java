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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.Vector;

public final class EarthianBloodline extends AbstractBloodline {
   private static final String GROUND_SLAM_KEY = "earthian.ground_slam";
   private static final String ROOT_TRAP_KEY = "earthian.root_prison";
   private static final String WORLDBREAKER_KEY = "earthian.worldbreaker";
   private static final String OBSIDIAN_CAGE_KEY = "earthian.obsidian_cage";
   private static final String CONSUME_KEY = "earthian.consume";

   public EarthianBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.EARTHIAN);
   }

   public void applyPassive(Player player) {
      int resistanceAmplifier = this.level(player) >= 5 ? this.plugin.getConfig().getInt("bloodlines.earthian.passive.resistance-amplifier-at-level-5", 1) : 0;
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"), 120, resistanceAmplifier, true, false, true));
   }

   public void removePassive(Player player) {
      PassiveEffects.remove(player, ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"));
      PassiveEffects.remove(player, ServerCompat.effect("REGENERATION"));
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "earthian.ground_slam", this.configSeconds("ground-slam.cooldown-seconds"), this.configSeconds("ground-slam.cooldown-reduction-per-level"), 20L)) {
         this.cooldown(player, "earthian.ground_slam");
      } else {
         this.manager().armGroundSlam(player);
         double launchPower = this.plugin.getConfig().getDouble("bloodlines.earthian.ground-slam.launch-power", 1.9) + (double)Math.max(0, this.level(player) - 1) * this.plugin.getConfig().getDouble("bloodlines.earthian.ground-slam.launch-power-per-level", 0.12);
         player.setVelocity(new Vector(player.getVelocity().getX(), launchPower, player.getVelocity().getZ()));
         this.manager().fx().playVanillaOnly(player.getLocation(), () -> ServerCompat.spawnParticle(player.getWorld(), "CLOUD", player.getLocation(), 25, 0.4, 0.2, 0.4, 0.01));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_RAVAGER_ROAR, SoundCategory.PLAYERS, 0.8F, 0.8F);
         this.activated(player, "Ability Activated");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "earthian.root_prison", this.configSeconds("root-trap.cooldown-seconds"), this.configSeconds("root-trap.cooldown-reduction-per-level"), 60L)) {
         this.cooldown(player, "earthian.root_prison");
      } else {
         double radius = this.plugin.getConfig().getDouble("bloodlines.earthian.root-trap.radius", (double)5.0F) + (double)Math.max(0, this.level(player) - 1) * this.plugin.getConfig().getDouble("bloodlines.earthian.root-trap.radius-per-level", 0.35);
         int durationTicks = this.plugin.getConfig().getInt("bloodlines.earthian.root-trap.duration-ticks", 100) + Math.max(0, this.level(player) - 1) * this.plugin.getConfig().getInt("bloodlines.earthian.root-trap.duration-ticks-per-level", 20);
         int slownessAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.earthian.root-trap.slowness-amplifier-at-level-5", 3), 2 + Math.max(0, this.level(player) - 1) / 2);
         int miningFatigueAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.earthian.root-trap.mining-fatigue-amplifier-at-level-5", 2), 1 + Math.max(0, this.level(player) - 1) / 3);
         Vector center = player.getLocation().toVector();

         for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities(radius, (entity) -> this.manager().isEnemyTarget(player, entity))) {
            nearby.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), durationTicks, slownessAmplifier, true, true, true));
            nearby.addPotionEffect(new PotionEffect(ServerCompat.effect("MINING_FATIGUE", "SLOW_DIGGING"), durationTicks, miningFatigueAmplifier, true, true, true));
            Vector pull = center.clone().subtract(nearby.getLocation().toVector()).normalize().multiply(0.45);
            pull.setY(Math.max(-0.08, nearby.getVelocity().getY() * (double)0.25F));
            nearby.setVelocity(pull);
         }

         this.manager().fx().play("earthian_root_trap", player.getLocation(), null, Math.max(0.5, Math.min(2.0, radius / 5.0)), () -> ServerCompat.spawnParticle(player.getWorld(), "BLOCK|BLOCK_CRACK", player.getLocation().add((double)0.0F, 0.1, (double)0.0F), 40, radius / (double)2.0F, 0.2, radius / (double)2.0F, player.getLocation().getBlock().getBlockData()));
         player.getWorld().playSound(player.getLocation(), Sound.BLOCK_ROOTED_DIRT_BREAK, SoundCategory.PLAYERS, 1.0F, 0.9F);
         this.activated(player, "Ability Activated");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "earthian.worldbreaker", this.configSeconds("worldbreaker.cooldown-seconds"), this.configSeconds("worldbreaker.cooldown-reduction-per-level"), 60L)) {
         this.cooldown(player, "earthian.worldbreaker");
      } else {
         this.manager().startEarthianWorldbreaker(player);
         this.manager().fx().playVanillaOnly(player.getLocation(), () -> ServerCompat.spawnParticle(player.getWorld(), "BLOCK|BLOCK_CRACK", player.getLocation().add((double)0.0F, 0.1, (double)0.0F), 85, 1.2, 0.35, 1.2, player.getLocation().getBlock().getBlockData()));
         player.getWorld().playSound(player.getLocation(), ServerCompat.sound("ENTITY_WARDEN_SONIC_BOOM", "ENTITY_GENERIC_EXPLODE"), SoundCategory.PLAYERS, 0.9F, 0.65F);
         this.activated(player, "Ability Activated");
      }
   }

   public boolean supportsFourthAbility() {
      return true;
   }

   public void handleFourthAbility(Player player) {
      if (this.level(player) < 4) {
         this.manager().showPopup(player, "Obsidian Cage unlocks at level 4.", NamedTextColor.RED);
      } else if (!this.startCooldown(player, "earthian.obsidian_cage", 240L, 10L, 75L)) {
         this.cooldown(player, "earthian.obsidian_cage");
      } else if (!this.manager().startObsidianCage(player)) {
         this.profile(player).clearCooldown("earthian.obsidian_cage");
         this.manager().showPopup(player, "Could not form Obsidian Cage here.", NamedTextColor.RED);
      } else {
         this.activated(player, "Obsidian Cage");
      }
   }

   public boolean supportsFifthAbility() {
      return true;
   }

   public void handleFifthAbility(Player player) {
      if (this.level(player) < 5) {
         this.manager().showPopup(player, "Consume unlocks at level 5.", NamedTextColor.RED);
      } else if (!this.startCooldown(player, "earthian.consume", 300L, 12L, 90L)) {
         this.cooldown(player, "earthian.consume");
      } else if (!this.manager().startConsume(player)) {
         this.profile(player).clearCooldown("earthian.consume");
         this.manager().showPopup(player, "No target for Consume.", NamedTextColor.RED);
      } else {
         this.activated(player, "Consume");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Resistance I always active", NamedTextColor.GRAY), Component.text("Reduced knockback and reduced fall damage", NamedTextColor.GRAY), Component.text("Regeneration after 20 seconds still", NamedTextColor.GRAY), Component.text("Special: Worldbreaker", NamedTextColor.GRAY), Component.text("Level 4: Obsidian Cage", NamedTextColor.GRAY), Component.text("Level 5: Consume", NamedTextColor.GRAY));
   }
}
