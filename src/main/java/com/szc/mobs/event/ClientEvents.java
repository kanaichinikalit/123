package com.szc.mobs.event;

import com.szc.mobs.SzcMobs;
import com.szc.mobs.client.MimicRenderer;
import com.szc.mobs.client.OwlOnShoulderLayer;
import com.szc.mobs.client.OwlRenderer;
import com.szc.mobs.client.OwlShoulderModel;
import com.szc.mobs.registry.ModEntities;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SzcMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.OWL.get(), OwlRenderer::new);
        event.registerEntityRenderer(ModEntities.MIMIC.get(), MimicRenderer::new);
    }

    @SubscribeEvent
    public static void onLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(OwlShoulderModel.LAYER, OwlShoulderModel::createLayer);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        PlayerRenderer normal = event.getSkin("default");
        if (normal != null) {
            normal.addLayer(new OwlOnShoulderLayer(normal, event.getEntityModels()));
        }
        PlayerRenderer slim = event.getSkin("slim");
        if (slim != null) {
            slim.addLayer(new OwlOnShoulderLayer(slim, event.getEntityModels()));
        }
    }
}
