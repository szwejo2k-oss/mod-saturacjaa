package pl.kolory.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.kolory.Effect;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // po narysowaniu swiata, przed HUD i menu
    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void kolory$apply(DeltaTracker delta, CallbackInfo ci) {
        Effect.apply();
    }
}
