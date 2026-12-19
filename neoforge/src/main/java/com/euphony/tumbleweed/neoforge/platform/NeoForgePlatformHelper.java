package com.euphony.tumbleweed.neoforge.platform;

import com.euphony.tumbleweed.network.AnchorPayload;
import com.euphony.tumbleweed.platform.TumbleweedPlatform;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;

import java.nio.file.Path;

public final class NeoForgePlatformHelper implements TumbleweedPlatform {
    @Override
    public Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendAnchorSync(ServerPlayer player, AnchorPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }
}
