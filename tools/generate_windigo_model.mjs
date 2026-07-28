import fs from "node:fs";
import path from "node:path";

const rootDir = path.resolve(import.meta.dirname, "..");
const sourcePath = path.join(rootDir, "src/main/resources/assets/lucid/models/entity/windigo.bbmodel");
const outputPath = path.join(rootDir, "src/main/java/com/example/lucid/client/model/WindigoModel.java");
const animationsOutputPath = path.join(rootDir, "src/main/java/com/example/lucid/client/model/WindigoAnimations.java");
const model = JSON.parse(fs.readFileSync(sourcePath, "utf8"));
const elements = new Map(model.elements.map(element => [element.uuid, element]));
const groups = new Map(model.groups.map(group => [group.uuid, group]));
let partIndex = 0;

const number = value => {
    const rounded = Math.abs(value) < 0.000001 ? 0 : value;
    return `${Number(rounded.toFixed(5))}F`;
};
const radians = value => number((value ?? 0) * Math.PI / 180);
const variable = name => `${name.replace(/[^a-zA-Z0-9_]/g, "_")}_${partIndex++}`;
const geometry = [];

function emitCube(parentVar, parentOrigin, uuid) {
    const cube = elements.get(uuid);
    if (!cube || cube.export === false) return;
    const origin = cube.origin ?? parentOrigin;
    const rotation = cube.rotation ?? [0, 0, 0];
    const from = cube.from;
    const to = cube.to;
    const uv = cube.uv_offset ?? [0, 0];
    const inflate = cube.inflate ?? 0;
    const cubeName = `cube_${partIndex}`;
    const x = origin[0] - to[0];
    const y = origin[1] - to[1];
    const z = from[2] - origin[2];
    const dx = to[0] - from[0];
    const dy = to[1] - from[1];
    const dz = to[2] - from[2];
    const offset = [parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2]];
    geometry.push(`        ${parentVar}.addOrReplaceChild("${cubeName}", CubeListBuilder.create().texOffs(${uv[0]}, ${uv[1]}).addBox(${number(x)}, ${number(y)}, ${number(z)}, ${number(dx)}, ${number(dy)}, ${number(dz)}, new CubeDeformation(${number(inflate)})), PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));`);
    partIndex++;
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
    geometry.push(`        PartDefinition ${groupVar} = ${parentVar}.addOrReplaceChild("${group.name}", CubeListBuilder.create(), PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));`);
    for (const child of node.children ?? []) {
        if (typeof child === "string") emitCube(groupVar, origin, child);
        else emitGroup(groupVar, origin, child);
    }
}

for (const root of model.outliner) emitGroup("root", [0, 0, 0], root, true);

const animationNames = new Map([
    ["animation.windigo.idle", "IDLE"],
    ["animation.windigo.walk", "WALK"],
    ["animation.windigo.dash", "DASH"],
    ["animation.windigo.attack", "ATTACK"],
]);

function vectorFor(channel, point) {
    const values = channel === "position"
        ? [-Number(point.x), Number(point.y), Number(point.z)]
        : [-Number(point.x), -Number(point.y), Number(point.z)];
    const method = channel === "position" ? "posVec" : "degreeVec";
    return `KeyframeAnimations.${method}(${values.map(number).join(", ")})`;
}

function emitAnimation(animation) {
    const constant = animationNames.get(animation.name);
    if (!constant) return null;
    const lines = [`    public static final AnimationDefinition ${constant} = AnimationDefinition.Builder.withLength(${number(animation.length)})${animation.loop === "loop" ? ".looping()" : ""}`];
    for (const [boneUuid, animator] of Object.entries(animation.animators)) {
        if (!animator.keyframes?.length || !groups.has(boneUuid)) continue;
        const byChannel = Map.groupBy(animator.keyframes, keyframe => keyframe.channel);
        for (const [channel, keyframes] of byChannel) {
            if (channel !== "rotation" && channel !== "position") continue;
            const target = channel === "rotation" ? "ROTATION" : "POSITION";
            const frames = keyframes
                .sort((a, b) => a.time - b.time)
                .map(frame => `new Keyframe(${number(frame.time)}, ${vectorFor(channel, frame.data_points[0])}, AnimationChannel.Interpolations.LINEAR)`)
                .join(",\n                    ");
            lines.push(`            .addAnimation("${animator.name}", new AnimationChannel(AnimationChannel.Targets.${target},\n                    ${frames}))`);
        }
    }
    lines.push("            .build();");
    return lines.join("\n");
}

