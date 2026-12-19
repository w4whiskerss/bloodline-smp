#!/usr/bin/env python3
import subprocess, re
cache = {}
def fetch(v, cls):
    k = (v, cls)
    if k not in cache:
        url = "https://raw.githubusercontent.com/FabricMC/yarn/%s/mappings/%s.mapping" % (v, cls)
        cache[k] = subprocess.run(["curl", "-s", "-f", url], capture_output=True, text=True).stdout
    return cache[k]

def parse(text, nested=None):
    lines = text.splitlines()
    if nested:
        out, inside, depth = [], False, None
        for line in lines:
            m = re.match(r"(\t*)CLASS\s+\S+\s+(\S+)", line)
            if m:
                if inside and len(m.group(1)) <= depth: inside = False
                if m.group(2).split('$')[-1] == nested:
                    inside, depth = True, len(m.group(1)); continue
            if inside: out.append(line)
        lines = out
    res = []
    for line in lines:
        m = re.match(r"\s*(METHOD|FIELD)\s+(.*)", line)
        if not m: continue
        kind, parts = m.group(1), m.group(2).split()
        if parts[0] == '<init>': name, inter, desc = '<init>', '<init>', parts[1]
        elif len(parts) >= 3: inter, name, desc = parts[0], parts[1], parts[2]
        elif len(parts) == 2: name, desc = parts; inter = name
        else: continue
        res.append((kind, name, inter, desc))
    return res

def family(v, classes):
    allm = []
    for c in classes:
        nested = None
        if '$' in c: c, nested = c.split('$')
        allm += parse(fetch(v, c), nested)
    return allm

SCREEN = ["net/minecraft/client/gui/screen/Screen", "net/minecraft/client/gui/ParentElement", "net/minecraft/client/gui/AbstractParentElement",
          "net/minecraft/client/gui/Element", "net/minecraft/client/gui/Drawable", "net/minecraft/client/gui/Selectable"]
WIDGET = ["net/minecraft/client/gui/widget/ClickableWidget", "net/minecraft/client/gui/widget/PressableWidget", "net/minecraft/client/gui/widget/ButtonWidget",
          "net/minecraft/client/gui/widget/TextFieldWidget", "net/minecraft/client/gui/Element", "net/minecraft/client/gui/Drawable", "net/minecraft/client/gui/widget/Widget"]
ENTITY = ["net/minecraft/entity/Entity", "net/minecraft/client/network/ClientPlayerEntity", "net/minecraft/client/network/AbstractClientPlayerEntity", "net/minecraft/entity/player/PlayerEntity", "net/minecraft/entity/LivingEntity"]
MC = ["net/minecraft/client/MinecraftClient", "net/minecraft/util/thread/ThreadExecutor"]

COMMON = [
 ("Screen", SCREEN, ["init", "close", "render", "mouseClicked", "mouseDragged", "mouseReleased", "keyPressed", "charTyped", "addDrawableChild", "addSelectableChild", "client", "width", "height", "title", "textRenderer"]),
 ("widgets", WIDGET, ["setMessage", "active", "setText", "getText", "setChangedListener", "setMaxLength", "<init>"]),
 ("MinecraftClient", MC, ["setScreen", "getInstance", "getWindow", "getNetworkHandler", "getCurrentServerEntry", "currentScreen", "player", "options", "textRenderer", "world", "getResourceManager", "execute"]),
 ("GameOptions/Window/ServerInfo", ["net/minecraft/client/option/GameOptions", "net/minecraft/client/util/Window", "net/minecraft/client/network/ServerInfo"], ["hudHidden", "getScaledWidth", "getScaledHeight", "address"]),
 ("KeyBinding", ["net/minecraft/client/option/KeyBinding"], ["<init>", "wasPressed", "getBoundKeyLocalizedText"]),
 ("Entity", ENTITY, ["getYaw", "getX", "getY", "getZ"]),
]
def spec(extra): return COMMON + extra

