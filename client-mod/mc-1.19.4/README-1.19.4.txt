Bloodline Hotkeys - Minecraft 1.19.3 to 1.19.4 (Fabric, Yarn mappings 1.19.4, Java 17)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/

Compiled against 1.19.4, meant for 1.19.3 and 1.19.4.
Differences from mc-1.19.2: the registries moved to net.minecraft.registry (Registries.PARTICLE_TYPE), ResourceManager.containsResource became
getResource(id).isPresent(), ButtonWidget uses a builder instead of a constructor, and the handshake command goes through
networkHandler.sendChatCommand(command).

Not compiled or run when this was written. Check that the versions in gradle.properties exist (Yarn / Fabric API for 1.19.4).
