package com.example.lucid.item;

import java.util.List;

import com.example.lucid.LucidMod;
import com.example.lucid.entity.GrapplingHookEntity;
import com.example.lucid.progression.BloomingSystem;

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
import net.minecraft.world.phys.AABB;

public final class GrapplingGunItem extends Item {
    private static final double HOOK_SEARCH_RADIUS = 128.0;

    public GrapplingGunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            List<GrapplingHookEntity> hooks = serverLevel.getEntitiesOfClass(
                    GrapplingHookEntity.class,
                    new AABB(player.blockPosition()).inflate(HOOK_SEARCH_RADIUS),
                    hook -> hook.isOwnedBy(player));
            if (!hooks.isEmpty()) {
                hooks.forEach(GrapplingHookEntity::retract);
                level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 0.8F, 1.3F);
            } else {
                GrapplingHookEntity hook = new GrapplingHookEntity(LucidMod.GRAPPLING_HOOK.get(), serverLevel, player);
                float velocity = 2.4F + BloomingSystem.grappleLevel(player) * 0.25F;
                hook.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 0.0F);
                serverLevel.addFreshEntity(hook);
                level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.9F, 0.75F);
            }
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
