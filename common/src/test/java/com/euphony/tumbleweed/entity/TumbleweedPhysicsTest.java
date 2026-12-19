package com.euphony.tumbleweed.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TumbleweedPhysicsTest {

    @Test
    void hitboxSizeAndRenderScaleMatchOriginalFormula() {
        assertEquals(0.5f, TumbleweedPhysics.hitboxSize(-2), 1e-6f);
        assertEquals(0.75f, TumbleweedPhysics.hitboxSize(0), 1e-6f);
        assertEquals(1.0f, TumbleweedPhysics.hitboxSize(2), 1e-6f);

        assertEquals(1.0f - (1.0f / 1024.0f), TumbleweedPhysics.clientHitboxWidth(2), 1e-7f);

        assertEquals(0.75f, TumbleweedPhysics.renderScale(-2), 1e-6f);
        assertEquals(1.0f, TumbleweedPhysics.renderScale(0), 1e-6f);
        assertEquals(1.25f, TumbleweedPhysics.renderScale(2), 1e-6f);
    }

    @Test
    void variationForIdIsDeterministicAndWithinExpectedBounds() {
        TumbleweedPhysics.EntityVariation first = TumbleweedPhysics.variationForId(42);
        TumbleweedPhysics.EntityVariation second = TumbleweedPhysics.variationForId(42);

        assertEquals(first, second);
        for (int id = -20; id <= 20; id++) {
            TumbleweedPhysics.EntityVariation v = TumbleweedPhysics.variationForId(id);
            assertTrue(v.windMod() >= 0.95 && v.windMod() <= 1.05, "windMod out of bounds: " + v.windMod());
            assertTrue(v.lifetime() >= 2400 && v.lifetime() < 2600, "lifetime out of bounds: " + v.lifetime());
        }
    }

    @Test
    void groundBounceUsesMinimumWindLiftWhenWindIsStrong() {
        double strongWindBounce = TumbleweedPhysics.groundBounceY(-0.05, -0.0625, -0.0625, 2);
        assertEquals(0.20, strongWindBounce, 1e-6);

        double fastFallBounce = TumbleweedPhysics.groundBounceY(-0.5, -0.0625, -0.0625, 2);
        assertEquals(0.35, fastFallBounce, 1e-6);

        double calmWindBounce = TumbleweedPhysics.groundBounceY(-0.1, 0.0, 0.0, 2);
        assertEquals(0.07, calmWindBounce, 1e-6);
    }

    @Test
    void fadeAlphaInterpolatesSmoothlyAndNeverLeavesUnitInterval() {
        assertEquals(1.0f, TumbleweedPhysics.fadeAlpha(0, 0, 0.5f), 1e-6f);
        assertEquals(0.5f, TumbleweedPhysics.fadeAlpha(39, 41, 0.5f), 1e-6f);
        assertEquals(0.0f, TumbleweedPhysics.fadeAlpha(80, 81, 0.5f), 1e-6f);
        assertEquals(1.0f, TumbleweedPhysics.fadeAlpha(-2, -1, 0.5f), 1e-6f);
    }

    @Test
    void quantizeAnchorCoordRoundsTo4096Grid() {
        assertEquals(1.0, TumbleweedPhysics.quantizeAnchorCoord(1.0), 1e-12);
        assertEquals(1.0, TumbleweedPhysics.quantizeAnchorCoord(1.0 + 0.4 / 4096.0), 1e-12);
        assertEquals(1.0 + 1.0 / 4096.0, TumbleweedPhysics.quantizeAnchorCoord(1.0 + 0.6 / 4096.0), 1e-12);
        assertEquals(-1.0, TumbleweedPhysics.quantizeAnchorCoord(-1.0 - 0.1 / 4096.0), 1e-12);
        assertEquals(-1.0 - 1.0 / 4096.0, TumbleweedPhysics.quantizeAnchorCoord(-1.0 - 0.6 / 4096.0), 1e-12);
    }
}
