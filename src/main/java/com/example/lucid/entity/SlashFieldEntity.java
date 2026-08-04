package com.example.lucid.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

public class SlashFieldEntity extends Entity {
    public static final int LIFETIME_TICKS = 80;
    public static final double RADIUS = 3.25;
    private static final int DAMAGE_INTERVAL_TICKS = 10;
    private static final float DAMAGE_PER_PULSE = 3.0F;
    private LivingEntity owner;

    public SlashFieldEntity(EntityType<? extends SlashFieldEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void setOwner(LivingEntity owner) {
        this.owner = owner;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (this.tickCount >= LIFETIME_TICKS) {
            this.discard();
            return;
        }

        if (this.tickCount % 3 == 0) {
            this.spawnSlashParticles(serverLevel);
        }
        if (this.tickCount % DAMAGE_INTERVAL_TICKS == 0) {
            this.damageEntities(serverLevel);
        }
        if (this.tickCount % 20 == 0) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.HOSTILE, 0.3F, 0.8F + this.random.nextFloat() * 0.3F);
        }
    }

    private void spawnSlashParticles(ServerLevel level) {
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double distance = 0.45 + this.random.nextDouble() * (RADIUS - 0.45);
        double x = this.getX() + Math.cos(angle) * distance;
        double z = this.getZ() + Math.sin(angle) * distance;
        double y = this.getY() + 0.25 + this.random.nextDouble() * 1.5;
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, x, y, z, 1, 0.04, 0.1, 0.04, 0.0);
        if (this.tickCount % 6 == 0) {
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.7, this.getZ(), 1, RADIUS * 0.6, 0.35, RADIUS * 0.6, 0.01);
        }
    }

    private void damageEntities(ServerLevel level) {
        if (this.owner == null) {
            return;
        }
        AABB bounds = new AABB(
                this.getX() - RADIUS, this.getY() - 0.5, this.getZ() - RADIUS,
                this.getX() + RADIUS, this.getY() + 2.5, this.getZ() + RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, bounds, this::canDamage)) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            if (dx * dx + dz * dz <= RADIUS * RADIUS) {
                DamageSource source = this.owner instanceof Player player
                        ? this.damageSources().playerAttack(player)
                        : this.damageSources().mobAttack((Mob) this.owner);
                target.hurtServer(level, source, DAMAGE_PER_PULSE);
            }
        }
    }

    private boolean canDamage(LivingEntity target) {
        return target.isAlive()
                && target != this.owner
                && !(target instanceof WindigoEntity)
                && this.owner.canAttack(target);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
