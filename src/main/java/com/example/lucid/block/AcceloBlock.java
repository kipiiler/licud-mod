package com.example.lucid.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class AcceloBlock extends Block {
    public static final double LAUNCH_VELOCITY = 0.98;

    public AcceloBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        launch(level, pos, entity);
        super.stepOn(level, pos, state, entity);
    }

    public static void launch(Level level, BlockPos pos, Entity entity) {
        if (entity.isShiftKeyDown()) {
            return;
        }

        Vec3 movement = entity.getDeltaMovement();
        if (movement.y > 0.4) {
            return;
        }

        entity.setDeltaMovement(movement.x, LAUNCH_VELOCITY, movement.z);
        entity.hurtMarked = true;
        entity.resetFallDistance();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new DustParticleOptions(0x43C8FF, 1.25F),
                    pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                    16, 0.5, 0.08, 0.5, 0.04);
            level.playSound(null, pos, SoundEvents.BREEZE_JUMP, SoundSource.BLOCKS, 0.8F, 1.2F);
        }
    }
}
