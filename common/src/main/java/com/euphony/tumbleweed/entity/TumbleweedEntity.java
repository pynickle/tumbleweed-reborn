package com.euphony.tumbleweed.entity;

import com.euphony.tumbleweed.Tumbleweed;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.List;

public class TumbleweedEntity extends Entity {
    private static final EntityDataAccessor<Integer> SIZE =
            SynchedEntityData.defineId(TumbleweedEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CUSTOM_WIND_ENABLED =
            SynchedEntityData.defineId(TumbleweedEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> CUSTOM_WIND_X =
            SynchedEntityData.defineId(TumbleweedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CUSTOM_WIND_Z =
            SynchedEntityData.defineId(TumbleweedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FADING =
            SynchedEntityData.defineId(TumbleweedEntity.class, EntityDataSerializers.BOOLEAN);

    private int age;
    public int fadeProgress;
    public int prevFadeProgress;
    private boolean persistent;
    private double windMod = 1.0;
    private int lifetime = 2 * 60 * 20;
    private float angularX;
    private float angularZ;
    public float stretch = 1.0f;
    public float prevStretch = 1.0f;
    private boolean prevVerticalCol;
    private Vec3 prevMotion = Vec3.ZERO;
    private int despawnCounter;

    public float rotOffsetX;
    public float rotOffsetY;
    public float rotOffsetZ;
    public Quaternionf quat;
    public Quaternionf prevQuat;

    public TumbleweedEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
        this.setRequiresPrecisePosition(true);
        refreshDimensions();

        if (this.level().isClientSide()) {
            initClient();
        } else if (this.level() instanceof ServerLevel) {
            applyVariationForId(getId());
        }
    }

    private void initClient() {
        this.rotOffsetX = 360.0f * level().getRandom().nextFloat();
        this.rotOffsetY = 360.0f * level().getRandom().nextFloat();
        this.rotOffsetZ = 360.0f * level().getRandom().nextFloat();
        this.quat = new Quaternionf();
        this.prevQuat = new Quaternionf();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SIZE, 2);
        builder.define(CUSTOM_WIND_ENABLED, false);
        builder.define(CUSTOM_WIND_X, 0.0f);
        builder.define(CUSTOM_WIND_Z, 0.0f);
        builder.define(FADING, false);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("Size", getSize());
        output.putBoolean("CustomWindEnabled", getCustomWindEnabled());
        output.putFloat("CustomWindX", getCustomWindX());
        output.putFloat("CustomWindZ", getCustomWindZ());
        output.putBoolean("Persistent", persistent);

        AABB bb = this.getBoundingBox();
        output.store(
                "AABB",
                Codec.DOUBLE.listOf(),
                List.of(bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ)
        );
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        input.getInt("Size").ifPresent(size -> this.entityData.set(SIZE, size));
        this.entityData.set(CUSTOM_WIND_ENABLED, input.getBooleanOr("CustomWindEnabled", false));
        this.entityData.set(CUSTOM_WIND_X, input.getFloatOr("CustomWindX", 0.0f));
        this.entityData.set(CUSTOM_WIND_Z, input.getFloatOr("CustomWindZ", 0.0f));
        this.persistent = input.getBooleanOr("Persistent", false);

        input.read("AABB", Codec.DOUBLE.listOf())
                .filter(coords -> coords.size() == 6)
                .ifPresent(coords -> setBoundingBox(new AABB(
                        coords.get(0), coords.get(1), coords.get(2),
                        coords.get(3), coords.get(4), coords.get(5)
                )));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(SIZE)) {
            refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        int size = this.getSize();
        float height = TumbleweedPhysics.hitboxSize(size);
        float width = level().isClientSide() ? TumbleweedPhysics.clientHitboxWidth(size) : height;
        return EntityDimensions.scalable(width, height);
    }

    @Override
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        applyVariationForId(id);
    }

    private void applyVariationForId(int id) {
        TumbleweedPhysics.EntityVariation variation = TumbleweedPhysics.variationForId(id);
        this.windMod = variation.windMod();
        this.lifetime = variation.lifetime();
    }

    @Override
    public void tick() {
        super.tick();

        this.prevFadeProgress = this.fadeProgress;

        if (this.level().isClientSide()) {
            preTickClient();
        }

        if (this.getVehicle() != null) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }

        if (!this.isInWater()) {
            this.setDeltaMovement(getDeltaMovement().subtract(0.0, 0.012, 0.0));
        }

        this.prevMotion = this.getDeltaMovement();
        this.move(MoverType.SELF, getDeltaMovement());

        double windX = getCustomWindEnabled() ? getCustomWindX() : TumbleweedPhysics.DEFAULT_WIND_X * windMod;
        double windZ = getCustomWindEnabled() ? getCustomWindZ() : TumbleweedPhysics.DEFAULT_WIND_Z * windMod;

        if (this.isInWater()) {
            this.setDeltaMovement(getDeltaMovement().multiply(0.95, 1.0, 0.95).add(0.0, 0.02, 0.0));
            windX = 0.0;
            windZ = 0.0;
        } else if (windX != 0.0 || windZ != 0.0) {
            this.setDeltaMovement(windX, getDeltaMovement().y, windZ);
        }

        if (this.level().isClientSide()) {
            tickClient();
        }

        if (this.onGround()) {
            double bounceY = TumbleweedPhysics.groundBounceY(prevMotion.y, windX, windZ, getSize());
            this.setDeltaMovement(getDeltaMovement().x, bounceY, getDeltaMovement().z);
        }

        this.setDeltaMovement(getDeltaMovement().multiply(0.98, 0.98, 0.98));

        collideWithNearbyEntities();

        if (!this.level().isClientSide()) {
            this.age += (horizontalCollision || isInWater()) ? 8 : 1;

            if (this.age > this.lifetime && this.fadeProgress == 0) {
                this.entityData.set(FADING, true);
            }

            tryDespawn();
        }

        if (isFading()) {
            this.fadeProgress++;
            if (this.fadeProgress > TumbleweedPhysics.FADE_TIME) {
                remove(RemovalReason.DISCARDED);
            }
        }
    }

