package com.example.lucid.item;

import com.example.lucid.progression.TiamanaSystem;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class RosaryItem extends Item {
    public RosaryItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            int beads = TiamanaSystem.completedCount(player);
            player.sendSystemMessage(Component.translatable("message.lucid.rosary_progress", beads,
                    TiamanaSystem.TOTAL_EVENTS));
        }
        return InteractionResult.SUCCESS;
    }
}
