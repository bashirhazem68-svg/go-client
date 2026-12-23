package go.client.mixin;

import go.client.Config;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.render.Camera.class)
public interface CameraAccessor {
    @Accessor("pos") net.minecraft.util.math.Vec3d getPosition();
}
