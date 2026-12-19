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

public class VoiderBloodline extends AbstractBloodline {
   private static final String VOID_BLINK_KEY = "voider.void_blink";
   private static final String DARKENED_KEY = "voider.darkened";
   private static final String VOID_CONTROL_KEY = "voider.void_control";
   private static final String ENDERMAN_GUARD_KEY = "voider.enderman_guard";
   private static final String VOID_COLLAPSE_KEY = "voider.void_collapse";

   public VoiderBloodline(BloodlinePlugin plugin, BloodlineType type) {
      super(plugin, type);
   }

   public void applyPassive(Player player) {
      if (this.type() == BloodlineType.UNIVERSAL) {
         this.manager().applyVoiderDailyPassive(player);
      }

      if (this.manager().shouldGrantVoiderInvisibility(player, this.type())) {
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("INVISIBILITY"), 120, 0, true, false, true));
      } else {
         PassiveEffects.remove(player, ServerCompat.effect("INVISIBILITY"));
      }

      if (this.level(player) >= 4) {
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("NIGHT_VISION"), 240, 0, true, false, true));
      } else {
         PassiveEffects.remove(player, ServerCompat.effect("NIGHT_VISION"));
      }

   }

   public void removePassive(Player player) {
      if (this.type() == BloodlineType.UNIVERSAL) {
         this.manager().removeVoiderDailyPassive(player);
      }

      PassiveEffects.remove(player, ServerCompat.effect("INVISIBILITY"));
      PassiveEffects.remove(player, ServerCompat.effect("NIGHT_VISION"));
   }

   public void handlePrimaryAbility(Player player) {
      if (!this.startCooldown(player, "voider.void_blink", this.configSeconds("void-blink.cooldown-seconds"), this.configSeconds("void-blink.cooldown-reduction-per-level"), 12L)) {
         this.cooldown(player, "voider.void_blink");
      } else if (!this.manager().startVoidBlink(player, this.type() == BloodlineType.UNIVERSAL)) {
         this.profile(player).clearCooldown("voider.void_blink");
         this.manager().showPopup(player, "No room to blink there - find a clearer spot.", NamedTextColor.RED);
      } else {
         this.manager().fx().playVanillaOnly(player.getLocation(), () -> ServerCompat.spawnParticle(player.getWorld(), "PORTAL", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 42, 0.45, 0.6, 0.45, 0.05));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.2F);
         this.activated(player, "Ability Activated");
      }
   }

   public void handleSecondaryAbility(Player player) {
      if (!this.startCooldown(player, "voider.void_control", this.configSeconds("void-control.cooldown-seconds"), this.configSeconds("void-control.cooldown-reduction-per-level"), 45L)) {
         this.cooldown(player, "voider.void_control");
      } else if (!this.manager().startVoidControl(player, this.type() == BloodlineType.UNIVERSAL)) {
         this.profile(player).clearCooldown("voider.void_control");
         this.manager().showPopup(player, "No target in sight.", NamedTextColor.RED);
      } else {
         this.manager().fx().playVanillaOnly(player.getLocation(), () -> ServerCompat.spawnParticle(player.getWorld(), "PORTAL", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 50, (double)0.5F, 0.8, (double)0.5F, 0.05));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
         this.activated(player, "Void Control: target blinded and rooted");
      }
   }

   public boolean supportsSpecialAbility() {
      return true;
   }

   public void handleSpecialAbility(Player player) {
      if (!this.startCooldown(player, "voider.darkened", this.configSeconds("darkened.cooldown-seconds"), this.configSeconds("darkened.cooldown-reduction-per-level"), 60L)) {
         this.cooldown(player, "voider.darkened");
      } else {
         this.manager().startDarkened(player, this.type() == BloodlineType.UNIVERSAL);
         this.manager().fx().play("voider_darkened", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "REVERSE_PORTAL", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 60, 0.4, 0.8, 0.4, 0.05));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WARDEN_NEARBY_CLOSE, SoundCategory.PLAYERS, 1.0F, 0.7F);
         this.activated(player, "Ability Activated");
      }
   }

   public boolean supportsFourthAbility() {
      return true;
   }

   public void handleFourthAbility(Player player) {
      if (this.level(player) < 4) {
         this.manager().showPopup(player, "Enderman Guard unlocks at level 4.", NamedTextColor.RED);
      } else if (!this.startCooldown(player, "voider.enderman_guard", 210L, 8L, 75L)) {
         this.cooldown(player, "voider.enderman_guard");
      } else {
         this.manager().startEndermanGuard(player);
         this.activated(player, "Enderman Guard: allied Endermen summoned");
      }
   }

   public boolean supportsFifthAbility() {
      return true;
   }

   public void handleFifthAbility(Player player) {
      if (this.level(player) < 5) {
         this.manager().showPopup(player, "Fifth Voider ability unlocks at level 5.", NamedTextColor.RED);
      } else if (!this.startCooldown(player, "voider.void_collapse", 300L, 12L, 90L)) {
         this.cooldown(player, "voider.void_collapse");
      } else {
         this.manager().startVoiderFinalAbility(player);
         this.activated(player, this.plugin.getGameplaySettings().isPublicMode() ? "Void Collapse" : "Void Domain");
      }
   }

   public List<Component> describePassives(Player player) {
      return List.of(Component.text("Level 4+: Night Vision", NamedTextColor.GRAY), Component.text("Invisibility only applies in the End", NamedTextColor.GRAY), Component.text("Higher levels strengthen blink values", NamedTextColor.GRAY), Component.text("Primary: Void Blink - teleport to where you look", NamedTextColor.GRAY), Component.text("Secondary: Void Control - blind and root the player or mob you look at", NamedTextColor.GRAY), Component.text("Special: Darkened", NamedTextColor.GRAY), Component.text("Level 4: Enderman Guard - summons allied Endermen that attack nearby enemies", NamedTextColor.GRAY), Component.text("Level 5: Void Collapse / Void Domain", NamedTextColor.GRAY));
   }
}
