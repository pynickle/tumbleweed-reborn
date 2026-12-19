package com.euphony.tumbleweed.mixin;

import com.euphony.tumbleweed.entity.TumbleweedEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmlandBlock.class)
public class FarmlandBlockMixin {
    @Inject(method = "fallOn", at = @At("HEAD"))
    private void tumbleweed$fallOn(
            Level level,
            BlockState state,
            BlockPos pos,
            Entity entity,
            double fallDistance,
            CallbackInfo ci
    ) {
        if (level instanceof ServerLevel serverLevel
                && entity instanceof TumbleweedEntity tumbleweed
                && tumbleweed.canTumbleweedTrample(serverLevel)) {
            ((FarmlandBlock) (Object) this).turnToBaseBlock(entity, state, level, pos);
        }
    }
}
