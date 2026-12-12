package com.terraformersmc.modmenu.api;

/** Compile-time stub of Mod Menu's API. Excluded from the built jar; the real class comes from Mod Menu at runtime. */
public interface ModMenuApi {
   default ConfigScreenFactory<?> getModConfigScreenFactory() {
      return parent -> null;
   }
}
