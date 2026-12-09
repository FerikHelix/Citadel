package com.github.alexthe666.citadel.client.model.basic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import java.util.List;
import java.util.Map;

public abstract class BasicEntityModel<T extends EntityRenderState> extends EntityModel<T> {
    public int textureWidth = 64;
    public int textureHeight = 32;

    protected BasicEntityModel() {
        super(new ModelPart(List.of(), Map.of()), RenderTypes::entityCutout);
    }

    /**
     * Citadel models build their geometry from {@link BasicModelPart}s rather than a
     * vanilla {@link ModelPart} tree, so they render through this method instead of
     * the (now final) {@link net.minecraft.client.model.Model#renderToBuffer}.
     */
    public void renderToBufferCustom(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLightIn, int packedOverlayIn, int color) {
        this.parts().forEach((part) -> part.render(poseStack, vertexConsumer, packedLightIn, packedOverlayIn, color));
    }

    public abstract Iterable<BasicModelPart> parts();
}
