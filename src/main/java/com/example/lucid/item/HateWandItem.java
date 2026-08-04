package com.example.lucid.item;

import com.example.lucid.progression.LucidStat;
import com.example.lucid.progression.LucidStats;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class HateWandItem extends Item {
    public HateWandItem(Properties properties) {
        super(properties.stacksTo(1).durability(512));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && target.level() instanceof ServerLevel serverLevel) {
            float bonus = (float)LucidStats.value(player, LucidStat.HATE) * 0.5F;
            if (bonus > 0.0F) {
                target.hurtServer(serverLevel, player.damageSources().playerAttack(player), bonus);
            }
        }
        super.hurtEnemy(stack, target, attacker);
    }
}
