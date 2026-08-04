package com.example.lucid.entity;

import com.example.lucid.LucidMod;
import com.example.lucid.progression.BloomingSystem;

import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class GrapplingHookEntity extends ThrowableProjectile {
    private static final EntityDataAccessor<Boolean> DATA_ANCHORED = SynchedEntityData.defineId(
            GrapplingHookEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ANCHOR_FACE = SynchedEntityData.defineId(
            GrapplingHookEntity.class, EntityDataSerializers.INT);
    private static final int MAX_LIFETIME = 20 * 20;
    private static final double MAX_DISTANCE = 96.0;

    public GrapplingHookEntity(EntityType<? extends GrapplingHookEntity> type, Level level) {
        super(type, level);
    }

    public GrapplingHookEntity(EntityType<? extends GrapplingHookEntity> type, Level level, LivingEntity owner) {
        this(type, level);
        this.setOwner(owner);
        Vec3 look = owner.getLookAngle();
        this.setPos(owner.getX() + look.x * 0.45, owner.getEyeY() - 0.2 + look.y * 0.45, owner.getZ() + look.z * 0.45);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        entityData.define(DATA_ANCHORED, false);
        entityData.define(DATA_ANCHOR_FACE, -1);
    }

    @Override
    protected double getDefaultGravity() {
        return isAnchored() ? 0.0 : 0.015;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return false;
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        // The hook passes through entities and only anchors to solid blocks.
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        Direction face = hitResult.getDirection();
        this.setPos(hitResult.getLocation().add(face.getUnitVec3().scale(0.27)));
        this.setDeltaMovement(Vec3.ZERO);
        this.getEntityData().set(DATA_ANCHOR_FACE, face.get3DDataValue());
        this.getEntityData().set(DATA_ANCHORED, true);
    }

    @Override
    public void tick() {
        super.tick();
        Entity owner = this.getOwner();
        double maxDistance = MAX_DISTANCE;
        if (owner instanceof net.minecraft.world.entity.player.Player player) {
            maxDistance += BloomingSystem.grappleLevel(player) * 16.0;
        }
        if (owner == null || !owner.isAlive() || this.tickCount > MAX_LIFETIME || this.distanceToSqr(owner) > maxDistance * maxDistance) {
            this.discard();
            return;
        }

        if (!(owner instanceof LivingEntity livingOwner)
                || (!livingOwner.getMainHandItem().is(LucidMod.GRAPPLING_GUN.get())
                        && !livingOwner.getOffhandItem().is(LucidMod.GRAPPLING_GUN.get()))) {
            this.discard();
            return;
        }

        if (isAnchored()) {
            this.setDeltaMovement(Vec3.ZERO);
            if (!this.level().isClientSide()) {
                pullOwner(livingOwner);
            }
        }
    }

    private void pullOwner(LivingEntity owner) {
        Vec3 target = this.position().subtract(owner.position());
        double distance = target.length();
        if (distance < 2.2) {
            return;
        }

        int surge = owner instanceof net.minecraft.world.entity.player.Player player
                ? BloomingSystem.grappleLevel(player)
                : 0;
        double strength = Math.min(0.42 + surge * 0.04, 0.12 + surge * 0.02 + distance * 0.018);
        Vec3 pull = target.normalize().scale(strength);
        Vec3 movement = owner.getDeltaMovement().scale(0.88).add(pull);
        owner.setDeltaMovement(movement);
        owner.hurtMarked = true;
        owner.resetFallDistance();
    }

    public boolean isAnchored() {
        return this.getEntityData().get(DATA_ANCHORED);
    }

    public Vec3 getHookDirection() {
        int faceId = this.getEntityData().get(DATA_ANCHOR_FACE);
        if (isAnchored() && faceId >= 0) {
            return Direction.from3DDataValue(faceId).getUnitVec3().scale(-1.0);
        }
        Vec3 movement = this.getDeltaMovement();
        return movement.lengthSqr() > 1.0E-6 ? movement.normalize() : new Vec3(0.0, 0.0, 1.0);
    }

    public boolean isOwnedBy(Entity entity) {
        return this.getOwner() == entity;
    }

    public void retract() {
        this.discard();
    }

    public ItemStack getGunStack() {
        return new ItemStack(LucidMod.GRAPPLING_GUN.get());
    }
}
