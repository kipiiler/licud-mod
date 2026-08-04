package com.example.lucid.menu;

import com.example.lucid.LucidMod;
import com.example.lucid.progression.BloomingSystem;
import com.example.lucid.progression.BloomingSystem.BloomOption;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

public class BloomingMenu extends AbstractContainerMenu {
    private final DataSlot level = DataSlot.standalone();
    private final DataSlot experience = DataSlot.standalone();
    private final DataSlot threshold = DataSlot.standalone();
    private final DataSlot[] options = new DataSlot[BloomingSystem.OPTION_COUNT];

    public BloomingMenu(int containerId, Inventory inventory) {
        super(LucidMod.BLOOMING_MENU.get(), containerId);
        this.level.set(BloomingSystem.level(inventory.player));
        this.experience.set(BloomingSystem.experience(inventory.player));
        this.threshold.set(BloomingSystem.threshold(inventory.player));
        int[] selected = BloomingSystem.optionsFor(inventory.player);
        for (int index = 0; index < this.options.length; index++) {
            this.options[index] = DataSlot.standalone();
            this.options[index].set(selected[index]);
            this.addDataSlot(this.options[index]);
        }
        this.addDataSlot(this.level);
        this.addDataSlot(this.experience);
        this.addDataSlot(this.threshold);
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId < 0 || buttonId >= this.options.length || !(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        return BloomingSystem.choose(serverPlayer, this.options[buttonId].get());
    }

    public BloomOption option(int index) {
        return index >= 0 && index < this.options.length ? BloomOption.byId(this.options[index].get()) : null;
    }

    public int bloomLevel() {
        return this.level.get();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
