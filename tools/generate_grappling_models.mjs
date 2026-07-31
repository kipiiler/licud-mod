import fs from "node:fs";
import path from "node:path";

const rootDir = path.resolve(import.meta.dirname, "..");
const resourceDir = path.join(rootDir, "src/main/resources/assets/lucid/models/entity");
const javaDir = path.join(rootDir, "src/main/java/com/example/lucid/client/model");
const models = [
    {
        id: "grappling_gun",
        className: "GrapplingGunModel",
        stateClass: "GrapplingGunRenderState",
        textureSize: 256,
        animations: true,
    },
    {
        id: "grappling_hook_projectile",
        className: "GrapplingHookModel",
        stateClass: "GrapplingHookRenderState",
        textureSize: 128,
        animations: false,
    },
];

const number = value => {
    const rounded = Math.abs(Number(value)) < 0.000001 ? 0 : Number(value);
    return `${Number(rounded.toFixed(5))}F`;
};
const radians = value => number((value ?? 0) * Math.PI / 180);
const faceDirections = new Map([
    ["north", "NORTH"], ["south", "SOUTH"],
    ["east", "WEST"], ["west", "EAST"],
    ["up", "UP"], ["down", "DOWN"],
]);

function buildGeometry(config, model) {
    const elements = new Map(model.elements.map(element => [element.uuid, element]));
    const groups = new Map();
    const geometry = [];
    const uvCalls = [];
    let partIndex = 0;
    const variable = name => `${name.replace(/[^a-zA-Z0-9_]/g, "_")}_${partIndex++}`;

    function collect(nodes) {
        for (const node of nodes ?? []) {
            if (typeof node === "string") continue;
            groups.set(node.uuid, node);
            collect(node.children);
        }
    }
    collect(model.outliner);

    function emitCube(parentVar, parentOrigin, uuid) {
        const cube = elements.get(uuid);
        if (!cube || cube.export === false) return;
        const origin = cube.origin ?? parentOrigin;
        const rotation = cube.rotation ?? [0, 0, 0];
        const cubePartName = `geometry_${partIndex}`;
        const cubeVar = variable(cube.name);
        const x = origin[0] - cube.to[0];
        const y = origin[1] - cube.to[1];
        const z = cube.from[2] - origin[2];
        const dx = cube.to[0] - cube.from[0];
        const dy = cube.to[1] - cube.from[1];
        const dz = cube.to[2] - cube.from[2];
        const offset = [parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2]];
        geometry.push(`        PartDefinition ${cubeVar} = ${parentVar}.addOrReplaceChild("${cubePartName}", CubeListBuilder.create().texOffs(0, 0).addBox(${number(x)}, ${number(y)}, ${number(z)}, ${number(dx)}, ${number(dy)}, ${number(dz)}, new CubeDeformation(${number(cube.inflate ?? 0)})), PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));`);
        const faces = Object.entries(cube.faces ?? {})
            .filter(([, face]) => Array.isArray(face.uv) && face.texture !== null)
            .map(([faceName, face]) => `                Map.entry(Direction.${faceDirections.get(faceName)}, new float[] {${face.uv.map(number).join(", ")}})`)
            .join(",\n");
        uvCalls.push(`        remapCubeUvs(parts.apply("${cubePartName}"), Map.ofEntries(\n${faces}));`);
    }

    function emitGroup(parentVar, parentOrigin, node, isRoot = false) {
        const origin = node.origin ?? [0, 0, 0];
        const rotation = node.rotation ?? [0, 0, 0];
        const groupVar = variable(node.name);
        const offset = isRoot
            ? [-origin[0], 24 - origin[1], origin[2]]
            : [parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2]];
        geometry.push(`        PartDefinition ${groupVar} = ${parentVar}.addOrReplaceChild("${node.name}", CubeListBuilder.create(), PartPose.offsetAndRotation(${number(offset[0])}, ${number(offset[1])}, ${number(offset[2])}, ${radians(-rotation[0])}, ${radians(-rotation[1])}, ${radians(rotation[2])}));`);
        for (const child of node.children ?? []) {
            if (typeof child === "string") emitCube(groupVar, origin, child);
            else emitGroup(groupVar, origin, child);
        }
    }
    for (const node of model.outliner) emitGroup("root", [0, 0, 0], node, true);
    return {geometry, uvCalls, groupNames: new Set([...groups.values()].map(group => group.name))};
}

