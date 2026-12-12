import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/** Checks MergeUniversal on made-up jars (no Minecraft needed). Run with: gradle checkMerge */
public class MergeCheck {
   static int fails = 0;
   static final String P = "dev/whiskers/bloodlinehotkeys/";

   static void check(boolean ok, String what) { System.out.println((ok ? "PASS " : "FAIL ") + what); if (!ok) fails++; }

   static byte[] cls(int major) { // a class file header is all the merger looks at
      return new byte[]{(byte)0xCA, (byte)0xFE, (byte)0xBA, (byte)0xBE, 0, 0, (byte)(major >> 8), (byte)major, 0, 0, 0, 0};
   }

   static void jar(Path path, String bridge, int bridgeMajor, int sharedMajor, String asset, boolean withShared, String extraName) throws IOException {
      try (ZipOutputStream z = new ZipOutputStream(Files.newOutputStream(path))) {
         put(z, "fabric.mod.json", "{}".getBytes(StandardCharsets.UTF_8));
         put(z, "assets/bloodlinesmp/particles/a.json", asset.getBytes(StandardCharsets.UTF_8));
         put(z, P + "common/Util.class", cls(sharedMajor));
         if (withShared) {
            for (String n : new String[]{"BloodlineHotkeysEntry", "BloodlineModMenuEntry", "BridgeLoader"}) put(z, P + n + ".class", cls(sharedMajor));
         }
         put(z, P + bridge + "/BloodlineHotkeysClient.class", cls(bridgeMajor));
         put(z, P + bridge + "/McGfx.class", cls(bridgeMajor));
         if (extraName != null) put(z, extraName, cls(52));
      }
   }

   static void put(ZipOutputStream z, String name, byte[] data) throws IOException { z.putNextEntry(new ZipEntry(name)); z.write(data); z.closeEntry(); }

   static MergeUniversal.Input in(String id, Path p) { return new MergeUniversal.Input(id, p); }

   static boolean anyProblem(MergeUniversal.Result r, String text) { for (String p : r.problems) if (p.contains(text)) return true; return false; }

   public static void main(String[] args) throws Exception {
      Path d = Files.createTempDirectory("merge");
      Path meta = Paths.get(args.length > 0 ? args[0] : "universal/fabric.mod.json");
      Path a = d.resolve("a.jar"), b = d.resolve("b.jar"), c = d.resolve("c.jar"), out = d.resolve("out.jar");
      jar(a, "v1_16_5", 52, 52, "png", true, null);
      jar(b, "v1_21_11", 65, 65, "png", true, null);
      jar(c, "v26_2", 69, 69, "png", true, null);

      MergeUniversal.Result r = MergeUniversal.merge(Arrays.asList(in("v1_16_5", a), in("v1_21_11", b), in("v26_2", c)), "9.9.9", meta, out);
      check(r.problems.isEmpty(), "three versions merge: " + r.problems);
      if (r.problems.isEmpty()) {
         try (ZipFile z = new ZipFile(out.toFile())) {
            boolean all = true;
            for (String v : new String[]{"v1_16_5", "v1_21_11", "v26_2"}) all &= z.getEntry(P + v + "/BloodlineHotkeysClient.class") != null;
            check(all, "all three bridges are in the jar");
            byte[] shared = z.getInputStream(z.getEntry(P + "common/Util.class")).readAllBytes();
            check(shared[7] == 52, "shared classes come from the Java 8 build");
            check(r.bridgeMajors.toString().equals("{v1_16_5=52, v1_21_11=65, v26_2=69}"), "bridges keep their own Java versions: " + r.bridgeMajors);
            String m = new String(z.getInputStream(z.getEntry("fabric.mod.json")).readAllBytes(), StandardCharsets.UTF_8);
            check(m.contains("\"version\": \"9.9.9\"") && m.contains("dev.whiskers.bloodlinehotkeys.BloodlineHotkeysEntry"), "fabric.mod.json: version filled in, shared entrypoints");
            check(m.contains("\"1.16.x\", \"1.21.11\", \"~26.2\""), "fabric.mod.json lists every supported Minecraft version");
            int assets = 0;
            for (java.util.Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements();) if (e.nextElement().getName().endsWith("a.json")) assets++;
            check(assets == 1, "assets are included once");
         }
      }
      // same input gives the same jar
      Path out2 = d.resolve("out2.jar");
      MergeUniversal.merge(Arrays.asList(in("v1_16_5", a), in("v1_21_11", b), in("v26_2", c)), "9.9.9", meta, out2);
      check(Arrays.equals(Files.readAllBytes(out), Files.readAllBytes(out2)), "merging twice gives byte-identical jars");

      // a directory input finds the mod jar and ignores -sources / -dev
      Path dir = Files.createDirectory(d.resolve("libs"));
      jar(dir.resolve("bloodline-hotkeys-1.0.jar"), "v1_16_5", 52, 52, "png", true, null);
      Files.write(dir.resolve("bloodline-hotkeys-1.0-sources.jar"), new byte[0]);
      Files.write(dir.resolve("bloodline-hotkeys-1.0-dev.jar"), new byte[0]);
      check(MergeUniversal.resolve(dir).getFileName().toString().equals("bloodline-hotkeys-1.0.jar"), "a build/libs folder resolves to the mod jar only");

      Path bad = d.resolve("bad.jar"); jar(bad, "v1_16_5", 52, 65, "png", true, null);
      r = MergeUniversal.merge(Arrays.asList(in("v1_16_5", bad), in("v1_21_11", b)), "1", meta, d.resolve("o3.jar"));
      check(!r.problems.isEmpty() && anyProblem(r, "Java class version 65") && !Files.exists(d.resolve("o3.jar")), "shared code compiled above Java 8 is rejected and nothing is written");

      Path drift = d.resolve("drift.jar"); jar(drift, "v1_21_11", 65, 65, "different", true, null);
      r = MergeUniversal.merge(Arrays.asList(in("v1_16_5", a), in("v1_21_11", drift)), "1", meta, d.resolve("o4.jar"));
      check(anyProblem(r, "differs"), "assets that differ between versions are caught");

      Path noload = d.resolve("noload.jar"); jar(noload, "v1_16_5", 52, 52, "png", false, null);
      r = MergeUniversal.merge(Arrays.asList(in("v1_16_5", noload), in("v1_21_11", b)), "1", meta, d.resolve("o5.jar"));
      check(anyProblem(r, "loader"), "a base jar without the shared entrypoints is caught");

      Path stub = d.resolve("stub.jar"); jar(stub, "v1_16_5", 52, 52, "png", true, "com/terraformersmc/modmenu/api/ModMenuApi.class");
      r = MergeUniversal.merge(Arrays.asList(in("v1_16_5", stub), in("v1_21_11", b)), "1", meta, d.resolve("o6.jar"));
      check(anyProblem(r, "stub"), "leaked Mod Menu stubs are caught");

      Path wrong = d.resolve("wrong.jar"); jar(wrong, "v1_16_5", 52, 52, "png", true, null); // claims v1_21_11 but has the v1_16_5 package
      r = MergeUniversal.merge(Arrays.asList(in("v1_16_5", a), in("v1_21_11", wrong)), "1", meta, d.resolve("o7.jar"));
      check(anyProblem(r, "no classes in"), "a jar without its own bridge package is caught");

      System.out.println(fails == 0 ? "ALL PASSED" : fails + " FAILED");
      if (fails > 0) System.exit(1);
   }
}
