package com.szc.mobs.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Guarda se o sorteio do Imitador já foi feito (para não repetir ao recarregar o mundo). */
public class MimicSpawnData extends SavedData {
    private boolean rolled;

    public static MimicSpawnData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(MimicSpawnData::load, MimicSpawnData::new, "szc_mobs_mimic");
    }

    public static MimicSpawnData load(CompoundTag tag) {
        MimicSpawnData data = new MimicSpawnData();
        data.rolled = tag.getBoolean("Rolled");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Rolled", this.rolled);
        return tag;
    }

    public boolean isRolled() {
        return this.rolled;
    }

    public void setRolled() {
        this.rolled = true;
        this.setDirty();
    }
}
