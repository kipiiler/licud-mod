package com.example.lucid.entity;

import com.example.lucid.LucidMod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class YhvhEntity extends WindigoEntity {
    public YhvhEntity(EntityType<? extends YhvhEntity> type, Level level) {
        super(type, level);
        this.xpReward = 100;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 96.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.SCALE, 1.8);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel serverLevel) || tickCount % 160 != 0) {
            return;
        }
        float healthRatio = getHealth() / getMaxHealth();
        int minions = healthRatio > 0.66F ? 1 : healthRatio > 0.33F ? 2 : 3;
        for (int index = 0; index < minions; index++) {
            ManikinEntity minion = LucidMod.MANIKIN.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
            if (minion != null) {
                double angle = Math.PI * 2.0 * index / minions;
                minion.setPos(position().add(Math.cos(angle) * 5.0, 0.0, Math.sin(angle) * 5.0));
                minion.setTarget(getTarget());
                serverLevel.addFreshEntity(minion);
            }
        }
        if (healthRatio < 0.5F && getTarget() != null) {
            Vec3 direction = getTarget().position().subtract(position()).normalize();
            setDeltaMovement(direction.scale(1.3).add(0.0, 0.25, 0.0));
        }
    }
}
