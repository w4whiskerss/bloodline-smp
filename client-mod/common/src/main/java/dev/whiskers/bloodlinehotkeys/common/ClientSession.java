package dev.whiskers.bloodlinehotkeys.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Connection state and the HUD data received from the server. Contains the protocol handling. */
public final class ClientSession {
   public static final String HANDSHAKE_COMMAND = "bloodlinehandshake";
   public final HudState hud = new HudState();
   /** Receives effect events sent by the server ("FX" messages). */
   public FxListener fxListener;
   public boolean serverDetected;
   public boolean hotkeyHandshakeActive;
   public boolean handshakeCommandSent;
   public long lastHelloAt;

   /** Called when joining a server: forget the previous connection's handshake state. */
   public void resetConnection() {
      this.serverDetected = false;
      this.hotkeyHandshakeActive = false;
      this.handshakeCommandSent = false;
      this.lastHelloAt = 0L;
   }

   /** Called when leaving a server or world: also clears everything shown on the HUD. */
   public void resetAll() {
      this.resetConnection();
      this.hud.reset();
   }

   public boolean shouldSendHello() {
      return this.lastHelloAt == 0L || System.currentTimeMillis() - this.lastHelloAt >= 1000L;
   }

   /** Tells the server whether this client draws its own ability effects (so it can skip the vanilla particles). */
   public static String fxCapsPayload(boolean enabled) {
      return "FX_CAPS\u001fenabled=" + enabled;
   }

   public static String abilityPayload(String ability) {
      return "ABILITY\u001f" + ability;
   }

   /** Handles a message received on the bloodline channel. */
   public void handlePayload(String payload) {
      if (payload != null && !Util.blank(payload)) {
         this.serverDetected = true;
         String[] sections = payload.split("\u001f");
         if (sections.length != 0) {
            String opcode = sections[0];
            if (opcode.equals("HELLO_ACK")) {
               this.hud.lastSyncAt = System.currentTimeMillis();
            } else if (opcode.equals("HOTKEYS_ACK")) {
               this.hotkeyHandshakeActive = true;
               this.hud.lastSyncAt = System.currentTimeMillis();
            } else if (opcode.equals("POPUP")) {
               Map<String, String> data = parseData(sections);
               this.hud.popupMessage = data.containsKey("message") ? data.get("message") : "";
               this.hud.popupColor = data.containsKey("color") ? data.get("color") : "white";
               this.hud.popupUntil = System.currentTimeMillis() + 2400L;
            } else if (opcode.equals("FX")) {
               if (this.fxListener != null) {
                  Map<String, String> data = parseData(sections);
                  String id = data.get("id");
                  if (id != null) {
                     this.fxListener.onFx(id, Util.parseDouble(data.get("x"), 0.0), Util.parseDouble(data.get("y"), 0.0), Util.parseDouble(data.get("z"), 0.0), Util.parseDouble(data.get("dx"), 0.0), Util.parseDouble(data.get("dy"), 0.0), Util.parseDouble(data.get("dz"), 0.0), Util.parseDouble(data.get("scale"), 1.0));
                  }
               }
            } else if (opcode.equals("SYNC")) {
               this.hotkeyHandshakeActive = true;
               this.applySync(parseData(sections));
            }
         }
      }
   }

   public static Map<String, String> parseData(String[] sections) {
      Map<String, String> data = new HashMap<String, String>();

      for (int index = 1; index < sections.length; ++index) {
         int equals = sections[index].indexOf(61);
         if (equals > 0) {
            data.put(sections[index].substring(0, equals), sections[index].substring(equals + 1));
         }
      }

      return data;
   }

