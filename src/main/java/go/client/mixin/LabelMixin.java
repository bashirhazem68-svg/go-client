package go.client.mixin;

import go.client.Config;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Hides the vanilla player nametag so only ours shows. */
@Mixin(net.minecraft.client.render.entity.LivingEntityRenderer.class)
public class LabelMixin {
    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true)
    private void go$label(net.minecraft.entity.LivingEntity e, double d, CallbackInfoReturnable<Boolean> cir) {
        if (Config.TAGS.on && e instanceof net.minecraft.entity.player.PlayerEntity) cir.setReturnValue(false);
    }
}
