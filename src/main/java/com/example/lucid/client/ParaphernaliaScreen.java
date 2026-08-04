package com.example.lucid.client;

import com.example.lucid.item.GarbSlot;
import com.example.lucid.menu.ParaphernaliaMenu;
import com.example.lucid.progression.LucidStat;
import com.example.lucid.progression.TiamanaSystem;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ParaphernaliaScreen extends AbstractContainerScreen<ParaphernaliaMenu> {
    public ParaphernaliaScreen(ParaphernaliaMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 252, 184);
        this.inventoryLabelY = 92;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF3E4947);
        graphics.fill(x + 2, y + 2, x + this.imageWidth - 2, y + this.imageHeight - 2, 0xFF171C1D);
        graphics.text(this.font, Component.translatable("container.lucid.paraphernalia"), x + 10, y + 8,
                0xFFE7F1E8, false);
        graphics.text(this.font, Component.translatable("container.lucid.paraphernalia.capacity",
                this.menu.capacity()), x + 10, y + 82, 0xFF9FC9B5, false);
        graphics.text(this.font, Component.translatable("container.lucid.paraphernalia.rosary",
                this.menu.rosaryBeads(), TiamanaSystem.TOTAL_EVENTS), x + 134, y + 8, 0xFFF0D46B, false);

        int column = 0;
        int row = 0;
        for (LucidStat stat : LucidStat.values()) {
            int statX = x + 134 + column * 56;
            int statY = y + 24 + row * 13;
            graphics.text(this.font, Component.translatable("stat.lucid." + stat.key()), statX, statY,
                    0xFFAAB9B4, false);
            graphics.text(this.font, format(this.menu.stat(stat)), statX + 38, statY, 0xFFFFFFFF, false);
            row++;
            if (row == 7) {
                row = 0;
                column++;
            }
        }
    }

    private static String format(double value) {
        return value == Math.rint(value) ? Integer.toString((int)value) : String.format("%.1f", value);
    }
}
