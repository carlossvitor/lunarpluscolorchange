package dev.carli.lunarpluschanger;

import dev.carli.lunarpluschanger.util.ModLogger;
import dev.carli.lunarpluschanger.util.PlusColorCommand;
import dev.carli.lunarpluschanger.util.PlusColorUtil;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.weavemc.api.ModInitializer;
import net.weavemc.api.PacketEvent;
import net.weavemc.api.RenderWorldEvent;
import net.weavemc.api.event.EventBus;
import net.weavemc.api.event.SubscribeEvent;
import org.jetbrains.annotations.NotNull;

import java.lang.instrument.Instrumentation;

public class LunarPlusChangerMod implements ModInitializer {
    @Override
    public void init() {
        ModLogger.info("LunarPlusChanger initialized");
        ModLogger.info("Current plus color is #" + PlusColorUtil.getCustomPlusHex());
        ModLogger.info("Color config path: " + PlusColorUtil.getConfigPathText());
        EventBus.subscribe(this);
    }

    @Override
    public void preInit(@NotNull Instrumentation instrumentation) {
        ModLogger.info("LunarPlusChanger pre-initializing");
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldEvent event) {
        PlusColorUtil.applyRuntimeLunarPlusColor();
    }

    @SubscribeEvent
    public void onPacketSend(PacketEvent.Send event) {
        Object packet = event.getPacket();
        if (!(packet instanceof C01PacketChatMessage)) {
            return;
        }

        C01PacketChatMessage chatPacket = (C01PacketChatMessage) packet;
        String message = chatPacket.getMessage();
        if (!PlusColorCommand.isPlusColorCommand(message)) {
            return;
        }

        event.setCancelled(true);
        PlusColorCommand.handleCommand(message);
    }
}
