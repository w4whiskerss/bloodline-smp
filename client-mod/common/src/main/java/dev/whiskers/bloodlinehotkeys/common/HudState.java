package dev.whiskers.bloodlinehotkeys.common;

public final class HudState {
   public String bloodlineKey = "";
   public String bloodlineName = "Bloodline";
   public int level = 1;
   public String mode = "SCRIPTED";
   public boolean worldDisabled;
   public boolean zeroCooldown;
   public boolean omniHeld;
   public String primaryName = "Primary";
   public String secondaryName = "Secondary";
   public String specialName = "Special";
   public String fourthName = "Fourth";
   public String fifthName = "Fifth";
   public String primaryIcon = "";
   public String secondaryIcon = "";
   public String specialIcon = "";
   public String fourthIcon = "";
   public String fifthIcon = "";
   public long primaryRemaining;
   public long secondaryRemaining;
   public long specialRemaining;
   public long fourthRemaining;
   public long fifthRemaining;
   public long primaryTotal;
   public long secondaryTotal;
   public long specialTotal;
   public long fourthTotal;
   public long fifthTotal;
   public int secondaryCharges;
   public String timerLabel = "";
   public long timerRemaining;
   public long timerTotal;
   public boolean primaryUnlocked = true;
   public boolean secondaryUnlocked;
   public boolean specialUnlocked;
   public boolean fourthUnlocked;
   public boolean fifthUnlocked;
   public String popupMessage = "";
   public String popupColor = "white";
   public long popupUntil;
   public long lastSyncAt;

   public void reset() {
      this.bloodlineKey = "";
      this.bloodlineName = "Bloodline";
      this.level = 1;
      this.mode = "SCRIPTED";
      this.worldDisabled = false;
      this.zeroCooldown = false;
      this.omniHeld = false;
      this.primaryName = "Primary";
      this.secondaryName = "Secondary";
      this.specialName = "Special";
      this.fourthName = "Fourth";
      this.fifthName = "Fifth";
      this.primaryIcon = "";
      this.secondaryIcon = "";
      this.specialIcon = "";
      this.fourthIcon = "";
      this.fifthIcon = "";
      this.primaryRemaining = 0L;
      this.secondaryRemaining = 0L;
      this.specialRemaining = 0L;
      this.fourthRemaining = 0L;
      this.fifthRemaining = 0L;
      this.primaryTotal = 0L;
      this.secondaryTotal = 0L;
      this.specialTotal = 0L;
      this.fourthTotal = 0L;
      this.fifthTotal = 0L;
      this.secondaryCharges = 0;
      this.timerLabel = "";
      this.timerRemaining = 0L;
      this.timerTotal = 0L;
      this.primaryUnlocked = true;
      this.secondaryUnlocked = false;
      this.specialUnlocked = false;
      this.fourthUnlocked = false;
      this.fifthUnlocked = false;
      this.popupMessage = "";
      this.popupColor = "white";
      this.popupUntil = 0L;
      this.lastSyncAt = 0L;
   }

   public String secondaryNameForHud() {
      return "Void Send".equals(this.secondaryName) && this.secondaryCharges > 0 ? this.secondaryName + " x" + this.secondaryCharges : this.secondaryName;
   }
}
