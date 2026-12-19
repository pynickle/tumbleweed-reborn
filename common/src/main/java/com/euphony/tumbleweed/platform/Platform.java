package com.euphony.tumbleweed.platform;

import com.euphony.tumbleweed.network.AnchorPayload;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

public final class Platform {
    private Platform() {
    }

    public static Path getConfigDirectory() {
        return PlatformServices.getPlatform().getConfigDirectory();
    }

    public static void sendAnchorSync(ServerPlayer player, AnchorPayload payload) {
        PlatformServices.getPlatform().sendAnchorSync(player, payload);
    }
}
