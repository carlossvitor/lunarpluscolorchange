package dev.carli.lunarpluschanger.util;

import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class PlusColorSettings {
    private static final Object LOCK = new Object();
    private static final String KEY_PLUS_RGB = "plusRgb";

    private static boolean loaded;
    private static int currentRgb;
    private static Path configPath;

    private PlusColorSettings() {
    }

    public static int getPlusRgb(int defaultRgb) {
        synchronized (LOCK) {
            ensureLoaded(defaultRgb);
            return currentRgb;
        }
    }

    public static boolean setPlusRgb(int rgb) {
        synchronized (LOCK) {
            ensureLoaded(rgb);
            currentRgb = rgb & 0xFFFFFF;
            return save();
        }
    }

    public static String getConfigPathText() {
        synchronized (LOCK) {
            ensureLoaded(0x55FFFF);
            return configPath.toAbsolutePath().toString();
        }
    }

    private static void ensureLoaded(int fallbackRgb) {
        if (loaded) {
            return;
        }

        currentRgb = fallbackRgb & 0xFFFFFF;
        configPath = resolveConfigPath();
        loadFromDisk();
        loaded = true;
    }

    private static void loadFromDisk() {
        if (!Files.exists(configPath)) {
            save();
            return;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
            String raw = properties.getProperty(KEY_PLUS_RGB);
            if (raw != null) {
                int parsed = Integer.parseInt(raw.trim(), 16);
                currentRgb = parsed & 0xFFFFFF;
            }
        } catch (Throwable throwable) {
            ModLogger.info("Failed to load color config: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
    }

    private static boolean save() {
        try {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            Properties properties = new Properties();
            properties.setProperty(KEY_PLUS_RGB, String.format("%06X", currentRgb & 0xFFFFFF));
            try (OutputStream output = Files.newOutputStream(configPath)) {
                properties.store(output, "LunarPlusChanger settings");
            }
            ModLogger.info("Saved plus color config rgb=0x" + String.format("%06X", currentRgb & 0xFFFFFF));
            return true;
        } catch (IOException exception) {
            ModLogger.info("Failed to save color config: " + exception.getClass().getSimpleName() + ": " + exception.getMessage());
            return false;
        }
    }

    private static Path resolveConfigPath() {
        try {
            Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft != null && minecraft.mcDataDir != null) {
                return minecraft.mcDataDir.toPath().resolve("config").resolve("lunarpluschanger.properties");
            }
        } catch (Throwable ignored) {
        }

        return Paths.get(System.getProperty("user.dir", ".")).resolve("lunarpluschanger.properties");
    }
}
