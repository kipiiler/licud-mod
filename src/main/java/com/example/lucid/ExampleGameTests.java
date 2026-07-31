package com.example.lucid;

import java.util.Comparator;
import java.util.List;

import com.example.lucid.entity.SlashFieldEntity;
import com.example.lucid.entity.WindigoEntity;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Trivial GameTests for Modernity sandbox validation.
 * These tests do not require world structures and serve as a sanity check
 * that the GameTest harness is wired correctly via runGameTestServer.
 *
 * NeoForge 26+ uses registry-based GameTest registration, not annotations.
 * See LucidMod.java for DeferredRegister and RegisterGameTestsEvent wiring.
 */
public class ExampleGameTests {

    public static void trivialAddition(GameTestHelper helper) {
        // 1 + 1 = 2 sanity check
        helper.assertTrue(1 + 1 == 2, "expected 1+1 to equal 2");
        helper.succeed();
    }

    public static void trivialMultiplication(GameTestHelper helper) {
        // 2 * 3 = 6 sanity check
        helper.assertTrue(2 * 3 == 6, "expected 2*3 to equal 6");
        helper.assertFalse(2 * 2 == 5, "expected 2*2 not to equal 5");
        helper.succeed();
    }

    public static void windigoDashTracksTargetAndStaggersTrail(GameTestHelper helper) {
        for (int x = 0; x <= 4; x++) {
            for (int z = 0; z <= 15; z++) {
                helper.setBlock(x, 1, z, Blocks.STONE);
                for (int y = 2; y <= 6; y++) {
                    helper.setBlock(x, y, z, Blocks.AIR);
                }
            }
        }

        Vec3 targetPosition = new Vec3(2.5, 2.0, 1.5);
        Vec3 startPosition = new Vec3(2.5, 2.0, 13.5);
        Vec3 absoluteTargetPosition = helper.absoluteVec(targetPosition);
        Vec3 absoluteStartPosition = helper.absoluteVec(startPosition);
        Cow target = helper.spawn(EntityTypes.COW, targetPosition, EntitySpawnReason.TRIGGERED);
        target.setAbsorptionAmount(100.0F);
        target.setNoAi(true);
        WindigoEntity windigo = helper.spawn(LucidMod.WINDIGO.get(), startPosition, EntitySpawnReason.TRIGGERED);
        windigo.setPersistenceRequired();
        windigo.setOnGround(true);
        windigo.setTarget(target);

        double initialDistance = horizontalDistance(absoluteStartPosition, absoluteTargetPosition);
        boolean[] dashSeen = {false};
        double[] maximumY = {windigo.getY()};

        for (int tick = 1; tick <= 60; tick++) {
            helper.runAtTickTime(tick, () -> {
                if (!dashSeen[0]) {
                    windigo.setTarget(target);
                }
                if (windigo.isDashing()) {
                    dashSeen[0] = true;
                    maximumY[0] = Math.max(maximumY[0], windigo.getY());
                    return;
                }
                if (!dashSeen[0]) {
                    return;
                }

                double traveled = horizontalDistance(absoluteStartPosition, windigo.position());
                double remaining = horizontalDistance(windigo.position(), absoluteTargetPosition);
                helper.assertTrue(maximumY[0] - absoluteStartPosition.y <= 2.0,
                        "dash rose more than two blocks");
                helper.assertTrue(traveled <= initialDistance + 0.5,
                        "dash overshot its initial target distance");
                helper.assertTrue(remaining <= 3.0,
                        "dash did not finish near its target");

                AABB trailBounds = new AABB(
                        0.0, 1.0, 0.0,
                        5.0, 6.0, 16.0).move(helper.absoluteVec(Vec3.ZERO));
                List<SlashFieldEntity> fields = helper.getLevel().getEntitiesOfClass(
                        SlashFieldEntity.class, trailBounds);
                helper.assertTrue(fields.size() >= 4,
                        "dash did not create enough slash fields along its path");

                SlashFieldEntity originField = fields.stream()
                        .min(Comparator.comparingDouble(field -> field.position().distanceToSqr(
                                absoluteStartPosition)))
                        .orElseThrow();
                SlashFieldEntity landingField = fields.stream()
                        .min(Comparator.comparingDouble(field -> field.position().distanceToSqr(
                                absoluteTargetPosition)))
                        .orElseThrow();
                helper.assertTrue(originField.tickCount > landingField.tickCount,
                        "slash trail fields were not staggered from origin to landing");
                helper.succeed();
            });
        }

        helper.runAtTickTime(61, () -> helper.fail(String.format(
                "Windigo did not complete a dash in time (ground=%s, noAi=%s, target=%s, los=%s, distance=%.2f, pos=%s)",
                windigo.onGround(), windigo.isNoAi(), windigo.getTarget() != null,
                windigo.hasLineOfSight(target),
                Math.sqrt(windigo.distanceToSqr(target)), windigo.position())));
    }

    private static double horizontalDistance(Vec3 first, Vec3 second) {
        double dx = first.x - second.x;
        double dz = first.z - second.z;
        return Math.sqrt(dx * dx + dz * dz);
    }
}
