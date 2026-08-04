package com.example.lucid.block;

import com.example.lucid.LucidMod;
import com.example.lucid.progression.BloomingSystem;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class BlessingCubeBlock extends Block {
    public BlessingCubeBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void playerDestroy(
            Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (player instanceof ServerPlayer serverPlayer) {
            BloomingSystem.addExperience(serverPlayer, 1);
            var reward = switch (level.getRandom().nextInt(4)) {
                case 0 -> LucidMod.SERPENT_RING.get();
                case 1 -> LucidMod.DUCK_EARRING.get();
                case 2 -> LucidMod.HEAVY_BOOTS.get();
                default -> LucidMod.ICE_SHOES.get();
            };
            popResource(level, pos, new ItemStack(reward));
        }
    }
}
