package dev.whiskers.bloodline.ability.impl;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.ability.AbstractBloodline;
import dev.whiskers.bloodline.manager.ShriekerAbilities;
import dev.whiskers.bloodline.model.BloodlineType;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

/** Sculk and darkness: sound, silence and spreading sculk. */
public final class ShriekerBloodline extends AbstractBloodline {
   public ShriekerBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.SHRIEKER);
   }

   public void applyPassive(Player player) {
      this.manager().shrieker().applyPassive(player);
   }

   public void removePassive(Player player) {
      this.manager().shrieker().removePassive(player);
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "shrieker.sonic_boom", this.configSeconds("sonic-boom.cooldown-seconds"), this.configSeconds("sonic-boom.cooldown-reduction-per-level"), ShriekerAbilities.minSeconds(0))) {
         this.cooldown(player, "shrieker.sonic_boom");
      } else {
         this.manager().shrieker().sonicBoom(player);
         this.activated(player, "Sonic Boom");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "shrieker.sculk_spread", this.configSeconds("sculk-spread.cooldown-seconds"), this.configSeconds("sculk-spread.cooldown-reduction-per-level"), ShriekerAbilities.minSeconds(1))) {
         this.cooldown(player, "shrieker.sculk_spread");
      } else {
         this.manager().shrieker().sculkSpread(player);
         this.activated(player, "Sculk Spread");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "shrieker.shriek", this.configSeconds("shriek.cooldown-seconds"), this.configSeconds("shriek.cooldown-reduction-per-level"), ShriekerAbilities.minSeconds(2))) {
         this.cooldown(player, "shrieker.shriek");
      } else {
         this.manager().shrieker().shriek(player);
         this.activated(player, "Shriek");
      }
   }

   public boolean supportsFourthAbility() {
      return true;
   }

   public void handleFourthAbility(Player player) {
      if (!this.startCooldown(player, "shrieker.wardens_gaze", this.configSeconds("wardens-gaze.cooldown-seconds"), this.configSeconds("wardens-gaze.cooldown-reduction-per-level"), ShriekerAbilities.minSeconds(3))) {
         this.cooldown(player, "shrieker.wardens_gaze");
      } else if (!this.manager().shrieker().wardensGaze(player)) {
         this.profile(player).clearCooldown("shrieker.wardens_gaze");
         this.manager().showPopup(player, "No player in range.", NamedTextColor.RED);
      } else {
         this.activated(player, "Warden's Gaze");
      }
   }

   public boolean supportsFifthAbility() {
      return true;
   }

   public void handleFifthAbility(Player player) {
      if (!this.startCooldown(player, "shrieker.deep_dark", this.configSeconds("deep-dark.cooldown-seconds"), this.configSeconds("deep-dark.cooldown-reduction-per-level"), ShriekerAbilities.minSeconds(4))) {
         this.cooldown(player, "shrieker.deep_dark");
      } else {
         this.manager().shrieker().deepDark(player);
         this.activated(player, "Deep Dark");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Passive: Speed and +10% damage in the dark", NamedTextColor.GRAY), Component.text("Passive: Immune to Darkness", NamedTextColor.GRAY), Component.text("Primary: Sonic Boom", NamedTextColor.GRAY), Component.text("Secondary: Sculk Spread", NamedTextColor.GRAY), Component.text("Special: Shriek", NamedTextColor.GRAY), Component.text("Level 4: Warden's Gaze", NamedTextColor.GRAY), Component.text("Level 5: Deep Dark", NamedTextColor.GRAY));
   }
}
