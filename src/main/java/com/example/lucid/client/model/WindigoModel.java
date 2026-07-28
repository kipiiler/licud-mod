package com.example.lucid.client.model;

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
        PartDefinition full_0 = root.addOrReplaceChild("full", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition body_1 = full_0.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -23.91044F, 2.68763F, 0F, 0F, 0F));
        body_1.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(21, 80).addBox(-2.8F, -3.4F, -2.5F, 5.6F, 8.8F, 5.3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.59634F, -0.34465F, -0.2618F, 0F, 0F));
        body_1.addOrReplaceChild("cube_3", CubeListBuilder.create().texOffs(39, 5).addBox(-4.8F, -6.9F, -3.7F, 9.6F, 6.8F, 10.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -9.66631F, -2.51717F, 0.3927F, 0F, 0F));
        body_1.addOrReplaceChild("cube_4", CubeListBuilder.create().texOffs(67, 0).addBox(-3.8F, -2.9F, -2.8F, 7.6F, 7.8F, 6.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -7.61129F, -1.22208F, 0.3927F, 0F, 0F));
        body_1.addOrReplaceChild("cube_5", CubeListBuilder.create().texOffs(0, 50).addBox(-3.8F, -0.9F, -4.8F, 7.6F, 5.8F, 9.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -17.13924F, -6.5662F, 0.95993F, 0F, 0F));
        body_1.addOrReplaceChild("cube_6", CubeListBuilder.create().texOffs(64, 21).addBox(-1.8F, -4.9F, -5.2F, 3.6F, 9.8F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.32955F, -12.17291F, -2.47304F, 0.38059F, -0.09921F, 0.24267F));
        body_1.addOrReplaceChild("cube_7", CubeListBuilder.create().texOffs(0, 64).addBox(-1.8F, -4.9F, -5.2F, 3.6F, 9.8F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.32955F, -12.17291F, -2.47304F, 0.38059F, 0.09921F, -0.24267F));
        PartDefinition head_8 = body_1.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -15.01499F, -7.87917F, 0F, 0F, 0F));
        head_8.addOrReplaceChild("cube_9", CubeListBuilder.create().texOffs(49, 106).addBox(-1.8F, -0.9F, -3.3F, 3.6F, 5.8F, 4.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -4.60183F, -0.52164F, 0.5236F, 0F, 0F));
        head_8.addOrReplaceChild("cube_10", CubeListBuilder.create().texOffs(66, 74).addBox(-2.8F, -2.4F, -2.8F, 5.6F, 6.8F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -5.79786F, -1.35953F, 1.65806F, 0F, 0F));
        head_8.addOrReplaceChild("cube_11", CubeListBuilder.create().texOffs(39, 113).addBox(-1.9F, -7.6F, -0.2F, 3.8F, 5F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -5.81529F, -1.16029F, 1.65806F, 0F, 0F));
        head_8.addOrReplaceChild("cube_12", CubeListBuilder.create().texOffs(0, 29).addBox(-1.7F, -7.4F, -2.2F, 3.4F, 4.8F, 2F, new CubeDeformation(0.24F)), PartPose.offsetAndRotation(0F, -5.81529F, -1.16029F, 1.65806F, 0F, 0F));
        head_8.addOrReplaceChild("cube_13", CubeListBuilder.create().texOffs(74, 48).addBox(-2.8F, -2.4F, -2.8F, 5.6F, 6.8F, 7F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, -5.79786F, -1.35953F, 1.65806F, 0F, 0F));
        head_8.addOrReplaceChild("cube_14", CubeListBuilder.create().texOffs(24, 41).addBox(-0.44882F, 3.04593F, -4.8F, 12.6F, 0F, 9.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -14.64213F, -2.06694F, 1.27743F, 0.46231F, -0.13393F));
        head_8.addOrReplaceChild("cube_15", CubeListBuilder.create().texOffs(0, 41).addBox(-12.15118F, 3.04593F, -4.8F, 12.6F, 0F, 9.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -14.64213F, -2.06694F, 1.27743F, -0.46231F, 0.13393F));
        head_8.addOrReplaceChild("cube_16", CubeListBuilder.create().texOffs(0, 25).addBox(-13.15118F, 3.04593F, -4.8F, 13.6F, 0F, 10.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -13.7936F, 1.89286F, 0.85762F, -0.37506F, 0.30689F));
        head_8.addOrReplaceChild("cube_17", CubeListBuilder.create().texOffs(0, 15).addBox(-0.44882F, 3.04593F, -4.8F, 13.6F, 0F, 10.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -13.7936F, 1.89286F, 0.85762F, 0.37506F, -0.30689F));
        head_8.addOrReplaceChild("cube_18", CubeListBuilder.create().texOffs(0, 22).addBox(-1.9F, -7.6F, -0.2F, 3.8F, 5F, 2F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, -5.81529F, -1.16029F, 1.65806F, 0F, 0F));
        PartDefinition jaw_19 = head_8.addOrReplaceChild("jaw", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -3.49503F, -2.2318F, 0.3927F, 0F, 0F));
        jaw_19.addOrReplaceChild("cube_20", CubeListBuilder.create().texOffs(0, 64).addBox(-2.3F, -5.36762F, -0.91726F, 4.6F, 6.4F, 1.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0.33017F, -0.73675F, 2.00713F, 0F, 0F));
        jaw_19.addOrReplaceChild("cube_21", CubeListBuilder.create().texOffs(73, 112).addBox(-2.3F, -5.36762F, 0.28274F, 4.6F, 5.4F, 2F, new CubeDeformation(-0.001F)), PartPose.offsetAndRotation(0F, 0.33017F, -0.73675F, 2.00713F, 0F, 0F));
        jaw_19.addOrReplaceChild("cube_22", CubeListBuilder.create().texOffs(0, 15).addBox(-2.3F, -5.36762F, -0.91726F, 4.6F, 6.4F, 1.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, 0.33017F, -0.73675F, 2.00713F, 0F, 0F));
        body_1.addOrReplaceChild("cube_23", CubeListBuilder.create().texOffs(80, 13).addBox(-2.8F, -0.4F, -2.5F, 5.6F, 8.8F, 5.3F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(0F, -1.59634F, -0.34465F, -0.2618F, 0F, 0F));
        body_1.addOrReplaceChild("cube_24", CubeListBuilder.create().texOffs(48, 41).addBox(-3.8F, -0.9F, -4.8F, 7.6F, 5.8F, 9.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, -17.13924F, -6.5662F, 0.95993F, 0F, 0F));
        body_1.addOrReplaceChild("cube_25", CubeListBuilder.create().texOffs(58, 55).addBox(-1.8F, -4.9F, -5.2F, 3.6F, 9.8F, 10F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-4.32955F, -12.17291F, -2.47304F, 0.38059F, 0.09921F, -0.24267F));
        body_1.addOrReplaceChild("cube_26", CubeListBuilder.create().texOffs(32, 50).addBox(-1.8F, -4.9F, -5.2F, 3.6F, 9.8F, 10F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(4.32955F, -12.17291F, -2.47304F, 0.38059F, -0.09921F, 0.24267F));
        body_1.addOrReplaceChild("cube_27", CubeListBuilder.create().texOffs(26, 25).addBox(-4.8F, -3.4F, -5.25F, 9.6F, 6.8F, 10.5F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, -13.49305F, -2.42455F, 0.3927F, 0F, 0F));
        body_1.addOrReplaceChild("cube_28", CubeListBuilder.create().texOffs(41, 85).addBox(-5.8F, -7.4F, 0.25F, 11.6F, 9.8F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -11.71095F, 3.72558F, 0.61087F, 0F, 0F));
        body_1.addOrReplaceChild("cube_29", CubeListBuilder.create().texOffs(90, 29).addBox(-5.8F, -6.9F, 0.9F, 11.6F, 6.8F, 0.1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -15.04938F, 4.13473F, 0.95993F, 0F, 0F));
        body_1.addOrReplaceChild("cube_30", CubeListBuilder.create().texOffs(0, 0).addBox(-8.8F, 0F, -7.8F, 17.6F, 0F, 15.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -16.55546F, -6.70343F, 0.87266F, 0F, 0F));
        body_1.addOrReplaceChild("cube_31", CubeListBuilder.create().texOffs(0, 35).addBox(-5.8F, -6.2F, 1.8F, 11.6F, 6.8F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -16.72889F, 3.47958F, 1.39626F, 0F, 0F));
        PartDefinition left_arm_32 = body_1.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(5.79554F, -11.63179F, -2.60944F, 0F, 0F, 0F));
        left_arm_32.addOrReplaceChild("cube_33", CubeListBuilder.create().texOffs(55, 96).addBox(-0.06532F, -3.56052F, -3.18269F, 5.6F, 5.8F, 5.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.54229F, -0.78361F, 0.45017F, 0.50403F, 0.05958F, 0.62727F));
        left_arm_32.addOrReplaceChild("cube_34", CubeListBuilder.create().texOffs(105, 84).addBox(5.53468F, -2.56052F, -2.18269F, 7.6F, 3.8F, 3.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.54229F, -0.78361F, 0.45017F, 0.50403F, 0.05958F, 0.62727F));
        left_arm_32.addOrReplaceChild("cube_35", CubeListBuilder.create().texOffs(91, 46).addBox(5.53468F, -2.56052F, -2.18269F, 7.6F, 3.8F, 4.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-0.54229F, -0.78361F, 0.45017F, 0.50403F, 0.05958F, 0.62727F));
        left_arm_32.addOrReplaceChild("cube_36", CubeListBuilder.create().texOffs(93, 0).addBox(-0.06532F, -3.56052F, -3.18269F, 5.6F, 5.8F, 5.6F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(-0.54229F, -0.78361F, 0.45017F, 0.50403F, 0.05958F, 0.62727F));
        PartDefinition left_arm_down_37 = left_arm_32.addOrReplaceChild("left_arm_down", CubeListBuilder.create(), PartPose.offsetAndRotation(10.16173F, 6.34768F, -0.67835F, 0F, 0F, 0F));
        left_arm_down_37.addOrReplaceChild("cube_38", CubeListBuilder.create().texOffs(31, 104).addBox(-3F, -1.9F, -1.5F, 4F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.87398F, 1.21387F, -0.21153F, 0.98535F, -0.95399F, -0.29388F));
        left_arm_down_37.addOrReplaceChild("cube_39", CubeListBuilder.create().texOffs(78, 93).addBox(-1.5F, -1.5F, -3.5F, 3F, 3F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.68463F, 4.71723F, -2.6254F, 0.98535F, -0.95399F, -0.29388F));
        PartDefinition left_finger1_40 = left_arm_down_37.addOrReplaceChild("left_finger1", CubeListBuilder.create(), PartPose.offsetAndRotation(7.13957F, 6.1272F, -5.20564F, 0F, 0F, 0F));
        left_finger1_40.addOrReplaceChild("cube_41", CubeListBuilder.create().texOffs(71, 33).addBox(-1.28147F, -0.53901F, -6.50718F, 0F, 4F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.4F, 0.2F, 0.5F, 1.18144F, -0.89981F, 0.05961F));
        PartDefinition left_finger3_42 = left_arm_down_37.addOrReplaceChild("left_finger3", CubeListBuilder.create(), PartPose.offsetAndRotation(8.42146F, 6.07813F, -3.22788F, 0F, 0F, 0F));
        left_finger3_42.addOrReplaceChild("cube_43", CubeListBuilder.create().texOffs(16, 57).addBox(1.21853F, -0.53901F, -6.50718F, 0F, 4F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.11811F, 0.24907F, -1.47776F, 1.71184F, -0.95085F, -0.59566F));
        PartDefinition left_finger2_44 = left_arm_down_37.addOrReplaceChild("left_finger2", CubeListBuilder.create(), PartPose.offsetAndRotation(7.96278F, 6.03558F, -4.59644F, 0F, 0F, 0F));
        left_finger2_44.addOrReplaceChild("cube_45", CubeListBuilder.create().texOffs(48, 48).addBox(-0.18147F, -0.53901F, -6.50718F, 0F, 4F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.57679F, 0.29162F, -0.1092F, 1.46531F, -0.95399F, -0.29388F));
        PartDefinition big_finger_left_46 = left_arm_down_37.addOrReplaceChild("big_finger_left", CubeListBuilder.create(), PartPose.offsetAndRotation(3.78206F, 4.96259F, -2.77751F, 0F, 0F, 0F));
        big_finger_left_46.addOrReplaceChild("cube_47", CubeListBuilder.create().texOffs(23, 42).addBox(1.77215F, 0.17968F, -8.09439F, 0F, 4F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, 0F, 0F, 0.79221F, 1.02576F, -0.60083F));
        left_arm_down_37.addOrReplaceChild("cube_48", CubeListBuilder.create().texOffs(100, 10).addBox(-3F, -2F, -1.5F, 4F, 4F, 5F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(1.87398F, 1.21387F, -0.21153F, 0.98535F, -0.95399F, -0.29388F));
        left_arm_down_37.addOrReplaceChild("cube_49", CubeListBuilder.create().texOffs(54, 21).addBox(-1.5F, -1.5F, -3.5F, 3F, 3F, 7F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(4.68463F, 4.71723F, -2.6254F, 0.98535F, -0.95399F, -0.29388F));
        left_arm_32.addOrReplaceChild("cube_50", CubeListBuilder.create().texOffs(46, 64).addBox(0F, -5.9F, -5.3F, 0F, 11.8F, 10.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, 1F, 0F, 0.4293F, 0.27903F, 0.19317F));
        PartDefinition right_arm_51 = body_1.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-6.0556F, -11.53936F, -2.60943F, 0F, 0F, 0F));
        right_arm_51.addOrReplaceChild("cube_52", CubeListBuilder.create().texOffs(104, 53).addBox(-13.13468F, -2.56052F, -2.18269F, 7.6F, 3.8F, 3.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.80235F, -0.87604F, 0.45016F, 0.50403F, -0.05958F, -0.62727F));
        right_arm_51.addOrReplaceChild("cube_53", CubeListBuilder.create().texOffs(35, 94).addBox(-5.53468F, -3.56052F, -3.18269F, 5.6F, 5.8F, 5.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.80235F, -0.87604F, 0.45016F, 0.50403F, -0.05958F, -0.62727F));
        right_arm_51.addOrReplaceChild("cube_54", CubeListBuilder.create().texOffs(44, 118).addBox(-5.53468F, -3.56052F, -3.18269F, 5.6F, 5.8F, 5.6F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(0.80235F, -0.87604F, 0.45016F, 0.50403F, -0.05958F, -0.62727F));
        right_arm_51.addOrReplaceChild("cube_55", CubeListBuilder.create().texOffs(91, 93).addBox(-13.13468F, -2.56052F, -2.18269F, 7.6F, 3.8F, 4.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.80235F, -0.87604F, 0.45016F, 0.50403F, -0.05958F, -0.62727F));
        PartDefinition right_arm_down_56 = right_arm_51.addOrReplaceChild("right_arm_down", CubeListBuilder.create(), PartPose.offsetAndRotation(-9.90167F, 6.25525F, -1.67836F, 0F, 0F, 0F));
        right_arm_down_56.addOrReplaceChild("cube_57", CubeListBuilder.create().texOffs(70, 103).addBox(-1F, -1.9F, -1.5F, 4F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.87398F, 1.21387F, 0.78847F, 0.98535F, 0.95399F, 0.29388F));
        PartDefinition big_finger_right_58 = right_arm_down_56.addOrReplaceChild("big_finger_right", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.11945F, 5.75006F, -2.97915F, 0F, 0F, 0F));
        big_finger_right_58.addOrReplaceChild("cube_59", CubeListBuilder.create().texOffs(36, 13).addBox(-1.77215F, 0.17968F, -8.09439F, 0F, 4F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2.33739F, -0.78747F, 1.20164F, 0.79221F, -1.02576F, 0.60083F));
        PartDefinition right_finger2_60 = right_arm_down_56.addOrReplaceChild("right_finger2", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.53957F, 6.3272F, -3.70564F, 0F, 0F, 0F));
        right_finger2_60.addOrReplaceChild("cube_61", CubeListBuilder.create().texOffs(23, 47).addBox(0.18147F, -0.53901F, -6.50718F, 0F, 4F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1F, 0F, 0F, 1.46531F, 0.95399F, 0.29388F));
        PartDefinition right_finger3_62 = right_arm_down_56.addOrReplaceChild("right_finger3", CubeListBuilder.create(), PartPose.offsetAndRotation(-8.53957F, 6.3272F, -3.70564F, 0F, 0F, 0F));
        right_finger3_62.addOrReplaceChild("cube_63", CubeListBuilder.create().texOffs(0, 4).addBox(-1.21853F, -0.53901F, -6.50718F, 0F, 4F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 1.71184F, 0.95085F, 0.59566F));
        PartDefinition right_finger1_64 = right_arm_down_56.addOrReplaceChild("right_finger1", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.08117F, 6.60069F, -3.77867F, 0F, 0F, 0F));
        right_finger1_64.addOrReplaceChild("cube_65", CubeListBuilder.create().texOffs(0, 0).addBox(1.28147F, -0.53901F, -6.50718F, 0F, 4F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.4584F, -0.27349F, 0.07303F, 1.18144F, 0.89981F, -0.05961F));
        right_arm_down_56.addOrReplaceChild("cube_66", CubeListBuilder.create().texOffs(93, 19).addBox(-1.5F, -1.5F, -3.5F, 3F, 3F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.68463F, 4.71723F, -1.6254F, 0.98535F, 0.95399F, 0.29388F));
        right_arm_down_56.addOrReplaceChild("cube_67", CubeListBuilder.create().texOffs(91, 54).addBox(-1.5F, -1.5F, -3.5F, 3F, 3F, 7F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-4.68463F, 4.71723F, -1.6254F, 0.98535F, 0.95399F, 0.29388F));
        right_arm_down_56.addOrReplaceChild("cube_68", CubeListBuilder.create().texOffs(0, 119).addBox(-1F, -2F, -1.5F, 4F, 4F, 5F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-1.87398F, 1.21387F, 0.78847F, 0.98535F, 0.95399F, 0.29388F));
        right_arm_51.addOrReplaceChild("cube_69", CubeListBuilder.create().texOffs(26, 59).addBox(-3.93468F, -6.56052F, -5.18269F, 0F, 11.8F, 10.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.80235F, -0.87604F, 0.45016F, 0.50403F, -0.05958F, -0.62727F));
        body_1.addOrReplaceChild("cube_70", CubeListBuilder.create().texOffs(0, 0).addBox(-8.8F, 0F, -5.8F, 17.6F, 0F, 15.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -16.55546F, -6.70343F, 0.3927F, 0F, 0F));
        body_1.addOrReplaceChild("cube_71", CubeListBuilder.create().texOffs(0, 95).addBox(-3.8F, -2.9F, -2.8F, 7.6F, 7.8F, 6.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, -7.61129F, -1.22208F, 0.3927F, 0F, 0F));
        PartDefinition right_leg_72 = full_0.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.275F, -21.61338F, 2.32372F, 0F, 0F, 0F));
        right_leg_72.addOrReplaceChild("cube_73", CubeListBuilder.create().texOffs(110, 97).addBox(-7.35F, -1.5F, -0.6F, 4.1F, 4.8F, 3.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.325F, 2.12374F, -3.8208F, -0.7854F, 0F, 0F));
        right_leg_72.addOrReplaceChild("cube_74", CubeListBuilder.create().texOffs(85, 35).addBox(-7.85F, -7.5F, -1.6F, 5F, 6.8F, 5.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.325F, 2.26516F, -3.96222F, -0.7854F, 0F, 0F));
        right_leg_72.addOrReplaceChild("cube_75", CubeListBuilder.create().texOffs(85, 110).addBox(-7.35F, -1.5F, -0.6F, 4.1F, 4.8F, 3.6F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(3.325F, 2.12374F, -3.8208F, -0.7854F, 0F, 0F));
        right_leg_72.addOrReplaceChild("cube_76", CubeListBuilder.create().texOffs(0, 83).addBox(-7.85F, -7.5F, -1.6F, 5F, 7.8F, 5.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(3.325F, 2.26516F, -3.96222F, -0.7854F, 0F, 0F));
        PartDefinition right_leg_down_77 = right_leg_72.addOrReplaceChild("right_leg_down", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.155F, 5.5752F, -4.72252F, 0F, 0F, 0F));
        right_leg_down_77.addOrReplaceChild("cube_78", CubeListBuilder.create().texOffs(103, 104).addBox(-12.6F, -0.98745F, -0.33955F, 3.6F, 3.8F, 6.6F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(10.93F, 4.50138F, 3.76221F, 2.44346F, 0F, 0F));
        right_leg_down_77.addOrReplaceChild("cube_79", CubeListBuilder.create().texOffs(99, 113).addBox(-7.35F, -1.9F, -1.8F, 4.1F, 3.8F, 3.6F, new CubeDeformation(-0.001F)), PartPose.offsetAndRotation(5.48F, -0.06481F, -0.06812F, 0.17453F, 0F, 0F));
        right_leg_down_77.addOrReplaceChild("cube_80", CubeListBuilder.create().texOffs(109, 44).addBox(-7.35F, -1.9F, -1.8F, 4.1F, 3.8F, 3.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(5.48F, -0.06481F, -0.06812F, 0.17453F, 0F, 0F));
        PartDefinition right_foot_81 = right_leg_down_77.addOrReplaceChild("right_foot", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.07F, 4.80109F, 5.55508F, 0F, 0F, 0F));
        right_foot_81.addOrReplaceChild("cube_82", CubeListBuilder.create().texOffs(112, 26).addBox(-2F, -2.61758F, -1.67295F, 4F, 4F, 3.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -0.22579F, 0.2143F, 1.8326F, 0F, 0F));
        right_foot_81.addOrReplaceChild("cube_83", CubeListBuilder.create().texOffs(106, 19).addBox(-2F, -2.61758F, -1.67295F, 4F, 4F, 3.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, -0.22579F, 0.2143F, 1.8326F, 0F, 0F));
        right_foot_81.addOrReplaceChild("cube_84", CubeListBuilder.create().texOffs(59, 111).addBox(-1.5F, 8.46288F, -5.37058F, 3F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -0.22579F, 0.2143F, 0F, 0F, 0F));
        right_foot_81.addOrReplaceChild("cube_85", CubeListBuilder.create().texOffs(100, 74).addBox(-1F, -1.42516F, -7.89877F, 2F, 3F, 7.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -0.22579F, 0.2143F, 1.309F, 0F, 0F));
        right_foot_81.addOrReplaceChild("cube_86", CubeListBuilder.create().texOffs(98, 64).addBox(-1F, -1.42516F, -7.89877F, 2F, 3F, 7.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, -0.22579F, 0.2143F, 1.309F, 0F, 0F));
        right_foot_81.addOrReplaceChild("cube_87", CubeListBuilder.create().texOffs(0, 46).addBox(-1.3F, -0.29774F, -9.76813F, 2.6F, 3.3F, 2.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, -0.22579F, 0.2143F, 1.13446F, 0F, 0F));
        right_foot_81.addOrReplaceChild("cube_88", CubeListBuilder.create().texOffs(109, 60).addBox(-1.5F, 8.46288F, -5.37058F, 3F, 3F, 4F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, -0.22579F, 0.2143F, 0F, 0F, 0F));
        PartDefinition left_leg_89 = full_0.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(3.525F, -21.61338F, 2.32372F, 0F, 0F, 0F));
        left_leg_89.addOrReplaceChild("cube_90", CubeListBuilder.create().texOffs(111, 74).addBox(3.25F, -1.5F, -0.6F, 4.1F, 4.8F, 3.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.475F, 2.12374F, -3.8208F, -0.7854F, 0F, 0F));
        left_leg_89.addOrReplaceChild("cube_91", CubeListBuilder.create().texOffs(85, 82).addBox(2.75F, -7.5F, -1.6F, 5F, 6.8F, 5.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.475F, 2.26516F, -3.96222F, -0.7854F, 0F, 0F));
        left_leg_89.addOrReplaceChild("cube_92", CubeListBuilder.create().texOffs(83, 69).addBox(2.75F, -7.5F, -1.6F, 5F, 7.8F, 5.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-3.475F, 2.26516F, -3.96222F, -0.7854F, 0F, 0F));
        left_leg_89.addOrReplaceChild("cube_93", CubeListBuilder.create().texOffs(109, 90).addBox(3.25F, -1.5F, -0.6F, 4.1F, 4.8F, 3.6F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(-3.475F, 2.12374F, -3.8208F, -0.7854F, 0F, 0F));
        PartDefinition left_leg_down_94 = left_leg_89.addOrReplaceChild("left_leg_down", CubeListBuilder.create(), PartPose.offsetAndRotation(1.875F, 5.81189F, -4.1866F, 0F, 0F, 0F));
        left_leg_down_94.addOrReplaceChild("cube_95", CubeListBuilder.create().texOffs(105, 35).addBox(-1.9F, -2.18057F, -5.55232F, 3.6F, 3.8F, 6.6F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0F, 0F, 0F, 2.44346F, 0F, 0F));
        left_leg_down_94.addOrReplaceChild("cube_96", CubeListBuilder.create().texOffs(25, 113).addBox(-2.1F, -2.30181F, -2.34251F, 4.1F, 3.8F, 3.6F, new CubeDeformation(-0.001F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.17453F, 0F, 0F));
        left_leg_down_94.addOrReplaceChild("cube_97", CubeListBuilder.create().texOffs(113, 7).addBox(-2.1F, -2.30181F, -2.34251F, 4.1F, 3.8F, 3.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.17453F, 0F, 0F));
        PartDefinition left_foot_98 = left_leg_down_94.addOrReplaceChild("left_foot", CubeListBuilder.create(), PartPose.offsetAndRotation(0.1F, 4.51049F, 4.47198F, 0F, 0F, 0F));
        left_foot_98.addOrReplaceChild("cube_99", CubeListBuilder.create().texOffs(11, 112).addBox(-1.9F, 1.31463F, -7.21825F, 4F, 4F, 3.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.1F, -4.51049F, -4.47198F, 1.8326F, 0F, 0F));
        left_foot_98.addOrReplaceChild("cube_100", CubeListBuilder.create().texOffs(0, 0).addBox(-1.9F, 1.31463F, -7.21825F, 4F, 4F, 3.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-0.1F, -4.51049F, -4.47198F, 1.8326F, 0F, 0F));
        left_foot_98.addOrReplaceChild("cube_101", CubeListBuilder.create().texOffs(113, 0).addBox(-1.4F, 12.80149F, -0.13712F, 3F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.1F, -4.51049F, -4.47198F, 0F, 0F, 0F));
        left_foot_98.addOrReplaceChild("cube_102", CubeListBuilder.create().texOffs(91, 100).addBox(-0.9F, 4.75288F, -10.73503F, 2F, 3F, 7.6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.1F, -4.51049F, -4.47198F, 1.309F, 0F, 0F));
        left_foot_98.addOrReplaceChild("cube_103", CubeListBuilder.create().texOffs(0, 41).addBox(-1.2F, 6.27895F, -11.48849F, 2.6F, 3.3F, 2.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-0.1F, -4.51049F, -4.47198F, 1.13446F, 0F, 0F));
        left_foot_98.addOrReplaceChild("cube_104", CubeListBuilder.create().texOffs(78, 118).addBox(-0.9F, 4.75288F, -10.73503F, 2F, 3F, 7.6F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-0.1F, -4.51049F, -4.47198F, 1.309F, 0F, 0F));
        left_foot_98.addOrReplaceChild("cube_105", CubeListBuilder.create().texOffs(0, 108).addBox(-1.4F, 12.80149F, -0.13712F, 3F, 3F, 4F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-0.1F, -4.51049F, -4.47198F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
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
