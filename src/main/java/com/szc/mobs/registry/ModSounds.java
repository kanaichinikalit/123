package com.szc.mobs.registry;

import com.szc.mobs.SzcMobs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SzcMobs.MOD_ID);

    public static final RegistryObject<SoundEvent> OWL_AMBIENT = register("owl.ambient");
    public static final RegistryObject<SoundEvent> OWL_HURT = register("owl.hurt");
    public static final RegistryObject<SoundEvent> OWL_DEATH = register("owl.death");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> new SoundEvent(new ResourceLocation(SzcMobs.MOD_ID, name)));
    }
}
