package com.example.lucid.block;

import com.example.lucid.progression.LucidPlayerData;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class RejuvenationAnchorBlock extends Block {
    public RejuvenationAnchorBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player instanceof ServerPlayer serverPlayer) {
            LucidPlayerData.setString(serverPlayer, "rebirth", "dimension",
                    level.dimension().identifier().toString());
            LucidPlayerData.setInt(serverPlayer, "rebirth", "x", pos.getX());
            LucidPlayerData.setInt(serverPlayer, "rebirth", "y", pos.getY() + 1);
            LucidPlayerData.setInt(serverPlayer, "rebirth", "z", pos.getZ());
            serverPlayer.sendSystemMessage(Component.translatable("message.lucid.rebirth_set"));
        }
        return InteractionResult.SUCCESS;
    }
}
