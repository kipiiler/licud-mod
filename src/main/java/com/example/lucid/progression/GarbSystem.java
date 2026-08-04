package com.example.lucid.progression;

import java.util.EnumMap;
import java.util.Map;

import com.example.lucid.LucidMod;
import com.example.lucid.item.GarbItem;
import com.example.lucid.item.GarbSlot;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class GarbSystem {
    public static final String DATA_SECTION = "garb";
    private static final Map<LucidStat, Identifier> MODIFIERS = new EnumMap<>(LucidStat.class);

    static {
        for (LucidStat stat : LucidStat.values()) {
            MODIFIERS.put(stat, Identifier.fromNamespaceAndPath(LucidMod.MODID, "garb." + stat.key()));
        }
    }

    private GarbSystem() {
    }

    public static boolean equip(Player player, ItemStack held) {
        if (!(held.getItem() instanceof GarbItem garb)) {
            return false;
        }
        ItemStack previous = equipped(player, garb.slot());
        if (previous.isEmpty() && filledSlots(player) >= BloomingSystem.garbCapacity(player)) {
            player.sendSystemMessage(Component.translatable("message.lucid.garb.full",
                    BloomingSystem.garbCapacity(player)));
            return false;
        }
        ItemStack equipped = held.copyWithCount(1);
        held.shrink(1);
        setEquipped(player, garb.slot(), equipped);
        if (!previous.isEmpty() && !player.getInventory().add(previous)) {
            player.drop(previous, false);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            applyAttributes(serverPlayer);
        }
        player.sendSystemMessage(Component.translatable("message.lucid.garb.equipped", equipped.getHoverName()));
        return true;
    }

    public static ItemStack equipped(Player player, GarbSlot slot) {
        return LucidPlayerData.getItem(player, DATA_SECTION, slot.name().toLowerCase());
    }

    public static void setEquipped(Player player, GarbSlot slot, ItemStack stack) {
        LucidPlayerData.setItem(player, DATA_SECTION, slot.name().toLowerCase(), stack);
    }

    public static double modifier(Player player, LucidStat stat) {
        double total = 0.0;
        for (GarbSlot slot : GarbSlot.values()) {
            ItemStack stack = equipped(player, slot);
            if (stack.getItem() instanceof GarbItem garb) {
                total += garb.modifier(stat);
            }
        }
        return total;
    }

    public static int filledSlots(Player player) {
        int count = 0;
        for (GarbSlot slot : GarbSlot.values()) {
            if (!equipped(player, slot).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public static void applyAttributes(ServerPlayer player) {
        update(player.getAttribute(Attributes.MAX_HEALTH), LucidStat.HEART,
                modifier(player, LucidStat.HEART) * 2.0, AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.OXYGEN_BONUS), LucidStat.LUNG,
                modifier(player, LucidStat.LUNG), AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.ATTACK_DAMAGE), LucidStat.POWER,
                modifier(player, LucidStat.POWER), AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.MOVEMENT_SPEED), LucidStat.SPEED,
                modifier(player, LucidStat.SPEED) * 0.01, AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.FRICTION_MODIFIER), LucidStat.SLIP,
                modifier(player, LucidStat.SLIP) * 0.15, AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER), LucidStat.MUSH,
                modifier(player, LucidStat.MUSH) * -0.1, AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.JUMP_STRENGTH), LucidStat.LEAP,
                modifier(player, LucidStat.LEAP) * 0.08, AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY), LucidStat.FLUID,
                Math.min(1.0, modifier(player, LucidStat.FLUID) * 0.2), AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.GRAVITY), LucidStat.MASS,
                modifier(player, LucidStat.MASS) * 0.01, AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.KNOCKBACK_RESISTANCE), LucidStat.MASS,
                Math.min(1.0, modifier(player, LucidStat.MASS) * 0.1), AttributeModifier.Operation.ADD_VALUE,
                "mass_knockback");
        update(player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), LucidStat.SPAN,
                modifier(player, LucidStat.SPAN) * 0.5, AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE), LucidStat.SPAN,
                modifier(player, LucidStat.SPAN) * 0.5, AttributeModifier.Operation.ADD_VALUE,
                "span_entity");
        update(player.getAttribute(Attributes.ARMOR), LucidStat.MASS,
                equipped(player, GarbSlot.BODY).is(LucidMod.AGATE_ARMOR.get()) ? 6.0 : 0.0,
                AttributeModifier.Operation.ADD_VALUE, "agate_armor");
        if (equipped(player, GarbSlot.HEAD).is(LucidMod.OMNI_HAT.get())) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.NIGHT_VISION, 240, 0, true, false, true));
        }
        if (player.tickCount % 240 == 0 && equipped(player, GarbSlot.NECK).is(LucidMod.VOCAL_STRING.get())) {
            player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BELL.value(),
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.35F, 1.4F);
        }
    }

    private static void update(AttributeInstance attribute, LucidStat stat, double amount,
            AttributeModifier.Operation operation) {
        update(attribute, stat, amount, operation, stat.key());
    }

    private static void update(AttributeInstance attribute, LucidStat stat, double amount,
            AttributeModifier.Operation operation, String suffix) {
        if (attribute == null) {
            return;
        }
        Identifier id = suffix.equals(stat.key())
                ? MODIFIERS.get(stat)
                : Identifier.fromNamespaceAndPath(LucidMod.MODID, "garb." + suffix);
        if (amount == 0.0) {
            attribute.removeModifier(id);
        } else {
            attribute.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }
}
