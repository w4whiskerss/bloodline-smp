import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Merges the per-version jars into one jar that runs on every supported Minecraft version. Gradle runs this (task
 * "universalJar" in the root build.gradle).
 *
 * <p>The shared code (common + the entrypoints in loader) is taken once, from the first jar, which must be the one with
 * the OLDEST Java target (the 1.16.5 build, Java 8 bytecode, so it loads everywhere). From every other jar only that
 * version's own package (dev/whiskers/bloodlinehotkeys/&lt;id&gt;/) is copied in. At runtime the entrypoint reads the
 * Minecraft version and loads just one of those packages; the others are never touched, so they can't fail.
 *
 * <p>Usage: MergeUniversal --version 2.9.6 --meta universal/fabric.mod.json --out OUT.jar ID=JAR_OR_DIR [ID=JAR_OR_DIR ...]
 * The first ID=... is the base. A directory means "the mod jar in there" (not -sources, not -dev).
 */
public final class MergeUniversal {
   static final String PKG = "dev/whiskers/bloodlinehotkeys/";
   static final int SHARED_MAX_MAJOR = 52; // Java 8

   /** Outcome of a merge: problems is empty when the jar was written. */
   public static final class Result {
      public final List<String> problems = new ArrayList<String>();
      public final Map<String, Integer> bridgeMajors = new LinkedHashMap<String, Integer>();
      public int sharedMajor;
      public int entries;
   }

   public static final class Input {
      final String id;
      final Path path;

      public Input(String id, Path path) {
         this.id = id;
         this.path = path;
      }
   }

   public static void main(String[] args) throws IOException {
      String version = null;
      Path meta = Paths.get("universal/fabric.mod.json");
      Path out = null;
      List<Input> inputs = new ArrayList<Input>();
      for(int i = 0; i < args.length; ++i) {
         if (args[i].equals("--version")) {
            version = args[++i];
         } else if (args[i].equals("--meta")) {
            meta = Paths.get(args[++i]);
         } else if (args[i].equals("--out")) {
            out = Paths.get(args[++i]);
         } else {
            int eq = args[i].indexOf('=');
            if (eq < 1) {
               throw new IllegalArgumentException("Expected ID=PATH but got " + args[i]);
            }

            inputs.add(new Input(args[i].substring(0, eq), resolve(Paths.get(args[i].substring(eq + 1)))));
         }
      }

      if (version == null || out == null || inputs.isEmpty()) {
         throw new IllegalArgumentException("Usage: --version V --out OUT.jar [--meta fabric.mod.json] ID=JAR_OR_DIR ...");
      }

      Result result = merge(inputs, version, meta, out);
      if (!result.problems.isEmpty()) {
         System.err.println("MERGE FAILED:");
         for(String problem : result.problems) {
            System.err.println("  - " + problem);
         }

         System.exit(1);
      }

      System.out.println("Wrote " + out + " (" + result.entries + " entries)");
      System.out.println("Shared code is Java class version " + result.sharedMajor + "; bridge class versions: " + result.bridgeMajors);
   }

   /** A directory means the mod jar inside it; a file is used as is. */
   static Path resolve(Path path) throws IOException {
      if (!Files.isDirectory(path)) {
         return path;
      }

      List<Path> found = new ArrayList<Path>();
      try (java.util.stream.Stream<Path> files = Files.list(path)) {
         for(Path file : (Iterable<Path>)files::iterator) {
            String name = file.getFileName().toString();
            if (name.startsWith("bloodline-hotkeys-") && name.endsWith(".jar") && !name.endsWith("-sources.jar") && !name.endsWith("-dev.jar")) {
               found.add(file);
            }
         }
      }

      if (found.size() != 1) {
         throw new IOException("Expected exactly one mod jar in " + path + " but found " + found);
      }

      return found.get(0);
   }

   static int major(byte[] data) {
      if (data.length < 8 || (data[0] & 0xFF) != 0xCA || (data[1] & 0xFF) != 0xFE || (data[2] & 0xFF) != 0xBA || (data[3] & 0xFF) != 0xBE) {
         throw new IllegalArgumentException("not a class file");
      }

      return ((data[6] & 0xFF) << 8) | (data[7] & 0xFF);
   }

   private static byte[] read(ZipFile zip, ZipEntry entry) throws IOException {
      try (InputStream in = zip.getInputStream(entry)) {
         ByteArrayOutputStream buffer = new ByteArrayOutputStream();
         byte[] chunk = new byte[8192];
         int n;
         while((n = in.read(chunk)) > 0) {
            buffer.write(chunk, 0, n);
         }

         return buffer.toByteArray();
      }
   }

   private static boolean skipped(String name) {
      return name.endsWith("/") || name.equals("META-INF/MANIFEST.MF") || name.equals("fabric.mod.json");
   }

