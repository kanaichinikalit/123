package com.szc.mobs.client;

import com.szc.mobs.SzcMobs;
import com.szc.mobs.entity.OwlEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class OwlModel extends AnimatedGeoModel<OwlEntity> {
    @Override
    public ResourceLocation getModelResource(OwlEntity owl) {
        return new ResourceLocation(SzcMobs.MOD_ID, "geo/owl.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(OwlEntity owl) {
        String tex = owl.getVariant() == OwlEntity.VARIANT_SNOWY ? "owl_snowy" : "owl_forest";
        return new ResourceLocation(SzcMobs.MOD_ID, "textures/entity/" + tex + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(OwlEntity owl) {
        return new ResourceLocation(SzcMobs.MOD_ID, "animations/owl.animation.json");
    }
}
