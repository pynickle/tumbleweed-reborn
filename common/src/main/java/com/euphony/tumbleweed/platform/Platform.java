package com.euphony.tumbleweed.platform;

import com.euphony.tumbleweed.network.AnchorPayload;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;
import java.util.ServiceLoader;

public final class Platform {
    private static final TumbleweedPlatform PLATFORM = ServiceLoader.load(TumbleweedPlatform.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No Tumbleweed platform service found"));

    private Platform() {
    }

    public static Path getConfigDirectory() {
        return PLATFORM.getConfigDirectory();
    }

    public static void sendAnchorSync(ServerPlayer player, AnchorPayload payload) {
        PLATFORM.sendAnchorSync(player, payload);
    }
}
