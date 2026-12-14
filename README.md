# Adaptive PvP Assistant (Fabric 26.3)

A small, opt-in **client-side training assistant** for permitted single-player, private-server, and explicitly authorized test environments. It is intentionally not an anti-cheat bypass and does not conceal its behaviour. There is no randomized click cadence, aim jitter, or attempt to make automation pass as a human player. Server rules and permission cannot be inferred by the client, so the user must confirm permission each launch before AI actions can start.

> **Scope warning:** this is a functioning baseline, not the “ultimate” feature set in the request. Current automation only approaches the nearest visible player and holds vanilla attack input when in range. It does not implement healing, block placement, cobweb tactics, pickup navigation, kit-specific policies, opponent learning, or pathfinding. Those are explicitly shown as unavailable in the UI rather than advertised as working.

## Requirements and target

- Minecraft Java Edition **26.3**
- Fabric Loader **0.19.5 or newer** (tested version is not available in this workspace)
- Fabric API **0.169.4+26.3**
- Java **25**
- Fabric Loom **1.17.21** with Gradle **9.6.0** (Fabric's 26.3 announcement recommends the Loom 1.17 / Gradle 9.6.0 line)
- Gradle 9.6.0 (no wrapper is included in this checkout)

The project uses Loom's non-remapping plugin and Mojang's unobfuscated names for Minecraft 26.x.

## Build

From the project root, with Gradle 9.6.0 and JDK 25 installed:

```sh
gradle build
```

The output jar should be under `build/libs/`. This workspace had neither Java nor Gradle installed, so the release jar was built by GitHub Actions on Java 25 / Gradle 9.6.0. **Download the published [v0.1.0 jar](https://github.com/Waldas1981/AFHAWFHOAWFHOIAHFOAH/releases/download/v0.1.0/adaptive-pvp-assistant-0.1.0.jar)** or view the [GitHub release](https://github.com/Waldas1981/AFHAWFHOAWFHOIAHFOAH/releases/tag/v0.1.0). Future `v*` tags build and publish the runtime jar only when the build succeeds.

## Install and use

1. Build the project, or obtain a jar produced by a successful build.
2. Install Fabric Loader for Minecraft 26.3 and matching Fabric API.
3. Place the mod jar in the instance's `mods/` folder.
4. Enter a world in which you are allowed to use automation.
5. Press **`[`** to open the dashboard. The binding can also be changed through Minecraft's Controls screen; **End** is the emergency-stop binding.
6. Confirm **Permission** on the dashboard for this session. This confirmation is deliberately not persisted.
7. Leave **Automatic Mode** enabled, then press **Start AI**.
8. Press **Stop AI**, **Emergency Stop**, or **End** to halt. Opening any screen pauses input steering; Stop releases all mod-controlled key states.

The controller only uses client-visible player/entity and inventory data. It does not inspect hidden inventories, send automation data to an external service, alter packets, or attempt to bypass anti-cheat. Multiplayer permission is the user's responsibility.

## Current features

- Fabric client entrypoint and 26.3-specific metadata/build configuration.
- Rebindable `[`: dashboard key mapping registered with Fabric; separate End emergency-stop mapping.
- Vanilla widget-based dashboard with Dashboard, Behaviour, Inventory, and Diagnostics pages. Controls use the native Button widget/event pipeline, not hand-rolled hitboxes.
- Persistent Automatic Mode and cautious/aggressive approach settings; the permission check is session-only.
- Start/Stop/Emergency Stop state management and release of movement/attack/use input mappings.
- Safe pause/stop on unavailable player/world, death, and while any screen is open.
- Client-visible inventory scan with a periodic/fingerprint-triggered refresh and capability summary for weapon, shield, ranged, healing, cobweb, block, mace, and pearl categories.
- Basic nearest-player target selection (within 24 blocks), yaw/pitch steering, line-of-sight check, approach, optional sprint at distance, and a held vanilla attack binding while in range; Minecraft handles the native attack cadence and cooldown.
- Local properties config at `config/adaptive-pvp-assistant.properties`.
- Diagnostics and explicit limitation messaging.

## Known limitations / risks

- A successful Java 25 / Gradle 9.6.0 GitHub Actions build is recorded in `TESTING.md`; compilation and jar packaging passed for the recorded commit. No in-game load or gameplay test has been performed.
- This workspace has no local Java runtime or Gradle installation, so the build was verified remotely rather than locally. Runtime behavior and compatibility with modified servers still require testing.
- No wrapper is included, so use a compatible system Gradle or add a checked-in wrapper in a Java-enabled development environment.
- Inventory capability classification is a quick scan based partly on visible item display names; localization and server-defined items can affect detection. The scan is advisory; detected capabilities do not imply the associated tactic is implemented.
- Target selection does not distinguish friends, teams, or server-defined combatants. Do not start it where attacking the nearest player would be unsafe or disallowed.
- There is no server compatibility/rule detection. The tool cannot determine whether a particular server allows automation.
- No automated learning, imitation learning, demonstrations, or opponent model exists.
- Healing, weapon-switching, block/web interactions, explosives, item collection, tactical navigation, and group fights are not implemented.
- A modded server may reject or change ordinary client input actions. No retry loop or evasion is used.

## Project and test instructions

See [`TESTING.md`](TESTING.md) for static-check results, a repeatable test matrix, and the distinction between code presence and actual in-game verification. Research notes and source-access status are in [`RESEARCH.md`](RESEARCH.md).
