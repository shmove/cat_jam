package com.shmove.cat_jam.mixin;

import com.shmove.cat_jam.access.JammingEntityModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.animal.feline.AbstractFelineModel;
import net.minecraft.client.renderer.entity.state.FelineRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(AbstractFelineModel.class)
public abstract class FelineEntityModelMixin<T extends FelineRenderState> extends EntityModel<T> implements JammingEntityModel {

    @Shadow
    protected ModelPart head;

    protected FelineEntityModelMixin(ModelPart root) {
        super(root);
    }

    @Override
    public ModelPart cat_jam$getHead() {
        return head;
    }

    @Override
    public float cat_jam$getInitialHeadPivotY() {
        return head.y; // Cat head pivots are reset every frame
    }

}
