package dev.whiskers.bloodline.model;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerProfile {
   public static final int MAX_LEVEL = 5;
   private final UUID uuid;
   private final EnumMap<BloodlineType, Integer> levels = new EnumMap(BloodlineType.class);
   private final Map<String, Long> cooldowns = new HashMap();
   private BloodlineType activeBloodline;
   private long spartanFlamingHandsUntil;
   private UUID cursedBySpartan;
   private long cursedUntil;
   private int voidSendCharges = 2;
   private long voidSendLastRechargeAt;
   private String voidDailyEffect;
   private long voidDailyEffectAssignedAt;
   private boolean freshAssignmentPending;
   private boolean omniBladeSpectatorLocked;

   public PlayerProfile(UUID uuid, BloodlineType activeBloodline) {
      this.uuid = uuid;
      this.activeBloodline = activeBloodline;
   }

   public UUID uuid() {
      return this.uuid;
   }

   public BloodlineType activeBloodline() {
      return this.activeBloodline;
   }

   public void setActiveBloodline(BloodlineType activeBloodline) {
      this.activeBloodline = activeBloodline;
   }

   public int level(BloodlineType type) {
      return (Integer)this.levels.getOrDefault(type, 0);
   }

   public Map<BloodlineType, Integer> levels() {
      return this.levels;
   }

   public void setLevel(BloodlineType type, int level) {
      if (level <= 0) {
         this.levels.remove(type);
      } else {
         this.levels.put(type, Math.min(5, level));
      }
   }

   public void setSingleBloodline(BloodlineType type, int level) {
      this.levels.clear();
      this.setLevel(type, level);
      this.activeBloodline = type;
   }

   public boolean owns(BloodlineType type) {
      return this.level(type) > 0;
   }

   public int activeLevel() {
      return this.level(this.activeBloodline);
   }

   public Map<String, Long> cooldowns() {
      return this.cooldowns;
   }

   public long getCooldown(String key) {
      return (Long)this.cooldowns.getOrDefault(key, 0L);
   }

   public void setCooldown(String key, long value) {
      this.cooldowns.put(key, value);
   }

   public void clearCooldown(String key) {
      this.cooldowns.remove(key);
   }

   public long spartanFlamingHandsUntil() {
      return this.spartanFlamingHandsUntil;
   }

   public void setSpartanFlamingHandsUntil(long spartanFlamingHandsUntil) {
      this.spartanFlamingHandsUntil = spartanFlamingHandsUntil;
   }

   public UUID cursedBySpartan() {
      return this.cursedBySpartan;
   }

   public void setCursedBySpartan(UUID cursedBySpartan) {
      this.cursedBySpartan = cursedBySpartan;
   }

   public long cursedUntil() {
      return this.cursedUntil;
   }

   public void setCursedUntil(long cursedUntil) {
      this.cursedUntil = cursedUntil;
   }

   public int voidSendCharges() {
      return this.voidSendCharges;
   }

   public void setVoidSendCharges(int voidSendCharges) {
      this.voidSendCharges = Math.max(0, Math.min(2, voidSendCharges));
   }

   public long voidSendLastRechargeAt() {
      return this.voidSendLastRechargeAt;
   }

   public void setVoidSendLastRechargeAt(long voidSendLastRechargeAt) {
      this.voidSendLastRechargeAt = voidSendLastRechargeAt;
   }

   public String voidDailyEffect() {
      return this.voidDailyEffect;
   }

   public void setVoidDailyEffect(String voidDailyEffect) {
      this.voidDailyEffect = voidDailyEffect;
   }

   public long voidDailyEffectAssignedAt() {
      return this.voidDailyEffectAssignedAt;
   }

   public void setVoidDailyEffectAssignedAt(long voidDailyEffectAssignedAt) {
      this.voidDailyEffectAssignedAt = voidDailyEffectAssignedAt;
   }

   public boolean freshAssignmentPending() {
      return this.freshAssignmentPending;
   }

   public void setFreshAssignmentPending(boolean freshAssignmentPending) {
      this.freshAssignmentPending = freshAssignmentPending;
   }

   public boolean omniBladeSpectatorLocked() {
      return this.omniBladeSpectatorLocked;
   }

   public void setOmniBladeSpectatorLocked(boolean omniBladeSpectatorLocked) {
      this.omniBladeSpectatorLocked = omniBladeSpectatorLocked;
   }

   public boolean hasAllBaseBloodlinesAtMax() {
      return this.level(BloodlineType.AQUA) >= 5 && this.level(BloodlineType.SPARTAN) >= 5 && this.level(BloodlineType.EARTHIAN) >= 5 && this.level(BloodlineType.VOIDER) >= 5;
   }

   /** Death penalty: lose the given number of levels, down to a minimum of level 1. */
   public void decreaseActiveBloodlineLevel(int levels) {
      int next = Math.max(1, this.activeLevel() - Math.max(0, levels));
      this.setSingleBloodline(this.activeBloodline, next);
      this.cooldowns.clear();
   }

   public void resetActiveBloodlineLevel() {
      this.setSingleBloodline(this.activeBloodline, 1);
      this.cooldowns.clear();
   }
}
