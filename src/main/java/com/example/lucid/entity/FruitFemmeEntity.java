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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class FruitFemmeEntity extends PathfinderMob {
    private static final int MIN_FOOD_DELAY = 20 * 90;
    private static final int FOOD_DELAY_VARIANCE = 20 * 90;
    private int foodCooldown;

    public FruitFemmeEntity(EntityType<? extends FruitFemmeEntity> type, Level level) {
        super(type, level);
        this.foodCooldown = this.nextFoodDelay();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 11.0)
                .add(Attributes.MOVEMENT_SPEED, 0.12)
                .add(Attributes.FOLLOW_RANGE, 10.0)
                .add(Attributes.STEP_HEIGHT, 0.0);
    }

    public static boolean checkSpawnRules(
            EntityType<? extends FruitFemmeEntity> type,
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
        this.goalSelector.addGoal(1, new PanicGoal(this, 0.82));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.52));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || !this.isAlive()) {
            return;
        }
        if (--this.foodCooldown <= 0) {
            this.foodCooldown = this.nextFoodDelay();
            if (level.getGameRules().get(GameRules.MOB_DROPS)) {
                ItemStack food = this.random.nextBoolean()
                        ? new ItemStack(Items.BREAD)
                        : new ItemStack(LucidMod.DOUGH_RING.get());
                ItemEntity drop = new ItemEntity(level, this.getX(), this.getY() + 0.35, this.getZ(), food);
                drop.setDefaultPickUpDelay();
                level.addFreshEntity(drop);
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("FoodCooldown", this.foodCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.foodCooldown = Math.max(1, input.getIntOr("FoodCooldown", this.nextFoodDelay()));
    }

    private int nextFoodDelay() {
        return MIN_FOOD_DELAY + this.random.nextInt(FOOD_DELAY_VARIANCE + 1);
    }
}
