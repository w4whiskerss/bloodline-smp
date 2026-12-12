import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * A Minecraft version with no bridge: nothing may crash, the mod just stays off. Each version is tested in a fresh
 * class loader, because the entrypoints remember which bridge they picked.
 */
public class LoaderCheckUnsupported {
   static int fails = 0;
   static void check(boolean ok, String what) { System.out.println((ok ? "PASS " : "FAIL ") + what); if (!ok) fails++; }

   public static void main(String[] args) throws Exception {
      Logger.getLogger("bloodline_hotkeys").setLevel(Level.OFF); // the entrypoints log an error on purpose
      List<URL> urls = new ArrayList<URL>();
      for (String path : System.getProperty("java.class.path").split(File.pathSeparator)) urls.add(new File(path).toURI().toURL());
      for (String version : new String[]{"1.17.1", "1.21.10", "26.3", "24w14a", "null"}) {
         URLClassLoader isolated = new URLClassLoader(urls.toArray(new URL[0]), null); // null parent: only the JDK itself is shared
         Class<?> runner = Class.forName("LoaderCheckUnsupported$Run", true, isolated);
         Method run = runner.getMethod("run", String.class);
         String problem = (String)run.invoke(null, version);
         check(problem == null, "Minecraft " + version + ": entrypoint and Mod Menu factory stay quiet and the mod stays off" + (problem == null ? "" : " - " + problem));
      }

      if (fails > 0) System.exit(1);
   }

   /** Runs inside the isolated class loader. Returns null when everything behaved, else what went wrong. */
   public static class Run {
      public static String run(String version) throws Exception {
         net.fabricmc.loader.api.FabricLoader.testVersion = "null".equals(version) ? null : version;
         new dev.whiskers.bloodlinehotkeys.BloodlineHotkeysEntry().onInitializeClient();
         com.terraformersmc.modmenu.api.ConfigScreenFactory<?> factory = new dev.whiskers.bloodlinehotkeys.BloodlineModMenuEntry().getModConfigScreenFactory();
         if (factory == null) return "no factory";
         if (factory.create(new net.minecraft.client.gui.screens.Screen("p")) != null) return "factory returned a screen";
         if (dev.whiskers.bloodlinehotkeys.v1_21_11.BloodlineHotkeysClient.started != 0) return "a bridge was started";
         return null;
      }
   }
}
