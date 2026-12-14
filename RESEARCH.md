# Research and compatibility log

**Access date:** 2026-12-14 (UTC)
**Target:** Minecraft Java Edition 26.3 / Fabric
**Page-access count:** 6 distinct pages accessed in this work session: 5 fully fetched pages and 1 partial page (the 26.3 release announcement had an additional chunk that was not read). Search snippets are listed separately and are not counted as full-page reads. No PvP mechanic was verified in a live game.

| Source | Publisher | Access mode/status | Version / use | Cross-check and remaining uncertainty |
|---|---|---|---|---|
| [Fabric for Minecraft 26.3](https://fabricmc.net/2026/09/15/263.html) | Fabric | Fetched chunk 0; page reports more content, remaining chunk not fetched | Official 26.3 modding guidance. Reports Loom 1.17 and Gradle 9.6.0 recommended at release, Loader 0.19.5 stable then, and API changes including 26.3's block-transformer migration. | Primary source; only partial page was read. Does not verify the exact patch version chosen for this project's Fabric API dependency. |
| [Fabric Loom reference](https://docs.fabricmc.net/develop/loom/) | Fabric | Full page fetched (chunks 0 and 1) | Confirms `net.fabricmc.fabric-loom` for non-obfuscated versions 26.1+ and split client source-set pattern. | Primary source. Gradle 9.6.0 / Loom 1.17.21 resolved and built successfully in CI; the initial nonexistent 1.17.0 pin was corrected. |
| [Fabric key mappings](https://docs.fabricmc.net/develop/key-mappings) | Fabric | Full page fetched | KeyMapping category, `KeyMappingHelper`, `InputConstants.Type.KEYBOARD`, and client-tick consumption; used for `[`, End, controls registration. | Primary source. Both mappings compile; actual in-game key response remains untested. |
| [Fabric custom screens](https://docs.fabricmc.net/develop/rendering/gui/custom-screens) | Fabric | Full page fetched | 26.3 `Screen.init`, `extractRenderState(GuiGraphicsExtractor, ...)`, `Gui.setScreen`, and parent screen pattern. | Primary source. Runtime layout/click behavior remains untested. |
| [Fabric custom widgets](https://docs.fabricmc.net/develop/rendering/gui/custom-widgets) | Fabric | Full page fetched | Native widget interaction/event handling and screen registration. | Primary source. Buttons use vanilla `Button` builder, but no actual mouse/keyboard test was run. |
| [Fabric API versions search result](https://modrinth.com/mod/fabric-api/versions?g=26.3) | Modrinth | Search result excerpt only; page not fetched | Search excerpt showed 26.3 API releases through `0.169.0+26.3`; an additional CurseForge search result excerpt showed `0.169.4+26.3`. | Not a full-page read. The selected `0.169.4+26.3` dependency resolved as part of the successful CI build. |
| [SDL3 scancodes](https://minecraft.wiki/w/SDL3_scancodes) | Minecraft Wiki | Full page fetched (4 chunks) | Table identifies Minecraft `key.keyboard.left.bracket` as SDL scancode 47 (`SDL_SCANCODE_LEFTBRACKET`); used as the default 26.3 key value. | Community-maintained source marked as needing updates; compile confirms type compatibility but not physical-key behavior. The key remains rebindable and must be tested in-game. |
| [Fabric for Minecraft 26.4 search result](https://fabricmc.net/2026/12/08/264.html) | Fabric | Search result excerpt only | Version context and current Loom generation; not used to claim 26.3 behavior. | Search excerpt only, not a full-page read. |

## What this research supports

- The 26.3 generation uses the non-remapping Loom plugin ID, Mojang names, Java 25, and an updated input/keybinding model. CI successfully resolved the selected dependencies and built the project with Loom 1.17.21, Gradle 9.6.0, Loader 0.20.1, and Fabric API 0.169.4+26.3 at commit `40ffb72` ([run](https://github.com/Waldas1981/AFHAWFHOAWFHOIAHFOAH/actions/runs/49329193354)).
- The UI uses the documented 26.3 `extractRenderState` screen flow and native widgets, not manually implemented mouse hitboxes.
- No combat technique (sword timing, shield disabling, cobweb trapping/healing, mace combat, explosives, water escapes, etc.) has been researched and gameplay-verified enough to implement responsibly. They remain unavailable rather than claimed as working.
- Search snippets were used to discover current dependency/version context, not to substantiate combat mechanics or claim that a mod compiles.

## Unverified claims / next research

1. Run the client on 26.3 to verify input registration, widget interaction and controller lifecycle.
2. Research each intended PvP mechanic against authoritative/version-specific sources and in-world tests before adding it.
3. Verify server-rule constraints manually for any multiplayer environment; the client cannot reliably infer permission or server policy.
