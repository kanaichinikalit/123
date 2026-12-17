package com.szc.mobs.event;

import com.szc.mobs.SzcMobs;
import com.szc.mobs.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A coruja só sai do ombro quando o jogador cai pelo menos FALL_LIMIT blocos.
 * (O jogo normal solta o bicho do ombro com queda bem menor; aqui seguramos a queda pequena.)
 */
@Mod.EventBusSubscriber(modid = SzcMobs.MOD_ID)
public class ForgeEvents {
    public static final float FALL_LIMIT = 2.0F;
    private static final Map<UUID, Float> STASH = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side != LogicalSide.SERVER) {
            return;
        }
        Player player = event.player;
        if (event.phase == TickEvent.Phase.START) {
            if (player.fallDistance > 0.5F && player.fallDistance < FALL_LIMIT && hasOwlOnShoulder(player)) {
                STASH.put(player.getUUID(), player.fallDistance);
                player.fallDistance = 0.0F;
            }
        } else {
            Float saved = STASH.remove(player.getUUID());
            if (saved != null && !player.isOnGround()) {
                player.fallDistance = saved;
            }
        }
    }

    private static boolean hasOwlOnShoulder(Player player) {
        String id = ModEntities.OWL.getId().toString();
        CompoundTag left = player.getShoulderEntityLeft();
        CompoundTag right = player.getShoulderEntityRight();
        return id.equals(left.getString("id")) || id.equals(right.getString("id"));
    }
}
