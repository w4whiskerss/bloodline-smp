Bloodline Hotkeys - Minecraft 1.21 to 1.21.1 (Fabric, Yarn mappings 1.21.1, Java 21)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/

Compiled against 1.21.1, meant for 1.21 and 1.21.1.
Differences from mc-1.20.6: `new Identifier(a, b)` became `Identifier.of(a, b)` (the constructor is private from 1.21).

Not compiled or run when this was written. Check that the versions in gradle.properties exist (Yarn / Fabric API for 1.21.1).
