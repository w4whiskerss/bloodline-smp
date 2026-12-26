import dev.whiskers.bloodlinehotkeys.common.*;
import java.nio.file.*;
import java.util.*;

public class Check {
   static int fails = 0;
   static String id(String version) { BridgeSelector.Bridge b = BridgeSelector.select(version); return b == null ? "none" : b.id; }
   static void check(boolean ok, String what) { System.out.println((ok ? "PASS " : "FAIL ") + what); if (!ok) fails++; }

   public static void main(String[] a) throws Exception {
      Path dir = Files.createTempDirectory("bl");
      Path cfg = dir.resolve("bloodline_hotkeys.properties");
      ClientSession s = new ClientSession();
      HudLayoutConfig layout = new HudLayoutConfig(cfg);
      layout.load();
      HudGeometry geo = new HudGeometry(layout);
      KeyLabels keys = i -> "KEY" + i;
      HudPainter painter = new HudPainter(s, layout, geo, keys);

      final List<String> texts = new ArrayList<String>();
      final int[] fills = {0};
      Gfx g = new Gfx() {
         public void fill(int x1, int y1, int x2, int y2, int c) { fills[0]++; }
         public void text(String v, int x, int y, int c) { texts.add(v); }
         public int textWidth(String v) { return v.length() * 6; }
         public boolean icon(String b, String i, int x, int y, int sz) { return "dash".equals(i); }
      };

      painter.render(g, 854, 480);
      check(texts.isEmpty(), "nothing drawn before the handshake");

      s.handlePayload("HOTKEYS_ACK");
      s.handlePayload("SYNC\u001fbloodline=hera\u001fbloodlineName=Hera\u001flevel=5\u001fmode=PUBLIC\u001fprimaryName=Updraft\u001fprimaryIcon=updraft\u001fsecondaryName=Flight\u001fsecondaryIcon=dash\u001fsecondaryUnlocked=true\u001fspecialName=Dash\u001fspecialUnlocked=true\u001ffourthName=Wind Control\u001ffifthName=locked\u001ftimerLabel=Flight\u001ftimerRemaining=8000\u001ftimerTotal=10000\u001fprimaryRemaining=3000\u001fprimaryTotal=6000");
      check("hera".equals(s.hud.bloodlineKey) && s.hud.level == 5, "sync parsed bloodline and level");
      check(s.visibleSlots().length == 4, "4 visible slots (fifth is locked)");
      texts.clear();
      painter.render(g, 854, 480);
      check(texts.contains("Hera Lv.5"), "status bar title is 'Hera Lv.5' (no mode tag)");
      boolean bracket=false; for (String t : texts) { if (t.contains("[") || t.contains("PUBLIC")) bracket=true; } check(!bracket, "no [mode] text anywhere");
      check(texts.contains("KEY0") && texts.contains("1") , "key labels and slot numbers drawn");
      check(texts.contains("Flight 8s") || texts.contains("Flight 7s"), "timer label drawn: " + texts);

      s.handlePayload("POPUP\u001fmessage=Rerolled to Aqua\u001fcolor=gold");
      texts.clear();
      painter.render(g, 854, 480);
      check(texts.contains("Rerolled to Aqua"), "popup drawn");
      check(Util.popupColor("gold") != -1 && Util.popupColor("nope") == -1, "popup colours (gold known, unknown = white)");
      check(((Util.popupColor("gold") >>> 24) & 0xFF) == 0xFF, "popup colours are opaque");

      HudEditorModel m = new HudEditorModel(s, layout, geo, painter, keys);
      m.setScreenSize(854, 480);
      SlotBounds[] b = geo.resolveSlotBounds(4, 854, 480);
      int cx = b[1].x() + 4, cy = b[1].y() + 4;
      check(m.mouseClicked(cx, cy, 0) && m.selectedSlot() == 1, "click selects slot 2");
      check(m.mouseDragged(cx + 40, cy - 30, 0), "drag moves it");
      check(m.mouseReleased(0), "release saves");
      String[] f = m.fieldValues();
      check(Integer.parseInt(f[0]) == b[1].x() + 40 && Integer.parseInt(f[1]) == b[1].y() - 30, "fields show new position " + Arrays.toString(f));
      HudLayoutConfig reloaded = new HudLayoutConfig(cfg);
      reloaded.load();
      SlotBounds nb = new HudGeometry(reloaded).resolveSlotBounds(4, 854, 480)[1];
      check(nb.x() == b[1].x() + 40 && nb.y() == b[1].y() - 30, "position survives save and reload");
      SlotBounds fs = new HudGeometry(reloaded).resolveSlotBounds(4, 1920, 1080)[1];
      check(fs.x() > nb.x(), "position scales with a bigger window");
      m.applyFields("100", "50", "40");
      SlotBounds ap = geo.resolveSlotBounds(4, 854, 480)[1];
      check(ap.x() == 100 && ap.y() == 50 && ap.size() == 40, "typed fields applied");
      m.resetPick();
      check(geo.resolveSlotBounds(4, 854, 480)[1].x() == b[1].x(), "reset puts the box back");
      m.mouseClicked(b[1].x() + 4, b[1].y() + 4, 0); m.mouseReleased(0);
      texts.clear(); m.render(g, "Bloodline Ability HUD");
      check(texts.contains("Bloodline Ability HUD") && texts.contains("Slot 2 (KEY1)"), "editor panel text: " + texts.size() + " items");

      ClientSettings cs = new ClientSettings(cfg);
      cs.load();
      cs.save();
      ClientSettings cs2 = new ClientSettings(cfg); cs2.load();
      check(cs2.fxEnabled, "settings persist");

      s.resetAll();
      check(s.takeConnectPayload() == null, "nothing to send without a secret");
      s.handlePayload("SECRET\u001fvalue=abc-123");
      check("CONNECT\u001fsecret=abc-123".equals(s.takeConnectPayload()) && s.takeConnectPayload() == null, "secret is answered once");
      check(!s.hotkeyHandshakeActive, "a secret alone does not enable hotkeys");
      s.handlePayload("SECRET\u001fvalue=stale");
      s.resetConnection();
      check(s.takeConnectPayload() == null, "reconnect drops the old secret");

      s.resetAll();
      check(!s.hotkeyHandshakeActive && s.hud.bloodlineName.equals("Bloodline") && s.shouldSendHello(), "reset clears state");

      final Set<String> known = new HashSet<String>(Arrays.asList("electric_spark", "crit", "end_rod", "splash", "bubble", "flame", "soul_fire_flame", "large_smoke", "smoke", "reverse_portal", "portal", "snowflake", "cloud", "ash", "enchant", "item_snowball", "happy_villager", "lava", "composter", "spore_blossom_air", "crimson_spore", "damage_indicator", "sculk_soul", "soul", "sonic_boom"));
      final List<double[]> spawned = new ArrayList<double[]>();
      final Set<String> badNames = new HashSet<String>();
      final Set<String> usedCustom = new HashSet<String>();
      final Set<String> noFallback = new HashSet<String>();
      ParticleSink sink = new ParticleSink() {
         public void spawn(String names, double x, double y, double z, double vx, double vy, double vz) {
            String[] parts = names.split("\\|");
            for (String n : parts) {
               if (n.startsWith("bloodlinesmp:")) { String sprite = n.substring(13); if (!CustomParticles.has(sprite) && !CustomParticles.isPending(sprite)) badNames.add(n); if (CustomParticles.has(sprite)) usedCustom.add(n); }
               else if (!known.contains(n)) badNames.add(n);
            }
            if (parts[parts.length - 1].contains(":")) noFallback.add(names);
            spawned.add(new double[]{x, y, z});
         }
      };
      ClientSettings fxs = new ClientSettings(dir.resolve("fx.properties"));
      FxEngine engine = new FxEngine(sink, fxs);
      check(engine.ids().size() >= 53, "at least 53 effects registered: " + engine.ids().size());
      List<String> badIds = new ArrayList<String>();
      for (String id : engine.ids()) { if (!id.matches("[a-z]+(_[a-z]+)+")) badIds.add(id); }
      check(badIds.isEmpty(), "effect ids are plain names the server can send (no namespace) " + badIds);
      String[] serverIds = {"raiju_lightning_strike","earthian_consume","verdant_bloom","sanguine_blood_lash","shrieker_shriek","voider_void_domain","hera_flight","universal_rift_dash","spartan_fireball","aqua_suffocation_curse"};
      List<String> missingIds = new ArrayList<String>();
      for (String id : serverIds) { if (!engine.has(id)) missingIds.add(id); }
      check(missingIds.isEmpty(), "ids the server really sends are all known to the client " + missingIds);
      int worst = 0;
      boolean allFinish = true, allEmit = true;
      for (String id : engine.ids()) {
         spawned.clear();
         engine.play(id, 10.0, 64.0, -5.0, 1.0, 0.0, 0.0, 1.0);
         int peak = spawned.size();
         int ticks = 0;
         while (engine.activeCount() > 0 && ticks < 400) {
            int before = spawned.size();
            engine.tick();
            peak = Math.max(peak, spawned.size() - before);
            ticks++;
         }
         if (engine.activeCount() > 0) { allFinish = false; System.out.println("  does not finish: " + id); engine.clear(); }
         if (spawned.isEmpty()) { allEmit = false; System.out.println("  emits nothing: " + id); }
         worst = Math.max(worst, peak);
      }
      check(allFinish, "every effect finishes on its own");
      check(noFallback.isEmpty(), "every particle list ends with a vanilla fallback " + noFallback);
      check(usedCustom.size() >= 54, "effects use the custom textures: " + usedCustom.size() + " of " + CustomParticles.NAMES.length + " sprites");
      check(allEmit, "every effect spawns particles");
      check(badNames.isEmpty(), "only real vanilla particle names are used " + badNames);
      check(worst < 400, "no effect spawns more than 400 particles in a tick (worst " + worst + ")");

      spawned.clear(); fxs.fxIntensity = 1.0F; engine.play("otzi_freeze", 0, 0, 0, 0, 0, 0, 1.0); int normal = spawned.size(); engine.clear();
      spawned.clear(); fxs.fxIntensity = 0.5F; engine.play("otzi_freeze", 0, 0, 0, 0, 0, 0, 1.0); int half = spawned.size(); engine.clear();
      spawned.clear(); fxs.fxIntensity = 2.0F; engine.play("otzi_freeze", 0, 0, 0, 0, 0, 0, 1.0); int dbl = spawned.size(); engine.clear();
      check(half < normal && normal < dbl, "intensity scales particle counts: " + half + " < " + normal + " < " + dbl);
      fxs.fxIntensity = 1.0F;

      check(!engine.play("nope", 0, 0, 0, 0, 0, 0, 1.0), "unknown effect id is ignored");
      fxs.fxEnabled = false; spawned.clear();
      check(!engine.play("raiju_dash", 0, 0, 0, 1, 0, 0, 1.0) && spawned.isEmpty(), "nothing plays while effects are switched off");
      fxs.fxEnabled = true;
      for (int i = 0; i < 100; i++) engine.play("hera_updraft", 0, 0, 0, 0, 0, 0, 1.0);
      check(engine.activeCount() <= 64, "at most 64 effects run at once (" + engine.activeCount() + ")");
      engine.clear();

      ClientSession fxSession = new ClientSession();
      fxSession.fxListener = engine;
      spawned.clear();
      fxSession.handlePayload("FX\u001fid=raiju_dash\u001fx=1\u001fy=2\u001fz=3\u001fdx=1\u001fdy=0\u001fdz=0\u001fscale=1");
      boolean atEnd = false;
      for (double[] p : spawned) { if (Math.abs(p[0] - 1.0) < 0.5 && Math.abs(p[1] - 3.0) < 0.5 && Math.abs(p[2] - 3.0) < 0.5) atEnd = true; }
      check(!spawned.isEmpty() && atEnd, "FX message plays the effect at the sent position");
      double minX = 99; for (double[] p : spawned) minX = Math.min(minX, p[0]);
      check(minX < -3.0, "the dash trail extends behind the player along -direction (min x " + minX + ")");
      spawned.clear();
      fxSession.handlePayload("FX\u001fx=1\u001fy=2");
      fxSession.handlePayload("FX\u001fid=nope");
      check(spawned.isEmpty(), "FX messages without a usable id are ignored");
      check("FX_CAPS\u001fenabled=true".equals(ClientSession.fxCapsPayload(true)), "FX_CAPS payload");

      fxs.fxEnabled = false; fxs.fxIntensity = 1.5F; fxs.save();
      ClientSettings back = new ClientSettings(dir.resolve("fx.properties")); back.load();
      check(!back.fxEnabled && back.fxIntensity == 1.5F, "effect settings persist");
      Properties raw = new Properties(); raw.setProperty("fx_intensity", "99"); raw.setProperty("fx_enabled", "true");
      java.io.OutputStream os = Files.newOutputStream(dir.resolve("fx2.properties")); raw.store(os, ""); os.close();
      ClientSettings clamped = new ClientSettings(dir.resolve("fx2.properties")); clamped.load();
      check(clamped.fxIntensity == 2.0F && clamped.fxEnabled, "out-of-range intensity is clamped");

      ClientSettings cs3 = new ClientSettings(dir.resolve("fx3.properties")); cs3.load();
      FxEngine e3 = new FxEngine(sink, cs3);
      FxControls ctl = new FxControls(cs3, e3);
      check(ctl.enabledLabel().equals("Custom effects: ON"), "toggle label on: " + ctl.enabledLabel());
      ctl.toggle();
      check(!cs3.fxEnabled && ctl.enabledLabel().startsWith("Custom effects: OFF"), "toggle switches off and saves");
      String[] seen = new String[6];
      for (int i = 0; i < 6; i++) { seen[i] = ctl.intensityLabel(); ctl.cycleIntensity(); }
      check(seen[0].equals("Effect intensity: 100%") && seen[1].equals("Effect intensity: 150%") && seen[2].equals("Effect intensity: 200%") && seen[3].equals("Effect intensity: 50%") && seen[4].equals("Effect intensity: 75%") && seen[5].equals("Effect intensity: 100%"), "intensity cycles 100,150,200,50,75,100");
      spawned.clear();
      check(ctl.previewId().isEmpty() && ctl.previewLabel().startsWith("Preview effects"), "before the first click the label doesn't name an effect");
      List<String> order = new ArrayList<String>(e3.ids());
      boolean labelsMatch = true, wrapped = false;
      for (int i = 0; i < order.size() + 1; i++) {
         spawned.clear();
         boolean ok = ctl.preview(0, 64, 0, 1, 0, 0);
         String expectedId = order.get(i % order.size());
         if (!ok || spawned.isEmpty() || !ctl.previewId().equals(expectedId) || !ctl.previewLabel().equals("Preview: " + expectedId)) labelsMatch = false;
         e3.clear();
         if (i == order.size()) wrapped = ctl.previewId().equals(order.get(0));
      }
      check(labelsMatch, "each click plays the effect named on the button afterwards (all " + order.size() + ")");
      check(wrapped, "after the last effect the preview wraps around to the first");
      check(!cs3.fxEnabled, "preview doesn't change the on/off setting");
      e3.clear();

      check(id("1.16.5").equals("v1_16_5"), "1.16.5 uses the 1.16 bridge");
      check(id("1.16").equals("v1_16_5"), "1.16 uses the 1.16 bridge");
      check(id("1.16.4+build.9").equals("v1_16_5"), "build suffix is ignored");
      check(id("1.21.11").equals("v1_21_11"), "1.21.11 uses its own bridge");
      check(id("26.2").equals("v26_2"), "26.2 uses the 26.2 bridge");
      check(id("26.2.1").equals("v26_2"), "26.2.1 uses the 26.2 bridge");
      check(id("26.2-snapshot-1").equals("v26_2"), "26.2 snapshots use the 26.2 bridge");
      check(id("1.17").equals("v1_18_2"), "1.17 uses the 1.17-1.18 bridge");
      check(id("1.17.1").equals("v1_18_2"), "1.17.1 uses the 1.17-1.18 bridge");
      check(id("1.18").equals("v1_18_2"), "1.18 uses the 1.17-1.18 bridge");
      check(id("1.18.2").equals("v1_18_2"), "1.18.2 uses the 1.17-1.18 bridge");
      check(id("1.19").equals("none") && id("1.19.0").equals("none"), "1.19.0 has no bridge (1.19.1 changed chat commands again)");
      check(id("1.19.1").equals("v1_19_2") && id("1.19.2").equals("v1_19_2"), "1.19.1 and 1.19.2 use the 1.19.2 bridge");
      check(id("1.19.3").equals("v1_19_4") && id("1.19.4").equals("v1_19_4"), "1.19.3 and 1.19.4 use the 1.19.4 bridge");
      check(id("1.20").equals("v1_20_1") && id("1.20.1").equals("v1_20_1") && id("1.20.4").equals("v1_20_1"), "1.20 to 1.20.4 use the 1.20 bridge");
      check(id("1.20.5").equals("v1_20_6") && id("1.20.6").equals("v1_20_6"), "1.20.5 and 1.20.6 use the CustomPayload bridge");
      check(id("1.21").equals("v1_21_1") && id("1.21.1").equals("v1_21_1"), "1.21 and 1.21.1 use the 1.21.1 bridge");
      check(id("1.21.2").equals("v1_21_5") && id("1.21.4").equals("v1_21_5") && id("1.21.5").equals("v1_21_5"), "1.21.2 to 1.21.5 use the 1.21.5 bridge");
      check(id("1.21.6").equals("v1_21_8") && id("1.21.8").equals("v1_21_8"), "1.21.6 to 1.21.8 use the 1.21.8 bridge");
      check(id("1.21.9").equals("v1_21_10") && id("1.21.10").equals("v1_21_10"), "1.21.9 and 1.21.10 use the 1.21.10 bridge (input events were reworked)");
      check(id("1.21.11").equals("v1_21_11"), "1.21.11 keeps its own bridge");
      check(id("1.16.5").equals("v1_16_5") && id("1.17").equals("v1_18_2"), "1.16 and 1.17 do not overlap");
      check(id("1.21.12").equals("none"), "1.21.12 has no bridge");
      check(id("26.3").equals("v26_3") && id("26.3.1").equals("v26_3"), "26.3 and 26.3.1 use the 26.3 bridge");
      check(id("26.4").equals("v26_4") && id("26.4.1").equals("v26_4"), "26.4 and 26.4.1 use the 26.4 bridge");
      check(id("26.5").equals("none") && id("27.0").equals("none"), "26.5 and later have no bridge yet");
      check(id("26.1").equals("none"), "26.1 has no bridge (26.2 was the first built)");
      check(id("24w14a").equals("none"), "old snapshot names are rejected, not guessed");
      check(id("").equals("none") && id(null).equals("none"), "empty and null versions are rejected");
      check(BridgeSelector.select("1.21.11").entryClass().equals("dev.whiskers.bloodlinehotkeys.v1_21_11.BloodlineHotkeysClient"), "entry class name follows the package convention");
      check(BridgeSelector.supportedVersions().equals("1.16.x, 1.17-1.18.x, 1.19.1-1.19.2, 1.19.3-1.19.4, 1.20-1.20.4, 1.20.5-1.20.6, 1.21-1.21.1, 1.21.2-1.21.5, 1.21.6-1.21.8, 1.21.9-1.21.10, 1.21.11, 26.2.x, 26.3.x, 26.4.x"), "supported list for messages: " + BridgeSelector.supportedVersions());
      System.out.println(fails == 0 ? "ALL PASSED" : fails + " FAILED");
      System.exit(fails == 0 ? 0 : 1);
   }
}
