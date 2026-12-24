package dev.fpsboost.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.fpsboost.Culling;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void fpsboost$cull(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) Entity entity) {
        if (Culling.hideEntity(entity)) {
            cir.setReturnValue(false);
        }
    }
}
