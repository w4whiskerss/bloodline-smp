package dev.whiskers.bloodline.ability.impl;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.ability.AbstractBloodline;
import dev.whiskers.bloodline.manager.VerdantAbilities;
import dev.whiskers.bloodline.model.BloodlineType;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

/** Nature: heals itself, poisons enemies and outlasts people. */
public final class VerdantBloodline extends AbstractBloodline {
   public VerdantBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.VERDANT);
   }

   public void applyPassive(Player player) {
      this.manager().verdant().applyPassive(player);
   }

   public void removePassive(Player player) {
      this.manager().verdant().removePassive(player);
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "verdant.bloom", this.configSeconds("bloom.cooldown-seconds"), this.configSeconds("bloom.cooldown-reduction-per-level"), VerdantAbilities.minSeconds(0))) {
         this.cooldown(player, "verdant.bloom");
      } else {
         this.manager().verdant().bloom(player);
         this.activated(player, "Bloom");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "verdant.thorn_lash", this.configSeconds("thorn-lash.cooldown-seconds"), this.configSeconds("thorn-lash.cooldown-reduction-per-level"), VerdantAbilities.minSeconds(1))) {
         this.cooldown(player, "verdant.thorn_lash");
      } else if (!this.manager().verdant().thornLash(player)) {
         this.profile(player).clearCooldown("verdant.thorn_lash");
         this.manager().showPopup(player, "No target in sight.", NamedTextColor.RED);
      } else {
         this.activated(player, "Thorn Lash");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "verdant.spore_cloud", this.configSeconds("spore-cloud.cooldown-seconds"), this.configSeconds("spore-cloud.cooldown-reduction-per-level"), VerdantAbilities.minSeconds(2))) {
         this.cooldown(player, "verdant.spore_cloud");
      } else {
         this.manager().verdant().sporeCloud(player);
         this.activated(player, "Spore Cloud");
      }
   }

   public boolean supportsFourthAbility() {
      return true;
   }

   public void handleFourthAbility(Player player) {
      if (!this.startCooldown(player, "verdant.thornguard", this.configSeconds("thornguard.cooldown-seconds"), this.configSeconds("thornguard.cooldown-reduction-per-level"), VerdantAbilities.minSeconds(3))) {
         this.cooldown(player, "verdant.thornguard");
      } else {
         this.manager().verdant().thornguard(player);
         this.activated(player, "Thornguard");
      }
   }

   public boolean supportsFifthAbility() {
      return true;
   }

   public void handleFifthAbility(Player player) {
      if (!this.startCooldown(player, "verdant.grove", this.configSeconds("grove.cooldown-seconds"), this.configSeconds("grove.cooldown-reduction-per-level"), VerdantAbilities.minSeconds(4))) {
         this.cooldown(player, "verdant.grove");
      } else {
         this.manager().verdant().grove(player);
         this.activated(player, "Verdant Grove");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Passive: Regeneration in daylight", NamedTextColor.GRAY), Component.text("Passive: Immune to Poison", NamedTextColor.GRAY), Component.text("Weakness: takes 25% more fire damage", NamedTextColor.GRAY), Component.text("Primary: Bloom", NamedTextColor.GRAY), Component.text("Secondary: Thorn Lash", NamedTextColor.GRAY), Component.text("Special: Spore Cloud", NamedTextColor.GRAY), Component.text("Level 4: Thornguard", NamedTextColor.GRAY), Component.text("Level 5: Verdant Grove", NamedTextColor.GRAY));
   }
}
