package com.euphony.tumbleweed.client;

import com.euphony.tumbleweed.network.AnchorPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class TumbleweedClientHandlers {
    private TumbleweedClientHandlers() {
    }

    public static void handleAnchorSync(AnchorPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Entity entity = minecraft.level.getEntity(payload.entityId());
        if (entity != null) {
            entity.syncPacketPositionCodec(payload.x(), payload.y(), payload.z());
        }
    }
}
