package com.euphony.tumbleweed.fabric.platform;

import com.euphony.tumbleweed.network.AnchorPayload;
import com.euphony.tumbleweed.platform.TumbleweedPlatform;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

public final class FabricPlatformHelper implements TumbleweedPlatform {
    @Override
    public Path getConfigDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void sendAnchorSync(ServerPlayer player, AnchorPayload payload) {
        if (ServerPlayNetworking.canSend(player, AnchorPayload.TYPE)) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
