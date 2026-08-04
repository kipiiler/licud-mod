package com.example.lucid.progression;

import java.util.ArrayList;
import java.util.List;

import com.example.lucid.LucidMod;
import com.example.lucid.menu.BloomingMenu;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BloomingSystem {
    public static final int OPTION_COUNT = 5;
    private static final String ROOT_KEY = "lucid_blooming";
    private static final String XP_KEY = "xp";
    private static final String LEVEL_KEY = "level";
    private static final String PENDING_KEY = "pending";
    private static final Identifier LIFE_MODIFIER = Identifier.fromNamespaceAndPath(LucidMod.MODID, "bloom.life");
    private static final Identifier AIR_MODIFIER = Identifier.fromNamespaceAndPath(LucidMod.MODID, "bloom.air");
    private static final Identifier SPEED_MODIFIER = Identifier.fromNamespaceAndPath(LucidMod.MODID, "bloom.speed");

    private BloomingSystem() {
    }

    public static void addExperience(ServerPlayer player, int amount) {
        if (amount <= 0) {
            return;
        }
        setValue(player, XP_KEY, experience(player) + amount);
        rollPending(player);
        if (isPending(player)) {
            player.level().getServer().execute(() -> open(player));
        }
    }

    public static void tick(ServerPlayer player) {
        if (player.tickCount % 40 == 0) {
            applyAttributes(player);
            applyAccumulator(player);
        }
        if (isPending(player) && player.containerMenu == player.inventoryMenu) {
            open(player);
        }
    }

    private static void rollPending(ServerPlayer player) {
        if (!isPending(player) && experience(player) >= threshold(player)) {
            setValue(player, XP_KEY, experience(player) - threshold(player));
            LucidPlayerData.setBoolean(player, ROOT_KEY, PENDING_KEY, true);
        }
    }

    public static void open(ServerPlayer player) {
        if (!isPending(player) || player.containerMenu instanceof BloomingMenu) {
            return;
        }
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, menuPlayer) -> new BloomingMenu(containerId, inventory),
                Component.translatable("container.lucid.blooming")));
    }

    public static void forceBloom(ServerPlayer player) {
        LucidPlayerData.setBoolean(player, ROOT_KEY, PENDING_KEY, true);
        open(player);
    }

    public static int[] optionsFor(Player player) {
        List<Integer> pool = new ArrayList<>();
        for (BloomOption option : BloomOption.canonicalValues()) {
            pool.add(option.id());
        }
        int start = Math.floorMod(player.getUUID().hashCode() + level(player) * 3, pool.size());
        int[] options = new int[OPTION_COUNT];
        for (int index = 0; index < OPTION_COUNT; index++) {
            options[index] = pool.get((start + index) % pool.size());
        }
        return options;
    }

    public static boolean choose(ServerPlayer player, int optionId) {
        if (!isPending(player)) {
            return false;
        }
        boolean offered = false;
        for (int candidate : optionsFor(player)) {
            offered |= candidate == optionId;
        }
        BloomOption option = BloomOption.byId(optionId);
        if (!offered || option == null) {
            return false;
        }

        LucidPlayerData.setBoolean(player, ROOT_KEY, PENDING_KEY, false);
        setValue(player, LEVEL_KEY, level(player) + 1);
        setValue(player, option.key(), optionLevel(player, option) + 1);
        grantReward(player, option);
        applyAttributes(player);
        player.sendSystemMessage(Component.translatable("message.lucid.blooming.chosen", option.displayName()));
        player.closeContainer();
        rollPending(player);
        return true;
    }

    private static void grantReward(ServerPlayer player, BloomOption option) {
        ItemStack reward = switch (option) {
            case CACHE_FLUX -> new ItemStack(LucidMod.CACHE_CUBE.get(), 3);
            case EXPANSION -> new ItemStack(LucidMod.EXPANSION_POUCH.get());
            case QUALIA_LINK -> new ItemStack(LucidMod.CLONAQUALIA_BLOCK.get());
            case PLANTER -> new ItemStack(LucidMod.FRUIT_SEED_ITEM.get(), 3);
            case REJUVENATION_ANCHOR -> new ItemStack(LucidMod.REJUVENATION_ANCHOR_ITEM.get());
            case TIAMANA_LEYLINE -> new ItemStack(LucidMod.DORMANT_PENDANT.get());
            case VERMIN_SHAPER -> new ItemStack(LucidMod.EMPTY_CAPSULE.get());
            case WANDERING_SPIRIT -> new ItemStack(LucidMod.DYBBUK_NECKLACE.get());
            case DIVINE_NECTAR -> new ItemStack(Items.GOLD_BLOCK);
            default -> ItemStack.EMPTY;
        };
        if (option == BloomOption.FAITH_SURGE) {
            LucidPlayerData.setInt(player, "stats", LucidStat.FAITH.key(),
                    LucidPlayerData.getInt(player, "stats", LucidStat.FAITH.key()) + 3);
        } else if (option == BloomOption.HATE_SURGE) {
            LucidPlayerData.setInt(player, "stats", LucidStat.HATE.key(),
                    LucidPlayerData.getInt(player, "stats", LucidStat.HATE.key()) + 3);
        }
        if (!reward.isEmpty() && !player.getInventory().add(reward)) {
            player.drop(reward, false);
        }
    }

    public static void applyAttributes(ServerPlayer player) {
        updateAttribute(player.getAttribute(Attributes.MAX_HEALTH), LIFE_MODIFIER,
                optionLevel(player, BloomOption.LIFE_SURGE) * 2.0);
        updateAttribute(player.getAttribute(Attributes.OXYGEN_BONUS), AIR_MODIFIER,
                optionLevel(player, BloomOption.AIR_SURGE) * 5.0);
        updateAttribute(player.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_MODIFIER,
                optionLevel(player, BloomOption.VELOCITY) * 0.02);
    }

    private static void updateAttribute(AttributeInstance attribute, Identifier id, double amount) {
        if (attribute == null) {
            return;
        }
        if (amount == 0.0) {
            attribute.removeModifier(id);
        } else {
            attribute.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static int grappleLevel(Player player) {
        return optionLevel(player, BloomOption.GRAPPLE_SURGE);
    }

    public static boolean isPending(Player player) {
        if (LucidPlayerData.getBoolean(player, ROOT_KEY, PENDING_KEY)) {
            return true;
        }
        CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        boolean legacy = persisted.getCompoundOrEmpty(ROOT_KEY).getBooleanOr(PENDING_KEY, false);
        if (legacy) {
            LucidPlayerData.setBoolean(player, ROOT_KEY, PENDING_KEY, true);
        }
        return legacy;
    }

    public static int experience(Player player) {
        return value(player, XP_KEY);
    }

    public static int level(Player player) {
        return value(player, LEVEL_KEY);
    }

    public static int threshold(Player player) {
        return 4 + level(player) * 2;
    }

    public static int optionLevel(Player player, BloomOption option) {
        return value(player, option.key());
    }

    public static int garbCapacity(Player player) {
        return Math.min(com.example.lucid.item.GarbSlot.values().length,
                3 + optionLevel(player, BloomOption.BEAUTY));
    }

    private static void applyAccumulator(ServerPlayer player) {
        int bonus = optionLevel(player, BloomOption.ACCUMULATOR) * 8;
        if (bonus == 0) {
            return;
        }
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            int base = stack.getItem().getDefaultMaxStackSize();
            if (!stack.isEmpty() && base > 1) {
                stack.set(DataComponents.MAX_STACK_SIZE, Math.min(99, base + bonus));
            }
        }
    }

    private static int value(Player player, String key) {
        int current = LucidPlayerData.getInt(player, ROOT_KEY, key);
        if (current != 0) {
            return current;
        }
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        CompoundTag legacy = persisted.getCompoundOrEmpty(ROOT_KEY);
        int migrated = legacy.getIntOr(key, 0);
        if (migrated != 0) {
            LucidPlayerData.setInt(player, ROOT_KEY, key, migrated);
        }
        return migrated;
    }

    private static void setValue(Player player, String key, int value) {
        LucidPlayerData.setInt(player, ROOT_KEY, key, value);
    }

    @Deprecated
    private static CompoundTag data(Player player) {
        CompoundTag data = new CompoundTag();
        data.putInt(XP_KEY, experience(player));
        data.putInt(LEVEL_KEY, level(player));
        return data;
    }

    public enum BloomOption {
        LIFE_SURGE(0, "life", Items.GOLDEN_APPLE),
        AIR_SURGE(1, "air", Items.NAUTILUS_SHELL),
        VELOCITY(2, "velocity", Items.SUGAR),
        GRAPPLE_SURGE(3, "grapple", null),
        CACHE_FLUX(4, "cache", null),
        EXPANSION(5, "expansion", null),
        QUALIA_LINK(6, "qualia", null),
        BEAUTY(7, "beauty", Items.PINK_PETALS),
        ACCUMULATOR(8, "accumulator", Items.BUNDLE),
        FAITH_SURGE(9, "faith", Items.GLOWSTONE_DUST),
        HATE_SURGE(10, "hate", Items.FERMENTED_SPIDER_EYE),
        PLANTER(11, "planter", null),
        REJUVENATION_ANCHOR(12, "rejuvenation", null),
        TIAMANA_LEYLINE(13, "tiamana", null),
        VERMIN_SHAPER(14, "vermin_shaper", null),
        WANDERING_SPIRIT(15, "wandering_spirit", null),
        DIVINE_NECTAR(16, "divine_nectar", Items.GOLD_BLOCK);

        private static final BloomOption[] CANONICAL = {
                LIFE_SURGE, AIR_SURGE, BEAUTY, CACHE_FLUX, ACCUMULATOR,
                EXPANSION, FAITH_SURGE, HATE_SURGE, PLANTER, QUALIA_LINK,
                REJUVENATION_ANCHOR, TIAMANA_LEYLINE, VERMIN_SHAPER,
                WANDERING_SPIRIT, DIVINE_NECTAR
        };

        private final int id;
        private final String key;
        private final Item icon;

        BloomOption(int id, String key, Item icon) {
            this.id = id;
            this.key = key;
            this.icon = icon;
        }

        public int id() {
            return this.id;
        }

        public String key() {
            return this.key;
        }

        public Component displayName() {
            return Component.translatable("bloom.lucid." + this.key);
        }

        public Component description() {
            return Component.translatable("bloom.lucid." + this.key + ".description");
        }

        public ItemStack iconStack() {
            return switch (this) {
                case GRAPPLE_SURGE -> new ItemStack(LucidMod.GRAPPLING_GUN.get());
                case CACHE_FLUX -> new ItemStack(LucidMod.CACHE_CUBE.get());
                case EXPANSION -> new ItemStack(LucidMod.EXPANSION_POUCH.get());
                case QUALIA_LINK -> new ItemStack(LucidMod.CLONAQUALIA_BLOCK.get());
                case PLANTER -> new ItemStack(LucidMod.FRUIT_SEED_ITEM.get());
                case REJUVENATION_ANCHOR -> new ItemStack(LucidMod.REJUVENATION_ANCHOR_ITEM.get());
                case TIAMANA_LEYLINE -> new ItemStack(LucidMod.DORMANT_PENDANT.get());
                case VERMIN_SHAPER -> new ItemStack(LucidMod.EMPTY_CAPSULE.get());
                case WANDERING_SPIRIT -> new ItemStack(LucidMod.DYBBUK_NECKLACE.get());
                default -> new ItemStack(this.icon);
            };
        }

        public static BloomOption[] canonicalValues() {
            return CANONICAL.clone();
        }

        public static BloomOption byId(int id) {
            for (BloomOption option : values()) {
                if (option.id == id) {
                    return option;
                }
            }
            return null;
        }
    }
}
