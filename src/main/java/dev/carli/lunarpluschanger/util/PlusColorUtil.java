package dev.carli.lunarpluschanger.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.EnumChatFormatting;

import java.lang.reflect.Method;
import java.util.Objects;
import java.util.UUID;

public final class PlusColorUtil {
    private static final int DEFAULT_PLUS_RGB = 0x55FFFF;
    private static final int[] LEGACY_RGB = new int[]{
            0x000000, 0x0000AA, 0x00AA00, 0x00AAAA,
            0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF,
            0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };
    private static final EnumChatFormatting[] LEGACY_COLORS = new EnumChatFormatting[]{
            EnumChatFormatting.BLACK,
            EnumChatFormatting.DARK_BLUE,
            EnumChatFormatting.DARK_GREEN,
            EnumChatFormatting.DARK_AQUA,
            EnumChatFormatting.DARK_RED,
            EnumChatFormatting.DARK_PURPLE,
            EnumChatFormatting.GOLD,
            EnumChatFormatting.GRAY,
            EnumChatFormatting.DARK_GRAY,
            EnumChatFormatting.BLUE,
            EnumChatFormatting.GREEN,
            EnumChatFormatting.AQUA,
            EnumChatFormatting.RED,
            EnumChatFormatting.LIGHT_PURPLE,
            EnumChatFormatting.YELLOW,
            EnumChatFormatting.WHITE
    };
    private static volatile long lastRuntimeApplyMs;
    private static volatile int lastRuntimeAppliedRgb = -1;
    private static volatile long forceRuntimeApplyUntilMs;

    private PlusColorUtil() {
    }

    public static String recolorTabName(NetworkPlayerInfo playerInfo, String original) {
        if (playerInfo == null) {
            ModLogger.debugOnce("skip-tab-null-playerinfo", "Skipping tab recolor because NetworkPlayerInfo is null");
            return original;
        }

        if (!isLocalPlayer(playerInfo.getGameProfile())) {
            return original;
        }

        return recolorPlus(original);
    }

    public static String recolorNametag(AbstractClientPlayer player, String original) {
        if (player == null) {
            ModLogger.debugOnce("skip-nametag-null-player", "Skipping nametag recolor because player is null");
            return original;
        }

        if (!isLocalPlayer(player.getGameProfile())) {
            return original;
        }

        return recolorPlus(original);
    }

