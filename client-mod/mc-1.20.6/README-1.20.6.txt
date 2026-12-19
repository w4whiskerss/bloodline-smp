Bloodline Hotkeys - Minecraft 1.20.5 to 1.20.6 (Fabric, Yarn mappings 1.20.6, Java 21)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/

Compiled against 1.20.6, meant for 1.20.5 and 1.20.6 (Java 21 is required from 1.20.5 on).
Differences from mc-1.20.1: networking was rewritten - the "bloodline:main" channel is now a CustomPayload with a PacketCodec,
registered with PayloadTypeRegistry (both directions); the particle registration no longer names the simple particle class (it was renamed),
it uses `var` and ParticleEffect instead.

Not compiled or run when this was written. Check that the versions in gradle.properties exist (Yarn / Fabric API for 1.20.6).
