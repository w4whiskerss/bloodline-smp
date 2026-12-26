Bloodline Hotkeys - Minecraft 26.3 (Fabric, unobfuscated Mojang names, Java 25)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/
Needs Loom 1.19.4 and Gradle 9.9.2 or newer (the versions Fabric API itself uses for 26.3).

Differences from mc-26.2:
- 26.3 replaced GLFW with SDL, so key codes and mouse-button numbers changed. The default keys now use the InputConstants.KEY_* constants instead of
  raw numbers, and the editor's mouse handling converts the button (left = InputConstants.MOUSE_BUTTON_LEFT) into the 0/1 the shared code expects.
- RenderPipeline moved packages in 26.3, so the 26.2 jar cannot be reused; the source is otherwise the same.

Checked against Fabric API 0.169.4+26.3's sources (imports, mixin signatures, call shapes). Not compiled or run when this was written.
