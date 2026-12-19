package com.euphony.tumbleweed.mixin;

import com.euphony.tumbleweed.entity.TumbleweedEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmBlock.class)
public class FarmBlockMixin {
    @Inject(method = "fallOn", at = @At("HEAD"))
    private void tumbleweed$fallOn(
            Level level,
            BlockState state,
            BlockPos pos,
            Entity entity,
            float fallDistance,
            CallbackInfo ci
    ) {
        if (!level.isClientSide && entity instanceof TumbleweedEntity tumbleweed && tumbleweed.canTumbleweedTrample()) {
            FarmBlock.turnToDirt(entity, state, level, pos);
        }
    }
}
