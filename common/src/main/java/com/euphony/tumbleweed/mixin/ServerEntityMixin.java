package com.euphony.tumbleweed.mixin;

import com.euphony.tumbleweed.entity.TumbleweedEntity;
import com.euphony.tumbleweed.entity.TumbleweedPhysics;
import com.euphony.tumbleweed.network.AnchorPayload;
import com.euphony.tumbleweed.platform.Platform;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

// Workaround for MC-170907 entity delta-position drift on 1.21.1 (see docs/adr/0002)
@Mixin(ServerEntity.class)
public class ServerEntityMixin {
    @Final
    @Shadow
    private Entity entity;

    @Final
    @Shadow
    private VecDeltaCodec positionCodec;

    @Shadow
    private int tickCount;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void tumbleweed$onInit(
            ServerLevel level,
            Entity entity,
            int updateInterval,
            boolean trackDelta,
            Consumer<Packet<?>> broadcast,
            CallbackInfo ci
    ) {
        if (entity instanceof TumbleweedEntity) {
            this.tickCount = updateInterval;
            this.positionCodec.setBase(tumbleweed$quantize(this.positionCodec.getBase()));
        }
    }

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void tumbleweed$beforeSendChanges(CallbackInfo ci) {
        if (this.entity instanceof TumbleweedEntity) {
            this.positionCodec.setBase(tumbleweed$quantize(this.positionCodec.getBase()));
        }
    }

    @Inject(method = "addPairing", at = @At("RETURN"))
    private void tumbleweed$afterAddPairing(ServerPlayer player, CallbackInfo ci) {
        if (this.entity instanceof TumbleweedEntity) {
            Vec3 quantizedBase = tumbleweed$quantize(this.positionCodec.getBase());
            this.positionCodec.setBase(quantizedBase);
            Platform.sendAnchorSync(player, new AnchorPayload(this.entity.getId(), quantizedBase));
        }
    }

    @Unique
    private static Vec3 tumbleweed$quantize(Vec3 position) {
        return new Vec3(
                TumbleweedPhysics.quantizeAnchorCoord(position.x),
                TumbleweedPhysics.quantizeAnchorCoord(position.y),
                TumbleweedPhysics.quantizeAnchorCoord(position.z)
        );
    }
}
