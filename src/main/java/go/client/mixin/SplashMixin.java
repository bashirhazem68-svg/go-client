package go.client.mixin;

import go.client.Config;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Speeds up the fade after loading finishes. */
@Mixin(net.minecraft.client.gui.screen.SplashOverlay.class)
public class SplashMixin {
    @Shadow private long reloadCompleteTime;

    @Inject(method = "render", at = @At("TAIL"))
    private void go$fade(CallbackInfo ci) {
        if (Config.render(3) && reloadCompleteTime > 0) reloadCompleteTime -= 50;
    }
}
