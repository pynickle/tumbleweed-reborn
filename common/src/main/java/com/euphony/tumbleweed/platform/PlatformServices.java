package com.euphony.tumbleweed.platform;

import java.util.ServiceLoader;

public final class PlatformServices {
    private static final TumbleweedPlatform PLATFORM = ServiceLoader.load(TumbleweedPlatform.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No Tumbleweed platform service found"));

    private PlatformServices() {
    }

    public static TumbleweedPlatform getPlatform() {
        return PLATFORM;
    }
}
