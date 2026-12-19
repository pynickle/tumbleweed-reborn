package com.euphony.tumbleweed.mixin.accessor;

import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractSkeleton.class)
public interface AbstractSkeletonAccessor {
    @Invoker("getArrow")
    AbstractArrow tumbleweed$invokeGetArrow(ItemStack arrow, float velocity, @Nullable ItemStack weapon);
}
