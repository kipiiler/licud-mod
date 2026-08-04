package com.example.lucid.item;

import com.example.lucid.LucidMod;
import com.example.lucid.entity.BallProjectileEntity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class BallWandItem extends Item {
    private static final int COOLDOWN_TICKS = 8;

    public BallWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            BallProjectileEntity projectile = new BallProjectileEntity(
                    LucidMod.BALL_PROJECTILE.get(), player, serverLevel);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.65F, 0.35F);
            serverLevel.addFreshEntity(projectile);
            level.playSound(null, player.blockPosition(), SoundEvents.ENDER_PEARL_THROW,
                    SoundSource.PLAYERS, 0.65F, 1.55F);
        }

        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
