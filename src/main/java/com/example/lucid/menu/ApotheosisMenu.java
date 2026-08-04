package com.example.lucid.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.example.lucid.LucidMod;
import com.example.lucid.progression.BloomingSystem;
import com.example.lucid.progression.ApotheosisEngine;
import com.example.lucid.progression.LucidPlayerData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ApotheosisMenu extends AbstractContainerMenu {
    public static final int INPUT_COUNT = 6;
    public static final int RESULT_SLOT = 6;
    private static final int PLAYER_INVENTORY_START = 7;
    private static final String DISCOVERY_PREFIX = "lucid_apotheosis_";

    private final ContainerLevelAccess access;
    private final Player player;
    private final DataSlot recipeId = DataSlot.standalone();
    private final DataSlot discovered = DataSlot.standalone();
    private final DataSlot discoveredRecipes = DataSlot.standalone();
    private final DataSlot dynamicRarity = DataSlot.standalone();
    private boolean updating;

    private final SimpleContainer inputs = new SimpleContainer(INPUT_COUNT) {
        @Override
        public void setChanged() {
            super.setChanged();
            if (!ApotheosisMenu.this.updating) {
                ApotheosisMenu.this.slotsChanged(this);
            }
        }
    };
    private final SimpleContainer result = new SimpleContainer(1);

    public ApotheosisMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public ApotheosisMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(LucidMod.APOTHEOSIS_MENU.get(), containerId);
        this.access = access;
        this.player = inventory.player;

        int[][] inputPositions = {
                {54, 17}, {82, 32}, {82, 61}, {54, 76}, {26, 61}, {26, 32}
        };
        for (int slot = 0; slot < INPUT_COUNT; slot++) {
            this.addSlot(new Slot(this.inputs, slot, inputPositions[slot][0], inputPositions[slot][1]));
        }

        this.addSlot(new Slot(this.result, 0, 164, 47) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack crafted) {
                Synthesis synthesis = ApotheosisMenu.this.currentSynthesis();
                if (synthesis != null && synthesis.matches(ApotheosisMenu.this.inputs)) {
                    crafted.onCraftedBy(player, crafted.getCount());
                    markDiscovered(player, synthesis);
                    ApotheosisMenu.this.discoveredRecipes.set(getDiscoveredRecipeMask(player));
                    ApotheosisMenu.this.consumeInputs();
                    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                        BloomingSystem.addExperience(serverPlayer, 1);
                    }
                    ApotheosisMenu.this.access.execute((level, pos) -> level.playSound(
                            null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.15F));
                } else if (ApotheosisMenu.this.recipeId.get() == -2) {
                    ApotheosisEngine.Result dynamic = ApotheosisEngine.synthesize(ApotheosisMenu.this.inputs);
                    if (dynamic != null && crafted.is(dynamic.item())) {
                        crafted.onCraftedBy(player, crafted.getCount());
                        LucidPlayerData.setBoolean(player, "apotheosis_dynamic", dynamic.discoveryKey(), true);
                        ApotheosisMenu.this.consumeInputs();
                        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                            BloomingSystem.addExperience(serverPlayer, Math.max(1, dynamic.rarityLights()));
                        }
                        ApotheosisMenu.this.access.execute((level, pos) -> level.playSound(
                                null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.8F, 0.95F));
                    }
                }
                super.onTake(player, crafted);
            }
        });

        this.addStandardInventorySlots(inventory, 26, 112);
        this.addDataSlot(this.recipeId);
        this.addDataSlot(this.discovered);
        this.discoveredRecipes.set(getDiscoveredRecipeMask(this.player));
        this.addDataSlot(this.discoveredRecipes);
        this.addDataSlot(this.dynamicRarity);
        this.updateResult();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, LucidMod.APOTHEOSIS_TABLE.get());
    }

    @Override
    public void slotsChanged(Container container) {
        this.updateResult();
        this.broadcastChanges();
    }

    public boolean hasSynthesis() {
        return this.recipeId.get() != -1;
    }

    public boolean isDiscovered() {
        return this.discovered.get() != 0;
    }

    public int rarityLights() {
        Synthesis synthesis = this.currentSynthesis();
        return synthesis == null ? this.dynamicRarity.get() : synthesis.rarityLights;
    }

    public List<RecipeDisplay> unlockedRecipes() {
        int mask = this.discoveredRecipes.get();
        List<RecipeDisplay> recipes = new ArrayList<>();
        for (Synthesis synthesis : Synthesis.values()) {
            if ((mask & (1 << synthesis.id)) != 0) {
                recipes.add(synthesis.display());
            }
        }
        return List.copyOf(recipes);
    }

    public int discoveredRecipeCount() {
        return Integer.bitCount(this.discoveredRecipes.get());
    }

    private void updateResult() {
        Synthesis synthesis = Synthesis.find(this.inputs);
        if (synthesis != null) {
            this.recipeId.set(synthesis.id);
            this.dynamicRarity.set(0);
            this.discovered.set(isDiscovered(this.player, synthesis) ? 1 : 0);
            this.result.setItem(0, new ItemStack(synthesis.output.get(), synthesis.outputCount));
            return;
        }
        ApotheosisEngine.Result dynamic = ApotheosisEngine.synthesize(this.inputs);
        if (dynamic == null) {
            this.recipeId.set(-1);
            this.dynamicRarity.set(0);
            this.discovered.set(0);
            this.result.setItem(0, ItemStack.EMPTY);
        } else {
            this.recipeId.set(-2);
            this.dynamicRarity.set(dynamic.rarityLights());
            this.discovered.set(LucidPlayerData.getBoolean(
                    this.player, "apotheosis_dynamic", dynamic.discoveryKey()) ? 1 : 0);
            this.result.setItem(0, new ItemStack(dynamic.item(), dynamic.count()));
        }
    }

    private Synthesis currentSynthesis() {
        return Synthesis.byId(this.recipeId.get());
    }

    private void consumeInputs() {
        this.updating = true;
        for (int slot = 0; slot < INPUT_COUNT; slot++) {
            this.inputs.setItem(slot, ItemStack.EMPTY);
        }
        this.updating = false;
        this.updateResult();
    }

    public static int findRecipeId(Container container) {
        Synthesis synthesis = Synthesis.find(container);
        return synthesis == null ? -1 : synthesis.id;
    }

    private static boolean isDiscovered(Player player, Synthesis synthesis) {
        CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        return persisted.getBooleanOr(DISCOVERY_PREFIX + synthesis.id, false);
    }

    public static int getDiscoveredRecipeMask(Player player) {
        int mask = 0;
        for (Synthesis synthesis : Synthesis.values()) {
            if (isDiscovered(player, synthesis)) {
                mask |= 1 << synthesis.id;
            }
        }
        return mask;
    }

    public static boolean unlockRecipe(Player player, int recipeId) {
        Synthesis synthesis = Synthesis.byId(recipeId);
        if (synthesis == null) {
            return false;
        }
        markDiscovered(player, synthesis);
        return true;
    }

    private static void markDiscovered(Player player, Synthesis synthesis) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        persisted.putBoolean(DISCOVERY_PREFIX + synthesis.id, true);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (slotIndex == RESULT_SLOT) {
            if (!this.moveItemStackTo(stack, PLAYER_INVENTORY_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, original);
        } else if (slotIndex < INPUT_COUNT) {
            if (!this.moveItemStackTo(stack, PLAYER_INVENTORY_START, this.slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, INPUT_COUNT, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.result.removeItemNoUpdate(0);
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputs));
    }

    private enum Synthesis {
        WOODEN_PICK(0, 1, LucidMod.WOODEN_PICK, 1, Match.WOODEN_PICK,
                List.of(new IngredientDisplay(Items.OAK_LOG, 2), new IngredientDisplay(Items.STICK, 1))),
        BONE_PICK(1, 2, LucidMod.BONE_PICK, 1, Match.BONE_PICK,
                List.of(new IngredientDisplay(Items.BONE, 1), new IngredientDisplay(Items.SPIDER_EYE, 1))),
        AMETHYST_KNIFE(2, 2, LucidMod.AMETHYST_KNIFE, 1, Match.AMETHYST_KNIFE,
                List.of(new IngredientDisplay(Items.AMETHYST_SHARD, 1), new IngredientDisplay(Items.STICK, 1))),
        CLAY_LUMP(3, 1, LucidMod.CLAY_LUMP, 2, Match.CLAY_LUMP,
                List.of(new IngredientDisplay(Items.CLAY, 1), new IngredientDisplay(Items.SPIDER_EYE, 1))),
        BALLOON(4, 1, LucidMod.BALLOON, 3, Match.BALLOON,
                List.of(new IngredientDisplay(LucidMod.CYST.get(), 1), new IngredientDisplay(LucidMod.CLAY_LUMP.get(), 1))),
        BALL_WAND(5, 2, LucidMod.BALL_WAND, 1, Match.BALL_WAND,
                List.of(new IngredientDisplay(LucidMod.BALLOON.get(), 2), new IngredientDisplay(Items.STICK, 1))),
        MAGNETITE(6, 1, LucidMod.MAGNETITE, 1, Match.MAGNETITE,
                List.of(new IngredientDisplay(Items.IRON_INGOT, 1), new IngredientDisplay(Items.COAL, 1))),
        GEAR(7, 2, LucidMod.GEAR, 6, Match.GEAR,
                List.of(new IngredientDisplay(LucidMod.ACCELO_BLOCK_ITEM.get(), 1), new IngredientDisplay(LucidMod.MAGNETITE.get(), 2))),
        ACCELO_BLOCK(8, 3, LucidMod.ACCELO_BLOCK_ITEM, 4, Match.ACCELO_BLOCK,
                List.of(new IngredientDisplay(LucidMod.GEAR.get(), 3), new IngredientDisplay(LucidMod.CACHE_CUBE_ITEM.get(), 1))),
        TILE_BLOCK(9, 1, LucidMod.TILE_BLOCK_ITEM, 4, Match.TILE_BLOCK,
                List.of(new IngredientDisplay(LucidMod.CLAY_LUMP.get(), 2), new IngredientDisplay(Items.STONE, 1))),
        DOUGH_RING(10, 1, LucidMod.DOUGH_RING, 1, Match.DOUGH_RING,
                List.of(new IngredientDisplay(Items.BREAD, 1), new IngredientDisplay(Items.SUGAR, 1))),
        PIMBLE_BLOCK(11, 1, LucidMod.PIMBLE_BLOCK_ITEM, 2, Match.PIMBLE_BLOCK,
                List.of(new IngredientDisplay(Items.OAK_LOG, 1), new IngredientDisplay(LucidMod.DOUGH_RING.get(), 1))),
        ABBLE_BLOCK(12, 1, LucidMod.ABBLE_BLOCK_ITEM, 2, Match.ABBLE_BLOCK,
                List.of(new IngredientDisplay(LucidMod.PIMBLE_BLOCK_ITEM.get(), 1), new IngredientDisplay(LucidMod.TILE_BLOCK_ITEM.get(), 1))),
        BLUE_PLASTIC_BLOCK(13, 1, LucidMod.BLUE_PLASTIC_BLOCK_ITEM, 2, Match.BLUE_PLASTIC_BLOCK,
                List.of(new IngredientDisplay(LucidMod.BALLOON.get(), 1), new IngredientDisplay(Items.LAPIS_LAZULI, 1))),
        BUBBLE_HAT(14, 3, LucidMod.BUBBLE_HAT, 1, Match.BUBBLE_HAT,
                List.of(new IngredientDisplay(LucidMod.BALLOON.get(), 1), new IngredientDisplay(Items.OAK_LEAVES, 1))),
        LIMESTONE_BLOCK(15, 1, LucidMod.LIMESTONE_BLOCK_ITEM, 4, Match.LIMESTONE_BLOCK,
                List.of(new IngredientDisplay(Items.CALCITE, 2), new IngredientDisplay(LucidMod.MOSS_BLOCK_ITEM.get(), 1))),
        LIMESTONE_TILE_BLOCK(16, 1, LucidMod.LIMESTONE_TILE_BLOCK_ITEM, 4, Match.LIMESTONE_TILE_BLOCK,
                List.of(new IngredientDisplay(LucidMod.LIMESTONE_BLOCK_ITEM.get(), 2))),
        FRUIT_SEED(17, 1, LucidMod.FRUIT_SEED_ITEM, 2, Match.FRUIT_SEED,
                List.of(new IngredientDisplay(Items.SWEET_BERRIES, 2), new IngredientDisplay(Items.STICK, 1))),
        GRASS_GRASS_BLOCK(18, 2, LucidMod.GRASS_GRASS_BLOCK_ITEM, 2, Match.GRASS_GRASS_BLOCK,
                List.of(new IngredientDisplay(LucidMod.MOSS_BLOCK_ITEM.get(), 1), new IngredientDisplay(LucidMod.FRUIT_SEED_ITEM.get(), 1))),
        STYLE_SEED(19, 3, LucidMod.STYLE_SEED, 1, Match.STYLE_SEED,
                List.of(new IngredientDisplay(LucidMod.FRUIT_SEED_ITEM.get(), 1),
                        new IngredientDisplay(Items.AMETHYST_SHARD, 1), new IngredientDisplay(Items.GOLD_NUGGET, 1))),
        MOSS_BLOCK(20, 1, LucidMod.MOSS_BLOCK_ITEM, 6, Match.MOSS_BLOCK,
                List.of(new IngredientDisplay(LucidMod.GRASS_GRASS_BLOCK_ITEM.get(), 1),
                        new IngredientDisplay(Items.OAK_LOG, 1))),
        REVELATION_NUT(21, 3, LucidMod.REVELATION_NUT, 1, Match.REVELATION_NUT,
                List.of(new IngredientDisplay(LucidMod.BUBBLEBEAR_EGG.get(), 1),
                        new IngredientDisplay(LucidMod.ACCELO_BLOCK_ITEM.get(), 1)));

        private final int id;
        private final int rarityLights;
        private final Supplier<? extends Item> output;
        private final int outputCount;
        private final Match match;
        private final List<IngredientDisplay> ingredients;

        Synthesis(int id, int rarityLights, Supplier<? extends Item> output, int outputCount,
                Match match, List<IngredientDisplay> ingredients) {
            this.id = id;
            this.rarityLights = rarityLights;
            this.output = output;
            this.outputCount = outputCount;
            this.match = match;
            this.ingredients = ingredients;
        }

        RecipeDisplay display() {
            List<ItemStack> inputs = this.ingredients.stream()
                    .map(ingredient -> new ItemStack(ingredient.item(), ingredient.count()))
                    .toList();
            return new RecipeDisplay(this.id, this.rarityLights,
                    new ItemStack(this.output.get(), this.outputCount), inputs);
        }

        boolean matches(Container container) {
            return this.match.matches(container);
        }

        static Synthesis find(Container container) {
            for (Synthesis synthesis : values()) {
                if (synthesis.matches(container)) {
                    return synthesis;
                }
            }
            return null;
        }

        static Synthesis byId(int id) {
            for (Synthesis synthesis : values()) {
                if (synthesis.id == id) {
                    return synthesis;
                }
            }
            return null;
        }
    }

    private record IngredientDisplay(Item item, int count) {
    }

    public record RecipeDisplay(int id, int rarityLights, ItemStack output, List<ItemStack> ingredients) {
    }

    private enum Match {
        WOODEN_PICK {
            @Override
            boolean matches(Container container) {
                int logs = 0;
                int sticks = 0;
                for (int slot = 0; slot < container.getContainerSize(); slot++) {
                    ItemStack stack = container.getItem(slot);
                    if (stack.isEmpty()) {
                        continue;
                    }
                    if (stack.is(ItemTags.LOGS)) {
                        logs += stack.getCount();
                    } else if (stack.is(Items.STICK)) {
                        sticks += stack.getCount();
                    } else {
                        return false;
                    }
                }
                return logs == 2 && sticks == 1;
            }
        },
        BONE_PICK {
            @Override
            boolean matches(Container container) {
                int bones = 0;
                int eyes = 0;
                for (int slot = 0; slot < container.getContainerSize(); slot++) {
                    ItemStack stack = container.getItem(slot);
                    if (stack.isEmpty()) {
                        continue;
                    }
                    if (stack.is(Items.BONE)) {
                        bones += stack.getCount();
                    } else if (stack.is(Items.SPIDER_EYE)) {
                        eyes += stack.getCount();
                    } else {
                        return false;
                    }
                }
                return bones == 1 && eyes == 1;
            }
        },
        AMETHYST_KNIFE {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(Items.AMETHYST_SHARD, 1, Items.STICK, 1));
            }
        },
        CLAY_LUMP {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(Items.CLAY, 1, Items.SPIDER_EYE, 1));
            }
        },
        BALLOON {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.CYST.get(), 1, LucidMod.CLAY_LUMP.get(), 1));
            }
        },
        BALL_WAND {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.BALLOON.get(), 2, Items.STICK, 1));
            }
        },
        MAGNETITE {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(Items.IRON_INGOT, 1, Items.COAL, 1));
            }
        },
        GEAR {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.ACCELO_BLOCK_ITEM.get(), 1, LucidMod.MAGNETITE.get(), 2));
            }
        },
        ACCELO_BLOCK {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.GEAR.get(), 3, LucidMod.CACHE_CUBE_ITEM.get(), 1));
            }
        },
        TILE_BLOCK {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.CLAY_LUMP.get(), 2, Items.STONE, 1));
            }
        },
        DOUGH_RING {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(Items.BREAD, 1, Items.SUGAR, 1));
            }
        },
        PIMBLE_BLOCK {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(Items.OAK_LOG, 1, LucidMod.DOUGH_RING.get(), 1));
            }
        },
        ABBLE_BLOCK {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.PIMBLE_BLOCK_ITEM.get(), 1, LucidMod.TILE_BLOCK_ITEM.get(), 1));
            }
        },
        BLUE_PLASTIC_BLOCK {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.BALLOON.get(), 1, Items.LAPIS_LAZULI, 1));
            }
        },
        BUBBLE_HAT {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.BALLOON.get(), 1, Items.OAK_LEAVES, 1));
            }
        },
        LIMESTONE_BLOCK {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(Items.CALCITE, 2, LucidMod.MOSS_BLOCK_ITEM.get(), 1));
            }
        },
        LIMESTONE_TILE_BLOCK {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.LIMESTONE_BLOCK_ITEM.get(), 2));
            }
        },
        FRUIT_SEED {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(Items.SWEET_BERRIES, 2, Items.STICK, 1));
            }
        },
        GRASS_GRASS_BLOCK {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(LucidMod.MOSS_BLOCK_ITEM.get(), 1, LucidMod.FRUIT_SEED_ITEM.get(), 1));
            }
        },
        STYLE_SEED {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(
                        LucidMod.FRUIT_SEED_ITEM.get(), 1,
                        Items.AMETHYST_SHARD, 1,
                        Items.GOLD_NUGGET, 1));
            }
        },
        MOSS_BLOCK {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(
                        LucidMod.GRASS_GRASS_BLOCK_ITEM.get(), 1,
                        Items.OAK_LOG, 1));
            }
        },
        REVELATION_NUT {
            @Override boolean matches(Container container) {
                return exact(container, Map.of(
                        LucidMod.BUBBLEBEAR_EGG.get(), 1,
                        LucidMod.ACCELO_BLOCK_ITEM.get(), 1));
            }
        };

        static boolean exact(Container container, Map<Item, Integer> requirements) {
            Map<Item, Integer> counts = new java.util.HashMap<>();
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                if (!requirements.containsKey(stack.getItem())) {
                    return false;
                }
                counts.merge(stack.getItem(), stack.getCount(), Integer::sum);
            }
            return counts.equals(requirements);
        }

        abstract boolean matches(Container container);
    }
}
