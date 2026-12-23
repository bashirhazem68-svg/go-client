package go.client.mixin;

import go.client.Config;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.MinecraftClient.class)
public interface ClientAccessor {
    @Accessor("itemUseCooldown") int getItemUseCooldown();
    @Accessor("itemUseCooldown") void setItemUseCooldown(int value);
}
