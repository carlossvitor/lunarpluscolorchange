package dev.carli.lunarpluschanger.mixins;

import dev.carli.lunarpluschanger.util.PlusColorUtil;
import net.minecraft.client.entity.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class MixinAbstractClientPlayer {
    @Inject(method = "getDisplayNameString", at = @At("RETURN"), cancellable = true)
    private void lunarpluschanger$recolorDisplayName(CallbackInfoReturnable<String> cir) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        cir.setReturnValue(PlusColorUtil.recolorNametag(self, cir.getReturnValue()));
    }
}
