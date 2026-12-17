package com.szc.mobs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.szc.mobs.entity.MimicEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

/** Desenha a forma verdadeira (GeckoLib). */
public class MimicGeoRenderer extends GeoEntityRenderer<MimicEntity> {
    public MimicGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new MimicGeoModel());
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(MimicEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        poseStack.scale(1.0F, 1.0F, 1.0F);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
