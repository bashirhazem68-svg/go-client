package go.client.mixin;

import go.client.Config;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.render.GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void go$hurt(CallbackInfo ci) { if (Config.render(0)) ci.cancel(); }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void go$bob(CallbackInfo ci) { if (Config.NOBOUNCE.on) ci.cancel(); }
}
