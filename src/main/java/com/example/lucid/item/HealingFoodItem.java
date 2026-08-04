package com.example.lucid.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class HealingFoodItem extends Item {
    private final float healing;

    public HealingFoodItem(Properties properties, float healing) {
        super(properties);
        this.healing = healing;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        entity.heal(healing);
        return result;
    }
}
