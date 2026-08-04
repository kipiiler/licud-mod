package com.example.lucid.menu;

import com.example.lucid.LucidMod;
import com.example.lucid.item.GarbItem;
import com.example.lucid.item.GarbSlot;
import com.example.lucid.progression.BloomingSystem;
import com.example.lucid.progression.GarbSystem;
import com.example.lucid.progression.LucidStat;
import com.example.lucid.progression.LucidStats;
import com.example.lucid.progression.TiamanaSystem;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ParaphernaliaMenu extends AbstractContainerMenu {
    public static final int GARB_SLOTS = GarbSlot.values().length;
    private final Player player;
    private final DataSlot capacity = DataSlot.standalone();
    private final DataSlot rosary = DataSlot.standalone();
    private final DataSlot[] stats = new DataSlot[LucidStat.values().length];
    private boolean loading;
    private final SimpleContainer garb = new SimpleContainer(GARB_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            if (!ParaphernaliaMenu.this.loading && !ParaphernaliaMenu.this.player.level().isClientSide()) {
                ParaphernaliaMenu.this.persist();
            }
        }
    };

    public ParaphernaliaMenu(int containerId, Inventory inventory) {
        super(LucidMod.PARAPHERNALIA_MENU.get(), containerId);
        this.player = inventory.player;
        this.loading = true;
        int[][] positions = {
                {18, 28}, {42, 28}, {66, 28}, {90, 28}, {114, 28},
                {18, 55}, {42, 55}, {66, 55}, {90, 55}
        };
        for (int index = 0; index < GARB_SLOTS; index++) {
            GarbSlot expected = GarbSlot.values()[index];
            this.garb.setItem(index, GarbSystem.equipped(this.player, expected));
            final int slotIndex = index;
            this.addSlot(new Slot(this.garb, index, positions[index][0], positions[index][1]) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    if (!(stack.getItem() instanceof GarbItem item) || item.slot() != expected) {
                        return false;
                    }
                    return hasItem() || filledGarbSlots() < ParaphernaliaMenu.this.capacity.get();
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public void setChanged() {
                    super.setChanged();
                    if (!ParaphernaliaMenu.this.loading) {
                        GarbSystem.setEquipped(ParaphernaliaMenu.this.player, expected,
                                ParaphernaliaMenu.this.garb.getItem(slotIndex));
                        if (ParaphernaliaMenu.this.player instanceof ServerPlayer serverPlayer) {
                            GarbSystem.applyAttributes(serverPlayer);
                        }
                    }
                }
            });
        }
        this.loading = false;
        this.addStandardInventorySlots(inventory, 18, 102);

        this.capacity.set(BloomingSystem.garbCapacity(this.player));
        this.rosary.set(TiamanaSystem.completedCount(this.player));
        this.addDataSlot(this.capacity);
        this.addDataSlot(this.rosary);
        for (int index = 0; index < this.stats.length; index++) {
            this.stats[index] = DataSlot.standalone();
            this.stats[index].set((int)Math.round(LucidStats.value(this.player, LucidStat.values()[index]) * 100.0));
            this.addDataSlot(this.stats[index]);
        }
    }

    public int capacity() {
        return this.capacity.get();
    }

    public int rosaryBeads() {
        return this.rosary.get();
    }

    public double stat(LucidStat stat) {
        return this.stats[stat.ordinal()].get() / 100.0;
    }

    private int filledGarbSlots() {
        int count = 0;
        for (int slot = 0; slot < GARB_SLOTS; slot++) {
            if (!this.garb.getItem(slot).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private void persist() {
        for (int index = 0; index < GARB_SLOTS; index++) {
            GarbSystem.setEquipped(this.player, GarbSlot.values()[index], this.garb.getItem(index));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (slotIndex < GARB_SLOTS) {
            if (!this.moveItemStackTo(stack, GARB_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof GarbItem garbItem) {
            int target = garbItem.slot().ordinal();
            if (!this.moveItemStackTo(stack, target, target + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public void removed(Player player) {
        if (!player.level().isClientSide()) {
            persist();
        }
        super.removed(player);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
