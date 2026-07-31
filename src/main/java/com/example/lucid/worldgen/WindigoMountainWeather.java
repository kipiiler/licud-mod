package com.example.lucid.worldgen;

import java.util.SplittableRandom;

import com.example.lucid.LucidMod;
import com.example.lucid.entity.WindigoEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Provides biome-local wind and snow without changing global Overworld weather. */
@EventBusSubscriber(modid = LucidMod.MODID)
public final class WindigoMountainWeather {
    private static final ResourceKey<Biome> WINDIGO_PEAKS = ResourceKey.create(
            Registries.BIOME,
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "windigo_peaks"));
    private static final long DAY_TICKS = 24000L;
    private static final int PARTICLE_INTERVAL_TICKS = 4;
    private static final double WIND_TERMINAL_SPEED_SQR = 0.0036;
    private static final double WIND_ACCELERATION = 0.012;

    private WindigoMountainWeather() {}

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != ServerLevel.OVERWORLD) {
            return;
        }

        long day = Math.floorDiv(level.getGameTime(), DAY_TICKS);
        DailyWeather weather = weatherFor(level.getSeed(), day);
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof LivingEntity living)
                    || !living.isAlive()
                    || living.isPassenger()
                    || !isInsideMountain(living)) {
                continue;
            }

            if (weather.windy()
                    && !(living instanceof WindigoEntity)
                    && !isWearingWindigoBoots(living)
                    && living.getDeltaMovement().horizontalDistanceSqr() < WIND_TERMINAL_SPEED_SQR) {
                living.push(
                        weather.direction().x * WIND_ACCELERATION,
                        0.0,
                        weather.direction().z * WIND_ACCELERATION);
                living.hurtMarked = true;
            }

            if (living instanceof ServerPlayer player
                    && level.getGameTime() % PARTICLE_INTERVAL_TICKS == 0) {
                spawnWeatherParticles(level, player, weather);
            }
        }
    }

    private static boolean isInsideMountain(LivingEntity living) {
        return living.level().getBiome(living.blockPosition()).is(WINDIGO_PEAKS);
    }

    private static boolean isWearingWindigoBoots(LivingEntity living) {
        return living.getItemBySlot(EquipmentSlot.FEET).is(LucidMod.WINDIGO_BOOTS.get());
    }

    static DailyWeather weatherFor(long seed, long day) {
        SplittableRandom random = new SplittableRandom(seed ^ day * 0x9E3779B97F4A7C15L);
        boolean windy = Math.floorMod(day, 5L) != 4L;
        double angle = random.nextDouble(Math.PI * 2.0);
        return new DailyWeather(windy, new Vec3(Math.cos(angle), 0.0, Math.sin(angle)));
    }

    private static void spawnWeatherParticles(ServerLevel level, ServerPlayer player, DailyWeather weather) {
        double x = player.getX();
        double y = player.getY() + 4.0;
        double z = player.getZ();
        if (weather.windy()) {
            level.sendParticles(player, ParticleTypes.SMALL_GUST, false, false,
                    x + weather.direction().x * 3.0, y, z + weather.direction().z * 3.0,
                    1, 4.0, 2.0, 4.0, 0.02);
            for (int index = 0; index < 3; index++) {
                double side = level.getRandom().nextDouble() * 12.0 - 6.0;
                double forward = level.getRandom().nextDouble() * 10.0 - 5.0;
                double particleX = x + weather.direction().x * forward - weather.direction().z * side;
                double particleZ = z + weather.direction().z * forward + weather.direction().x * side;
                level.sendParticles(player, ParticleTypes.CLOUD, false, false,
                        particleX, y + level.getRandom().nextDouble() * 3.0, particleZ,
                        0,
                        weather.direction().x * 0.32,
                        0.0,
                        weather.direction().z * 0.32,
                        1.0);
                level.sendParticles(player, ParticleTypes.SNOWFLAKE, false, false,
                        particleX, y + level.getRandom().nextDouble() * 3.0, particleZ,
                        0,
                        weather.direction().x * 0.24,
                        -0.025,
                        weather.direction().z * 0.24,
                        1.0);
            }
        } else {
            level.sendParticles(player, ParticleTypes.SNOWFLAKE, false, false,
                    x, y, z, 8, 7.0, 2.0, 7.0, 0.035);
        }
    }

    record DailyWeather(boolean windy, Vec3 direction) {}
}
