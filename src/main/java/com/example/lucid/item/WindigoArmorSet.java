package com.example.lucid.item;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.example.lucid.LucidMod;
import com.example.lucid.entity.SlashFieldEntity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

public final class WindigoArmorSet {
    public static final float LIFESTEAL_HEAL = 4.0F;
    public static final int DASH_COOLDOWN_TICKS = 50;
    private static final Map<UUID, Long> LAST_DASH_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, DashTrail> ACTIVE_TRAILS = new ConcurrentHashMap<>();
    private static final double SLASH_TRAIL_SPACING = 2.75;
    private static final int TRAIL_TICKS = 12;

    private WindigoArmorSet() {
    }

    public static boolean hasFullSet(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(LucidMod.WINDIGO_HELMET.get())
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(LucidMod.WINDIGO_CHESTPLATE.get())
                && entity.getItemBySlot(EquipmentSlot.LEGS).is(LucidMod.WINDIGO_LEGGINGS.get())
                && entity.getItemBySlot(EquipmentSlot.FEET).is(LucidMod.WINDIGO_BOOTS.get());
    }

    public static boolean tryDash(ServerPlayer player) {
        if (!hasFullSet(player)) {
            return false;
        }

        long now = player.level().getGameTime();
        long remaining = DASH_COOLDOWN_TICKS - (now - LAST_DASH_TICK.getOrDefault(player.getUUID(), Long.MIN_VALUE / 2));
        if (remaining > 0) {
            return false;
        }

        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0.0, look.z);
        if (horizontal.lengthSqr() < 0.0001) {
            horizontal = new Vec3(0.0, 0.0, 1.0);
        } else {
            horizontal = horizontal.normalize();
        }
        player.setDeltaMovement(horizontal.x * 2.15, Math.max(0.32, 0.25 + look.y * 0.55), horizontal.z * 2.15);
        player.hurtMarked = true;
        player.resetFallDistance();
        LAST_DASH_TICK.put(player.getUUID(), now);

        ServerLevel level = (ServerLevel) player.level();
        Vec3 origin = player.position();
        createSlashField(level, player, origin);
        ACTIVE_TRAILS.put(player.getUUID(), new DashTrail(origin, TRAIL_TICKS));
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.6, player.getZ(),
                18, 0.35, 0.25, 0.35, 0.08);
        level.playSound(null, player.blockPosition(), SoundEvents.WIND_CHARGE_BURST.value(),
                SoundSource.PLAYERS, 0.9F, 0.75F);
        return true;
    }

    public static void tickDashTrail(ServerPlayer player) {
        DashTrail trail = ACTIVE_TRAILS.get(player.getUUID());
        if (trail == null) {
            return;
        }

        Vec3 position = player.position();
        Vec3 remaining = position.subtract(trail.lastSlashPosition);
        double distance = remaining.length();
        while (distance >= SLASH_TRAIL_SPACING) {
            trail.lastSlashPosition = trail.lastSlashPosition.add(remaining.scale(SLASH_TRAIL_SPACING / distance));
            createSlashField((ServerLevel) player.level(), player, trail.lastSlashPosition);
            remaining = position.subtract(trail.lastSlashPosition);
            distance = remaining.length();
        }

        trail.remainingTicks--;
        if (trail.remainingTicks <= 0) {
            if (position.distanceToSqr(trail.lastSlashPosition) >= 0.25) {
                createSlashField((ServerLevel) player.level(), player, position);
            }
            ACTIVE_TRAILS.remove(player.getUUID());
        }
    }

    public static boolean applyLifesteal(ServerPlayer player, LivingEntity victim) {
        if (!(victim instanceof Enemy) || !hasFullSet(player)) {
            return false;
        }

        player.heal(LIFESTEAL_HEAL);
        ServerLevel level = (ServerLevel) player.level();
        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                player.getX(), player.getY() + 1.0, player.getZ(), 8, 0.35, 0.4, 0.35, 0.05);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 0.45F, 0.7F);
        return true;
    }

    private static void createSlashField(ServerLevel level, ServerPlayer player, Vec3 position) {
        SlashFieldEntity field = LucidMod.WINDIGO_SLASH_FIELD.get().create(level, EntitySpawnReason.TRIGGERED);
        if (field != null) {
            field.snapTo(position.x, position.y + 0.1, position.z);
            field.setOwner(player);
            level.addFreshEntity(field);
        }
    }

    private static final class DashTrail {
        private Vec3 lastSlashPosition;
        private int remainingTicks;

        private DashTrail(Vec3 lastSlashPosition, int remainingTicks) {
            this.lastSlashPosition = lastSlashPosition;
            this.remainingTicks = remainingTicks;
        }
    }
}