   public static Result merge(List<Input> jars, String version, Path metaTemplate, Path outPath) throws IOException {
      Result result = new Result();
      Input base = jars.get(0);
      Map<String, byte[]> out = new TreeMap<String, byte[]>();
      Map<String, String> own = new LinkedHashMap<String, String>();
      for(Input jar : jars) {
         own.put(jar.id, PKG + jar.id + "/");
      }

      try (ZipFile zip = new ZipFile(base.path.toFile())) {
         for(ZipEntry entry : Collections.list(zip.entries())) {
            String name = entry.getName();
            if (skipped(name)) {
               continue;
            }

            byte[] data = read(zip, entry);
            for(Map.Entry<String, String> bridge : own.entrySet()) {
               if (!bridge.getKey().equals(base.id) && name.startsWith(bridge.getValue())) {
                  result.problems.add("base jar " + base.path + " already contains " + name);
               }
            }

            if (name.endsWith(".class")) {
               int m = major(data);
               if (name.startsWith(own.get(base.id))) {
                  result.bridgeMajors.merge(base.id, m, Math::max);
               } else {
                  result.sharedMajor = Math.max(result.sharedMajor, m);
                  if (m > SHARED_MAX_MAJOR) {
                     result.problems.add("shared class " + name + " is Java class version " + m + " (must be <= " + SHARED_MAX_MAJOR + " so it loads on Java 8)");
                  }
               }
            }

            out.put(name, data);
         }
      }

      for(Input jar : jars.subList(1, jars.size())) {
         int found = 0;
         try (ZipFile zip = new ZipFile(jar.path.toFile())) {
            for(ZipEntry entry : Collections.list(zip.entries())) {
               String name = entry.getName();
               if (skipped(name)) {
                  continue;
               }

               byte[] data = read(zip, entry);
               if (name.startsWith(own.get(jar.id))) {
                  if (out.containsKey(name)) {
                     result.problems.add("duplicate entry " + name);
                  }

                  out.put(name, data);
                  ++found;
                  if (name.endsWith(".class")) {
                     result.bridgeMajors.merge(jar.id, major(data), Math::max);
                  }
               } else if (!name.endsWith(".class")) {
                  // resources must be identical in every jar, otherwise the versions have drifted apart
                  byte[] existing = out.get(name);
                  if (existing != null && !Arrays.equals(digest(existing), digest(data))) {
                     result.problems.add(name + " differs between " + jar.path + " and the base jar");
                  } else if (existing == null && !name.startsWith("META-INF/")) {
                     result.problems.add(name + " only exists in " + jar.path);
                  }
               }
            }
         }

         if (found == 0) {
            result.problems.add(jar.path + " has no classes in " + own.get(jar.id));
         }
      }

      for(Input jar : jars) {
         if (!out.containsKey(own.get(jar.id) + "BloodlineHotkeysClient.class")) {
            result.problems.add("missing " + own.get(jar.id) + "BloodlineHotkeysClient.class");
         }
      }

      for(String needed : new String[]{"BloodlineHotkeysEntry", "BloodlineModMenuEntry", "BridgeLoader"}) {
         if (!out.containsKey(PKG + needed + ".class")) {
            result.problems.add("missing shared class " + PKG + needed + ".class (is loader/ compiled into the base jar?)");
         }
      }

      for(String name : out.keySet()) {
         if (name.startsWith("com/terraformersmc/")) {
            result.problems.add("Mod Menu stub classes leaked into the jar (" + name + ")");
            break;
         }
      }

      if (!result.problems.isEmpty()) {
         return result;
      }

      String meta = new String(Files.readAllBytes(metaTemplate), StandardCharsets.UTF_8).replace("${version}", version);
      if (outPath.getParent() != null) {
         Files.createDirectories(outPath.getParent());
      }

      try (OutputStream file = Files.newOutputStream(outPath); ZipOutputStream zip = new ZipOutputStream(file)) {
         put(zip, "META-INF/MANIFEST.MF", "Manifest-Version: 1.0\r\n\r\n".getBytes(StandardCharsets.UTF_8));
         put(zip, "fabric.mod.json", meta.getBytes(StandardCharsets.UTF_8));
         for(Map.Entry<String, byte[]> entry : out.entrySet()) {
            put(zip, entry.getKey(), entry.getValue());
         }
      }

      result.entries = out.size() + 2;
      return result;
   }

   private static void put(ZipOutputStream zip, String name, byte[] data) throws IOException {
      ZipEntry entry = new ZipEntry(name);
      entry.setTime(0L); // same input gives the same jar
      zip.putNextEntry(entry);
      zip.write(data);
      zip.closeEntry();
   }

   private static byte[] digest(byte[] data) throws IOException {
      try {
         return MessageDigest.getInstance("SHA-256").digest(data);
      } catch (java.security.NoSuchAlgorithmException e) {
         throw new IOException(e);
      }
   }
}
