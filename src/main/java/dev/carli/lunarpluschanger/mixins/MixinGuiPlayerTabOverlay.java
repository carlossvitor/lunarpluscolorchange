package dev.carli.lunarpluschanger.mixins;

import dev.carli.lunarpluschanger.util.PlusColorUtil;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetworkPlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiPlayerTabOverlay.class)
public class MixinGuiPlayerTabOverlay {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void lunarpluschanger$recolorTabName(NetworkPlayerInfo playerInfo, CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(PlusColorUtil.recolorTabName(playerInfo, cir.getReturnValue()));
    }
}
