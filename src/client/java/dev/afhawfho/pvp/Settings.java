package dev.afhawfho.pvp;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Small, version-tolerant settings store. No player or server data is written. */
public final class Settings {
    private static final String FILE_NAME = "adaptive-pvp-assistant.properties";
    public boolean automaticMode = true;
    public boolean permissionConfirmed = false;
    public boolean aggressiveApproach = false;
    public String lastStatus = "Idle — automation is off.";

    private Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    public void load() {
        Path path = path();
        if (!Files.isRegularFile(path)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
            automaticMode = Boolean.parseBoolean(properties.getProperty("automaticMode", "true"));
            // Permission is deliberately session-only; it must be confirmed again after relaunch.
            permissionConfirmed = false;
            aggressiveApproach = Boolean.parseBoolean(properties.getProperty("aggressiveApproach", "false"));
        } catch (IOException exception) {
            AdaptivePvpClient.LOGGER.warn("Could not load assistant settings; defaults will be used.", exception);
        }
    }

    public void save() {
        Properties properties = new Properties();
        properties.setProperty("automaticMode", Boolean.toString(automaticMode));
        properties.setProperty("aggressiveApproach", Boolean.toString(aggressiveApproach));
        try {
            Files.createDirectories(path().getParent());
            try (OutputStream output = Files.newOutputStream(path())) {
                properties.store(output, "Adaptive PvP Assistant settings; local only");
            }
        } catch (IOException exception) {
            AdaptivePvpClient.LOGGER.warn("Could not save assistant settings.", exception);
            lastStatus = "Settings could not be saved; see latest.log.";
        }
    }
}
