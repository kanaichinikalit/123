package com.szc.mobs.world;

import com.szc.mobs.SzcMobs;
import com.szc.mobs.entity.MimicEntity;
import com.szc.mobs.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * No dia DAY do mundo (o número que o comando /time query day mostra) há CHANCE de o Imitador aparecer
 * (como stalker) a uns 32-48 blocos de um jogador. O sorteio é feito uma única vez.
 */
@Mod.EventBusSubscriber(modid = SzcMobs.MOD_ID)
public class MimicDayEvents {
    public static final long DAY = 5L;
    public static final float CHANCE = 0.20F;

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 100 != 0) {
            return;
        }
        ServerLevel overworld = server.overworld();
        if (overworld.getDayTime() / 24000L != DAY) {
            return;
        }
        MimicSpawnData data = MimicSpawnData.get(overworld);
        if (data.isRolled()) {
            return;
        }
        List<ServerPlayer> players = new ArrayList<>();
        for (ServerPlayer player : overworld.players()) {
            if (!player.isSpectator()) {
                players.add(player);
            }
        }
        if (players.isEmpty()) {
            return;
        }
        data.setRolled();
        if (overworld.random.nextFloat() >= CHANCE) {
            return;
        }
        ServerPlayer chosen = players.get(overworld.random.nextInt(players.size()));
        for (int i = 0; i < 12; i++) {
            double angle = overworld.random.nextDouble() * Math.PI * 2.0D;
            double dist = 32.0D + overworld.random.nextDouble() * 16.0D;
            int x = (int) (chosen.getX() + Math.cos(angle) * dist);
            int z = (int) (chosen.getZ() + Math.sin(angle) * dist);
            int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            BlockPos below = pos.below();
            if (overworld.getBlockState(below).isFaceSturdy(overworld, below, Direction.UP)
                    && overworld.getBlockState(pos).isAir()) {
                MimicEntity mimic = ModEntities.MIMIC.get().create(overworld);
                if (mimic != null) {
                    mimic.moveTo(x + 0.5D, y, z + 0.5D, overworld.random.nextFloat() * 360.0F, 0.0F);
                    mimic.setSkinUuid(chosen.getUUID());
                    overworld.addFreshEntity(mimic);
                }
                return;
            }
        }
    }
}
