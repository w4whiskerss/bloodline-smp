package dev.whiskers.bloodline.ability.impl;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.ability.AbstractBloodline;
import dev.whiskers.bloodline.manager.SanguineAbilities;
import dev.whiskers.bloodline.model.BloodlineType;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

/** Blood: life steal, bleeding and trading health for power. */
public final class SanguineBloodline extends AbstractBloodline {
   public SanguineBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.SANGUINE);
   }

   public void applyPassive(Player player) {
      this.manager().sanguine().applyPassive(player);
   }

   public void removePassive(Player player) {
      this.manager().sanguine().removePassive(player);
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "sanguine.blood_lash", this.configSeconds("blood-lash.cooldown-seconds"), this.configSeconds("blood-lash.cooldown-reduction-per-level"), SanguineAbilities.minSeconds(0))) {
         this.cooldown(player, "sanguine.blood_lash");
      } else if (!this.manager().sanguine().bloodLash(player)) {
         this.profile(player).clearCooldown("sanguine.blood_lash");
         this.manager().showPopup(player, "No target in sight.", NamedTextColor.RED);
      } else {
         this.activated(player, "Blood Lash");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "sanguine.crimson_pact", this.configSeconds("crimson-pact.cooldown-seconds"), this.configSeconds("crimson-pact.cooldown-reduction-per-level"), SanguineAbilities.minSeconds(1))) {
         this.cooldown(player, "sanguine.crimson_pact");
      } else if (!this.manager().sanguine().crimsonPact(player)) {
         this.profile(player).clearCooldown("sanguine.crimson_pact");
         this.manager().showPopup(player, "Too weak to pay the blood price.", NamedTextColor.RED);
      } else {
         this.activated(player, "Crimson Pact");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "sanguine.hemorrhage", this.configSeconds("hemorrhage.cooldown-seconds"), this.configSeconds("hemorrhage.cooldown-reduction-per-level"), SanguineAbilities.minSeconds(2))) {
         this.cooldown(player, "sanguine.hemorrhage");
      } else if (!this.manager().sanguine().hemorrhage(player)) {
         this.profile(player).clearCooldown("sanguine.hemorrhage");
         this.manager().showPopup(player, "No target in sight.", NamedTextColor.RED);
      } else {
         this.activated(player, "Hemorrhage");
      }
   }

   public boolean supportsFourthAbility() {
      return true;
   }

   public void handleFourthAbility(Player player) {
      if (!this.startCooldown(player, "sanguine.blood_pool", this.configSeconds("blood-pool.cooldown-seconds"), this.configSeconds("blood-pool.cooldown-reduction-per-level"), SanguineAbilities.minSeconds(3))) {
         this.cooldown(player, "sanguine.blood_pool");
      } else {
         this.manager().sanguine().bloodPool(player);
         this.activated(player, "Blood Pool");
      }
   }

   public boolean supportsFifthAbility() {
      return true;
   }

   public void handleFifthAbility(Player player) {
      if (!this.startCooldown(player, "sanguine.crimson_rage", this.configSeconds("crimson-rage.cooldown-seconds"), this.configSeconds("crimson-rage.cooldown-reduction-per-level"), SanguineAbilities.minSeconds(4))) {
         this.cooldown(player, "sanguine.crimson_rage");
      } else {
         this.manager().sanguine().crimsonRage(player);
         this.activated(player, "Crimson Rage");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Passive: Heals from melee damage", NamedTextColor.GRAY), Component.text("Passive: Speed I below 30% health", NamedTextColor.GRAY), Component.text("Primary: Blood Lash", NamedTextColor.GRAY), Component.text("Secondary: Crimson Pact", NamedTextColor.GRAY), Component.text("Special: Hemorrhage", NamedTextColor.GRAY), Component.text("Level 4: Blood Pool", NamedTextColor.GRAY), Component.text("Level 5: Crimson Rage", NamedTextColor.GRAY));
   }
}
