package com.shmove.cat_jam.mixin;

import com.shmove.cat_jam.behaviour.JammingState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.level.Level;
import com.shmove.cat_jam.access.JammingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Cat.class)
public abstract class CatEntityMixin implements JammingEntity {

    @Unique
    private JammingState jammingState;

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At("TAIL"))
    private void init(EntityType<? extends Cat> entityType, Level world, CallbackInfo ci) {
        this.jammingState = new JammingState((Cat) (Object) this);
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void tick(CallbackInfo ci) {
        jammingState.tick();
    }

    @Override
    public JammingState cat_jam$getJammingState() {
        return jammingState;
    }

    @Override
    public boolean cat_jam$isInValidStateToJam() {
        Cat meow = (Cat) (Object) this;
        final boolean VALID_POSE = meow.isInSittingPose() || meow.isLying();
        final boolean VALID_ATTRIBUTES = meow.isTame();
        return VALID_POSE && VALID_ATTRIBUTES;
    }

}
