Bloodline Hotkeys - Minecraft 1.17 to 1.18.x (Fabric, Yarn mappings 1.18.2, Java 16 target)

Build:  gradle build  (or `gradle universalJar` from the folder above); the jar ends up in build/libs/
Needs:  JDK 21+ to run Gradle (compiles to Java 16, so it also loads on 1.17's Java 16). Fabric Loader >= 0.12 + Fabric API at runtime. Mod Menu optional.

Compiled against 1.18.2 and meant to run on 1.17, 1.17.1, 1.18, 1.18.1 and 1.18.2.
It stops at 1.19 on purpose: 1.19 changed chat (signed messages), so sending the handshake command needs different code (see mc-1.19.2 when it exists).

Differences from the 1.16.5 module: addButton -> addDrawableChild, addChild -> addSelectableChild, openScreen -> setScreen,
player.yaw -> getYaw(), textures are drawn through the shader system (setShader/setShaderTexture/setShaderColor).

Not compiled or run when this was written - please test on 1.17.1, 1.18.2 (and 1.18) since the jar is compiled against only one of them.
