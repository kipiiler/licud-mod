package com.example.lucid.item;

import com.example.lucid.LucidMod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class EmptyCapsuleItem extends Item {
    public EmptyCapsuleItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Player) && target.isAlive() && target.getHealth() <= target.getMaxHealth() * 0.5F) {
            if (!player.level().isClientSide()) {
                stack.set(DataComponents.CUSTOM_NAME, Component.literal("Capsule: ").append(target.getName()));
                stack.set(DataComponents.CUSTOM_DATA,
                        net.minecraft.world.item.component.CustomData.of(capsuleData(target)));
                target.discard();
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        if (!(context.getLevel() instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.copyTag().contains("entity")) {
            return InteractionResult.PASS;
        }
        var id = net.minecraft.resources.Identifier.tryParse(data.copyTag().getStringOr("entity", ""));
        var type = id == null ? null : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(id);
        Entity entity = type == null ? null : type.create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (entity != null) {
            entity.setPos(net.minecraft.world.phys.Vec3.atCenterOf(
                    context.getClickedPos().relative(context.getClickedFace())));
            serverLevel.addFreshEntity(entity);
            stack.remove(DataComponents.CUSTOM_DATA);
            stack.remove(DataComponents.CUSTOM_NAME);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    private static net.minecraft.nbt.CompoundTag capsuleData(LivingEntity target) {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putString("entity", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                .getKey(target.getType()).toString());
        return tag;
    }
}
