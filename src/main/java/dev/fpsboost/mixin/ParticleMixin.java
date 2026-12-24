package dev.fpsboost.mixin;

import dev.fpsboost.Culling;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class ParticleMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void fpsboost$limit(CallbackInfo ci) {
        if (Culling.dropParticle()) {
            ci.cancel();
        }
    }
}