    private static boolean isLocalPlayer(GameProfile profile) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.thePlayer == null || profile == null) {
            ModLogger.debugOnce("local-player-unavailable", "Local player check failed because Minecraft, thePlayer, or profile is unavailable");
            return false;
        }

        GameProfile localProfile = minecraft.thePlayer.getGameProfile();
        if (localProfile == null) {
            ModLogger.debugOnce("local-profile-unavailable", "Local player check failed because local GameProfile is unavailable");
            return false;
        }

        UUID profileId = profile.getId();
        UUID localId = localProfile.getId();
        if (profileId != null && localId != null) {
            return Objects.equals(profileId, localId);
        }

        return profile.getName() != null && profile.getName().equals(localProfile.getName());
    }

    private static String recolorPlus(String original) {
        if (original == null || original.indexOf('+') < 0) {
            ModLogger.debugOnce("skip-no-plus:" + String.valueOf(original), "Skipping recolor because text has no plus: " + describe(original));
            return original;
        }

        String stripped = EnumChatFormatting.getTextWithoutFormattingCodes(original);
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.thePlayer == null) {
            ModLogger.debugOnce("skip-minecraft-unavailable", "Skipping recolor because Minecraft or thePlayer is unavailable");
            return original;
        }

        if (stripped == null || !stripped.contains(minecraft.thePlayer.getName())) {
            ModLogger.debugOnce(
                    "skip-name-mismatch:" + String.valueOf(stripped),
                    "Skipping recolor because stripped text does not contain the local name. stripped=" + describe(stripped)
            );
            return original;
        }

        int plusIndex = original.indexOf('+');
        int formatStart = plusIndex;

        while (formatStart >= 2 && original.charAt(formatStart - 2) == '\u00A7') {
            formatStart -= 2;
        }

        String formattingRun = original.substring(formatStart, plusIndex);
        String preservedFormatting = preserveNonColorFormatting(formattingRun);
        String plusColorCode = toLegacyColor(getCustomPlusRgb()).toString();

        return original.substring(0, formatStart)
                + plusColorCode
                + preservedFormatting
                + "+"
                + original.substring(plusIndex + 1);
    }

    public static String describe(String text) {
        if (text == null) {
            return "<null>";
        }

        return text.replace("\u00A7", "\\u00A7");
    }

    public static int getCustomPlusRgb() {
        return PlusColorSettings.getPlusRgb(DEFAULT_PLUS_RGB);
    }

    public static String getCustomPlusHex() {
        return toHex(getCustomPlusRgb());
    }

    public static boolean setCustomPlusRgb(int rgb) {
        return PlusColorSettings.setPlusRgb(rgb & 0xFFFFFF);
    }

    public static void requestImmediateRefresh() {
        lastRuntimeAppliedRgb = -1;
        lastRuntimeApplyMs = 0L;
        forceRuntimeApplyUntilMs = System.currentTimeMillis() + 2500L;
        applyRuntimeLunarPlusColor();
        forceClientVisualRefresh();
    }

    public static String getConfigPathText() {
        return PlusColorSettings.getConfigPathText();
    }

    public static void applyRuntimeLunarPlusColor() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.thePlayer == null || minecraft.thePlayer.getGameProfile() == null) {
            return;
        }

        UUID localUuid = minecraft.thePlayer.getGameProfile().getId();
        if (localUuid == null) {
            return;
        }

        int rgb = getCustomPlusRgb();
        long now = System.currentTimeMillis();
        boolean forceApply = now <= forceRuntimeApplyUntilMs;
        if (!forceApply && rgb == lastRuntimeAppliedRgb && (now - lastRuntimeApplyMs) < 1500L) {
            return;
        }

        try {
            Class<?> lunarUtilClass = Class.forName("com.moonsworth.lunar.client.util.IIIIOIORHRHHHCOHROCCICIRCCHROH");
            Object clientSingleton = lunarUtilClass
                    .getMethod("ORCOHOIOHCHICRRHHHRRICIIRRIROO")
                    .invoke(null);
            if (clientSingleton == null) {
                return;
            }

            Object plusManagerRoot = clientSingleton
                    .getClass()
                    .getMethod("HORCCHCHIRRORIRCCCOIIICIRHHHOR")
                    .invoke(clientSingleton);
            if (plusManagerRoot == null) {
                return;
            }

            Object plusColorStore = plusManagerRoot
                    .getClass()
                    .getMethod("HRHOHHIRHHRRHROCRCRIRCICHOHRIO")
                    .invoke(plusManagerRoot);
            if (plusColorStore == null) {
                return;
            }

            plusColorStore
                    .getClass()
                    .getMethod("OCCOIOCCIOOCIOHOOHOICHRRHOICHI", UUID.class, int.class)
                    .invoke(plusColorStore, localUuid, rgb);

            lastRuntimeAppliedRgb = rgb;
            lastRuntimeApplyMs = now;
            if (forceApply) {
                forceRuntimeApplyUntilMs = 0L;
            }
            ModLogger.debugOnce(
                    "runtime-apply-color-" + rgb,
                    "Applied runtime Lunar plus color rgb=0x" + toHex(rgb) + " for UUID=" + localUuid
            );
        } catch (Throwable throwable) {
            ModLogger.debugOnce(
                    "runtime-apply-fail-" + throwable.getClass().getSimpleName(),
                    "Runtime Lunar plus color apply failed: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage()
            );
        }
    }

    public static Object createLunarColorMessage() {
        int rgb = getCustomPlusRgb();
        try {
            Class<?> colorClass = Class.forName("com.lunarclient.common.v1.Color");
            Method newBuilder = colorClass.getMethod("newBuilder");
            Object builder = newBuilder.invoke(null);

            Method setColor = builder.getClass().getMethod("setColor", int.class);
            setColor.invoke(builder, rgb);

            Method build = builder.getClass().getMethod("build");
            Object built = build.invoke(builder);

            ModLogger.debugOnce(
                    "lunar-color-message-created-" + rgb,
                    "Created Lunar color payload with rgb=0x" + toHex(rgb)
            );
            return built;
        } catch (Throwable throwable) {
            ModLogger.info("Failed to create Lunar color payload: " + throwable.getClass().getName() + ": " + throwable.getMessage());
            return null;
        }
    }

    public static boolean isLocalLunarPlusMessage(Object message) {
        if (message == null) {
            return false;
        }

        Integer badgeId = invokeIntGetter(message, "getBadgeId");
        if (badgeId != null && badgeId.intValue() <= 0) {
            ModLogger.debugOnce(
                    "skip-badge-id:" + message.getClass().getName(),
                    "Skipping Lunar plus override because badgeId <= 0 for " + message.getClass().getName()
            );
            return false;
        }

        Object playerUuid = invokeGetter(message, "getPlayerUuid");
        if (playerUuid == null) {
            return false;
        }

        boolean matches = isLocalUuidMessage(playerUuid);
        ModLogger.debugOnce(
                "uuid-check:" + message.getClass().getName() + ":" + describeUuidMessage(playerUuid),
                "Checked Lunar UUID for " + message.getClass().getName() + " uuid=" + describeUuidMessage(playerUuid) + " matchesLocal=" + matches
        );
        return matches;
    }

    public static boolean isLocalLunarLoginResponse(Object message) {
        if (message == null) {
            return false;
        }

        String className = message.getClass().getName();
        return "com.lunarclient.websocket.cosmetic.v2.LoginResponse".equals(className);
    }

    public static String describeUuidMessage(Object uuidMessage) {
        if (uuidMessage == null) {
            return "<null>";
        }

        try {
            Long high = invokeLongGetter(uuidMessage, "getHigh64");
            Long low = invokeLongGetter(uuidMessage, "getLow64");
            if (high == null || low == null) {
                return "<unknown>";
            }

            UUID uuid = new UUID(high.longValue(), low.longValue());
            return uuid.toString();
        } catch (Throwable throwable) {
            return "<error:" + throwable.getClass().getSimpleName() + ">";
        }
    }

    private static boolean isLocalUuidMessage(Object uuidMessage) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.thePlayer == null) {
            ModLogger.debugOnce("skip-local-uuid-minecraft-missing", "Skipping UUID match because Minecraft or thePlayer is unavailable");
            return false;
        }

        GameProfile profile = minecraft.thePlayer.getGameProfile();
        if (profile == null || profile.getId() == null) {
            ModLogger.debugOnce("skip-local-uuid-profile-missing", "Skipping UUID match because local GameProfile or UUID is unavailable");
            return false;
        }

        Long high = invokeLongGetter(uuidMessage, "getHigh64");
        Long low = invokeLongGetter(uuidMessage, "getLow64");
        if (high == null || low == null) {
            return false;
        }

        UUID uuid = new UUID(high.longValue(), low.longValue());
        return Objects.equals(profile.getId(), uuid);
    }

    private static Object invokeGetter(Object target, String methodName) {
        try {
            Method method = target.getClass().getMethod(methodName);
            method.setAccessible(true);
            return method.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Integer invokeIntGetter(Object target, String methodName) {
        Object value = invokeGetter(target, methodName);
        return value instanceof Integer ? (Integer) value : null;
    }

    private static Long invokeLongGetter(Object target, String methodName) {
        Object value = invokeGetter(target, methodName);
        return value instanceof Long ? (Long) value : null;
    }

    private static String preserveNonColorFormatting(String formattingRun) {
        if (formattingRun.isEmpty()) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i + 1 < formattingRun.length(); i += 2) {
            char prefix = formattingRun.charAt(i);
            char code = formattingRun.charAt(i + 1);
            if (prefix != '\u00A7') {
                continue;
            }

            if (!isColorCode(code)) {
                builder.append(prefix).append(code);
            }
        }

        return builder.toString();
    }

    private static boolean isColorCode(char code) {
        char lower = Character.toLowerCase(code);
        return (lower >= '0' && lower <= '9') || (lower >= 'a' && lower <= 'f');
    }

    private static EnumChatFormatting toLegacyColor(int rgb) {
        int bestIndex = 0;
        long bestDistance = Long.MAX_VALUE;
        int sourceR = (rgb >> 16) & 0xFF;
        int sourceG = (rgb >> 8) & 0xFF;
        int sourceB = rgb & 0xFF;

        for (int i = 0; i < LEGACY_RGB.length; i++) {
            int candidate = LEGACY_RGB[i];
            int candR = (candidate >> 16) & 0xFF;
            int candG = (candidate >> 8) & 0xFF;
            int candB = candidate & 0xFF;

            long dr = sourceR - candR;
            long dg = sourceG - candG;
            long db = sourceB - candB;
            long distance = dr * dr + dg * dg + db * db;
            if (distance < bestDistance) {
                bestDistance = distance;
                bestIndex = i;
            }
        }

        return LEGACY_COLORS[bestIndex];
    }

    private static String toHex(int rgb) {
        return String.format("%06X", rgb & 0xFFFFFF);
    }

    private static void forceClientVisualRefresh() {
        try {
            Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft == null) {
                return;
            }

            if (minecraft.renderGlobal != null) {
                minecraft.renderGlobal.setDisplayListEntitiesDirty();
            }
        } catch (Throwable ignored) {
        }
    }
}
