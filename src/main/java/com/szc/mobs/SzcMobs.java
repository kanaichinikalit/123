package com.szc.mobs;

import com.mojang.logging.LogUtils;
import com.szc.mobs.registry.ModEntities;
import com.szc.mobs.registry.ModItems;
import com.szc.mobs.registry.ModSounds;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import software.bernie.geckolib3.GeckoLib;

@Mod(SzcMobs.MOD_ID)
public class SzcMobs {
    public static final String MOD_ID = "szc_mobs";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SzcMobs() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        GeckoLib.initialize();
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        LOGGER.info("SZC Mobs carregado");
    }
}
