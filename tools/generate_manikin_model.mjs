import fs from "node:fs";
import path from "node:path";

const rootDir = path.resolve(import.meta.dirname, "..");
const sourcePath = path.join(rootDir, "src/main/resources/assets/lucid/models/entity/manikin.bbmodel");
const outputPath = path.join(rootDir, "src/main/java/com/example/lucid/client/model/ManikinModel.java");
const model = JSON.parse(fs.readFileSync(sourcePath, "utf8"));
const elements = new Map(model.elements.map(element => [element.uuid, element]));
let partIndex = 0;

const number = value => `${Number((Math.abs(value) < 0.000001 ? 0 : value).toFixed(5))}F`;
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
    const cubeName = `cube_${partIndex++}`;
    const offset = [parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2]];
    geometry.push(`        ${parentVar}.addOrReplaceChild("${cubeName}", CubeListBuilder.create().texOffs(${uv[0]}, ${uv[1]}).addBox(${number(origin[0] - to[0])}, ${number(origin[1] - to[1])}, ${number(from[2] - origin[2])}, ${number(to[0] - from[0])}, ${number(to[1] - from[1])}, ${number(to[2] - from[2])}, new CubeDeformation(${number(inflate)})), PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));`);
}

function emitGroup(parentVar, parentOrigin, group, isRoot = false) {
    const groupVar = variable(group.name);
    const origin = group.origin ?? [0, 0, 0];
    const rotation = group.rotation ?? [0, 0, 0];
    const offset = isRoot
        ? [-origin[0], 24 - origin[1], origin[2]]
        : [parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2]];
    geometry.push(`        PartDefinition ${groupVar} = ${parentVar}.addOrReplaceChild("${group.name}", CubeListBuilder.create(), PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));`);
    for (const child of group.children ?? []) {
        if (typeof child === "string") emitCube(groupVar, origin, child);
        else emitGroup(groupVar, origin, child);
    }
}

for (const root of model.outliner) emitGroup("root", [0, 0, 0], root, true);

const java = `package com.example.lucid.client.model;

// Generated from assets/lucid/models/entity/manikin.bbmodel by tools/generate_manikin_model.mjs.
import java.util.Objects;

import com.example.lucid.client.renderer.ManikinRenderState;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class ManikinModel extends EntityModel<ManikinRenderState> implements ArmedModel<ManikinRenderState> {
    private final ModelPart rootBone;
    private final ModelPart pelvis;
    private final ModelPart torso;
    private final ModelPart chest;
    private final ModelPart head;
    private final ModelPart leftUpperArm;
    private final ModelPart leftForearm;
    private final ModelPart leftHand;
    private final ModelPart rightUpperArm;
    private final ModelPart rightForearm;
    private final ModelPart rightHand;
    private final ModelPart leftThigh;
    private final ModelPart leftShin;
    private final ModelPart rightThigh;
    private final ModelPart rightShin;

    public ManikinModel(ModelPart root) {
        super(root);
        var parts = root.createPartLookup();
        this.rootBone = Objects.requireNonNull(parts.apply("root"));
        this.pelvis = Objects.requireNonNull(parts.apply("pelvis"));
        this.torso = Objects.requireNonNull(parts.apply("torso"));
        this.chest = Objects.requireNonNull(parts.apply("chest"));
        this.head = Objects.requireNonNull(parts.apply("head"));
        this.leftUpperArm = Objects.requireNonNull(parts.apply("left_upper_arm"));
        this.leftForearm = Objects.requireNonNull(parts.apply("left_forearm"));
        this.leftHand = Objects.requireNonNull(parts.apply("left_hand"));
        this.rightUpperArm = Objects.requireNonNull(parts.apply("right_upper_arm"));
        this.rightForearm = Objects.requireNonNull(parts.apply("right_forearm"));
        this.rightHand = Objects.requireNonNull(parts.apply("right_hand"));
        this.leftThigh = Objects.requireNonNull(parts.apply("left_thigh"));
        this.leftShin = Objects.requireNonNull(parts.apply("left_shin"));
        this.rightThigh = Objects.requireNonNull(parts.apply("right_thigh"));
        this.rightShin = Objects.requireNonNull(parts.apply("right_shin"));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
${geometry.join("\n")}
        return LayerDefinition.create(mesh, ${model.resolution.width}, ${model.resolution.height});
    }

    @Override
    public void setupAnim(ManikinRenderState state) {
        super.setupAnim(state);
        float speed = Math.min(1.0F, state.walkAnimationSpeed);
        float stride = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.35F * speed;
        this.leftThigh.xRot += stride;
        this.rightThigh.xRot -= stride;
        this.leftShin.xRot += Math.max(0.0F, -stride) * 0.45F;
        this.rightShin.xRot += Math.max(0.0F, stride) * 0.45F;
        this.leftUpperArm.xRot -= stride * 0.75F;
        this.rightUpperArm.xRot += stride * 0.75F;
        this.leftForearm.xRot -= 0.08F + speed * 0.18F;
        this.rightForearm.xRot -= 0.08F + speed * 0.18F;

        float idle = Mth.sin(state.ageInTicks * 0.07F) * 0.025F;
        this.chest.zRot += idle;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;

        if (state.attackTime > 0.0F) {
            float swing = Mth.sin(state.attackTime * Mth.PI);
            ModelPart attackingArm = state.attackArm == HumanoidArm.LEFT ? this.leftUpperArm : this.rightUpperArm;
            ModelPart attackingForearm = state.attackArm == HumanoidArm.LEFT ? this.leftForearm : this.rightForearm;
            attackingArm.xRot -= swing * 1.8F;
            attackingForearm.xRot -= swing * 0.65F;
        }
    }

    @Override
    public void translateToHand(ManikinRenderState state, HumanoidArm arm, PoseStack poseStack) {
        this.rootBone.translateAndRotate(poseStack);
        this.pelvis.translateAndRotate(poseStack);
        this.torso.translateAndRotate(poseStack);
        this.chest.translateAndRotate(poseStack);
        ModelPart upperArm = arm == HumanoidArm.LEFT ? this.leftUpperArm : this.rightUpperArm;
        ModelPart forearm = arm == HumanoidArm.LEFT ? this.leftForearm : this.rightForearm;
        ModelPart hand = arm == HumanoidArm.LEFT ? this.leftHand : this.rightHand;
        upperArm.translateAndRotate(poseStack);
        forearm.translateAndRotate(poseStack);
        hand.translateAndRotate(poseStack);
        poseStack.translate(0.0F, 9.0F / 16.0F, 0.0F);
    }
}
`;

fs.mkdirSync(path.dirname(outputPath), {recursive: true});
fs.writeFileSync(outputPath, java);
console.log(`Generated Manikin model (${partIndex} parts).`);
