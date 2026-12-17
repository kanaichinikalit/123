package com.szc.mobs.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/** Descobre a skin (e se é braço fino) de um jogador pelo UUID. */
public class SkinHelper {
    private static PlayerInfo info(UUID id) {
        if (id == null) {
            return null;
        }
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection == null ? null : connection.getPlayerInfo(id);
    }

    public static ResourceLocation skinOf(UUID id) {
        PlayerInfo info = info(id);
        if (info != null) {
            return info.getSkinLocation();
        }
        return id == null ? DefaultPlayerSkin.getDefaultSkin() : DefaultPlayerSkin.getDefaultSkin(id);
    }

    public static boolean isSlim(UUID id) {
        PlayerInfo info = info(id);
        if (info != null) {
            return "slim".equals(info.getModelName());
        }
        return id != null && "slim".equals(DefaultPlayerSkin.getSkinModelName(id));
    }
}
