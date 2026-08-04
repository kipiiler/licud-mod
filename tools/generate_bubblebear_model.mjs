import fs from "node:fs";
import path from "node:path";

const rootDir = path.resolve(import.meta.dirname, "..");
const sourcePath = path.join(rootDir, "src/main/resources/assets/lucid/models/entity/bubblebear.bbmodel");
const outputPath = path.join(rootDir, "src/main/java/com/example/lucid/client/model/BubblebearModel.java");
const model = JSON.parse(fs.readFileSync(sourcePath, "utf8"));
const elements = new Map(model.elements.map(element => [element.uuid, element]));
const methods = [];
let partIndex = 0;

const number = value => `${Number((Math.abs(value) < 0.000001 ? 0 : value).toFixed(5))}F`;
const radians = value => number((value ?? 0) * Math.PI / 180);
const methodName = name => `create${name.replace(/(^|_)([a-z])/g, (_, prefix, letter) => letter.toUpperCase())}`;
const uv = face => `{${face.uv.map(number).join(", ")}}`;

function cubeExpression(cube, parentOrigin) {
    const origin = cube.origin ?? parentOrigin;
    const rotation = cube.rotation ?? [0, 0, 0];
    const from = cube.from;
    const to = cube.to;
    const faces = cube.faces;
    const faceUvs = [faces.down, faces.up, faces.east, faces.south, faces.west, faces.north]
            .map(uv)
            .join(", ");
    const offset = [parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2]];
    return `cubePart(cube(${number(origin[0] - to[0])}, ${number(origin[1] - to[1])}, ${number(from[2] - origin[2])}, ${number(to[0] - from[0])}, ${number(to[1] - from[1])}, ${number(to[2] - from[2])}, new float[][]{${faceUvs}}), PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}))`;
}

function emitGroup(group, parentOrigin, isRoot = false) {
    const name = methodName(group.name);
    const origin = group.origin ?? [0, 0, 0];
    const rotation = group.rotation ?? [0, 0, 0];
    const offset = isRoot
        ? [-origin[0], 24 - origin[1], origin[2]]
        : [parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2]];
    const children = [];
    for (const child of group.children ?? []) {
        if (typeof child === "string") {
            const cube = elements.get(child);
            if (cube && cube.export !== false) {
                children.push(`        children.put("${cube.name}_${partIndex++}", ${cubeExpression(cube, origin)});`);
            }
        } else {
            emitGroup(child, origin);
            children.push(`        children.put("${child.name}", ${methodName(child.name)}());`);
        }
    }
    methods.push(`    private static ModelPart ${name}() {
        Map<String, ModelPart> children = new HashMap<>();
${children.join("\n")}
        return part(List.of(), children, PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));
    }
`);
}

const rootGroup = model.outliner[0];
emitGroup(rootGroup, [0, 0, 0], true);

const java = `package com.example.lucid.client.model;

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
    private static final int TEXTURE_WIDTH = ${model.resolution.width};
    private static final int TEXTURE_HEIGHT = ${model.resolution.height};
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
        this(${methodName(rootGroup.name)}());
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

${methods.reverse().join("\n")}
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
`;

fs.mkdirSync(path.dirname(outputPath), {recursive: true});
fs.writeFileSync(outputPath, java);
console.log(`Generated Bubblebear model (${partIndex} textured parts).`);
