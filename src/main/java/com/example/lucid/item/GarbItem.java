package com.example.lucid.item;

import java.util.Map;

import com.example.lucid.progression.GarbSystem;
import com.example.lucid.progression.LucidStat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class GarbItem extends Item {
    private final GarbSlot slot;
    private final Map<LucidStat, Double> modifiers;

    public GarbItem(Properties properties, GarbSlot slot, Map<LucidStat, Double> modifiers) {
        super(properties.stacksTo(1));
        this.slot = slot;
        this.modifiers = Map.copyOf(modifiers);
    }

    public GarbSlot slot() {
        return this.slot;
    }

    public double modifier(LucidStat stat) {
        return this.modifiers.getOrDefault(stat, 0.0);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            GarbSystem.equip(player, held);
        }
        return InteractionResult.SUCCESS;
    }
}
