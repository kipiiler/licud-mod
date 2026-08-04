package com.example.lucid.client.model;

// Generated from the promoted img2blockbench Bubblebear model.
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public final class BubblebearModel extends EntityModel<LivingEntityRenderState> {
    private static final int TEXTURE_WIDTH = 128;
    private static final int TEXTURE_HEIGHT = 128;
    private static final Direction[] FACE_ORDER = {
            Direction.DOWN, Direction.UP, Direction.WEST,
            Direction.NORTH, Direction.EAST, Direction.SOUTH
    };

    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart sprout;
    private final ModelPart flower;

    public BubblebearModel() {
        this(createRoot());
    }

    private BubblebearModel(ModelPart root) {
        super(root);
        var parts = root.createPartLookup();
        this.body = Objects.requireNonNull(parts.apply("body"));
        this.leftArm = Objects.requireNonNull(parts.apply("left_arm"));
        this.rightArm = Objects.requireNonNull(parts.apply("right_arm"));
        this.leftLeg = Objects.requireNonNull(parts.apply("left_leg"));
        this.rightLeg = Objects.requireNonNull(parts.apply("right_leg"));
        this.sprout = Objects.requireNonNull(parts.apply("sprout"));
        this.flower = Objects.requireNonNull(parts.apply("flower"));
    }

    private static ModelPart cubePart(ModelPart.Cube cube, PartPose pose) {
        return part(List.of(cube), Map.of(), pose);
    }

    private static ModelPart part(List<ModelPart.Cube> cubes, Map<String, ModelPart> children, PartPose pose) {
        ModelPart part = new ModelPart(cubes, children);
        part.setInitialPose(pose);
        part.loadPose(pose);
        return part;
    }

    private static ModelPart.Cube cube(
            float minX, float minY, float minZ,
            float width, float height, float depth,
            float[][] faceUvs) {
        ModelPart.Cube cube = new ModelPart.Cube(
                0, 0, minX, minY, minZ, width, height, depth,
                0.0F, 0.0F, 0.0F, false,
                TEXTURE_WIDTH, TEXTURE_HEIGHT, EnumSet.allOf(Direction.class));
        for (int i = 0; i < FACE_ORDER.length; i++) {
            float[] face = faceUvs[i];
            ModelPart.Polygon source = cube.polygons[i];
            cube.polygons[i] = new ModelPart.Polygon(
                    source.vertices(), face[0], face[1], face[2], face[3],
                    TEXTURE_WIDTH, TEXTURE_HEIGHT, false, FACE_ORDER[i]);
        }
        return cube;
    }

    private static ModelPart createRoot() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("body", createBody());
        children.put("left_leg", createLeftLeg());
        children.put("right_leg", createRightLeg());
        return part(List.of(), children, PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createRightLeg() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("right_leg_cube_15", cubePart(cube(-1.6F, 0F, -1.75F, 3F, 4F, 3.5F, new float[][]{{76F, 36F, 82F, 43F}, {66F, 36F, 72F, 43F}, {41F, 36F, 34F, 44F}, {45F, 36F, 51F, 44F}, {55F, 36F, 62F, 44F}, {30F, 36F, 24F, 44F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        return part(List.of(), children, PartPose.offsetAndRotation(2.1F, -4F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createLeftLeg() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("left_leg_cube_14", cubePart(cube(-1.4F, 0F, -1.75F, 3F, 4F, 3.5F, new float[][]{{14F, 36F, 20F, 43F}, {4F, 36F, 10F, 43F}, {97F, 24F, 90F, 32F}, {101F, 24F, 107F, 32F}, {111F, 24F, 118F, 32F}, {86F, 24F, 80F, 32F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        return part(List.of(), children, PartPose.offsetAndRotation(-2.1F, -4F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createBody() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("body_cube_0", cubePart(cube(-4F, -8F, -2.5F, 8F, 8F, 5F, new float[][]{{92F, 4F, 108F, 14F}, {72F, 4F, 88F, 14F}, {34F, 4F, 24F, 20F}, {38F, 4F, 54F, 20F}, {58F, 4F, 68F, 20F}, {20F, 4F, 4F, 20F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("left_ear_1", cubePart(cube(-4F, -8.5F, -1.5F, 2F, 1F, 2F, new float[][]{{4F, 48F, 8F, 52F}, {118F, 36F, 122F, 40F}, {98F, 36F, 94F, 38F}, {102F, 36F, 106F, 38F}, {110F, 36F, 114F, 38F}, {90F, 36F, 86F, 38F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("right_ear_2", cubePart(cube(2F, -8.5F, -1.5F, 2F, 1F, 2F, new float[][]{{52F, 48F, 56F, 52F}, {44F, 48F, 48F, 52F}, {24F, 48F, 20F, 50F}, {28F, 48F, 32F, 50F}, {36F, 48F, 40F, 50F}, {16F, 48F, 12F, 50F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("left_arm", createLeftArm());
        children.put("right_arm", createRightArm());
        children.put("sprout", createSprout());
        return part(List.of(), children, PartPose.offsetAndRotation(0F, -4F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createSprout() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("stem_lower_5", cubePart(cube(-0.25F, -2.25F, -0.25F, 0.5F, 2.5F, 0.5F, new float[][]{{85F, 48F, 86F, 49F}, {80F, 48F, 81F, 49F}, {66F, 48F, 65F, 53F}, {70F, 48F, 71F, 53F}, {75F, 48F, 76F, 53F}, {61F, 48F, 60F, 53F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.13963F)));
        children.put("stem_upper_6", cubePart(cube(-0.25F, -1.55F, -0.25F, 0.5F, 1.5F, 0.5F, new float[][]{{115F, 48F, 116F, 49F}, {110F, 48F, 111F, 49F}, {96F, 48F, 95F, 51F}, {100F, 48F, 101F, 51F}, {105F, 48F, 106F, 51F}, {91F, 48F, 90F, 51F}}), PartPose.offsetAndRotation(0F, -1.7F, 0F, 0F, 0F, 0.20944F)));
        children.put("left_leaf_7", cubePart(cube(0F, -0.65F, -0.5F, 2F, 0.5F, 1F, new float[][]{{32F, 57F, 36F, 59F}, {24F, 57F, 28F, 59F}, {6F, 57F, 4F, 58F}, {10F, 57F, 14F, 58F}, {18F, 57F, 20F, 58F}, {124F, 48F, 120F, 49F}}), PartPose.offsetAndRotation(0F, -1.6F, 0F, 0F, 0F, -0.38397F)));
        children.put("right_leaf_8", cubePart(cube(-1.8F, -0.35F, -0.5F, 2F, 0.5F, 1F, new float[][]{{76F, 57F, 80F, 59F}, {68F, 57F, 72F, 59F}, {50F, 57F, 48F, 58F}, {54F, 57F, 58F, 58F}, {62F, 57F, 64F, 58F}, {44F, 57F, 40F, 58F}}), PartPose.offsetAndRotation(-0.2F, -1.9F, 0F, 0F, 0F, 0.38397F)));
        children.put("flower", createFlower());
        return part(List.of(), children, PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createFlower() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("flower_center_cube_9", cubePart(cube(-0.6F, -0.6F, -0.5F, 1F, 1F, 1F, new float[][]{{114F, 57F, 116F, 59F}, {108F, 57F, 110F, 59F}, {92F, 57F, 90F, 59F}, {96F, 57F, 98F, 59F}, {102F, 57F, 104F, 59F}, {86F, 57F, 84F, 59F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("flower_top_10", cubePart(cube(-0.6F, -1.6F, -0.25F, 1F, 1F, 0.5F, new float[][]{{26F, 63F, 28F, 64F}, {20F, 63F, 22F, 64F}, {5F, 63F, 4F, 65F}, {9F, 63F, 11F, 65F}, {15F, 63F, 16F, 65F}, {122F, 57F, 120F, 59F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("flower_bottom_11", cubePart(cube(-0.6F, 0.4F, -0.25F, 1F, 1F, 0.5F, new float[][]{{60F, 63F, 62F, 64F}, {54F, 63F, 56F, 64F}, {39F, 63F, 38F, 65F}, {43F, 63F, 45F, 65F}, {49F, 63F, 50F, 65F}, {34F, 63F, 32F, 65F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("flower_left_12", cubePart(cube(0.4F, -0.6F, -0.25F, 1F, 1F, 0.5F, new float[][]{{94F, 63F, 96F, 64F}, {88F, 63F, 90F, 64F}, {73F, 63F, 72F, 65F}, {77F, 63F, 79F, 65F}, {83F, 63F, 84F, 65F}, {68F, 63F, 66F, 65F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("flower_right_13", cubePart(cube(-1.6F, -0.6F, -0.25F, 1F, 1F, 0.5F, new float[][]{{4F, 69F, 6F, 70F}, {122F, 63F, 124F, 64F}, {107F, 63F, 106F, 65F}, {111F, 63F, 113F, 65F}, {117F, 63F, 118F, 65F}, {102F, 63F, 100F, 65F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        return part(List.of(), children, PartPose.offsetAndRotation(-0.4F, -3.4F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createRightArm() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("right_arm_cube_4", cubePart(cube(-0.25F, -0.5F, -1.25F, 1.5F, 4F, 2.5F, new float[][]{{73F, 24F, 76F, 29F}, {66F, 24F, 69F, 29F}, {46F, 24F, 41F, 32F}, {50F, 24F, 53F, 32F}, {57F, 24F, 62F, 32F}, {37F, 24F, 34F, 32F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.06981F)));
        return part(List.of(), children, PartPose.offsetAndRotation(4F, -5F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createLeftArm() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("left_arm_cube_3", cubePart(cube(-1.25F, -0.5F, -1.25F, 1.5F, 4F, 2.5F, new float[][]{{27F, 24F, 30F, 29F}, {20F, 24F, 23F, 29F}, {124F, 4F, 119F, 12F}, {4F, 24F, 7F, 32F}, {11F, 24F, 16F, 32F}, {115F, 4F, 112F, 12F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.06981F)));
        return part(List.of(), children, PartPose.offsetAndRotation(-4F, -5F, 0F, 0F, 0F, 0F));
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        float speed = Math.min(1.0F, state.walkAnimationSpeed);
        float stride = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.15F * speed;
        this.leftLeg.xRot += stride;
        this.rightLeg.xRot -= stride;
        this.leftArm.xRot -= stride * 0.65F;
        this.rightArm.xRot += stride * 0.65F;
        this.body.zRot += Mth.sin(state.ageInTicks * 0.08F) * 0.018F;
        this.sprout.zRot += Mth.sin(state.ageInTicks * 0.12F) * 0.05F;
        this.flower.zRot -= Mth.sin(state.ageInTicks * 0.12F) * 0.025F;
    }
}
