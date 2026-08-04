package com.example.lucid.client;

import com.example.lucid.LucidMod;
import com.example.lucid.menu.ApotheosisMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ApotheosisScreen extends AbstractContainerScreen<ApotheosisMenu> {
    private static final int CRAFT_PANEL_WIDTH = 214;
    private static final int RECIPE_PANEL_WIDTH = 142;
    private static final int VISIBLE_RECIPE_ROWS = 4;
    private static final int PANEL = 0xFF17201F;
    private static final int PANEL_EDGE = 0xFF53716B;
    private static final int SLOT_DARK = 0xFF07100F;
    private static final int SLOT_EDGE = 0xFF85AAA1;
    private static final int TEXT = 0xFFE4EEE8;
    private static final int MUTED = 0xFF91AAA3;
    private static final int[] LIGHT_COLORS = {0xFF4FD8A7, 0xFFF1CE5B, 0xFFEF815E, 0xFFB980E8};
    private boolean recipeTabOpen;
    private Button craftTab;
    private Button recipeTab;
    private int recipeScroll;

    public ApotheosisScreen(ApotheosisMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 214, 194);
        this.titleLabelX = 26;
        this.titleLabelY = 6;
        this.inventoryLabelX = 26;
        this.inventoryLabelY = 101;
    }

    @Override
    protected void init() {
        super.init();
        this.craftTab = this.addRenderableWidget(Button.builder(
                        Component.translatable("container.lucid.apotheosis.tab.craft"),
                        button -> this.setRecipeTabOpen(false))
                .bounds(this.leftPos + 8, this.topPos - 18, 62, 18)
                .build());
        this.recipeTab = this.addRenderableWidget(Button.builder(
                        Component.translatable("container.lucid.apotheosis.tab.recipes"),
                        button -> this.setRecipeTabOpen(true))
                .bounds(this.leftPos + 72, this.topPos - 18, 78, 18)
                .build());
        this.applyTabLayout();
    }

    private void setRecipeTabOpen(boolean open) {
        this.recipeTabOpen = open;
        this.clampRecipeScroll();
        this.applyTabLayout();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.recipeTabOpen
                && inside((int) mouseX, (int) mouseY, this.leftPos + CRAFT_PANEL_WIDTH, this.topPos,
                        RECIPE_PANEL_WIDTH, this.imageHeight)) {
            this.recipeScroll -= (int) Math.signum(scrollY);
            this.clampRecipeScroll();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void clampRecipeScroll() {
        int maxScroll = Math.max(0, this.menu.unlockedRecipes().size() - VISIBLE_RECIPE_ROWS);
        this.recipeScroll = Math.max(0, Math.min(this.recipeScroll, maxScroll));
    }

    private void applyTabLayout() {
        int layoutWidth = this.recipeTabOpen
                ? CRAFT_PANEL_WIDTH + RECIPE_PANEL_WIDTH
                : CRAFT_PANEL_WIDTH;
        this.leftPos = (this.width - layoutWidth) / 2;
        if (this.craftTab != null) {
            this.craftTab.active = this.recipeTabOpen;
            this.craftTab.setPosition(this.leftPos + 8, this.topPos - 18);
        }
        if (this.recipeTab != null) {
            this.recipeTab.active = !this.recipeTabOpen;
            this.recipeTab.setPosition(this.leftPos + 72, this.topPos - 18);
        }
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop) {
        int layoutWidth = this.recipeTabOpen
                ? CRAFT_PANEL_WIDTH + RECIPE_PANEL_WIDTH
                : CRAFT_PANEL_WIDTH;
        return mouseX < guiLeft || mouseY < guiTop
                || mouseX >= guiLeft + layoutWidth || mouseY >= guiTop + this.imageHeight;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x, y, x + CRAFT_PANEL_WIDTH, y + this.imageHeight, PANEL_EDGE);
        graphics.fill(x + 2, y + 2, x + CRAFT_PANEL_WIDTH - 2, y + this.imageHeight - 2, PANEL);
        graphics.fill(x + 10, y + 15, x + 204, y + 97, 0xFF0D1715);
        graphics.fill(x + 12, y + 17, x + 202, y + 95, 0xFF111C1A);

        for (int slot = 0; slot <= ApotheosisMenu.RESULT_SLOT; slot++) {
            Slot menuSlot = this.menu.getSlot(slot);
            drawSlot(graphics, x + menuSlot.x - 1, y + menuSlot.y - 1);
        }
        for (int slot = ApotheosisMenu.RESULT_SLOT + 1; slot < this.menu.slots.size(); slot++) {
            Slot menuSlot = this.menu.getSlot(slot);
            drawSlot(graphics, x + menuSlot.x - 1, y + menuSlot.y - 1);
        }

        graphics.fill(x + 107, y + 52, x + 148, y + 54, 0xFF527A70);
        graphics.fill(x + 145, y + 49, x + 149, y + 57, 0xFF527A70);
        graphics.fill(x + 149, y + 51, x + 152, y + 55, 0xFF527A70);

        int activeLights = this.menu.rarityLights();
        for (int light = 0; light < LIGHT_COLORS.length; light++) {
            int lightY = y + 28 + light * 13;
            graphics.fill(x + 15, lightY, x + 21, lightY + 6,
                    light < activeLights ? LIGHT_COLORS[light] : 0xFF2A3835);
        }

        String state = !this.menu.hasSynthesis()
                ? Component.translatable("container.lucid.apotheosis.awaiting").getString()
                : this.menu.isDiscovered()
                        ? Component.translatable("container.lucid.apotheosis.discovered").getString()
                        : Component.translatable("container.lucid.apotheosis.unknown").getString();
        graphics.text(this.font, state, x + 112 - this.font.width(state) / 2, y + 82,
                this.menu.hasSynthesis() ? TEXT : MUTED, false);

        if (this.recipeTabOpen) {
            this.drawRecipePanel(graphics, x + CRAFT_PANEL_WIDTH, y);
        }
    }

    private void drawRecipePanel(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + RECIPE_PANEL_WIDTH, y + this.imageHeight, PANEL_EDGE);
        graphics.fill(x + 2, y + 2, x + RECIPE_PANEL_WIDTH - 2, y + this.imageHeight - 2, PANEL);
        graphics.text(this.font,
                Component.translatable("container.lucid.apotheosis.recipes", this.menu.discoveredRecipeCount()),
                x + 9, y + 8, TEXT, false);

        var recipes = this.menu.unlockedRecipes();
        if (recipes.isEmpty()) {
            graphics.text(this.font, Component.translatable("container.lucid.apotheosis.recipes.empty"),
                    x + 9, y + 31, MUTED, false);
            return;
        }

        this.clampRecipeScroll();
        int end = Math.min(recipes.size(), this.recipeScroll + VISIBLE_RECIPE_ROWS);
        String range = (this.recipeScroll + 1) + "-" + end + "/" + recipes.size();
        graphics.text(this.font, range, x + RECIPE_PANEL_WIDTH - 9 - this.font.width(range), y + 8, MUTED, false);
        for (int index = this.recipeScroll; index < end; index++) {
            ApotheosisMenu.RecipeDisplay recipe = recipes.get(index);
            int rowY = y + 23 + (index - this.recipeScroll) * 40;
            graphics.fill(x + 6, rowY, x + RECIPE_PANEL_WIDTH - 6, rowY + 36, 0xFF0D1715);
            drawSlot(graphics, x + 10, rowY + 9);
            graphics.item(recipe.output(), x + 11, rowY + 10, recipe.id());
            graphics.itemDecorations(this.font, recipe.output(), x + 11, rowY + 10);
            String outputName = recipe.output().getHoverName().getString();
            if (this.font.width(outputName) > RECIPE_PANEL_WIDTH - 42) {
                outputName = this.font.plainSubstrByWidth(outputName, RECIPE_PANEL_WIDTH - 57) + "...";
            }
            graphics.text(this.font, outputName, x + 34, rowY + 4, TEXT, false);
            graphics.text(this.font, ">", x + 36, rowY + 21, PANEL_EDGE, false);

            for (int ingredient = 0; ingredient < recipe.ingredients().size(); ingredient++) {
                ItemStack stack = recipe.ingredients().get(ingredient);
                int ingredientX = x + 50 + ingredient * 24;
                drawSlot(graphics, ingredientX - 1, rowY + 16);
                graphics.item(stack, ingredientX, rowY + 17, recipe.id() * 10 + ingredient + 1);
                graphics.itemDecorations(this.font, stack, ingredientX, rowY + 17);
            }
        }
    }

    private static void drawSlot(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, SLOT_EDGE);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, SLOT_DARK);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, TEXT, false);
        graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, MUTED, false);
    }

    @Override
    protected void renderSlotContents(
            GuiGraphicsExtractor graphics, ItemStack stack, Slot slot, String itemCount) {
        if (slot.index == ApotheosisMenu.RESULT_SLOT && !stack.isEmpty() && !this.menu.isDiscovered()) {
            super.renderSlotContents(graphics, new ItemStack(LucidMod.MYSTERY_SYNTHESIS.get()), slot, null);
            graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x553BB69A);
            return;
        }
        super.renderSlotContents(graphics, stack, slot, itemCount);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (this.recipeTabOpen && this.extractRecipeTooltip(graphics, mouseX, mouseY)) {
            return;
        }
        if (this.hoveredSlot != null
                && this.hoveredSlot.index == ApotheosisMenu.RESULT_SLOT
                && this.hoveredSlot.hasItem()
                && !this.menu.isDiscovered()) {
            graphics.setTooltipForNextFrame(
                    this.font, Component.translatable("container.lucid.apotheosis.mystery"), mouseX, mouseY);
            return;
        }
        super.extractTooltip(graphics, mouseX, mouseY);
    }

    private boolean extractRecipeTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int panelX = this.leftPos + CRAFT_PANEL_WIDTH;
        int panelY = this.topPos;
        var recipes = this.menu.unlockedRecipes();
        this.clampRecipeScroll();
        int end = Math.min(recipes.size(), this.recipeScroll + VISIBLE_RECIPE_ROWS);
        for (int index = this.recipeScroll; index < end; index++) {
            ApotheosisMenu.RecipeDisplay recipe = recipes.get(index);
            int rowY = panelY + 23 + (index - this.recipeScroll) * 40;
            if (inside(mouseX, mouseY, panelX + 10, rowY + 9, 18, 18)) {
                graphics.setTooltipForNextFrame(this.font, recipe.output(), mouseX, mouseY);
                return true;
            }
            for (int ingredient = 0; ingredient < recipe.ingredients().size(); ingredient++) {
                int ingredientX = panelX + 50 + ingredient * 24;
                if (inside(mouseX, mouseY, ingredientX - 1, rowY + 16, 18, 18)) {
                    graphics.setTooltipForNextFrame(
                            this.font, recipe.ingredients().get(ingredient), mouseX, mouseY);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean inside(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
