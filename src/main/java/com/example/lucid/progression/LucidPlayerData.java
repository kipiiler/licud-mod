package com.example.lucid.progression;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Central persistent schema for Lucid progression owned by a player. */
public final class LucidPlayerData {
    private static final String ROOT_KEY = "lucid_player";

    private LucidPlayerData() {
    }

    public static int getInt(Player player, String section, String key) {
        return section(player, section).getIntOr(key, 0);
    }

    public static void setInt(Player player, String section, String key, int value) {
        CompoundTag root = root(player);
        CompoundTag values = root.getCompoundOrEmpty(section);
        values.putInt(key, value);
        root.put(section, values);
        saveRoot(player, root);
    }

    public static long getLong(Player player, String section, String key) {
        return section(player, section).getLongOr(key, 0L);
    }

    public static void setLong(Player player, String section, String key, long value) {
        CompoundTag root = root(player);
        CompoundTag values = root.getCompoundOrEmpty(section);
        values.putLong(key, value);
        root.put(section, values);
        saveRoot(player, root);
    }

    public static boolean getBoolean(Player player, String section, String key) {
        return section(player, section).getBooleanOr(key, false);
    }

    public static void setBoolean(Player player, String section, String key, boolean value) {
        CompoundTag root = root(player);
        CompoundTag values = root.getCompoundOrEmpty(section);
        values.putBoolean(key, value);
        root.put(section, values);
        saveRoot(player, root);
    }

    public static String getString(Player player, String section, String key) {
        return section(player, section).getStringOr(key, "");
    }

    public static void setString(Player player, String section, String key, String value) {
        CompoundTag root = root(player);
        CompoundTag values = root.getCompoundOrEmpty(section);
        values.putString(key, value);
        root.put(section, values);
        saveRoot(player, root);
    }

    public static ItemStack getItem(Player player, String section, String key) {
        Identifier id = Identifier.tryParse(getString(player, section, key));
        Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.getValue(id);
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static void setItem(Player player, String section, String key, ItemStack stack) {
        String id = stack.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        setString(player, section, key, id);
    }

    public static CompoundTag section(Player player, String section) {
        return root(player).getCompoundOrEmpty(section);
    }

    private static CompoundTag root(Player player) {
        CompoundTag persistent = persistent(player);
        CompoundTag root = persistent.getCompoundOrEmpty(ROOT_KEY);
        persistent.put(ROOT_KEY, root);
        savePersistent(player, persistent);
        return root;
    }

    private static void saveRoot(Player player, CompoundTag root) {
        CompoundTag persistent = persistent(player);
        persistent.put(ROOT_KEY, root);
        savePersistent(player, persistent);
    }

    private static CompoundTag persistent(Player player) {
        return player.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
    }

    private static void savePersistent(Player player, CompoundTag persistent) {
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persistent);
    }
}
