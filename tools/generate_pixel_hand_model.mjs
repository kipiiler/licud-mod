import fs from "node:fs";
import path from "node:path";

const rootDir = path.resolve(import.meta.dirname, "..");
const sourcePath = path.join(rootDir, "src/main/resources/assets/lucid/models/entity/pixel_hand_ily.bbmodel");
const modelPath = path.join(rootDir, "src/main/java/com/example/lucid/client/model/PixelHandModel.java");
const animationsPath = path.join(rootDir, "src/main/java/com/example/lucid/client/model/PixelHandAnimations.java");
const model = JSON.parse(fs.readFileSync(sourcePath, "utf8"));
const elements = new Map(model.elements.map(element => [element.uuid, element]));
const groups = new Map(model.groups.map(group => [group.uuid, group]));
const geometry = [];
const uvCalls = [];
let partIndex = 0;

const number = value => {
    const rounded = Math.abs(value) < 0.000001 ? 0 : value;
    return `${Number(rounded.toFixed(5))}F`;
};
const radians = value => number((value ?? 0) * Math.PI / 180);
const variable = name => `${name.replace(/[^a-zA-Z0-9_]/g, "_")}_${partIndex++}`;
const partName = name => name === "root" ? "hand_root" : name;

const faceDirections = new Map([
    ["north", "NORTH"], ["south", "SOUTH"],
    ["east", "WEST"], ["west", "EAST"],
    ["up", "UP"], ["down", "DOWN"],
]);

function emitCube(parentVar, parentOrigin, uuid) {
    const cube = elements.get(uuid);
    if (!cube || cube.export === false) return;
    const origin = cube.origin ?? parentOrigin;
    const rotation = cube.rotation ?? [0, 0, 0];
    const from = cube.from;
    const to = cube.to;
    const inflate = cube.inflate ?? 0;
    const cubePartName = `geometry_${partIndex}`;
    const cubeVar = variable(cube.name);
    const x = origin[0] - to[0];
    const y = origin[1] - to[1];
    const z = from[2] - origin[2];
    const dx = to[0] - from[0];
    const dy = to[1] - from[1];
    const dz = to[2] - from[2];
    const offset = [parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2]];
    geometry.push(`        PartDefinition ${cubeVar} = ${parentVar}.addOrReplaceChild("${cubePartName}", CubeListBuilder.create().texOffs(0, 0).addBox(${number(x)}, ${number(y)}, ${number(z)}, ${number(dx)}, ${number(dy)}, ${number(dz)}, new CubeDeformation(${number(inflate)})), PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));`);

    const faces = Object.entries(cube.faces ?? {})
        .filter(([, face]) => Array.isArray(face.uv) && face.texture !== null)
        .map(([faceName, face]) => `                Map.entry(Direction.${faceDirections.get(faceName)}, new float[] {${face.uv.map(number).join(", ")}})`)
        .join(",\n");
    uvCalls.push(`        remapCubeUvs(parts.apply("${cubePartName}"), Map.ofEntries(\n${faces}));`);
}

function emitGroup(parentVar, parentOrigin, node, isRoot = false) {
    const group = groups.get(node.uuid);
    if (!group) return;
    const groupVar = variable(group.name);
    const origin = group.origin ?? [0, 0, 0];
    const rotation = group.rotation ?? [0, 0, 0];
    const offset = isRoot
        ? [-origin[0], 24 - origin[1], origin[2]]
        : [parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2]];
    geometry.push(`        PartDefinition ${groupVar} = ${parentVar}.addOrReplaceChild("${partName(group.name)}", CubeListBuilder.create(), PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));`);
    for (const child of node.children ?? []) {
        if (typeof child === "string") emitCube(groupVar, origin, child);
        else emitGroup(groupVar, origin, child);
    }
}

for (const root of model.outliner) emitGroup("root", [0, 0, 0], root, true);

const animationNames = new Map([
    ["animation.pixel_hand.idle", "IDLE"],
    ["idle_to_punch", "IDLE_TO_PUNCH"],
    ["punch", "PUNCH"],
    ["punch_to_idle", "PUNCH_TO_IDLE"],
]);

function vectorFor(channel, point) {
    const values = channel === "position"
        ? [-Number(point.x), Number(point.y), Number(point.z)]
        : [-Number(point.x), -Number(point.y), Number(point.z)];
    const method = channel === "position" ? "posVec" : "degreeVec";
    return `KeyframeAnimations.${method}(${values.map(number).join(", ")})`;
}

function interpolation(frame) {
    return frame.interpolation === "catmullrom" ? "CATMULLROM" : "LINEAR";
}

