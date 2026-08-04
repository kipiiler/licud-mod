package com.example.lucid.client.model;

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
        PartDefinition root_0 = root.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition pelvis_1 = root_0.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -16F, 0F, 0F, 0F, 0F));
        pelvis_1.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(0, 0).addBox(-4.25F, -3.5F, -2.75F, 8.5F, 5F, 5.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition torso_3 = pelvis_1.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -2.5F, 0F, 0F, 0F, 0F));
        torso_3.addOrReplaceChild("cube_4", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, -2.5F, 7F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition chest_5 = torso_3.addOrReplaceChild("chest", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -3.5F, 0F, 0F, 0F, 0F));
        chest_5.addOrReplaceChild("cube_6", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -4.75F, -3F, 11F, 5.5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition neck_7 = chest_5.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -4.5F, 0F, 0F, 0F, 0F));
        neck_7.addOrReplaceChild("cube_8", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -1.5F, -2F, 4F, 2F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition head_9 = neck_7.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -1F, 0F, 0F, 0F, 0F));
        head_9.addOrReplaceChild("cube_10", CubeListBuilder.create().texOffs(0, 0).addBox(-3.75F, -7.75F, -3.5F, 7.5F, 8.5F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition left_upper_arm_11 = chest_5.addOrReplaceChild("left_upper_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.7F, -3F, 0F, 0F, 0F, 0F));
        left_upper_arm_11.addOrReplaceChild("cube_12", CubeListBuilder.create().texOffs(0, 0).addBox(-2.3F, -0.5F, -2F, 4F, 8F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.06981F));
        PartDefinition left_forearm_13 = left_upper_arm_11.addOrReplaceChild("left_forearm", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.7F, 6.5F, 0F, 0F, 0F, 0F));
        left_forearm_13.addOrReplaceChild("cube_14", CubeListBuilder.create().texOffs(0, 0).addBox(-1.85F, -0.5F, -1.75F, 3.5F, 7F, 3.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.03491F));
        PartDefinition left_hand_15 = left_forearm_13.addOrReplaceChild("left_hand", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.3F, 5.7F, 0F, 0F, 0F, 0F));
        left_hand_15.addOrReplaceChild("cube_16", CubeListBuilder.create().texOffs(0, 0).addBox(-2.05F, -0.45F, -2F, 3.5F, 3.5F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition right_upper_arm_17 = chest_5.addOrReplaceChild("right_upper_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(5.7F, -3F, 0F, 0F, 0F, 0F));
        right_upper_arm_17.addOrReplaceChild("cube_18", CubeListBuilder.create().texOffs(0, 0).addBox(-1.7F, -0.5F, -2F, 4F, 8F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.06981F));
        PartDefinition right_forearm_19 = right_upper_arm_17.addOrReplaceChild("right_forearm", CubeListBuilder.create(), PartPose.offsetAndRotation(0.7F, 6.5F, 0F, 0F, 0F, 0F));
        right_forearm_19.addOrReplaceChild("cube_20", CubeListBuilder.create().texOffs(0, 0).addBox(-1.65F, -0.5F, -1.75F, 3.5F, 7F, 3.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.03491F));
        PartDefinition right_hand_21 = right_forearm_19.addOrReplaceChild("right_hand", CubeListBuilder.create(), PartPose.offsetAndRotation(0.3F, 5.7F, 0F, 0F, 0F, 0F));
        right_hand_21.addOrReplaceChild("cube_22", CubeListBuilder.create().texOffs(0, 0).addBox(-1.45F, -0.45F, -2F, 3.5F, 3.5F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition left_thigh_23 = pelvis_1.addOrReplaceChild("left_thigh", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.5F, -0.5F, 0F, 0F, 0F, 0F));
        left_thigh_23.addOrReplaceChild("cube_24", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -0.5F, -2.25F, 4F, 8F, 4.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition left_shin_25 = left_thigh_23.addOrReplaceChild("left_shin", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 7F, 0F, 0F, 0F, 0F));
        left_shin_25.addOrReplaceChild("cube_26", CubeListBuilder.create().texOffs(0, 0).addBox(-1.75F, -0.5F, -1.75F, 3.5F, 7F, 3.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition left_foot_27 = left_shin_25.addOrReplaceChild("left_foot", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 6.5F, 0F, 0F, 0F, 0F));
        left_foot_27.addOrReplaceChild("cube_28", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, 0F, -2F, 4F, 3F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition right_thigh_29 = pelvis_1.addOrReplaceChild("right_thigh", CubeListBuilder.create(), PartPose.offsetAndRotation(2.5F, -0.5F, 0F, 0F, 0F, 0F));
        right_thigh_29.addOrReplaceChild("cube_30", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -0.5F, -2.25F, 4F, 8F, 4.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition right_shin_31 = right_thigh_29.addOrReplaceChild("right_shin", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 7F, 0F, 0F, 0F, 0F));
        right_shin_31.addOrReplaceChild("cube_32", CubeListBuilder.create().texOffs(0, 0).addBox(-1.75F, -0.5F, -1.75F, 3.5F, 7F, 3.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition right_foot_33 = right_shin_31.addOrReplaceChild("right_foot", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 6.5F, 0F, 0F, 0F, 0F));
        right_foot_33.addOrReplaceChild("cube_34", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, 0F, -2F, 4F, 3F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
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
