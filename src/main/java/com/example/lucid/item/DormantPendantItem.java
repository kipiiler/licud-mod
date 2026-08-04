package com.example.lucid.item;

import com.example.lucid.LucidMod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class DormantPendantItem extends Item {
    private static final int SEARCH_RADIUS = 192;

    public DormantPendantItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            BlockPos origin = player.blockPosition();
            BlockPos nearest = null;
            double nearestDistance = Double.MAX_VALUE;
            for (BlockPos pos : BlockPos.betweenClosed(
                    origin.offset(-SEARCH_RADIUS, -64, -SEARCH_RADIUS),
                    origin.offset(SEARCH_RADIUS, 64, SEARCH_RADIUS))) {
                if (!serverLevel.getBlockState(pos).is(LucidMod.REVELATION_BLOCK.get())) {
                    continue;
                }
                double distance = pos.distSqr(origin);
                if (distance < nearestDistance) {
                    nearest = pos.immutable();
                    nearestDistance = distance;
                }
            }
            Component message = nearest == null
                    ? Component.translatable("message.lucid.pendant_silent")
                    : Component.translatable("message.lucid.pendant_points",
                            direction(origin, nearest), Math.round(Math.sqrt(nearestDistance)));
            player.sendSystemMessage(message);
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 40);
        }
        return InteractionResult.SUCCESS;
    }

    private static String direction(BlockPos origin, BlockPos target) {
        int dx = target.getX() - origin.getX();
        int dz = target.getZ() - origin.getZ();
        if (Math.abs(dx) > Math.abs(dz)) {
            return dx >= 0 ? "east" : "west";
        }
        return dz >= 0 ? "south" : "north";
    }
}
