package com.example.lucid.client.model;

// Generated from the promoted img2blockbench FruitFemme model.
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

public final class FruitFemmeModel extends EntityModel<LivingEntityRenderState> {
    private static final int TEXTURE_WIDTH = 128;
    private static final int TEXTURE_HEIGHT = 128;
    private static final Direction[] FACE_ORDER = {
            Direction.DOWN, Direction.UP, Direction.WEST,
            Direction.NORTH, Direction.EAST, Direction.SOUTH
    };

    private final ModelPart body;
    private final ModelPart upperBody;
    private final ModelPart stem;

    public FruitFemmeModel() {
        this(createRoot());
    }

    private FruitFemmeModel(ModelPart root) {
        super(root);
        var parts = root.createPartLookup();
        this.body = Objects.requireNonNull(parts.apply("body"));
        this.upperBody = Objects.requireNonNull(parts.apply("upper_body"));
        this.stem = Objects.requireNonNull(parts.apply("stem"));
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
        return part(List.of(), children, PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createBody() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("lower_base_0", cubePart(cube(-3.75F, -4F, -2.75F, 7.5F, 4F, 5.5F, new float[][]{{91F, 4F, 106F, 15F}, {72F, 4F, 87F, 15F}, {34F, 4F, 23F, 12F}, {38F, 4F, 53F, 12F}, {57F, 4F, 68F, 12F}, {19F, 4F, 4F, 12F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("lower_body_1", cubePart(cube(-4.5F, -7F, -3F, 9F, 4F, 6F, new float[][]{{102F, 19F, 120F, 31F}, {80F, 19F, 98F, 31F}, {38F, 19F, 26F, 27F}, {42F, 19F, 60F, 27F}, {64F, 19F, 76F, 27F}, {22F, 19F, 4F, 27F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("upper_body", createUpperBody());
        return part(List.of(), children, PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createUpperBody() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("waist_2", cubePart(cube(-4F, -1.5F, -2.75F, 8F, 2F, 5.5F, new float[][]{{94F, 35F, 110F, 46F}, {74F, 35F, 90F, 46F}, {35F, 35F, 24F, 39F}, {39F, 35F, 55F, 39F}, {59F, 35F, 70F, 39F}, {20F, 35F, 4F, 39F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("upper_body_3", cubePart(cube(-3.5F, -5.25F, -2.5F, 7F, 4.5F, 5F, new float[][]{{86F, 50F, 100F, 60F}, {68F, 50F, 82F, 60F}, {32F, 50F, 22F, 59F}, {36F, 50F, 50F, 59F}, {54F, 50F, 64F, 59F}, {18F, 50F, 4F, 59F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("pear_crown_4", cubePart(cube(-2.5F, -6.5F, -2F, 5F, 1F, 4F, new float[][]{{44F, 64F, 54F, 72F}, {30F, 64F, 40F, 72F}, {126F, 50F, 118F, 52F}, {4F, 64F, 14F, 66F}, {18F, 64F, 26F, 66F}, {114F, 50F, 104F, 52F}}), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        children.put("stem", createStem());
        return part(List.of(), children, PartPose.offsetAndRotation(0F, -7F, 0F, 0F, 0F, 0F));
    }

    private static ModelPart createStem() {
        Map<String, ModelPart> children = new HashMap<>();
        children.put("stem_cube_5", cubePart(cube(-0.5F, -3.5F, -0.5F, 1F, 4F, 1F, new float[][]{{88F, 64F, 90F, 66F}, {82F, 64F, 84F, 66F}, {66F, 64F, 64F, 72F}, {70F, 64F, 72F, 72F}, {76F, 64F, 78F, 72F}, {60F, 64F, 58F, 72F}}), PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, 0F, -0.05236F)));
        return part(List.of(), children, PartPose.offsetAndRotation(0F, -7F, 0F, 0F, 0F, 0F));
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        float speed = Math.min(1.0F, state.walkAnimationSpeed);
        float slide = Mth.sin(state.walkAnimationPos * 0.5F) * speed;
        this.body.zRot += slide * 0.035F;
        this.upperBody.zRot -= slide * 0.025F;
        this.stem.zRot += Mth.sin(state.ageInTicks * 0.1F) * 0.045F;
    }
}
