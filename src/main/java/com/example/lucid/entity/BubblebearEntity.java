package com.example.lucid.entity;

import com.example.lucid.LucidMod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class BubblebearEntity extends PathfinderMob {
    private static final int MIN_EGG_DELAY = 20 * 180;
    private static final int EGG_DELAY_VARIANCE = 20 * 120;
    private int eggCooldown;

    public BubblebearEntity(EntityType<? extends BubblebearEntity> type, Level level) {
        super(type, level);
        this.eggCooldown = this.nextEggDelay();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.18)
                .add(Attributes.FOLLOW_RANGE, 12.0)
                .add(Attributes.STEP_HEIGHT, 0.55);
    }

    public static boolean checkSpawnRules(
            EntityType<? extends BubblebearEntity> type,
            LevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random) {
        return Mob.checkMobSpawnRules(type, level, reason, pos, random)
                && (EntitySpawnReason.ignoresLightRequirements(reason) || level.getRawBrightness(pos, 0) > 8);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.18));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.72));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || !this.isAlive()) {
            return;
        }
        if (--this.eggCooldown <= 0) {
            this.eggCooldown = this.nextEggDelay();
            if (level.getGameRules().get(GameRules.MOB_DROPS)) {
                ItemEntity egg = new ItemEntity(
                        level, this.getX(), this.getY() + 0.2, this.getZ(),
                        new ItemStack(LucidMod.BUBBLEBEAR_EGG.get()));
                egg.setDefaultPickUpDelay();
                level.addFreshEntity(egg);
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("EggCooldown", this.eggCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.eggCooldown = Math.max(1, input.getIntOr("EggCooldown", this.nextEggDelay()));
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundType.WOOL.getStepSound(), 0.25F, 1.25F + this.random.nextFloat() * 0.15F);
    }

    private int nextEggDelay() {
        return MIN_EGG_DELAY + this.random.nextInt(EGG_DELAY_VARIANCE + 1);
    }
}
