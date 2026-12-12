package dev.whiskers.bloodline.ability.impl;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.model.BloodlineType;
import dev.whiskers.bloodline.util.PassiveEffects;
import dev.whiskers.bloodline.util.ServerCompat;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

public final class UniversalBloodline extends VoiderBloodline {
   private static final String UNIVERSAL_PRIMARY_KEY = "universal.rift_dash";
   private static final String UNIVERSAL_SECONDARY_KEY = "universal.blood_fusion";
   private static final String UNIVERSAL_SPECIAL_KEY = "universal.ascension";

   public UniversalBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.UNIVERSAL);
   }

   public void applyPassive(Player player) {
      super.applyPassive(player);
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("FIRE_RESISTANCE"), 120, 0, true, false, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"), 120, 0, true, false, true));
      if (player.isInWater()) {
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("WATER_BREATHING"), 40, 0, true, false, true));
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("DOLPHINS_GRACE"), 40, 0, true, false, true));
      } else {
         PassiveEffects.remove(player, ServerCompat.effect("WATER_BREATHING"));
         PassiveEffects.remove(player, ServerCompat.effect("DOLPHINS_GRACE"));
      }

   }

   public void removePassive(Player player) {
      super.removePassive(player);
      PassiveEffects.remove(player, ServerCompat.effect("FIRE_RESISTANCE"));
      PassiveEffects.remove(player, ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"));
      PassiveEffects.remove(player, ServerCompat.effect("WATER_BREATHING"));
      PassiveEffects.remove(player, ServerCompat.effect("DOLPHINS_GRACE"));
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "universal.rift_dash", 45L, 3L, 15L)) {
         this.cooldown(player, "universal.rift_dash");
      } else {
         this.manager().startUniversalRiftDash(player);
         this.activated(player, "Ability Activated");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "universal.blood_fusion", 240L, 10L, 60L)) {
         this.cooldown(player, "universal.blood_fusion");
      } else {
         this.manager().startUniversalBloodFusion(player);
         this.activated(player, "Ability Activated");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   // Omni only has three abilities. It extends VoiderBloodline, which would otherwise make it inherit
   // Voider's 4th/5th ability support (and the "Fourth/Fifth ability locked" popups that come with it).
   @Override
   public boolean supportsFourthAbility() {
      return false;
   }

   @Override
   public boolean supportsFifthAbility() {
      return false;
   }

   @Override
   public void handleFourthAbility(Player player) {
   }

   @Override
   public void handleFifthAbility(Player player) {
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "universal.ascension", 360L, 15L, 90L)) {
         this.cooldown(player, "universal.ascension");
      } else {
         this.manager().startUniversalAscension(player);
         this.activated(player, "Ability Activated");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Nerfed combination of Aqua, Spartan, Earthian, and Voider passives", NamedTextColor.GRAY), Component.text("Daily random level 1 potion effect", NamedTextColor.GRAY), Component.text("Primary: Rift Dash", NamedTextColor.GRAY), Component.text("Secondary: Blood Fusion", NamedTextColor.GRAY), Component.text("Special: Ascension", NamedTextColor.GRAY));
   }
}
