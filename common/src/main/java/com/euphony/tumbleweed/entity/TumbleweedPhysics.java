package com.euphony.tumbleweed.entity;

import java.util.Random;

public final class TumbleweedPhysics {
    public static final int FADE_TIME = 4 * 20;
    public static final int DESPAWN_RANGE = 160;
    public static final float BASE_SIZE = 3.0f / 4.0f;
    public static final float SIZE_STEP = 1.0f / 8.0f;
    public static final float CLIENT_WIDTH_EPSILON = 1.0f / 1024.0f;
    public static final double DEFAULT_WIND_X = -1.0 / 16.0;
    public static final double DEFAULT_WIND_Z = -1.0 / 16.0;
    private static final double STRONG_WIND_THRESHOLD_SQR = 0.05 * 0.05;
    private static final double QUANTIZE_SCALE = 4096.0;

    private TumbleweedPhysics() {
    }

    public record EntityVariation(double windMod, int lifetime) {
    }

    public static float hitboxSize(int size) {
        return BASE_SIZE + size * SIZE_STEP;
    }

    public static float clientHitboxWidth(int size) {
        return hitboxSize(size) - CLIENT_WIDTH_EPSILON;
    }

    public static float renderScale(int size) {
        return 1.0f + size * SIZE_STEP;
    }

    public static EntityVariation variationForId(int entityId) {
        Random rand = new Random(entityId);
        double windMod = 1.05 - 0.1 * rand.nextDouble();
        int lifetime = 2 * 60 * 20 + rand.nextInt(200);
        return new EntityVariation(windMod, lifetime);
    }

    public static double groundBounceY(double prevMotionY, double windX, double windZ, int size) {
        double elasticBounce = -prevMotionY * 0.7;
        if (windX * windX + windZ * windZ >= STRONG_WIND_THRESHOLD_SQR) {
            return Math.max(elasticBounce, 0.24 - Math.abs(size) * 0.02);
        }
        return elasticBounce;
    }

    public static float fadeAlpha(int prevFadeProgress, int fadeProgress, float partialTicks) {
        float interpolated = prevFadeProgress + (fadeProgress - prevFadeProgress) * partialTicks;
        float alpha = 1.0f - interpolated / (float) FADE_TIME;
        return Math.max(0.0f, Math.min(1.0f, alpha));
    }

    public static double quantizeAnchorCoord(double coord) {
        return Math.round(coord * QUANTIZE_SCALE) / QUANTIZE_SCALE;
    }
}
