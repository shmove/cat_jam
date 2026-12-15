package com.shmove.cat_jam.mixin;

import com.shmove.cat_jam.access.JammingEntity;
import com.shmove.cat_jam.access.JammingEntityRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void updateRenderState(T livingEntity, S livingEntityRenderState, float tickDelta, CallbackInfo ci) {
        if (!(livingEntity instanceof JammingEntity meowmix)) return;
        if (!(livingEntityRenderState instanceof JammingEntityRenderState meowrender)) throw new IllegalArgumentException("Cannot update render state of a JammingEntity without an accessible JammingEntityRenderState!");
        meowrender.cat_jam$setInValidStateToJam(meowmix.cat_jam$isInValidStateToJam());
        meowrender.cat_jam$setNodAnimationProgress(meowmix.cat_jam$getJammingState().getNodTick() + tickDelta);
        meowrender.cat_jam$setSlightNodAnimationProgress(meowmix.cat_jam$getJammingState().getSlightNodTick() + tickDelta);
    }

}
