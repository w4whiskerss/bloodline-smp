Bloodline Hotkeys - Minecraft 1.19.1 to 1.19.2 (Fabric, Yarn mappings 1.19.2, Java 17)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/

Compiled against 1.19.2, meant for 1.19.1 and 1.19.2. 1.19.0 is left out on purpose: 1.19.1 changed how chat commands are sent again.
Differences from mc-1.18.2: new LiteralText(...) -> Text.literal(...), the handshake command goes through player.sendCommand(command, null).

Not compiled or run when this was written. Check that the versions in gradle.properties exist (Yarn / Fabric API for 1.19.2).
