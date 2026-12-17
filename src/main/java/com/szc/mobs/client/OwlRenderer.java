package com.szc.mobs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.szc.mobs.entity.OwlEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

public class OwlRenderer extends GeoEntityRenderer<OwlEntity> {
    public OwlRenderer(EntityRendererProvider.Context context) {
        super(context, new OwlModel());
        this.shadowRadius = 0.3F;
    }

    @Override
    public void render(OwlEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        poseStack.scale(0.9F, 0.9F, 0.9F);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
