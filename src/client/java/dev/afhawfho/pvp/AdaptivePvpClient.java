package dev.afhawfho.pvp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AdaptivePvpClient implements ClientModInitializer {
    public static final String MOD_ID = "adaptive_pvp";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Settings SETTINGS = new Settings();
    public static final PvPController CONTROLLER = new PvPController(SETTINGS);

    private KeyMapping openMenu;
    private KeyMapping emergencyStop;

    @Override
    public void onInitializeClient() {
        SETTINGS.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "controls"));
        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.adaptive_pvp.open_menu", InputConstants.Type.KEYBOARD,
                47, category)); // SDL_SCANCODE_LEFTBRACKET on Minecraft 26.3; user-rebindable in Controls.
        emergencyStop = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.adaptive_pvp.emergency_stop", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_END, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.player != null && client.level != null) {
                    Screen current = client.gui.screen();
                    client.gui.setScreen(new DashboardScreen(current));
                }
            }
            while (emergencyStop.consumeClick()) {
                CONTROLLER.stop(client, "Emergency stop");
            }
            CONTROLLER.tick(client);
        });
        LOGGER.info("Adaptive PvP Assistant initialized. Automation is opt-in and permission-gated.");
    }
}