   public void applySync(Map<String, String> data) {
      HudState state = this.hud;
      state.bloodlineKey = (data.getOrDefault("bloodline", "")).toLowerCase();
      state.bloodlineName = data.getOrDefault("bloodlineName", "Bloodline");
      state.level = Util.parseInt(data.get("level"), 1);
      state.mode = data.getOrDefault("mode", "SCRIPTED");
      state.worldDisabled = Boolean.parseBoolean(data.getOrDefault("worldDisabled", "false"));
      state.zeroCooldown = Boolean.parseBoolean(data.getOrDefault("zeroCooldown", "false"));
      state.omniHeld = Boolean.parseBoolean(data.getOrDefault("omniHeld", "false"));
      state.primaryName = data.getOrDefault("primaryName", "Primary");
      state.secondaryName = data.getOrDefault("secondaryName", "Secondary");
      state.specialName = data.getOrDefault("specialName", "Special");
      state.fourthName = data.getOrDefault("fourthName", "Fourth");
      state.fifthName = data.getOrDefault("fifthName", "Fifth");
      state.primaryIcon = data.getOrDefault("primaryIcon", "");
      state.secondaryIcon = data.getOrDefault("secondaryIcon", "");
      state.specialIcon = data.getOrDefault("specialIcon", "");
      state.fourthIcon = data.getOrDefault("fourthIcon", "");
      state.fifthIcon = data.getOrDefault("fifthIcon", "");
      state.primaryRemaining = Util.parseLong(data.get("primaryRemaining"), 0L);
      state.secondaryRemaining = Util.parseLong(data.get("secondaryRemaining"), 0L);
      state.specialRemaining = Util.parseLong(data.get("specialRemaining"), 0L);
      state.fourthRemaining = Util.parseLong(data.get("fourthRemaining"), 0L);
      state.fifthRemaining = Util.parseLong(data.get("fifthRemaining"), 0L);
      state.primaryTotal = Util.parseLong(data.get("primaryTotal"), 0L);
      state.secondaryTotal = Util.parseLong(data.get("secondaryTotal"), 0L);
      state.specialTotal = Util.parseLong(data.get("specialTotal"), 0L);
      state.fourthTotal = Util.parseLong(data.get("fourthTotal"), 0L);
      state.fifthTotal = Util.parseLong(data.get("fifthTotal"), 0L);
      state.secondaryCharges = Util.parseInt(data.get("secondaryCharges"), 0);
      state.timerLabel = data.getOrDefault("timerLabel", "");
      state.timerRemaining = Util.parseLong(data.get("timerRemaining"), 0L);
      state.timerTotal = Util.parseLong(data.get("timerTotal"), 0L);
      state.primaryUnlocked = Boolean.parseBoolean(data.getOrDefault("primaryUnlocked", "true"));
      state.secondaryUnlocked = Boolean.parseBoolean(data.getOrDefault("secondaryUnlocked", "false"));
      state.specialUnlocked = Boolean.parseBoolean(data.getOrDefault("specialUnlocked", "false"));
      state.fourthUnlocked = Boolean.parseBoolean(data.getOrDefault("fourthUnlocked", "false"));
      state.fifthUnlocked = Boolean.parseBoolean(data.getOrDefault("fifthUnlocked", "false"));
      state.lastSyncAt = System.currentTimeMillis();
   }

   public long remainingNow(long syncedRemaining) {
      long elapsed = System.currentTimeMillis() - this.hud.lastSyncAt;
      return Math.max(0L, syncedRemaining - elapsed);
   }

   public boolean hasVisibleAbility(String name) {
      if (name != null && !Util.blank(name)) {
         return !"locked".equalsIgnoreCase(name.trim());
      } else {
         return false;
      }
   }

   /** The ability slots currently shown on the HUD (fourth and fifth only when the bloodline has them). */
   public SlotView[] visibleSlots() {
      HudState state = this.hud;
      List<SlotView> slots = new ArrayList<SlotView>();
      slots.add(new SlotView(state.primaryName, state.primaryIcon, this.remainingNow(state.primaryRemaining), state.primaryTotal, state.primaryUnlocked));
      slots.add(new SlotView(state.secondaryNameForHud(), state.secondaryIcon, this.remainingNow(state.secondaryRemaining), state.secondaryTotal, state.secondaryUnlocked));
      slots.add(new SlotView(state.specialName, state.specialIcon, this.remainingNow(state.specialRemaining), state.specialTotal, state.specialUnlocked));
      if (state.omniHeld || this.hasVisibleAbility(state.fourthName)) {
         slots.add(new SlotView(state.fourthName, state.fourthIcon, this.remainingNow(state.fourthRemaining), state.fourthTotal, state.fourthUnlocked));
      }

      if (state.omniHeld || this.hasVisibleAbility(state.fifthName)) {
         slots.add(new SlotView(state.fifthName, state.fifthIcon, this.remainingNow(state.fifthRemaining), state.fifthTotal, state.fifthUnlocked));
      }

      return slots.toArray(new SlotView[0]);
   }
}
