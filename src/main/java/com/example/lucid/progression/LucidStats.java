package com.example.lucid.progression;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class LucidStats {
    private static final String SECTION = "stats";

    private LucidStats() {
    }

    public static double value(Player player, LucidStat stat) {
        if (stat == LucidStat.BLOOM) {
            return BloomingSystem.level(player);
        }
        return LucidPlayerData.getInt(player, SECTION, stat.key()) + GarbSystem.modifier(player, stat);
    }

    public static int persistentValue(Player player, LucidStat stat) {
        return stat == LucidStat.BLOOM
                ? BloomingSystem.level(player)
                : LucidPlayerData.getInt(player, SECTION, stat.key());
    }

    public static void add(Player player, LucidStat stat, int amount) {
        if (stat != LucidStat.BLOOM && amount != 0) {
            LucidPlayerData.setInt(player, SECTION, stat.key(), persistentValue(player, stat) + amount);
        }
    }

    public static void apply(ServerPlayer player) {
        BloomingSystem.applyAttributes(player);
        GarbSystem.applyAttributes(player);
    }
}