function emitAnimations(animationJson, validBones) {
    const names = new Map([
        ["animation.grappling_gun.idle", "IDLE"],
        ["animation.grappling_gun.fire", "FIRE"],
        ["animation.grappling_gun.recoil", "RECOIL"],
        ["animation.grappling_gun.reload_retract", "RELOAD_RETRACT"],
    ]);
    const definitions = [];
    for (const [name, animation] of Object.entries(animationJson.animations)) {
        const constant = names.get(name);
        if (!constant) continue;
        const lines = [`    public static final AnimationDefinition ${constant} = AnimationDefinition.Builder.withLength(${number(animation.animation_length)})${animation.loop ? ".looping()" : ""}`];
        for (const [bone, channels] of Object.entries(animation.bones ?? {})) {
            if (!validBones.has(bone)) continue;
            for (const channel of ["rotation", "position", "scale"]) {
                const data = channels[channel];
                if (!data) continue;
                const entries = Array.isArray(data)
                    ? [["0", data]]
                    : Object.entries(data).sort((a, b) => Number(a[0]) - Number(b[0]));
                const target = channel === "rotation" ? "ROTATION" : channel === "position" ? "POSITION" : "SCALE";
                const method = channel === "rotation" ? "degreeVec" : channel === "position" ? "posVec" : "scaleVec";
                const frames = entries.map(([time, value]) => {
                    const vector = Array.isArray(value) ? value : value.post ?? value.pre;
                    const converted = channel === "rotation"
                        ? [-vector[0], -vector[1], vector[2]]
                        : channel === "position"
                            ? [-vector[0], vector[1], vector[2]]
                            : vector;
                    const interpolation = value?.lerp_mode === "catmullrom" ? "CATMULLROM" : "LINEAR";
                    return `new Keyframe(${number(time)}, KeyframeAnimations.${method}(${converted.map(number).join(", ")}), AnimationChannel.Interpolations.${interpolation})`;
                }).join(",\n                    ");
                lines.push(`            .addAnimation("${bone}", new AnimationChannel(AnimationChannel.Targets.${target},\n                    ${frames}))`);
            }
        }
        lines.push("            .build();");
        definitions.push(lines.join("\n"));
    }
    return definitions.join("\n\n");
}

function writeModel(config) {
    const sourcePath = path.join(resourceDir, `${config.id}.bbmodel`);
    const model = JSON.parse(fs.readFileSync(sourcePath, "utf8"));
    const {geometry, uvCalls, groupNames} = buildGeometry(config, model);
    const animationFields = config.animations ? `
    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation fireAnimation;
    private final KeyframeAnimation recoilAnimation;
    private final KeyframeAnimation reloadAnimation;` : "";
    const animationInit = config.animations ? `
        this.idleAnimation = GrapplingGunAnimations.IDLE.bake(root);
        this.fireAnimation = GrapplingGunAnimations.FIRE.bake(root);
        this.recoilAnimation = GrapplingGunAnimations.RECOIL.bake(root);
        this.reloadAnimation = GrapplingGunAnimations.RELOAD_RETRACT.bake(root);` : "";
    const setupAnim = config.animations ? `
    @Override
    public void setupAnim(${config.stateClass} state) {
        super.setupAnim(state);
        long time = (long)(state.animationTimeSeconds * 1000.0F);
        switch (state.action) {
            case IDLE -> this.idleAnimation.apply(time, 1.0F);
            case FIRE -> this.fireAnimation.apply(time, 1.0F);
            case RECOIL -> this.recoilAnimation.apply(time, 1.0F);
            case RELOAD_RETRACT -> this.reloadAnimation.apply(time, 1.0F);
        }
    }
` : "";
    const java = `package com.example.lucid.client.model;

// Generated by tools/generate_grappling_models.mjs.
import java.util.Map;
import java.util.Objects;

import com.example.lucid.LucidMod;
import com.example.lucid.client.renderer.${config.stateClass};

${config.animations ? "import net.minecraft.client.animation.KeyframeAnimation;\n" : ""}import net.minecraft.client.model.EntityModel;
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

public final class ${config.className} extends EntityModel<${config.stateClass}> {
    public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "${config.id}"), "main");
    private static final int TEXTURE_SIZE = ${config.textureSize};${animationFields}

    public ${config.className}(ModelPart root) {
        super(root);
        var parts = root.createPartLookup();
${uvCalls.join("\n")}${animationInit}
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
                Direction direction = Direction.getApproximateNearest(polygon.normal().x(), polygon.normal().y(), polygon.normal().z());
                float[] uv = uvs.get(direction);
                if (uv != null) {
                    cube.polygons[index] = new ModelPart.Polygon(polygon.vertices().clone(), uv[0], uv[1], uv[2], uv[3],
                            TEXTURE_SIZE, TEXTURE_SIZE, false, direction);
                }
            }
        });
    }
${setupAnim}}
`;
    fs.writeFileSync(path.join(javaDir, `${config.className}.java`), java);
    if (config.animations) {
        const json = JSON.parse(fs.readFileSync(path.join(resourceDir, "grappling_gun.animation.json"), "utf8"));
        const animations = `package com.example.lucid.client.model;

// Generated by tools/generate_grappling_models.mjs.
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class GrapplingGunAnimations {
    private GrapplingGunAnimations() {}

${emitAnimations(json, groupNames)}
}
`;
        fs.writeFileSync(path.join(javaDir, "GrapplingGunAnimations.java"), animations);
    }
    console.log(`Generated ${config.className} from ${config.id}.bbmodel`);
}

fs.mkdirSync(javaDir, {recursive: true});
for (const config of models) writeModel(config);