CHECKS = [
 ("v1_18_2", "1.18.2", ["1.17", "1.17.1", "1.18", "1.18.1"], spec([
   ("old chat/draw", ["net/minecraft/client/network/ClientPlayerEntity", "net/minecraft/client/gui/DrawableHelper", "net/minecraft/client/font/TextRenderer", "net/minecraft/client/render/GameRenderer", "net/minecraft/resource/ResourceManager", "net/minecraft/util/registry/Registry", "net/minecraft/world/WorldAccess", "net/minecraft/text/LiteralText"],
      ["sendChatMessage", "drawTexture", "fill", "drawWithShadow", "getWidth", "getPositionTexShader", "containsResource", "getOrEmpty", "register", "addParticle", "<init>"])])),
 ("v1_19_2", "1.19.2", ["1.19.1"], spec([
   ("1.19 api", ["net/minecraft/client/network/ClientPlayerEntity", "net/minecraft/client/gui/DrawableHelper", "net/minecraft/client/font/TextRenderer", "net/minecraft/client/render/GameRenderer", "net/minecraft/resource/ResourceFactory", "net/minecraft/util/registry/Registry", "net/minecraft/world/WorldAccess", "net/minecraft/text/Text"],
      ["sendCommand", "drawTexture", "fill", "drawWithShadow", "getWidth", "getPositionTexShader", "getResource", "getOrEmpty", "register", "addParticle", "literal"])])),
 ("v1_19_4", "1.19.4", ["1.19.3"], spec([
   ("1.19.3+ api", ["net/minecraft/client/network/ClientPlayNetworkHandler", "net/minecraft/client/gui/DrawableHelper", "net/minecraft/client/font/TextRenderer", "net/minecraft/client/render/GameRenderer", "net/minecraft/resource/ResourceFactory", "net/minecraft/registry/Registry", "net/minecraft/world/WorldAccess", "net/minecraft/client/gui/widget/ButtonWidget$Builder", "net/minecraft/client/gui/widget/ButtonWidget"],
      ["sendChatCommand", "drawTexture", "fill", "drawWithShadow", "getWidth", "getPositionTexProgram", "getResource", "getOrEmpty", "register", "addParticle", "builder", "dimensions", "build"])])),
 ("v1_20_1", "1.20.1", ["1.20", "1.20.2", "1.20.3", "1.20.4"], spec([
   ("DrawContext", ["net/minecraft/client/gui/DrawContext", "net/minecraft/client/network/ClientPlayNetworkHandler", "net/minecraft/resource/ResourceFactory", "net/minecraft/registry/Registry", "net/minecraft/world/WorldAccess", "net/minecraft/client/gui/widget/ButtonWidget", "net/minecraft/client/gui/widget/ButtonWidget$Builder", "net/minecraft/client/font/TextRenderer"],
      ["fill", "fillGradient", "drawTextWithShadow", "drawTexture", "sendChatCommand", "getResource", "getOrEmpty", "register", "addParticle", "builder", "dimensions", "build", "getWidth"])])),
 ("v1_20_6", "1.20.6", ["1.20.5"], spec([
   ("DrawContext+payload", ["net/minecraft/client/gui/DrawContext", "net/minecraft/client/network/ClientPlayNetworkHandler", "net/minecraft/resource/ResourceFactory", "net/minecraft/registry/Registry", "net/minecraft/world/WorldAccess", "net/minecraft/network/packet/CustomPayload", "net/minecraft/network/codec/PacketCodec", "net/minecraft/network/codec/PacketCodecs", "net/minecraft/client/gui/widget/ButtonWidget", "net/minecraft/client/gui/widget/ButtonWidget$Builder"],
      ["fill", "fillGradient", "drawTextWithShadow", "drawTexture", "sendChatCommand", "getResource", "getOrEmpty", "register", "addParticle", "getId", "tuple", "STRING", "builder", "dimensions", "build"])])),
 ("v1_21_1", "1.21.1", ["1.21"], spec([
   ("DrawContext+id", ["net/minecraft/client/gui/DrawContext", "net/minecraft/client/network/ClientPlayNetworkHandler", "net/minecraft/resource/ResourceFactory", "net/minecraft/registry/Registry", "net/minecraft/world/WorldAccess", "net/minecraft/network/packet/CustomPayload", "net/minecraft/util/Identifier"],
      ["fill", "fillGradient", "drawTextWithShadow", "drawTexture", "sendChatCommand", "getResource", "getOrEmpty", "register", "addParticle", "getId", "of"])])),
 ("v1_21_5", "1.21.5", ["1.21.2", "1.21.3", "1.21.4"], spec([
   ("DrawContext+layers", ["net/minecraft/client/gui/DrawContext", "net/minecraft/client/network/ClientPlayNetworkHandler", "net/minecraft/resource/ResourceFactory", "net/minecraft/registry/Registry", "net/minecraft/world/WorldAccess", "net/minecraft/network/packet/CustomPayload", "net/minecraft/util/Identifier", "net/minecraft/client/render/RenderLayer"],
      ["fill", "fillGradient", "drawTextWithShadow", "drawTexture", "sendChatCommand", "getResource", "getOptionalValue", "register", "addParticleClient", "getId", "of", "getGuiTextured"])])),
 ("v1_21_8", "1.21.8", ["1.21.6", "1.21.7"], spec([
   ("DrawContext+pipelines", ["net/minecraft/client/gui/DrawContext", "net/minecraft/client/network/ClientPlayNetworkHandler", "net/minecraft/resource/ResourceFactory", "net/minecraft/registry/Registry", "net/minecraft/world/WorldAccess", "net/minecraft/network/packet/CustomPayload", "net/minecraft/util/Identifier", "net/minecraft/client/gl/RenderPipelines"],
      ["fill", "fillGradient", "drawTextWithShadow", "drawTexture", "sendChatCommand", "getResource", "getOptionalValue", "register", "addParticleClient", "getId", "of", "GUI_TEXTURED"])])),
 ("v1_21_10", "1.21.10", ["1.21.9"], spec([
   ("input events", ["net/minecraft/client/gui/Click", "net/minecraft/client/input/KeyInput", "net/minecraft/client/input/CharInput"], ["button"]),
   ("key bindings", ["net/minecraft/client/option/KeyBinding", "net/minecraft/client/option/KeyBinding$Category"],
      ["<init>|(Ljava/lang/String;ILnet/minecraft/class_304$class_11900;)V", "create|(Lnet/minecraft/class_2960;)", "wasPressed", "getBoundKeyLocalizedText"]),
   ("DrawContext+pipelines", ["net/minecraft/client/gui/DrawContext", "net/minecraft/client/network/ClientPlayNetworkHandler", "net/minecraft/resource/ResourceFactory", "net/minecraft/registry/Registry", "net/minecraft/world/WorldAccess", "net/minecraft/network/packet/CustomPayload", "net/minecraft/network/codec/PacketCodec", "net/minecraft/network/codec/PacketCodecs", "net/minecraft/util/Identifier", "net/minecraft/client/gl/RenderPipelines", "net/minecraft/client/gui/widget/ButtonWidget", "net/minecraft/client/gui/widget/ButtonWidget$Builder"],
      ["fill", "fillGradient", "drawTextWithShadow", "drawTexture|Lcom/mojang/blaze3d/pipeline/RenderPipeline;", "sendChatCommand", "getResource", "getOptionalValue", "register", "addParticleClient", "getId", "tuple", "STRING", "of", "GUI_TEXTURED", "builder", "dimensions", "build"])])),
]

problems = 0
for bridge, base, others, groups in CHECKS:
    print("=== %s (compiled against %s; also runs on %s)" % (bridge, base, ", ".join(others)))
    other_pairs = {}
    for o in others:
        s = set()
        for _, classes, _ in groups:
            for kind, name, inter, desc in family(o, classes): s.add((kind, inter, desc))
        other_pairs[o] = s
    for label, classes, names in groups:
        fam = family(base, classes)
        for entry in names:
            name, _, want = entry.partition('|')
            found = [(k, i, d) for k, n, i, d in fam if n == name and want in d]
            if not found:
                print("  NOT FOUND at compile version (%s): %s.%s %s" % (base, label, name, want)); problems += 1; continue
            for o in others:
                gone = [(k, i, d) for (k, i, d) in found if (k, i, d) not in other_pairs[o]]
                if gone and len(gone) == len(found):
                    print("  INCOMPATIBLE on %s: %s.%s %s (base %s)" % (o, label, name, want, sorted(set(i for _, i, _ in gone)))); problems += 1
print("\nproblems:", problems)
