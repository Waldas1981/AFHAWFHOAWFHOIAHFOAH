#!/usr/bin/env python3
"""Offline structural checks; these do not replace Java compilation or gameplay tests."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parents[1]

def check(condition: bool, message: str) -> None:
    if not condition:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")

metadata = json.loads((ROOT / "src/main/resources/fabric.mod.json").read_text())
check(metadata["id"] == "adaptive_pvp", "Fabric mod metadata parses and has expected id")
check(metadata["environment"] == "client", "mod is declared client-only")
check(metadata["depends"]["minecraft"] == "26.3", "metadata pins Minecraft 26.3")
check(metadata["entrypoints"]["client"] == ["dev.afhawfho.pvp.AdaptivePvpClient"], "client entrypoint is declared")

client = (ROOT / "src/client/java/dev/afhawfho/pvp/AdaptivePvpClient.java").read_text()
controller = (ROOT / "src/client/java/dev/afhawfho/pvp/PvPController.java").read_text()
screen = (ROOT / "src/client/java/dev/afhawfho/pvp/DashboardScreen.java").read_text()
settings = (ROOT / "src/client/java/dev/afhawfho/pvp/Settings.java").read_text()

check("KeyMappingHelper.registerKeyMapping" in client and "SDL_SCANCODE_LEFTBRACKET" in client,
      "menu is registered as a configurable bracket key mapping")
check("KEY_END" in client and "Emergency Stop" in screen, "emergency stop key and UI action are wired")
check("CONTROLLER.tick(client)" in client and "CONTROLLER.start" in screen and "CONTROLLER.stop" in screen,
      "tick, Start, and Stop are connected to the controller")
check("releaseInputs(client)" in controller and all(token in controller for token in
      ("keyUp", "keyDown", "keyLeft", "keyRight", "keyJump", "keySprint", "keyAttack", "keyUse")),
      "stop path releases mod-controlled movement/attack/use key mappings")
check("permissionConfirmed" in controller and 'setProperty("permissionConfirmed"' not in settings,
      "permission confirmation is checked by controller and is not written to persistent config")
check("extractRenderState(GuiGraphicsExtractor" in screen and "Button.builder" in screen,
      "26.3 screen rendering and native button widgets are present")
check("InventorySnapshot.scan" in controller and "findTarget" in controller,
      "inventory scan and target-selection paths are wired")
check("keyAttack.setDown(true)" in controller and "awaiting cooldown" in controller,
      "vanilla attack input remains held in range across cooldowns")
check((ROOT / "RESEARCH.md").is_file() and (ROOT / "TESTING.md").is_file(),
      "research and test-status documentation exists")
print("Static checks passed. No Java compilation or Minecraft runtime behavior is implied.")
