package dev.afhawfho.pvp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

/**
 * A deliberately small, inspectable baseline controller. It only uses client-visible state and
 * vanilla input mappings. Advanced tactics are not represented as implemented capabilities.
 */
public final class PvPController {
    public enum State { STOPPED, RUNNING }

    private final Settings settings;
    private State state = State.STOPPED;
    private InventorySnapshot inventory;
    private Player target;
    private String currentAction = "Idle";
    private long ticks;
    private long lastScanTick;
    private int scanFingerprint;

    public PvPController(Settings settings) {
        this.settings = settings;
    }

    public State state() { return state; }
    public boolean isRunning() { return state == State.RUNNING; }
    public InventorySnapshot inventory() { return inventory; }
    public Player target() { return target; }
    public String currentAction() { return currentAction; }

    public void start(Minecraft client) {
        if (isRunning()) {
            settings.lastStatus = "Already running.";
            return;
        }
        if (client.player == null || client.level == null) {
            settings.lastStatus = "Cannot start: enter a world first.";
            currentAction = "Waiting for a player and world";
            return;
        }
        if (!settings.permissionConfirmed) {
            settings.lastStatus = "Start blocked: confirm automation is permitted in this environment.";
            currentAction = "Permission confirmation required";
            return;
        }
        if (!settings.automaticMode) {
            settings.lastStatus = "Manual mode is not implemented yet; Automatic Mode is required.";
            currentAction = "Manual mode unavailable";
            return;
        }
        inventory = InventorySnapshot.scan(client.player);
        scanFingerprint = fingerprint(client.player);
        lastScanTick = ticks;
        target = null;
        state = State.RUNNING;
        currentAction = "Scanning for a nearby player target";
        settings.lastStatus = "Running — client-visible state only; permitted environments only.";
    }

    public void rescan(Minecraft client) {
        if (client.player == null) {
            settings.lastStatus = "Cannot scan: enter a world first.";
            return;
        }
        inventory = InventorySnapshot.scan(client.player);
        scanFingerprint = fingerprint(client.player);
        lastScanTick = ticks;
        settings.lastStatus = "Inventory refreshed from client-visible slots.";
    }

    public void stop(Minecraft client, String reason) {
        releaseInputs(client);
        state = State.STOPPED;
        target = null;
        currentAction = "Stopped";
        settings.lastStatus = reason + ". All assistant-controlled inputs released.";
    }

    public void tick(Minecraft client) {
        ticks++;
        if (!isRunning()) return;
        if (client.player == null || client.level == null || !client.player.isAlive()) {
            stop(client, "Paused because the world/player is unavailable or the player is dead");
            return;
        }
        if (!settings.permissionConfirmed || !settings.automaticMode) {
            stop(client, "Stopped because permission was revoked or Automatic Mode was disabled");
            return;
        }
        // Never steer or attack while a screen is open. The dashboard remains available for stopping.
        if (client.gui.screen() != null) {
            releaseInputs(client);
            currentAction = "Paused while a screen is open";
            return;
        }

        LocalPlayer player = client.player;
        if (ticks - lastScanTick >= 20 || fingerprint(player) != scanFingerprint) {
            inventory = InventorySnapshot.scan(player);
            scanFingerprint = fingerprint(player);
            lastScanTick = ticks;
        }
        target = findTarget(client, player);
        if (target == null) {
            releaseInputs(client);
            currentAction = "No visible player target nearby";
            return;
        }

        face(player, target);
        double distance = player.distanceTo(target);
        boolean visible = player.hasLineOfSight(target);
        boolean ready = player.getAttackStrengthScale(0.5F) >= 0.9F;
        if (!visible) {
            releaseInputs(client);
            currentAction = "Target not in line of sight; holding position";
            return;
        }

        if (distance > 3.15D) {
            client.options.keyUp.setDown(true);
            client.options.keySprint.setDown(settings.aggressiveApproach && distance > 5.0D);
            client.options.keyAttack.setDown(false);
            currentAction = settings.aggressiveApproach
                    ? "Closing distance with the selected player target"
                    : "Approaching cautiously; sprint disabled";
        } else {
            client.options.keyUp.setDown(false);
            client.options.keySprint.setDown(false);
            // Hold the normal vanilla attack binding while safely in range. Minecraft itself
            // handles attack-repeat cadence and its combat cooldown; do not synthesize CPS/jitter.
            client.options.keyAttack.setDown(true);
            currentAction = ready
                    ? "Holding vanilla attack input in range (cooldown ready)"
                    : "Holding vanilla attack input in range (awaiting cooldown)";
        }
        client.options.keyDown.setDown(false);
        client.options.keyLeft.setDown(false);
        client.options.keyRight.setDown(false);
        client.options.keyJump.setDown(false);
        client.options.keyShift.setDown(false);
        client.options.keyUse.setDown(false);
    }

    private Player findTarget(Minecraft client, LocalPlayer player) {
        return client.level.players().stream()
                .filter(candidate -> candidate != player && candidate.isAlive() && !candidate.isSpectator())
                .filter(candidate -> player.distanceToSqr(candidate) <= 24.0D * 24.0D)
                .min((first, second) -> Double.compare(player.distanceToSqr(first), player.distanceToSqr(second)))
                .orElse(null);
    }

    private static void face(LocalPlayer player, Player target) {
        double dx = target.getX() - player.getX();
        double dy = target.getEyeY() - player.getEyeY();
        double dz = target.getZ() - player.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        player.setYRot(yaw);
        player.setXRot(pitch);
    }

    private int fingerprint(LocalPlayer player) {
        int result = 1;
        for (var stack : player.getInventory().getNonEquipmentItems()) {
            result = 31 * result + stack.getCount();
            if (!stack.isEmpty()) result = 31 * result + stack.getItem().hashCode();
        }
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND}) {
            var stack = player.getItemBySlot(slot);
            result = 31 * result + stack.getCount();
            if (!stack.isEmpty()) result = 31 * result + stack.getItem().hashCode();
        }
        return result;
    }

    private static void releaseInputs(Minecraft client) {
        if (client.options == null) return;
        client.options.keyUp.setDown(false);
        client.options.keyDown.setDown(false);
        client.options.keyLeft.setDown(false);
        client.options.keyRight.setDown(false);
        client.options.keyJump.setDown(false);
        client.options.keySprint.setDown(false);
        client.options.keyShift.setDown(false);
        client.options.keyAttack.setDown(false);
        client.options.keyUse.setDown(false);
    }
}