    private void preTickClient() {
        prevStretch = stretch;
        stretch = Math.min(1.0f, stretch * 1.2f);
        this.prevQuat = new Quaternionf(this.quat);
    }

    private void tickClient() {
        if (!prevVerticalCol && verticalCollision) {
            stretch *= 0.70f;
        }
        prevVerticalCol = verticalCollision;

        float radius = getBbWidth() * 0.5f;
        if (radius > 0.0f) {
            float motionAngleX = (float) prevMotion.z / radius;
            float motionAngleZ = (float) -prevMotion.x / radius;

            if (onGround()) {
                angularX = motionAngleX;
                angularZ = motionAngleZ;
            }

            if (isInWater()) {
                angularX += motionAngleX * 0.2f;
                angularZ += motionAngleZ * 0.2f;
            }
        }

        float resistance = isInWater() ? 0.9f : 0.96f;
        angularX *= resistance;
        angularZ *= resistance;

        Quaternionf step = new Quaternionf();
        step.rotateXYZ(angularX, 0.0f, angularZ);
        step.mul(quat);
        quat = step;
    }

    private void tryDespawn() {
        if (shouldPersist()) {
            this.age = 0;
            return;
        }

        Player player = this.level().getNearestPlayer(this, -1.0);
        if (player != null
                && player.distanceToSqr(this) > (double) TumbleweedPhysics.DESPAWN_RANGE * TumbleweedPhysics.DESPAWN_RANGE) {
            this.remove(RemovalReason.UNLOADED_WITH_PLAYER);
        }
    }

    public boolean shouldPersist() {
        return persistent || getVehicle() != null;
    }

