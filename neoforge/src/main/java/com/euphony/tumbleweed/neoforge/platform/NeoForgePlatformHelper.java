package com.euphony.tumbleweed.neoforge.platform;

import com.euphony.tumbleweed.platform.TumbleweedPlatform;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

public final class NeoForgePlatformHelper implements TumbleweedPlatform {
    @Override
    public Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }
}
