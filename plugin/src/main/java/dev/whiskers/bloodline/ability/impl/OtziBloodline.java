package dev.whiskers.bloodline.ability.impl;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.ability.AbstractBloodline;
import dev.whiskers.bloodline.model.BloodlineType;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

public final class OtziBloodline extends AbstractBloodline {
   private static final String FREEZE_KEY = "otzi.freeze";
   private static final String FREEZING_AURA_KEY = "otzi.freezing_aura";
   private static final String SLIPPERY_FIELD_KEY = "otzi.slippery_field";

   public OtziBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.OTZI);
   }

   public void applyPassive(Player player) {
   }

   public void removePassive(Player player) {
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "otzi.freeze", this.configSeconds("freeze.cooldown-seconds"), this.configSeconds("freeze.cooldown-reduction-per-level"), 30L)) {
         this.cooldown(player, "otzi.freeze");
      } else if (!this.manager().otziFreezeTarget(player)) {
         this.profile(player).clearCooldown("otzi.freeze");
         this.manager().showPopup(player, "No target in sight.", NamedTextColor.RED);
      } else {
         this.activated(player, "Freeze: target slowed and frostbitten");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "otzi.freezing_aura", this.configSeconds("freezing-aura.cooldown-seconds"), this.configSeconds("freezing-aura.cooldown-reduction-per-level"), 45L)) {
         this.cooldown(player, "otzi.freezing_aura");
      } else {
         this.manager().otziFreezingAura(player);
         this.activated(player, "Freezing Aura");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "otzi.slippery_field", this.configSeconds("slippery-field.cooldown-seconds"), this.configSeconds("slippery-field.cooldown-reduction-per-level"), 60L)) {
         this.cooldown(player, "otzi.slippery_field");
      } else {
         this.manager().startOtziSlipperyField(player);
         this.activated(player, "Slippery Field: others slide on the ice, you do not");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Primary: Freeze - heavily slow and frostbite the target you look at for 5 seconds", NamedTextColor.GRAY), Component.text("Secondary: Freezing effect in a 10 block radius", NamedTextColor.GRAY), Component.text("Special: Slippery Field - icy ground that sends everyone but you sliding for 30 seconds", NamedTextColor.GRAY));
   }
}
