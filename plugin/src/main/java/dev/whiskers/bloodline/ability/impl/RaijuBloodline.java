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

public final class RaijuBloodline extends AbstractBloodline {
   private static final String LIGHTNING_STRIKE_KEY = "raiju.lightning_strike";
   private static final String DASH_KEY = "raiju.dash";
   private static final String ELECTRIC_SHOCK_KEY = "raiju.electric_shock";
   private static final String ELECTRIC_CHARGES_KEY = "raiju.electric_charges";
   private static final String ELECTRO_DASH_KEY = "raiju.electro_dash";

   public RaijuBloodline(BloodlinePlugin plugin) {
      super(plugin, BloodlineType.RAIJU);
   }

   public void applyPassive(Player player) {
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("SPEED"), 120, 0, true, false, true));
   }

   public void removePassive(Player player) {
      PassiveEffects.remove(player, ServerCompat.effect("SPEED"));
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.manager().hasRaijuLightningTarget(player)) {
         this.manager().showPopup(player, "No target in range.", NamedTextColor.RED);
      } else if (!this.startCooldown(player, "raiju.lightning_strike", this.configSeconds("lightning-strike.cooldown-seconds"), this.configSeconds("lightning-strike.cooldown-reduction-per-level"), 20L)) {
         this.cooldown(player, "raiju.lightning_strike");
      } else {
         this.manager().raijuLightningStrike(player);
         this.activated(player, "Lightning Strike");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "raiju.dash", this.configSeconds("dash.cooldown-seconds"), this.configSeconds("dash.cooldown-reduction-per-level"), 8L)) {
         this.cooldown(player, "raiju.dash");
      } else {
         double strength = this.plugin.getConfig().getDouble("bloodlines.raiju.dash.strength", 1.8) + (double)Math.max(0, this.level(player) - 1) * this.plugin.getConfig().getDouble("bloodlines.raiju.dash.strength-per-level", 0.08);
         Vector velocity = player.getEyeLocation().getDirection().normalize().multiply(strength);
         velocity.setY(Math.max(0.12, velocity.getY() * 0.18));
         player.setVelocity(velocity);
         this.manager().startDashSweep(player, "raiju.dash", 14, "ELECTRIC_SPARK");
         this.manager().fx().play("raiju_dash", player.getLocation(), player.getEyeLocation().getDirection(), 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "ELECTRIC_SPARK", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 45, 0.45, 0.45, 0.45, 0.08));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.45F, 1.7F);
         this.activated(player, "Dash");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "raiju.electric_shock", this.configSeconds("electric-shock.cooldown-seconds"), this.configSeconds("electric-shock.cooldown-reduction-per-level"), 30L)) {
         this.cooldown(player, "raiju.electric_shock");
      } else if (!this.manager().raijuElectricShock(player)) {
         this.profile(player).clearCooldown("raiju.electric_shock");
         this.manager().showPopup(player, "No target in sight.", NamedTextColor.RED);
      } else {
         this.activated(player, "Electric Shock");
      }
   }

   public boolean supportsFourthAbility() {
      return true;
   }

   public void handleFourthAbility(Player player) {
      if (!this.manager().startRaijuElectricCharges(player, "raiju.electric_charges")) {
         this.cooldown(player, "raiju.electric_charges");
      } else {
         this.activated(player, "Electric Charges");
      }
   }

   public boolean supportsFifthAbility() {
      return true;
   }

   public void handleFifthAbility(Player player) {
      if (!this.startCooldown(player, "raiju.electro_dash", this.configSeconds("electro-dash.cooldown-seconds"), this.configSeconds("electro-dash.cooldown-reduction-per-level"), 120L)) {
         this.cooldown(player, "raiju.electro_dash");
      } else {
         this.manager().startRaijuElectroDash(player);
         this.activated(player, "Electro Dash");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Passive: Speed I always active", NamedTextColor.GRAY), Component.text("Primary: Lightning Strike", NamedTextColor.GRAY), Component.text("Secondary: Dash - damages whoever you dash through", NamedTextColor.GRAY), Component.text("Special: Electric Shock", NamedTextColor.GRAY), Component.text("Level 4: Electric Charges", NamedTextColor.GRAY), Component.text("Level 5: Electro Dash - a long speed boost that damages whoever you run through", NamedTextColor.GRAY));
   }
}
