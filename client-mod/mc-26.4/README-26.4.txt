Bloodline Hotkeys - Minecraft 26.4 (Fabric, unobfuscated Mojang names, Java 25)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/
Needs Loom 1.19.7 and Gradle 9.9.2 or newer (the versions Fabric API itself uses for 26.4).

Compiled against 26.4, meant for 26.4.x (26.4.1 is a hotfix; not separately tested).
Differences from mc-26.3 (all from the 26.4 GUI changes):
- Screens and widgets no longer receive mouseX/mouseY/delta: extractRenderState(graphics) and extractBackground(graphics) take only the graphics object.
- The HUD element is a single-method interface taking only the graphics object.
- GUI blits use GuiPipeline.TEXTURED instead of RenderPipelines.GUI_TEXTURED.

Checked against Fabric API 0.169.4+26.4's sources (imports, mixin signatures, call shapes). Not compiled or run when this was written.
