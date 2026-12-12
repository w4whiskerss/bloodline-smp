Bloodline Hotkeys - Minecraft 1.16.5 backport (Fabric, Yarn mappings, Java 8 target)

Build:  same Gradle as the 26.2 project (9.x, Loom 1.17.x): gradle build
        jar ends up in build/libs/
Needs:  JDK 21+ to run Gradle (compiles to Java 8). Fabric Loader >= 0.11.3 + Fabric API 0.42.0+1.16 at runtime. Mod Menu optional.

Included:  ability hotkeys, ability HUD, HUD editor (key I), auto-handshake servers (key O),
           Mod Menu config screen, same "bloodline:main" channel as the 26.2 version.
Left out:  single-player abilities (SinglePlayerAqua) and the key-conflict hint on the controls screen.

Not compiled or run when this was written - please test.