const animationDefinitions = model.animations.map(emitAnimation).filter(Boolean).join("\n\n");

const java = `package com.example.lucid.client.model;

// Generated from assets/lucid/models/entity/windigo.bbmodel by tools/generate_windigo_model.mjs.
import java.util.Objects;

import com.example.lucid.client.renderer.WindigoRenderState;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class WindigoModel extends EntityModel<WindigoRenderState> {
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart leftArm;
    private final ModelPart leftArmDown;
    private final ModelPart rightArm;
    private final ModelPart rightArmDown;
    private final ModelPart leftLeg;
    private final ModelPart leftLegDown;
    private final ModelPart rightLeg;
    private final ModelPart rightLegDown;
    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation dashAnimation;
    private final KeyframeAnimation attackAnimation;

    public WindigoModel(ModelPart root) {
        super(root);
        var parts = root.createPartLookup();
        this.body = Objects.requireNonNull(parts.apply("body"));
        this.head = Objects.requireNonNull(parts.apply("head"));
        this.jaw = Objects.requireNonNull(parts.apply("jaw"));
        this.leftArm = Objects.requireNonNull(parts.apply("left_arm"));
        this.leftArmDown = Objects.requireNonNull(parts.apply("left_arm_down"));
        this.rightArm = Objects.requireNonNull(parts.apply("right_arm"));
        this.rightArmDown = Objects.requireNonNull(parts.apply("right_arm_down"));
        this.leftLeg = Objects.requireNonNull(parts.apply("left_leg"));
        this.leftLegDown = Objects.requireNonNull(parts.apply("left_leg_down"));
        this.rightLeg = Objects.requireNonNull(parts.apply("right_leg"));
        this.rightLegDown = Objects.requireNonNull(parts.apply("right_leg_down"));
        this.idleAnimation = WindigoAnimations.IDLE.bake(root);
        this.walkAnimation = WindigoAnimations.WALK.bake(root);
        this.dashAnimation = WindigoAnimations.DASH.bake(root);
        this.attackAnimation = WindigoAnimations.ATTACK.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
${geometry.join("\n")}
        return LayerDefinition.create(mesh, ${model.resolution.width}, ${model.resolution.height});
    }

    @Override
    public void setupAnim(WindigoRenderState state) {
        super.setupAnim(state);
        if (state.isDashing) {
            this.dashAnimation.apply((long)(state.dashAnimationTime * 1000.0F), 1.0F);
        } else if (state.attackTime > 0.0F) {
            this.attackAnimation.apply((long)(state.attackTime * 1100.0F), 1.0F);
        } else if (state.walkAnimationSpeed > 0.03F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1.5F, 2.5F);
        } else {
            this.idleAnimation.apply((long)(state.ageInTicks * 50.0F), 1.0F);
        }

        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
    }
}
`;

const animationsJava = `package com.example.lucid.client.model;

// Generated from assets/lucid/models/entity/windigo.bbmodel by tools/generate_windigo_model.mjs.
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class WindigoAnimations {
    private WindigoAnimations() {
    }

${animationDefinitions}
}
`;

fs.mkdirSync(path.dirname(outputPath), {recursive: true});
fs.writeFileSync(outputPath, java);
fs.writeFileSync(animationsOutputPath, animationsJava);
console.log(`Generated Windigo model (${partIndex} parts) and ${animationNames.size} authored animations.`);
