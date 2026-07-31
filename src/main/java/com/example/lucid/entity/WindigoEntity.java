package com.example.lucid.entity;

import java.util.EnumSet;

import com.example.lucid.LucidMod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class WindigoEntity extends Monster {
    private static final double BASE_MAX_HEALTH = 48.0;
    private static final double SCALE_PER_KILL = 0.08;
    private static final double MAX_SCALE = 2.5;
    private static final float KILL_HEAL_AMOUNT = 12.0F;
    private static final EntityDataAccessor<Boolean> DATA_DASHING =
            SynchedEntityData.defineId(WindigoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_DASH_START_TICK =
            SynchedEntityData.defineId(WindigoEntity.class, EntityDataSerializers.INT);
    private int dashCooldown;
    private int distantRoarCooldown;
    private int aggroSoundCooldown;
    private boolean wasTargetingPlayer;

    public WindigoEntity(EntityType<? extends WindigoEntity> type, Level level) {
        super(type, level);
        this.xpReward = 15;
        this.distantRoarCooldown = 800 + this.random.nextInt(1001);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, BASE_MAX_HEALTH)
                .add(Attributes.ARMOR, 5.0)
                .add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.8)
                .add(Attributes.JUMP_STRENGTH, 0.9)
                .add(Attributes.MOVEMENT_SPEED, 0.38)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35);
    }

    public static boolean checkSpawnRules(
            EntityType<? extends Monster> type,
            LevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random) {
        boolean passesNaturalRarity = spawnReason != EntitySpawnReason.NATURAL || random.nextInt(10) == 0;
        return passesNaturalRarity
                && Monster.checkAnyLightMonsterSpawnRules(type, level, spawnReason, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_DASHING, false);
        entityData.define(DATA_DASH_START_TICK, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WindigoDashGoal(this));
        this.goalSelector.addGoal(1, new WindigoObstacleJumpGoal(this));
        this.goalSelector.addGoal(2, new WindigoPursuitGoal(this));
        this.goalSelector.addGoal(5, new WideWanderGoal(this));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
                this, LivingEntity.class, true, (target, level) -> !(target instanceof WindigoEntity)));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                this, WindigoEntity.class, true, (target, level) -> target != this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (this.dashCooldown > 0) {
                this.dashCooldown--;
            }
            if (this.distantRoarCooldown > 0) {
                this.distantRoarCooldown--;
            }
            if (this.aggroSoundCooldown > 0) {
                this.aggroSoundCooldown--;
            }
            this.tickThreatSounds();
        }
    }

    private void tickThreatSounds() {
        Player targetedPlayer = this.getTarget() instanceof Player player ? player : null;
        boolean targetingPlayer = targetedPlayer != null;
        if (targetingPlayer && !this.wasTargetingPlayer && this.aggroSoundCooldown == 0) {
            this.playThreatSound(LucidMod.WINDIGO_AGGRO.get(),
                    this.distanceScaledVolume(targetedPlayer, 80.0, 1.5F, 0.35F), 0.95F);
            this.aggroSoundCooldown = 500;
        }
        this.wasTargetingPlayer = targetingPlayer;

        if (this.distantRoarCooldown > 0) {
            return;
        }
        Player nearestPlayer = this.level().getNearestPlayer(this, 100.0);
        if (nearestPlayer != null && this.distanceToSqr(nearestPlayer) >= 400.0) {
            this.playThreatSound(LucidMod.WINDIGO_LONG_ROAR.get(),
                    this.distanceScaledVolume(nearestPlayer, 100.0, 1.8F, 0.3F),
                    0.85F + this.random.nextFloat() * 0.1F);
            this.distantRoarCooldown = 1800 + this.random.nextInt(1201);
        } else {
            this.distantRoarCooldown = 100;
        }
    }

    private float distanceScaledVolume(Player player, double maximumDistance, float nearVolume, float farVolume) {
        double distanceFactor = Math.min(1.0, this.distanceTo(player) / maximumDistance);
        return (float)(nearVolume + (farVolume - nearVolume) * distanceFactor);
    }

    private void playThreatSound(SoundEvent sound, float volume, float pitch) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                sound, SoundSource.HOSTILE, volume, pitch);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 220;
    }

    @Override
    public void playAmbientSound() {
        if (this.getTarget() == null && !this.isDashing()) {
            super.playAmbientSound();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return LucidMod.WINDIGO_CALM.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return LucidMod.WINDIGO_ROAR_3.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return LucidMod.WINDIGO_ROAR_2.get();
    }

    public boolean isDashing() {
        return this.entityData.get(DATA_DASHING);
    }

    public float getDashAnimationTime(float partialTick) {
        return Math.max(0.0F, (this.tickCount + partialTick - this.entityData.get(DATA_DASH_START_TICK)) / 20.0F);
    }

    private void setDashing(boolean dashing) {
        this.entityData.set(DATA_DASHING, dashing);
    }

    private void createSlashField(Vec3 position) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        SlashFieldEntity field = LucidMod.WINDIGO_SLASH_FIELD.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (field != null) {
            field.snapTo(position.x, position.y + 0.1, position.z);
            field.setOwner(this);
            serverLevel.addFreshEntity(field);
        }
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
        this.resetFallDistance();
        return false;
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity entity, DamageSource source) {
        this.growFromKill();
        this.heal(KILL_HEAL_AMOUNT);
        level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getBbHeight() * 0.65,
                this.getZ(), 8, this.getBbWidth() * 0.35, this.getBbHeight() * 0.25,
                this.getBbWidth() * 0.35, 0.08);
        level.sendParticles(SpellParticleOption.create(ParticleTypes.INSTANT_EFFECT, 1.0F, 0.15F, 0.3F, 1.0F),
                this.getX(), this.getY() + this.getBbHeight() * 0.5,
                this.getZ(), 16, this.getBbWidth() * 0.4, this.getBbHeight() * 0.3,
                this.getBbWidth() * 0.4, 0.12);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.HOSTILE, 0.9F, 0.7F);
        return super.killedEntity(level, entity, source);
    }

    private void growFromKill() {
        var scale = this.getAttribute(Attributes.SCALE);
        if (scale != null) {
            double newScale = Math.min(MAX_SCALE, scale.getBaseValue() + SCALE_PER_KILL);
            scale.setBaseValue(newScale);

            var maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                maxHealth.setBaseValue(BASE_MAX_HEALTH * newScale);
            }
        }
    }

    private static final class WindigoObstacleJumpGoal extends Goal {
        private static final double MAX_ASSISTED_JUMP_DISTANCE_SQR = 196.0;
        private static final double JUMP_FORWARD_SPEED = 0.32;
        private final WindigoEntity windigo;
        private int cooldown;

        private WindigoObstacleJumpGoal(WindigoEntity windigo) {
            this.windigo = windigo;
            this.setFlags(EnumSet.of(Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (this.windigo.isDashing() || !this.windigo.onGround()) {
                return false;
            }
            LivingEntity target = this.windigo.getTarget();
            if (target == null || this.windigo.distanceToSqr(target) > MAX_ASSISTED_JUMP_DISTANCE_SQR) {
                return this.windigo.horizontalCollision;
            }

            Path path = this.windigo.getNavigation().getPath();
            boolean pathClimbs = path != null
                    && !path.isDone()
                    && path.getNextNode().y > this.windigo.getBlockY();
            double horizontalDistanceSqr = this.windigo.distanceToSqr(
                    target.getX(), this.windigo.getY(), target.getZ());
            boolean targetIsAbove = horizontalDistanceSqr <= 49.0
                    && target.getY() > this.windigo.getY() + 0.65;
            return this.windigo.horizontalCollision || pathClimbs || targetIsAbove;
        }

        @Override
        public void start() {
            this.windigo.getJumpControl().jump();
            LivingEntity target = this.windigo.getTarget();
            if (target != null) {
                Vec3 towardTarget = new Vec3(
                        target.getX() - this.windigo.getX(),
                        0.0,
                        target.getZ() - this.windigo.getZ());
                if (towardTarget.lengthSqr() > 1.0E-4) {
                    Vec3 movement = this.windigo.getDeltaMovement();
                    Vec3 forward = towardTarget.normalize().scale(JUMP_FORWARD_SPEED);
                    this.windigo.setDeltaMovement(forward.x, movement.y, forward.z);
                    this.windigo.hurtMarked = true;
                }
            }
            this.cooldown = 8;
        }
    }

    private static final class WindigoPursuitGoal extends MeleeAttackGoal {
        private static final double CHASE_SPEED = 1.35;
        private final WindigoEntity windigo;

        private WindigoPursuitGoal(WindigoEntity windigo) {
            super(windigo, CHASE_SPEED, true);
            this.windigo = windigo;
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = this.windigo.getTarget();
            if (target != null
                    && !this.windigo.isDashing()
                    && !this.windigo.isWithinMeleeAttackRange(target)) {
                double elevation = target.getY() - this.windigo.getY();
                double horizontalDistanceSqr = this.windigo.distanceToSqr(
                        target.getX(), this.windigo.getY(), target.getZ());
                boolean directLeapRoute = elevation > 0.65
                        && elevation <= 3.5
                        && horizontalDistanceSqr <= 196.0;
                if (directLeapRoute) {
                    this.windigo.getNavigation().stop();
                }
                if (directLeapRoute || this.windigo.getNavigation().isDone()) {
                    this.windigo.getMoveControl().setWantedPosition(
                            target.getX(), target.getY(), target.getZ(), CHASE_SPEED);
                }
            }
        }
    }

    private static final class WideWanderGoal extends RandomStrollGoal {
        private WideWanderGoal(WindigoEntity windigo) {
            super(windigo, 0.95, 40, false);
        }

        @Override
        protected Vec3 getPosition() {
            return LandRandomPos.getPos(this.mob, 32, 10);
        }
    }

    private static final class WindigoDashGoal extends Goal {
        private static final int WINDUP_TICKS = 12;
        private static final int MIN_DASH_TICKS = 3;
        private static final int MAX_DASH_TICKS = 14;
        private static final double DASH_SPEED = 1.25;
        private static final double MAX_DASH_ARC_HEIGHT = 1.25;
        private static final double MAX_DASH_VERTICAL_DIFFERENCE = 4.0;
        private static final double SLASH_TRAIL_SPACING = 2.75;
        private static final double MIN_FINAL_TRAIL_DISTANCE_SQR = 0.25;
        private static final double MAX_DASH_DISTANCE_SQR = 225.0;
        private static final double CLOSE_DASH_DISTANCE_SQR = 25.0;
        private static final int CLOSE_DASH_COOLDOWN_TICKS = 140;
        private static final int FAR_DASH_COOLDOWN_TICKS = 60;
        private final WindigoEntity windigo;
        private int windup;
        private int dashTicks;
        private int totalDashTicks;
        private int elapsedDashTicks;
        private double startingDistanceSqr;
        private double dashArcHeight;
        private Vec3 dashOrigin = Vec3.ZERO;
        private Vec3 dashTarget = Vec3.ZERO;
        private Vec3 lastSlashPosition = Vec3.ZERO;

        private WindigoDashGoal(WindigoEntity windigo) {
            this.windigo = windigo;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.windigo.getTarget();
            if (target == null || !target.isAlive() || this.windigo.dashCooldown > 0) {
                return false;
            }
            double distanceSqr = this.windigo.distanceToSqr(target);
            double verticalDifference = Math.abs(target.getY() - this.windigo.getY());
            if (!this.windigo.onGround()
                    || distanceSqr > MAX_DASH_DISTANCE_SQR
                    || verticalDifference > MAX_DASH_VERTICAL_DIFFERENCE
                    || !this.windigo.getSensing().hasLineOfSight(target)) {
                return false;
            }
            return distanceSqr > CLOSE_DASH_DISTANCE_SQR || this.windigo.getRandom().nextInt(12) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.windigo.getTarget();
            return target != null && target.isAlive() && (this.windup > 0 || this.dashTicks > 0);
        }

        @Override
        public void start() {
            this.windigo.getNavigation().stop();
            this.windigo.setDashing(true);
            this.windigo.entityData.set(DATA_DASH_START_TICK, this.windigo.tickCount);
            LivingEntity target = this.windigo.getTarget();
            this.startingDistanceSqr = target == null ? 0.0 : this.windigo.distanceToSqr(target);
            this.windup = WINDUP_TICKS;
            this.dashTicks = 0;
            this.totalDashTicks = 0;
            this.elapsedDashTicks = 0;
            this.dashArcHeight = 0.0;
            this.dashOrigin = Vec3.ZERO;
            this.dashTarget = Vec3.ZERO;
            this.lastSlashPosition = Vec3.ZERO;
        }

        @Override
        public void tick() {
            LivingEntity target = this.windigo.getTarget();
            if (target == null) {
                return;
            }

            if (this.windup > 0) {
                this.windigo.getLookControl().setLookAt(target, 45.0F, 45.0F);
                this.windigo.setDeltaMovement(this.windigo.getDeltaMovement().multiply(0.2, 1.0, 0.2));
                this.windup--;
                if (this.windup == 0) {
                    this.dashOrigin = this.windigo.position();
                    double targetY = Math.max(
                            this.dashOrigin.y - MAX_DASH_VERTICAL_DIFFERENCE,
                            Math.min(this.dashOrigin.y + MAX_DASH_VERTICAL_DIFFERENCE, target.getY()));
                    this.dashTarget = new Vec3(target.getX(), targetY, target.getZ());
                    double dx = this.dashTarget.x - this.dashOrigin.x;
                    double dz = this.dashTarget.z - this.dashOrigin.z;
                    double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
                    int calculatedTicks = (int)Math.ceil(horizontalDistance / DASH_SPEED);
                    this.totalDashTicks = Math.max(MIN_DASH_TICKS, Math.min(MAX_DASH_TICKS, calculatedTicks));
                    this.dashTicks = this.totalDashTicks;
                    this.elapsedDashTicks = 0;
                    this.dashArcHeight = Math.min(MAX_DASH_ARC_HEIGHT, horizontalDistance * 0.1);
                    this.lastSlashPosition = this.dashOrigin;
                    this.windigo.createSlashField(this.dashOrigin);
                    this.windigo.entityData.set(DATA_DASH_START_TICK, this.windigo.tickCount);
                    this.windigo.playThreatSound(LucidMod.WINDIGO_SCREECH.get(), 1.6F,
                            0.9F + this.windigo.getRandom().nextFloat() * 0.1F);
                }
                return;
            }

            this.emitSlashTrailTo(this.windigo.position(), false);
            if (this.windigo.getBoundingBox().inflate(0.65).intersects(target.getBoundingBox())) {
                this.windigo.setDeltaMovement(Vec3.ZERO);
                this.dashTicks = 0;
                return;
            }

            this.elapsedDashTicks++;
            double progress = Math.min(1.0, (double)this.elapsedDashTicks / this.totalDashTicks);
            Vec3 nextPosition = this.dashOrigin.lerp(this.dashTarget, progress)
                    .add(0.0, Math.sin(Math.PI * progress) * this.dashArcHeight, 0.0);
            this.windigo.setDeltaMovement(nextPosition.subtract(this.windigo.position()));
            this.windigo.hurtMarked = true;
            this.dashTicks = this.totalDashTicks - this.elapsedDashTicks;
            if (this.windigo.horizontalCollision) {
                this.dashTicks = 0;
            }
        }

        private void emitSlashTrailTo(Vec3 position, boolean includeEndpoint) {
            Vec3 remaining = position.subtract(this.lastSlashPosition);
            double distance = remaining.length();
            while (distance >= SLASH_TRAIL_SPACING) {
                this.lastSlashPosition = this.lastSlashPosition.add(
                        remaining.scale(SLASH_TRAIL_SPACING / distance));
                this.windigo.createSlashField(this.lastSlashPosition);
                remaining = position.subtract(this.lastSlashPosition);
                distance = remaining.length();
            }

            if (includeEndpoint && position.distanceToSqr(this.lastSlashPosition) >= MIN_FINAL_TRAIL_DISTANCE_SQR) {
                this.lastSlashPosition = position;
                this.windigo.createSlashField(position);
            }
        }

        @Override
        public void stop() {
            if (this.windigo.isDashing()) {
                this.windigo.setDashing(false);
                if (this.totalDashTicks > 0) {
                    this.emitSlashTrailTo(this.windigo.position(), true);
                }
                this.windigo.setDeltaMovement(this.windigo.getDeltaMovement().multiply(0.25, 0.0, 0.25));
                this.windigo.playThreatSound(LucidMod.WINDIGO_ROAR_3.get(), 1.25F, 0.8F);
                double distanceFactor = Math.min(1.0, Math.sqrt(this.startingDistanceSqr) / Math.sqrt(MAX_DASH_DISTANCE_SQR));
                this.windigo.dashCooldown = (int)Math.round(
                        CLOSE_DASH_COOLDOWN_TICKS
                                + (FAR_DASH_COOLDOWN_TICKS - CLOSE_DASH_COOLDOWN_TICKS) * distanceFactor);
            }
            this.windup = 0;
            this.dashTicks = 0;
            this.totalDashTicks = 0;
            this.elapsedDashTicks = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }
    }
}
