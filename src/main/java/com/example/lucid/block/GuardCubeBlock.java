package com.example.lucid.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class GuardCubeBlock extends Block {
    public static final int PROTECTION_RADIUS = 20;
    public static final BooleanProperty RING_VISIBLE = BlockStateProperties.ENABLED;

    public GuardCubeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(RING_VISIBLE, true));
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        level.setBlock(pos, state.cycle(RING_VISIBLE), 3);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(RING_VISIBLE)) {
            return;
        }
        for (int point = 0; point < 3; point++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double x = pos.getX() + 0.5 + Math.cos(angle) * PROTECTION_RADIUS;
            double z = pos.getZ() + 0.5 + Math.sin(angle) * PROTECTION_RADIUS;
            level.addParticle(ParticleTypes.END_ROD, x, pos.getY() + 0.25, z, 0.0, 0.01, 0.0);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RING_VISIBLE);
    }
}
