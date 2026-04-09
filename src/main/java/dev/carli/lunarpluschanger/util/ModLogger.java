package dev.carli.lunarpluschanger.util;

import net.minecraft.client.Minecraft;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public final class ModLogger {
    private static final Object LOCK = new Object();
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    private static final Set<String> ONCE_KEYS = new HashSet<String>();
    private static volatile Path logPath;

    private ModLogger() {
    }

    public static void info(String message) {
        write("INFO", message);
    }

    public static void debug(String message) {
        write("DEBUG", message);
    }

    public static void debugOnce(String key, String message) {
        synchronized (LOCK) {
            if (!ONCE_KEYS.add(key)) {
                return;
            }
        }
        write("DEBUG", message);
    }

    public static Path getLogPath() {
        synchronized (LOCK) {
            ensurePath();
            return logPath;
        }
    }

    private static void write(String level, String message) {
        synchronized (LOCK) {
            ensurePath();
            String line = "[" + DATE_FORMAT.format(new Date()) + "] [" + level + "] " + message;
            try (BufferedWriter writer = Files.newBufferedWriter(
                    logPath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
            )) {
                writer.write(line);
                writer.newLine();
            } catch (IOException exception) {
                System.out.println("LunarPlusChanger log failure: " + exception.getMessage());
            }
        }
    }

    private static void ensurePath() {
        if (logPath != null) {
            return;
        }

        Path gameDirectory = resolveGameDirectory();
        logPath = gameDirectory.resolve("lunarpluschanger.log");
    }

    private static Path resolveGameDirectory() {
        try {
            Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft != null && minecraft.mcDataDir != null) {
                return minecraft.mcDataDir.toPath();
            }
        } catch (Throwable ignored) {
        }

        return Paths.get(System.getProperty("user.dir", "."));
    }
}