    public void tickDespawnNonEntityProcessing() {
        if (!shouldPersist()
                && tickCount > 0
                && level() instanceof ServerLevel serverLevel
                && !serverLevel.isPositionEntityTicking(blockPosition())) {
            despawnCounter++;
        } else {
            despawnCounter = 0;
        }

        if (despawnCounter > 20) {
            discard();
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.NAME_TAG) && stack.has(DataComponents.CUSTOM_NAME)) {
            if (!level().isClientSide()) {
                setCustomName(stack.getHoverName());
                persistent = true;
                stack.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurtClient(DamageSource source) {
        return !this.isInvulnerableToBase(source);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (this.isInvulnerableToBase(source)) {
            return false;
        }

        if (this.isAlive()) {
            this.remove(RemovalReason.KILLED);

            SoundEvents.GRASS.breakSound().ifPresent(sound -> this.playSound(sound, 1.0F, 0.8F));

            Entity killer = source.getEntity();
            if (killer instanceof Player player) {
                player.awardStat(Stats.ENTITY_KILLED.get(getType()));
            }

            if (Tumbleweed.config().enableDrops()
                    && (killer instanceof Player || !Tumbleweed.config().dropOnlyByPlayer())) {
                dropFromLootTable(serverLevel, source);
            }
        }

        return true;
    }

    @Nullable
    @Override
    public ItemEntity spawnAtLocation(ServerLevel level, ItemStack itemStack, Vec3 offset) {
        ItemEntity item = super.spawnAtLocation(level, itemStack, offset);
        if (item == null) {
            return null;
        }
        item.setDeltaMovement(0.0, 0.2, 0.0);
        return item;
    }

    protected void dropFromLootTable(ServerLevel serverLevel, DamageSource damageSource) {
        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(Tumbleweed.LOOT_TABLE_KEY);
        lootTable.getRandomItems(createLootParams(serverLevel, damageSource))
                .forEach(stack -> this.spawnAtLocation(serverLevel, stack));
    }

    protected LootParams createLootParams(ServerLevel serverLevel, DamageSource damageSource) {
        LootParams.Builder builder = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.THIS_ENTITY, this)
                .withParameter(LootContextParams.ORIGIN, this.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, damageSource)
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, damageSource.getEntity())
                .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, damageSource.getDirectEntity());
        if (damageSource.getEntity() instanceof Player player) {
            builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player);
        }
        return builder.create(LootContextParamSets.ENTITY);
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (attacker instanceof Player player) {
            if (this.level() instanceof ServerLevel serverLevel) {
                return this.hurtServer(serverLevel, damageSources().playerAttack(player), 0.0F);
            }
            return this.hurtClient(damageSources().playerAttack(player));
        }
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        SoundEvents.GRASS.stepSound().ifPresent(sound -> this.playSound(sound, 0.15F, 1.0F));
    }

    public boolean canTumbleweedTrample(ServerLevel serverLevel) {
        return serverLevel.getRandom().nextFloat() < 0.7F
                && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)
                && Tumbleweed.config().damageCrops();
    }

    @Override
    protected boolean repositionEntityAfterLoad() {
        return false;
    }

    private void collideWithNearbyEntities() {
        List<Entity> nearby = this.level().getEntities(
                this,
                this.getBoundingBox().inflate(0.2D, 0.0D, 0.2D),
                Entity::isPushable
        );

        for (Entity entity : nearby) {
            if (!this.level().isClientSide()
                    && entity instanceof AbstractMinecart minecart
                    && minecart.isRideable()
                    && minecart.getDeltaMovement().horizontalDistanceSqr() > 0.01D
                    && minecart.getPassengers().isEmpty()
                    && this.getVehicle() == null) {
                this.startRiding(minecart);
                this.setDeltaMovement(getDeltaMovement().add(0.0, 0.25, 0.0));
                this.syncVelocity = true;
            }

            entity.push(this);
        }
    }

    public boolean isNotColliding() {
        return this.level().isUnobstructed(this)
                && noBlockCollision()
                && !this.level().containsAnyLiquid(this.getBoundingBox());
    }

    private boolean noBlockCollision() {
        for (VoxelShape voxelShape : this.level().getBlockCollisions(this, this.getBoundingBox())) {
            if (!voxelShape.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public void setSize(int size) {
        this.entityData.set(SIZE, size);
    }

    public int getSize() {
        return this.entityData.get(SIZE);
    }

    public float getCustomWindX() {
        return this.entityData.get(CUSTOM_WIND_X);
    }

    public float getCustomWindZ() {
        return this.entityData.get(CUSTOM_WIND_Z);
    }

    public boolean getCustomWindEnabled() {
        return this.entityData.get(CUSTOM_WIND_ENABLED);
    }

    public boolean isFading() {
        return this.entityData.get(FADING);
    }
}
