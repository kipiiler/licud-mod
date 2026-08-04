import fs from "node:fs";
import path from "node:path";

const rootDir = path.resolve(import.meta.dirname, "..");
const sourcePath = path.join(rootDir, "src/main/resources/assets/lucid/models/entity/windigo_armor.bbmodel");
const outputPath = path.join(rootDir, "src/main/java/com/example/lucid/client/model/WindigoArmorModel.java");
const model = JSON.parse(fs.readFileSync(sourcePath, "utf8"));

const pivots = {
    head: [0, 24, 0], body: [0, 24, 0],
    left_arm: [5, 22, 0], right_arm: [-5, 22, 0],
    left_leg: [2, 12, 0], right_leg: [-2, 12, 0],
};
const partFor = name => name.startsWith("left_antler") || name.startsWith("right_antler") || name === "hood" || name === "brow"
    ? "head"
    : name.startsWith("left_shoulder") || name.startsWith("left_bracer") ? "left_arm"
    : name.startsWith("right_shoulder") || name.startsWith("right_bracer") ? "right_arm"
    : name.startsWith("left_thigh") || name.startsWith("left_knee") ? "left_leg"
    : name.startsWith("right_thigh") || name.startsWith("right_knee") ? "right_leg"
    : "body";
const textureFor = name => name.includes("antler") || name.includes("rib") || name.includes("knee") ? [64, 0]
    : name.includes("bracer") ? [128, 0]
    : name.includes("binding") ? [192, 0]
    : name.includes("blood") || name === "brow" ? [0, 64]
    : [0, 0];
const number = value => `${Number((Math.abs(value) < 0.000001 ? 0 : value).toFixed(4))}F`;
const radians = value => number((value ?? 0) * Math.PI / 180);
const geometry = new Map(Object.keys(pivots).map(name => [name, []]));

for (const cube of model.elements) {
    const part = partFor(cube.name);
    const pivot = pivots[part];
    const origin = cube.origin ?? pivot;
    const from = cube.from;
    const to = cube.to;
    const rotation = cube.rotation ?? [0, 0, 0];
    const uv = textureFor(cube.name);
    geometry.get(part).push(
        `        ${part}.addOrReplaceChild("${cube.name}", CubeListBuilder.create().texOffs(${uv[0]}, ${uv[1]}).addBox(${number(from[0] - origin[0])}, ${number(origin[1] - to[1])}, ${number(origin[2] - to[2])}, ${number(to[0] - from[0])}, ${number(to[1] - from[1])}, ${number(to[2] - from[2])}, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(${number(origin[0] - pivot[0])}, ${number(pivot[1] - origin[1])}, ${number(pivot[2] - origin[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));`
    );
}

const java = `package com.example.lucid.client.model;

// Generated from assets/lucid/models/entity/windigo_armor.bbmodel.
import com.example.lucid.LucidMod;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public class WindigoArmorModel extends HumanoidModel<AvatarRenderState> {
    public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "windigo_armor"), "main");

    public WindigoArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
${["head", "body", "left_arm", "right_arm", "left_leg", "right_leg"].flatMap(name => geometry.get(name)).join("\n")}
        return LayerDefinition.create(mesh, 256, 128);
    }

    public void setPieceVisibility(boolean helmet, boolean chestplate, boolean leggings) {
        this.head.visible = helmet;
        this.hat.visible = false;
        this.body.visible = chestplate;
        this.leftArm.visible = chestplate;
        this.rightArm.visible = chestplate;
        this.leftLeg.visible = leggings;
        this.rightLeg.visible = leggings;
    }
}
`;

fs.mkdirSync(path.dirname(outputPath), {recursive: true});
fs.writeFileSync(outputPath, java);
console.log(`Generated Windigo armor model from ${model.elements.length} approved cuboids.`);
