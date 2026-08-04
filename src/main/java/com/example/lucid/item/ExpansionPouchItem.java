package com.example.lucid.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

public final class ExpansionPouchItem extends Item {
    public ExpansionPouchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            ItemStack pouch = player.getItemInHand(hand);
            SimpleContainer container = new SimpleContainer(9) {
                @Override
                public void setChanged() {
                    List<ItemStack> contents = new ArrayList<>();
                    for (int slot = 0; slot < this.getContainerSize(); slot++) {
                        contents.add(this.getItem(slot));
                    }
                    pouch.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
                }
            };
            ItemContainerContents stored = pouch.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            for (int slot = 0; slot < Math.min(9, stored.getSlots()); slot++) {
                container.setItem(slot, stored.getStackInSlot(slot));
            }
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, menuPlayer) -> new ChestMenu(
                            MenuType.GENERIC_9x1, containerId, inventory, container, 1),
                    Component.translatable("container.lucid.expansion_pouch")));
        }
        return InteractionResult.SUCCESS;
    }
}
