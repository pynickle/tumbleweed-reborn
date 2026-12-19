package com.euphony.tumbleweed.platform;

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
}
