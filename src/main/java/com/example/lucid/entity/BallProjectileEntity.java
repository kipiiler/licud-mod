package com.example.lucid.entity;

import com.example.lucid.LucidMod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class BallProjectileEntity extends ThrowableItemProjectile {
    public static final float VERMIN_DAMAGE = 5.0F;
    private static final DustParticleOptions BLUE_DUST = new DustParticleOptions(0x268DFF, 1.1F);

    public BallProjectileEntity(EntityType<? extends BallProjectileEntity> type, Level level) {
        super(type, level);
    }

    public BallProjectileEntity(EntityType<? extends BallProjectileEntity> type, LivingEntity owner, Level level) {
        super(type, owner, level, new ItemStack(LucidMod.BALL_PROJECTILE_ITEM.get()));
    }

    @Override
    protected Item getDefaultItem() {
        return LucidMod.BALL_PROJECTILE_ITEM.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel && this.tickCount % 2 == 0) {
            serverLevel.sendParticles(BLUE_DUST, this.getX(), this.getY(), this.getZ(),
                    2, 0.05, 0.05, 0.05, 0.0);
        }
        if (this.tickCount > 100) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        damageVermin(hitResult.getEntity());
    }

    public boolean damageVermin(Entity target) {
        if (!(target instanceof Enemy) || !(target instanceof LivingEntity living)
                || !(this.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        return living.hurtServer(serverLevel,
                this.damageSources().thrown(this, this.getOwner()), VERMIN_DAMAGE);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) this.level();
            serverLevel.sendParticles(BLUE_DUST, this.getX(), this.getY(), this.getZ(),
                    14, 0.18, 0.18, 0.18, 0.08);
            this.discard();
        }
    }
}
