package dev.carli.lunarpluschanger.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class PlusColorCommand {
    private static final String ROOT = "pluscolor";
    private static final int DEFAULT_RGB = 0x55FFFF;
    private static final Map<String, Integer> PRESETS = createPresets();

    private PlusColorCommand() {
    }

    public static boolean isPlusColorCommand(String message) {
        String root = root(message);
        return ROOT.equalsIgnoreCase(root);
    }

    public static void handleCommand(String message) {
        String[] parts = parseParts(message);
        if (parts.length <= 1 || "help".equalsIgnoreCase(parts[1])) {
            sendHelp();
            return;
        }

        String arg = parts[1].toLowerCase(Locale.ROOT);
        if ("current".equals(arg)) {
            sendSelfMessage("Cor atual: #" + PlusColorUtil.getCustomPlusHex());
            return;
        }

        if ("reset".equals(arg)) {
            applyColor(DEFAULT_RGB);
            return;
        }

        if ("list".equals(arg)) {
            sendSelfMessage("Presets: " + String.join(", ", PRESETS.keySet()));
            return;
        }

        Integer parsed = parseColor(parts[1]);
        if (parsed == null) {
            sendSelfMessage("Uso: /pluscolor #RRGGBB | <preset> | current | list | reset");
            return;
        }

        applyColor(parsed.intValue());
    }

    private static void applyColor(int rgb) {
        boolean saved = PlusColorUtil.setCustomPlusRgb(rgb & 0xFFFFFF);
        PlusColorUtil.requestImmediateRefresh();
        sendSelfMessage("Nova cor: #" + String.format("%06X", rgb & 0xFFFFFF) + (saved ? " (salva)" : " (nao salva)"));
        ModLogger.info("Plus color changed with command to #" + String.format("%06X", rgb & 0xFFFFFF));
    }

    private static String root(String message) {
        if (message == null || message.length() < 2 || message.charAt(0) != '/') {
            return "";
        }

        String body = message.substring(1).trim();
        if (body.isEmpty()) {
            return "";
        }

        int firstSpace = body.indexOf(' ');
        return firstSpace >= 0 ? body.substring(0, firstSpace) : body;
    }

    private static String[] parseParts(String message) {
        String body = message == null ? "" : message.substring(1).trim();
        if (body.isEmpty()) {
            return new String[0];
        }
        return body.split("\\s+");
    }

    private static Integer parseColor(String raw) {
        if (raw == null) {
            return null;
        }

        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        Integer preset = PRESETS.get(normalized);
        if (preset != null) {
            return preset;
        }

        if (normalized.startsWith("#")) {
            normalized = normalized.substring(1);
        }

        if (!normalized.matches("[0-9a-f]{6}")) {
            return null;
        }

        try {
            return Integer.parseInt(normalized, 16);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static void sendHelp() {
        sendSelfMessage("Comandos:");
        sendSelfMessage("/pluscolor #RRGGBB");
        sendSelfMessage("/pluscolor <preset>");
        sendSelfMessage("/pluscolor current");
        sendSelfMessage("/pluscolor list");
        sendSelfMessage("/pluscolor reset");
    }

    private static void sendSelfMessage(String message) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.thePlayer == null) {
            return;
        }
        minecraft.thePlayer.addChatMessage(new ChatComponentText("\u00A7b[LunarPlusChanger]\u00A7r " + message));
    }

    private static Map<String, Integer> createPresets() {
        LinkedHashMap<String, Integer> presets = new LinkedHashMap<String, Integer>();
        presets.put("0m", 0x00E519);
        presets.put("3m", 0xFFFF55);
        presets.put("6m", 0x55FFFF);
        presets.put("9m", 0xFFAA00);
        presets.put("12m", 0x5555FF);
        presets.put("15m", 0xFF55FF);
        presets.put("18m", 0x00AAAA);
        presets.put("21m", 0x008000);
        presets.put("24m", 0xFD349C);
        presets.put("27m", 0xBC243C);
        presets.put("30m", 0xFFFFFF);
        presets.put("33m", 0xC4FC18);
        presets.put("36m", 0x111174);
        presets.put("39m", 0xFC3D03);
        presets.put("42m", 0xFF8AFF);
        presets.put("45m", 0x964B00);
        presets.put("48m", 0xE8A761);
        presets.put("51m", 0x7F00D9);
        presets.put("54m", 0xC0E0A4);
        presets.put("57m", 0xFFD7BE);
        presets.put("60m", 0xBF834E);
        presets.put("63m", 0xFA8072);
        presets.put("66m", 0x800080);
        presets.put("69m", 0x323232);
        presets.put("72m", 0xB2FFFC);
        presets.put("75m", 0xC7B8EA);
        presets.put("78m", 0x808080);
        presets.put("81m", 0x010101);
        presets.put("84m", 0x730505);

        return presets;
    }
}
