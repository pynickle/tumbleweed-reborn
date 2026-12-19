package com.euphony.tumbleweed.entity;

import com.euphony.tumbleweed.mixin.accessor.AbstractSkeletonAccessor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumSet;
import java.util.List;

public class ShootTumbleweedGoal extends Goal {
    private static final float MAX_DISTANCE = 18.0f;
    private static final float MIN_DISTANCE = 9.0f;

    private final AbstractSkeleton mob;
    private Entity target;
    private int lookTime;

    public ShootTumbleweedGoal(AbstractSkeleton mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean isHoldingBow() {
        return mob.isHolding(stack -> stack.getItem() instanceof BowItem);
    }

    @Override
    public boolean canUse() {
        if (!isHoldingBow() || mob.getRandom().nextFloat() > 0.003F) {
            return false;
        }
        List<TumbleweedEntity> candidates = mob.level().getEntitiesOfClass(
                TumbleweedEntity.class,
                mob.getBoundingBox().inflate(MAX_DISTANCE, 3.0D, MAX_DISTANCE),
                Entity::isAlive
        );
        Entity tumbleweed = findTarget(candidates, mob, mob.getX(), mob.getEyeY(), mob.getZ());
        if (tumbleweed == null) {
            return false;
        }
        this.target = tumbleweed;
        return true;
    }

    private static Entity findTarget(List<? extends Entity> list, LivingEntity from, double x, double y, double z) {
        double minDistSqr = -1.0D;
        Entity closest = null;

        for (Entity candidate : list) {
            double distSqr = candidate.distanceToSqr(x, y, z);
            if (distSqr > MIN_DISTANCE * MIN_DISTANCE
                    && distSqr < MAX_DISTANCE * MAX_DISTANCE
                    && from.hasLineOfSight(candidate)
                    && (minDistSqr < 0.0D || distSqr < minDistSqr)) {
                closest = candidate;
                minDistSqr = distSqr;
            }
        }

        return closest;
    }

    @Override
    public boolean canContinueToUse() {
        return lookTime > 0 && target != null && target.isAlive() && isHoldingBow();
    }

    @Override
    public void start() {
        lookTime = 70;
    }

    @Override
    public void stop() {
        target = null;
        mob.setAggressive(false);
        mob.stopUsingItem();
        lookTime = 0;
    }

    private void performRangedAttack(Entity target) {
        InteractionHand bowHand = ProjectileUtil.getWeaponHoldingHand(mob, Items.BOW);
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
        lookTime--;

        if (lookTime == 60) {
            mob.setAggressive(true);
        }

        if (target != null && target.isAlive()) {
            if (lookTime == 50) {
                mob.startUsingItem(ProjectileUtil.getWeaponHoldingHand(this.mob, Items.BOW));
            }

            if (lookTime == 40) {
                performRangedAttack(target);
                mob.stopUsingItem();
            }

            this.mob.getLookControl().setLookAt(target.getX(), mob.getEyeY(), target.getZ());
        }

        if (lookTime == 30) {
            mob.setAggressive(false);
        }
    }
}
