package com.euphony.tumbleweed.mixin;

import com.euphony.tumbleweed.entity.ShootTumbleweedGoal;
import com.euphony.tumbleweed.mixin.accessor.MobAccessor;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSkeleton.class)
public class AbstractSkeletonMixin {
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void tumbleweed$registerGoals(CallbackInfo ci) {
        ((MobAccessor) this).tumbleweed$getGoalSelector()
                .addGoal(5, new ShootTumbleweedGoal((AbstractSkeleton) (Object) this));
    }
}
