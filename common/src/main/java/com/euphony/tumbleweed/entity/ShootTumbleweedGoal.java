package com.euphony.tumbleweed.entity;

import com.euphony.tumbleweed.mixin.accessor.AbstractSkeletonAccessor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class ShootTumbleweedGoal extends Goal {
    private static final float MAX_DISTANCE = 18.0f;
    private static final float MIN_DISTANCE = 9.0f;

    private final AbstractSkeleton mob;
    private TumbleweedEntity target;
    private int aimTicks;

    public ShootTumbleweedGoal(AbstractSkeleton mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Nullable
    private InteractionHand findBowHand() {
        if (mob.getMainHandItem().getItem() instanceof BowItem) {
            return InteractionHand.MAIN_HAND;
        }
        if (mob.getOffhandItem().getItem() instanceof BowItem) {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }

    @Override
    public boolean canUse() {
        if (findBowHand() == null || mob.getRandom().nextFloat() > 0.003F) {
            return false;
        }
        List<TumbleweedEntity> candidates = mob.level().getEntitiesOfClass(
                TumbleweedEntity.class,
                mob.getBoundingBox().inflate(MAX_DISTANCE, 3.0D, MAX_DISTANCE),
                Entity::isAlive
        );
        TumbleweedEntity tumbleweed = findTarget(candidates);
        if (tumbleweed == null) {
            return false;
        }
        this.target = tumbleweed;
        return true;
    }

    @Nullable
    private TumbleweedEntity findTarget(List<TumbleweedEntity> candidates) {
        double minDistSqr = -1.0D;
        TumbleweedEntity closest = null;
        double x = mob.getX();
        double y = mob.getEyeY();
        double z = mob.getZ();

        for (TumbleweedEntity candidate : candidates) {
            double distSqr = candidate.distanceToSqr(x, y, z);
            if (distSqr > MIN_DISTANCE * MIN_DISTANCE
                    && distSqr < MAX_DISTANCE * MAX_DISTANCE
                    && mob.hasLineOfSight(candidate)
                    && (minDistSqr < 0.0D || distSqr < minDistSqr)) {
                closest = candidate;
                minDistSqr = distSqr;
            }
        }

        return closest;
    }

    @Override
    public boolean canContinueToUse() {
        return aimTicks > 0 && target != null && target.isAlive() && findBowHand() != null;
    }

    @Override
    public void start() {
        aimTicks = 70;
    }

    @Override
    public void stop() {
        target = null;
        mob.setAggressive(false);
        mob.stopUsingItem();
        aimTicks = 0;
    }

    private void performRangedAttack(TumbleweedEntity target, InteractionHand bowHand) {
        ItemStack bowStack = mob.getItemInHand(bowHand);
        ItemStack arrowStack = mob.getProjectile(bowStack);
        AbstractArrow arrow = ((AbstractSkeletonAccessor) mob).tumbleweed$invokeGetArrow(arrowStack, 0.1f, bowStack);
        double dx = target.getX() - mob.getX();
        double dy = target.getY(0.3D) - arrow.getY();
        double dz = target.getZ() - mob.getZ();
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        arrow.shoot(dx, dy + horizontalDist * 0.2F, dz, 1.6F, 1.0F);
        mob.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (mob.getRandom().nextFloat() * 0.4F + 0.8F));
        mob.level().addFreshEntity(arrow);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        aimTicks--;

        if (aimTicks == 60) {
            mob.setAggressive(true);
        }

        InteractionHand bowHand = findBowHand();
        if (target != null && target.isAlive() && bowHand != null) {
            if (aimTicks == 50) {
                mob.startUsingItem(bowHand);
            }

            if (aimTicks == 40) {
                performRangedAttack(target, bowHand);
                mob.stopUsingItem();
            }

            this.mob.getLookControl().setLookAt(target.getX(), mob.getEyeY(), target.getZ());
        }

        if (aimTicks == 30) {
            mob.setAggressive(false);
        }
    }
}
