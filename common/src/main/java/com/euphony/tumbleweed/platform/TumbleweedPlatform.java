package com.euphony.tumbleweed.platform;

import com.euphony.tumbleweed.network.AnchorPayload;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

public interface TumbleweedPlatform {
    Path getConfigDirectory();

    void sendAnchorSync(ServerPlayer player, AnchorPayload payload);
}
