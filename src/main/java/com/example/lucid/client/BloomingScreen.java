package com.example.lucid.client;

import com.example.lucid.menu.BloomingMenu;
import com.example.lucid.progression.BloomingSystem;
import com.example.lucid.progression.BloomingSystem.BloomOption;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

public class BloomingScreen extends AbstractContainerScreen<BloomingMenu> {
    private static final int PANEL = 0xF20B1717;
    private static final int BORDER = 0xFF8EC7B4;
    private static final int TEXT = 0xFFF3F7E7;
    private static final int OPTION_HALF_WIDTH = 38;
    private static final int[] X_POSITIONS = {48, 133, 218, 303, 388};

    public BloomingScreen(BloomingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 436, 184);
        this.titleLabelX = 0;
        this.titleLabelY = 0;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, BORDER);
        graphics.fill(x + 2, y + 2, x + this.imageWidth - 2, y + this.imageHeight - 2, PANEL);
        graphics.text(this.font, Component.translatable("container.lucid.blooming.level", this.menu.bloomLevel() + 1),
                x + 12, y + 12, 0xFF8EC7B4, false);
        Component prompt = Component.translatable("container.lucid.blooming.prompt");
        graphics.text(this.font, prompt, x + (this.imageWidth - this.font.width(prompt)) / 2, y + 28, TEXT, false);

        for (int index = 0; index < BloomingSystem.OPTION_COUNT; index++) {
            BloomOption option = this.menu.option(index);
            int optionX = x + X_POSITIONS[index];
            int optionY = y + 58;
            boolean hovered = mouseX >= optionX - OPTION_HALF_WIDTH && mouseX < optionX + OPTION_HALF_WIDTH
                    && mouseY >= optionY && mouseY < optionY + 112;
            int edge = hovered ? 0xFFF2D765 : 0xFF4D756B;
            graphics.fill(optionX - OPTION_HALF_WIDTH, optionY,
                    optionX + OPTION_HALF_WIDTH, optionY + 112, edge);
            graphics.fill(optionX - OPTION_HALF_WIDTH + 2, optionY + 2,
                    optionX + OPTION_HALF_WIDTH - 2, optionY + 110, 0xFF132321);
            graphics.fill(optionX - 15, optionY + 9, optionX + 15, optionY + 39, hovered ? 0xFF315D52 : 0xFF203D37);
            if (option != null) {
                graphics.item(option.iconStack(), optionX - 8, optionY + 16);
                int textY = optionY + 48;
                for (var line : this.font.split(option.displayName(), 72)) {
                    graphics.text(this.font, line, optionX - this.font.width(line) / 2, textY, TEXT, false);
                    textY += 9;
                }
                textY = Math.max(textY + 4, optionY + 70);
                for (var line : this.font.split(option.description(), 72)) {
                    graphics.text(this.font, line, optionX - this.font.width(line) / 2, textY, 0xFFA8BDB6, false);
                    textY += 9;
                }
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int index = 0; index < BloomingSystem.OPTION_COUNT; index++) {
            int optionX = this.leftPos + X_POSITIONS[index];
            int optionY = this.topPos + 58;
            if (event.x() >= optionX - OPTION_HALF_WIDTH && event.x() < optionX + OPTION_HALF_WIDTH
                    && event.y() >= optionY && event.y() < optionY + 112
                    && this.menu.option(index) != null) {
                Minecraft.getInstance().getSoundManager().play(
                        SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F));
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
