package go.client.mixin;

import go.client.Config;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.gui.screen.Screen.class)
public class ScreenMixin {
    @Inject(method = "renderInGameBackground", at = @At("HEAD"), cancellable = true)
    private void go$tint(CallbackInfo ci) { if (Config.render(2)) ci.cancel(); }
}