function emitAnimation(animation) {
    const constant = animationNames.get(animation.name);
    if (!constant) return null;
    const lines = [`    public static final AnimationDefinition ${constant} = AnimationDefinition.Builder.withLength(${number(animation.length)})${animation.loop === "loop" ? ".looping()" : ""}`];
    for (const [boneUuid, animator] of Object.entries(animation.animators)) {
        if (!animator.keyframes?.length || !groups.has(boneUuid)) continue;
        const byChannel = Map.groupBy(animator.keyframes, frame => frame.channel);
        for (const [channel, keyframes] of byChannel) {
            if (channel !== "rotation" && channel !== "position") continue;
            const target = channel === "rotation" ? "ROTATION" : "POSITION";
            const frames = keyframes
                .sort((a, b) => a.time - b.time)
                .map(frame => `new Keyframe(${number(frame.time)}, ${vectorFor(channel, frame.data_points[0])}, AnimationChannel.Interpolations.${interpolation(frame)})`)
                .join(",\n                    ");
            lines.push(`            .addAnimation("${partName(animator.name)}", new AnimationChannel(AnimationChannel.Targets.${target},\n                    ${frames}))`);
        }
    }
    lines.push("            .build();");
    return lines.join("\n");
}

const animations = model.animations.map(emitAnimation).filter(Boolean).join("\n\n");
const modelJava = `package com.example.lucid.client.model;

// Generated from assets/lucid/models/entity/pixel_hand_ily.bbmodel.
import java.util.Map;
import java.util.Objects;

import com.example.lucid.LucidMod;
import com.example.lucid.client.renderer.PixelHandRenderState;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

public final class PixelHandModel extends EntityModel<PixelHandRenderState> {
    public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "pixel_hand_ily"), "main");
    private static final int TEXTURE_SIZE = 256;
    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation idleToPunchAnimation;
    private final KeyframeAnimation punchAnimation;
    private final KeyframeAnimation punchToIdleAnimation;

    public PixelHandModel(ModelPart root) {
        super(root);
        var parts = root.createPartLookup();
${uvCalls.join("\n")}
        this.idleAnimation = PixelHandAnimations.IDLE.bake(root);
        this.idleToPunchAnimation = PixelHandAnimations.IDLE_TO_PUNCH.bake(root);
        this.punchAnimation = PixelHandAnimations.PUNCH.bake(root);
        this.punchToIdleAnimation = PixelHandAnimations.PUNCH_TO_IDLE.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
${geometry.join("\n")}
        return LayerDefinition.create(mesh, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    private static void remapCubeUvs(ModelPart part, Map<Direction, float[]> uvs) {
        Objects.requireNonNull(part).visit(new com.mojang.blaze3d.vertex.PoseStack(), (pose, path, cubeIndex, cube) -> {
            for (int index = 0; index < cube.polygons.length; index++) {
                ModelPart.Polygon polygon = cube.polygons[index];
                Direction direction = Direction.getApproximateNearest(
                        polygon.normal().x(), polygon.normal().y(), polygon.normal().z());
                float[] uv = uvs.get(direction);
                if (uv != null) {
                    cube.polygons[index] = new ModelPart.Polygon(
                            polygon.vertices().clone(), uv[0], uv[1], uv[2], uv[3],
                            TEXTURE_SIZE, TEXTURE_SIZE, false, direction);
                }
            }
        });
    }

    @Override
    public void setupAnim(PixelHandRenderState state) {
        super.setupAnim(state);
        switch (state.action) {
            case IDLE_TO_PUNCH -> this.idleToPunchAnimation.apply((long)(state.animationTimeSeconds * 1000.0F), 1.0F);
            case PUNCH -> this.punchAnimation.apply((long)(state.animationTimeSeconds * 1000.0F), 1.0F);
            case PUNCH_TO_IDLE -> this.punchToIdleAnimation.apply((long)(state.animationTimeSeconds * 1000.0F), 1.0F);
            case IDLE -> this.idleAnimation.apply((long)(state.animationTimeSeconds * 1000.0F), 1.0F);
        }
    }
}
`;

const animationsJava = `package com.example.lucid.client.model;

// Generated from assets/lucid/models/entity/pixel_hand_ily.bbmodel.
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class PixelHandAnimations {
    private PixelHandAnimations() {}

${animations}
}
`;

fs.mkdirSync(path.dirname(modelPath), {recursive: true});
fs.writeFileSync(modelPath, modelJava);
fs.writeFileSync(animationsPath, animationsJava);
console.log(`Generated Pixel Hand model (${model.elements.length} cuboids) and ${animationNames.size} animations.`);
