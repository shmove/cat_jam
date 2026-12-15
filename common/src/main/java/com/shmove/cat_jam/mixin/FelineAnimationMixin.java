package com.shmove.cat_jam.mixin;

import com.shmove.cat_jam.access.JammingEntityModel;
import com.shmove.cat_jam.access.JammingEntityRenderState;
import com.shmove.cat_jam.animation.Animator;
import net.minecraft.client.model.animal.feline.AdultFelineModel;
import net.minecraft.client.model.animal.feline.BabyFelineModel;
import net.minecraft.client.renderer.entity.state.FelineRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// LivingEntityRenderer no longer calls setupAnim on the main model itself; the model is posed later,
// when the submitted model is drawn. The head animation therefore runs at the end of the feline models' setupAnim.
@Mixin({AdultFelineModel.class, BabyFelineModel.class})
public abstract class FelineAnimationMixin {

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/FelineRenderState;)V", at = @At("TAIL"))
    private void animateHead(FelineRenderState state, CallbackInfo ci) {
        if (!(state instanceof JammingEntityRenderState meowrender)) return;
        Animator.animateHead(meowrender, (JammingEntityModel) this);
    }

}
