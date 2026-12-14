package dev.afhawfho.pvp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Dashboard built from vanilla widgets so click handling and keyboard focus remain native. */
public final class DashboardScreen extends Screen {
    private enum Page { DASHBOARD, BEHAVIOUR, INVENTORY, DIAGNOSTICS }

    private final Screen parent;
    private Page page = Page.DASHBOARD;
    private Button autoButton;
    private Button permissionButton;
    private Button riskButton;

    public DashboardScreen(Screen parent) {
        super(Component.literal("Adaptive PvP Assistant"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearWidgets();
        int panelWidth = Math.min(620, Math.max(300, width - 28));
        int left = (width - panelWidth) / 2;
        int top = Math.max(18, (height - 330) / 2);
        int tabY = top + 44;
        int gap = 6;
        int tabWidth = (panelWidth - 24 - 3 * gap) / 4;
        addTab(left + 12, tabY, tabWidth, "Dashboard", Page.DASHBOARD);
        addTab(left + 12 + tabWidth + gap, tabY, tabWidth, "Behaviour", Page.BEHAVIOUR);
        addTab(left + 12 + 2 * (tabWidth + gap), tabY, tabWidth, "Inventory", Page.INVENTORY);
        addTab(left + 12 + 3 * (tabWidth + gap), tabY, tabWidth, "Diagnostics", Page.DIAGNOSTICS);

        int buttonY = tabY + 44;
        int buttonWidth = (panelWidth - 36) / 2;
        switch (page) {
            case DASHBOARD -> {
                addButton(left + 12, buttonY, buttonWidth, "Start AI", button ->
                        AdaptivePvpClient.CONTROLLER.start(Minecraft.getInstance()));
                addButton(left + 24 + buttonWidth, buttonY, buttonWidth, "Stop AI", button ->
                        AdaptivePvpClient.CONTROLLER.stop(Minecraft.getInstance(), "Stopped by user"));
                addButton(left + 12, buttonY + 31, panelWidth - 24, "Emergency Stop", button ->
                        AdaptivePvpClient.CONTROLLER.stop(Minecraft.getInstance(), "Emergency stop"));
                autoButton = addButton(left + 12, buttonY + 74, buttonWidth, autoLabel(), button -> {
                    AdaptivePvpClient.SETTINGS.automaticMode = !AdaptivePvpClient.SETTINGS.automaticMode;
                    AdaptivePvpClient.SETTINGS.save();
                });
                permissionButton = addButton(left + 24 + buttonWidth, buttonY + 74, buttonWidth,
                        permissionLabel(), button -> {
                    AdaptivePvpClient.SETTINGS.permissionConfirmed = !AdaptivePvpClient.SETTINGS.permissionConfirmed;
                    AdaptivePvpClient.SETTINGS.save();
                });
                addButton(left + 12, buttonY + 105, panelWidth - 24, "Close", button -> onClose());
            }
            case BEHAVIOUR -> {
                riskButton = addButton(left + 12, buttonY, panelWidth - 24, riskLabel(), button -> {
                    AdaptivePvpClient.SETTINGS.aggressiveApproach = !AdaptivePvpClient.SETTINGS.aggressiveApproach;
                    AdaptivePvpClient.SETTINGS.save();
                });
                addButton(left + 12, buttonY + 90, panelWidth - 24, "Back to dashboard", button -> show(Page.DASHBOARD));
            }
            case INVENTORY -> {
                addButton(left + 12, buttonY, panelWidth - 24, "Rescan inventory now", button -> {
                    if (Minecraft.getInstance().player != null) {
                        AdaptivePvpClient.CONTROLLER.rescan(Minecraft.getInstance());
                    }
                });
                addButton(left + 12, buttonY + 90, panelWidth - 24, "Back to dashboard", button -> show(Page.DASHBOARD));
            }
            case DIAGNOSTICS -> {
                addButton(left + 12, buttonY, buttonWidth, "Stop AI", button ->
                        AdaptivePvpClient.CONTROLLER.stop(Minecraft.getInstance(), "Stopped from diagnostics"));
                addButton(left + 24 + buttonWidth, buttonY, buttonWidth, "Emergency Stop", button ->
                        AdaptivePvpClient.CONTROLLER.stop(Minecraft.getInstance(), "Emergency stop"));
                addButton(left + 12, buttonY + 90, panelWidth - 24, "Back to dashboard", button -> show(Page.DASHBOARD));
            }
        }
    }

    private void addTab(int x, int y, int w, String label, Page destination) {
        Button tab = Button.builder(Component.literal(label), button -> show(destination))
                .bounds(x, y, w, 22).build();
        tab.active = page != destination;
        addRenderableWidget(tab);
    }

    private Button addButton(int x, int y, int w, String label, Button.OnPress action) {
        Button button = Button.builder(Component.literal(label), action).bounds(x, y, w, 24).build();
        return addRenderableWidget(button);
    }

    private void show(Page destination) {
        page = destination;
        init();
    }

    private String autoLabel() {
        return "Automatic Mode: " + (AdaptivePvpClient.SETTINGS.automaticMode ? "ON" : "OFF");
    }

    private String permissionLabel() {
        return "Permission: " + (AdaptivePvpClient.SETTINGS.permissionConfirmed ? "CONFIRMED" : "REQUIRED");
    }

    private String riskLabel() {
        return "Approach: " + (AdaptivePvpClient.SETTINGS.aggressiveApproach ? "Aggressive" : "Cautious");
    }

    @Override
    public void tick() {
        super.tick();
        if (autoButton != null) autoButton.setMessage(Component.literal(autoLabel()));
        if (permissionButton != null) permissionButton.setMessage(Component.literal(permissionLabel()));
        if (riskButton != null) riskButton.setMessage(Component.literal(riskLabel()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int panelWidth = Math.min(620, Math.max(300, width - 28));
        int left = (width - panelWidth) / 2;
        int top = Math.max(18, (height - 330) / 2);
        graphics.fillGradient(left, top, left + panelWidth, top + 330, 0xF0182433, 0xF00B111B);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF4DD4AC);
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.text(font, "ADAPTIVE PvP  /  TRAINING ASSISTANT", left + 14, top + 12, 0xFFF2F6FA, true);
        graphics.text(font, pageTitle(), left + 14, top + 32, 0xFF9DB3C8, false);
        int textY = top + 132;
        switch (page) {
            case DASHBOARD -> renderDashboard(graphics, left + 14, textY);
            case BEHAVIOUR -> renderBehaviour(graphics, left + 14, textY);
            case INVENTORY -> renderInventory(graphics, left + 14, textY);
            case DIAGNOSTICS -> renderDiagnostics(graphics, left + 14, textY);
        }
        graphics.text(font, "Open menu: [   ·   Emergency stop: End   ·   Use only where automation is allowed",
                left + 14, top + 309, 0xFF93A4B6, false);
    }

    private String pageTitle() {
        return switch (page) {
            case DASHBOARD -> "Overview";
            case BEHAVIOUR -> "Behaviour settings";
            case INVENTORY -> "Client-visible inventory scan";
            case DIAGNOSTICS -> "Status and limitations";
        };
    }

    private void renderDashboard(GuiGraphicsExtractor graphics, int x, int y) {
        PvPController controller = AdaptivePvpClient.CONTROLLER;
        String state = controller.isRunning() ? "RUNNING" : "STOPPED";
        graphics.text(font, "STATE  " + state, x, y, controller.isRunning() ? 0xFF5FE0B5 : 0xFFFFC56E, true);
        graphics.text(font, "TARGET  " + targetName(controller.target()), x, y + 17, 0xFFE6EDF4, false);
        graphics.text(font, "ACTION  " + controller.currentAction(), x, y + 34, 0xFFE6EDF4, false);
        if (minecraft.player != null) {
            graphics.text(font, String.format("HEALTH  %.1f / %.1f", minecraft.player.getHealth(), minecraft.player.getMaxHealth()),
                    x, y + 51, 0xFFE6EDF4, false);
        }
        graphics.text(font, "STATUS  " + AdaptivePvpClient.SETTINGS.lastStatus, x, y + 68, 0xFFB7C5D3, false);
    }

    private void renderBehaviour(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.text(font, "Automatic Mode selects the available baseline strategy.", x, y, 0xFFE6EDF4, false);
        graphics.text(font, "Cautious / aggressive changes only approach and sprint intent.", x, y + 18, 0xFFE6EDF4, false);
        graphics.text(font, "Permission confirmation is required before Start can run.", x, y + 36, 0xFFE6EDF4, false);
        graphics.text(font, "Manual action policies and kit profiles are not implemented.", x, y + 54, 0xFFFFC56E, false);
    }

    private void renderInventory(GuiGraphicsExtractor graphics, int x, int y) {
        InventorySnapshot snapshot = AdaptivePvpClient.CONTROLLER.inventory();
        if (snapshot == null && minecraft.player != null) snapshot = InventorySnapshot.scan(minecraft.player);
        if (snapshot == null) {
            graphics.text(font, "Enter a world to scan your inventory.", x, y, 0xFFE6EDF4, false);
            return;
        }
        graphics.text(font, "Items: " + snapshot.summary(), x, y, 0xFFE6EDF4, false);
        graphics.text(font, "Sword " + yes(snapshot.sword()) + "  Axe " + yes(snapshot.axe())
                + "  Shield " + yes(snapshot.shield()), x, y + 19, 0xFFE6EDF4, false);
        graphics.text(font, "Ranged " + yes(snapshot.bow() || snapshot.crossbow()) + "  Heal " + yes(snapshot.healing())
                + "  Web " + yes(snapshot.cobweb()), x, y + 38, 0xFFE6EDF4, false);
        graphics.text(font, "Mace " + yes(snapshot.mace()) + "  Pearls " + yes(snapshot.pearls())
                + "  Blocks " + yes(snapshot.blocks()), x, y + 57, 0xFFE6EDF4, false);
        graphics.text(font, "Detection uses visible item names; it does not activate these tactics.", x, y + 76, 0xFFFFC56E, false);
    }

    private void renderDiagnostics(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.text(font, "Target: nearest visible player within 24 blocks; no hidden server state.", x, y, 0xFFE6EDF4, false);
        graphics.text(font, "Combat: basic aim, approach, cooldown-aware attack input only.", x, y + 18, 0xFFE6EDF4, false);
        graphics.text(font, "Server policy / anti-cheat compatibility is not detectable; no evasion is included.", x, y + 36, 0xFFE6EDF4, false);
        graphics.text(font, "Not implemented: healing, block/web placement, pickups, learning, pathfinding.", x, y + 54, 0xFFFFC56E, false);
        graphics.text(font, "Build / in-game test status: see README and TESTING.md.", x, y + 72, 0xFFB7C5D3, false);
    }

    private static String targetName(Player player) {
        return player == null ? "None" : player.getName().getString();
    }

    private static String yes(boolean value) { return value ? "✓" : "—"; }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
