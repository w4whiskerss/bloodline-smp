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

public final class SpartanBloodline extends AbstractBloodline {
   private static final String FIREBALL_KEY = "spartan.fireball";
   private static final String FLAMING_HANDS_KEY = "spartan.flaming_hands";
   private static final String HELL_DOMINION_KEY = "spartan.hell_dominion";
   private static final String FLAME_BARRIER_KEY = "spartan.flame_barrier";
   private static final String INFERNO_RUSH_KEY = "spartan.inferno_rush";

   public SpartanBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.SPARTAN);
   }

   public void applyPassive(Player player) {
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("FIRE_RESISTANCE"), 120, 0, true, false, true));
      int passiveStrength = this.level(player) >= 5 ? this.plugin.getConfig().getInt("bloodlines.spartan.passive.strength-amplifier-at-level-5", 1) : 0;
      if (passiveStrength > 0) {
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"), 120, passiveStrength, true, false, true));
      } else {
         PassiveEffects.remove(player, ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"));
      }

   }

   public void removePassive(Player player) {
      PassiveEffects.remove(player, ServerCompat.effect("FIRE_RESISTANCE"));
      PassiveEffects.remove(player, ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"));
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "spartan.fireball", this.configSeconds("fireball.cooldown-seconds"), this.configSeconds("fireball.cooldown-reduction-per-level"), 15L)) {
         this.cooldown(player, "spartan.fireball");
      } else {
         this.manager().launchSpartanFireball(player);
         this.manager().fx().play("spartan_fireball", player.getEyeLocation(), player.getEyeLocation().getDirection(), 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "FLAME", player.getEyeLocation(), 18, 0.15, 0.15, 0.15, 0.01));
         player.getWorld().playSound(player.getLocation(), Sound.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 1.0F, 1.0F);
         this.activated(player, "Ability Activated");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "spartan.flaming_hands", this.configSeconds("flaming-hands.cooldown-seconds"), this.configSeconds("flaming-hands.cooldown-reduction-per-level"), 60L)) {
         this.cooldown(player, "spartan.flaming_hands");
      } else {
         long durationSeconds = this.configSeconds("flaming-hands.duration-seconds") + (long)Math.max(0, this.level(player) - 1) * this.plugin.getConfig().getLong("bloodlines.spartan.flaming-hands.duration-seconds-per-level", 15L);
         long durationMillis = durationSeconds * 1000L;
         this.profile(player).setSpartanFlamingHandsUntil(System.currentTimeMillis() + durationMillis);
         this.manager().markDirty(player);
         this.manager().fx().play("spartan_flaming_hands", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "FLAME", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 45, (double)0.5F, 0.8, (double)0.5F, 0.04));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_AMBIENT, SoundCategory.PLAYERS, 1.0F, 0.85F);
         this.activated(player, "Flaming Hands: your hits set targets on fire for " + durationSeconds + "s");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "spartan.hell_dominion", this.configSeconds("hell-dominion.cooldown-seconds"), this.configSeconds("hell-dominion.cooldown-reduction-per-level"), 60L)) {
         this.cooldown(player, "spartan.hell_dominion");
      } else if (!this.manager().startSpartanHellDominion(player)) {
         this.profile(player).clearCooldown("spartan.hell_dominion");
         this.manager().showPopup(player, "Not enough space to spawn Hell Domain.", NamedTextColor.RED);
      } else {
         this.manager().fx().play("spartan_hell_domain", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "FLAME", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 90, 0.8, (double)1.0F, 0.8, 0.06));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 1.0F, 0.8F);
         this.activated(player, "Ability Activated");
      }
   }

   public boolean supportsFourthAbility() {
      return true;
   }

   public void handleFourthAbility(Player player) {
      if (this.level(player) < 4) {
         this.manager().showPopup(player, "Flame Barrier unlocks at level 4.", NamedTextColor.RED);
      } else if (!this.startCooldown(player, "spartan.flame_barrier", 180L, 8L, 60L)) {
         this.cooldown(player, "spartan.flame_barrier");
      } else {
         this.manager().startSpartanFlameBarrier(player);
         this.activated(player, "Flame Barrier");
      }
   }

   public boolean supportsFifthAbility() {
      return true;
   }

   public void handleFifthAbility(Player player) {
      if (this.level(player) < 5) {
         this.manager().showPopup(player, "Fifth Spartan ability unlocks at level 5.", NamedTextColor.RED);
      } else if (!this.startCooldown(player, "spartan.inferno_rush", 300L, 10L, 90L)) {
         this.cooldown(player, "spartan.inferno_rush");
      } else {
         this.manager().startSpartanFinalAbility(player);
         this.activated(player, this.plugin.getGameplaySettings().isPublicMode() ? "Inferno Rush" : "Crimson Domain");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Permanent Fire Resistance", NamedTextColor.GRAY), Component.text("Late-level passive Strength", NamedTextColor.GRAY), Component.text("Primary: Fireball", NamedTextColor.GRAY), Component.text("Secondary: Flaming Hands - your melee hits set targets on fire", NamedTextColor.GRAY), Component.text("Special: Hell Domain", NamedTextColor.GRAY), Component.text("Level 4: Flame Barrier", NamedTextColor.GRAY), Component.text("Level 5: Inferno Rush / Crimson Domain", NamedTextColor.GRAY));
   }
}
