package com.euphony.tumbleweed.fabric.platform;

import com.euphony.tumbleweed.platform.TumbleweedPlatform;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public final class FabricPlatformHelper implements TumbleweedPlatform {
    @Override
    public Path getConfigDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
