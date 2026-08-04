package com.example.lucid.client.model;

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
        head.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -8.5F, -4.5F, 9F, 9F, 9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("brow", CubeListBuilder.create().texOffs(0, 64).addBox(-4.75F, -4.25F, -6F, 9.5F, 2.5F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("left_antler_base", CubeListBuilder.create().texOffs(64, 0).addBox(-0.2F, -5.5F, -1F, 2F, 6F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.2F, -7.5F, 0F, 0F, 0.1396F, -0.384F));
        head.addOrReplaceChild("left_antler_beam", CubeListBuilder.create().texOffs(64, 0).addBox(0F, -5.5F, -1F, 2F, 6F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4F, -11.5F, 0F, 0F, -0.0873F, -0.3142F));
        head.addOrReplaceChild("left_antler_tine_front", CubeListBuilder.create().texOffs(64, 0).addBox(-0.2F, -0.95F, -1.15F, 4F, 1.5F, 1.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.2F, -12.8F, -0.6F, 0F, 0.3142F, 0.2793F));
        head.addOrReplaceChild("left_antler_tine_top", CubeListBuilder.create().texOffs(64, 0).addBox(-0.15F, -3.5F, -0.55F, 1.5F, 4F, 1.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.4F, -15F, 0.3F, -0.2094F, 0F, -0.3491F));
        head.addOrReplaceChild("right_antler_base", CubeListBuilder.create().texOffs(64, 0).addBox(-1.8F, -5.5F, -1F, 2F, 6F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.2F, -7.5F, 0F, 0F, -0.1396F, 0.384F));
        head.addOrReplaceChild("right_antler_beam", CubeListBuilder.create().texOffs(64, 0).addBox(-2F, -5.5F, -1F, 2F, 6F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4F, -11.5F, 0F, 0F, 0.0873F, 0.3142F));
        head.addOrReplaceChild("right_antler_tine_front", CubeListBuilder.create().texOffs(64, 0).addBox(-3.8F, -0.95F, -1.15F, 4F, 1.5F, 1.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.2F, -12.8F, -0.6F, 0F, -0.3142F, -0.2793F));
        head.addOrReplaceChild("right_antler_tine_top", CubeListBuilder.create().texOffs(64, 0).addBox(-1.35F, -3.5F, -0.55F, 1.5F, 4F, 1.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.4F, -15F, 0.3F, -0.2094F, 0F, 0.3491F));
        body.addOrReplaceChild("chest_shell", CubeListBuilder.create().texOffs(0, 0).addBox(-4.75F, -0.25F, -2.75F, 9.5F, 11.5F, 5.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("chest_binding", CubeListBuilder.create().texOffs(192, 0).addBox(-5F, 0.25F, -3F, 10F, 1.5F, 6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("upper_rib", CubeListBuilder.create().texOffs(64, 0).addBox(-4.5F, 2.25F, -4.5F, 9F, 1.5F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("middle_rib", CubeListBuilder.create().texOffs(64, 0).addBox(-4.75F, 4.75F, -4.5F, 9.5F, 1.5F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("lower_rib", CubeListBuilder.create().texOffs(64, 0).addBox(-4.25F, 7.25F, -4.5F, 8.5F, 1.5F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("blood_belt", CubeListBuilder.create().texOffs(0, 64).addBox(-4.5F, 10.5F, -2.75F, 9F, 2F, 5.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        left_arm.addOrReplaceChild("left_shoulder", CubeListBuilder.create().texOffs(0, 0).addBox(-1.75F, -1.5F, -3F, 4.5F, 5F, 6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.0873F));
        left_arm.addOrReplaceChild("left_bracer", CubeListBuilder.create().texOffs(128, 0).addBox(-2.25F, 5F, -2.5F, 4.5F, 5F, 5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        right_arm.addOrReplaceChild("right_shoulder", CubeListBuilder.create().texOffs(0, 0).addBox(-2.75F, -1.5F, -3F, 4.5F, 5F, 6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.0873F));
        right_arm.addOrReplaceChild("right_bracer", CubeListBuilder.create().texOffs(128, 0).addBox(-2.25F, 5F, -2.5F, 4.5F, 5F, 5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        left_leg.addOrReplaceChild("left_thigh_plate", CubeListBuilder.create().texOffs(0, 0).addBox(-2.25F, -0.25F, -2.5F, 4.5F, 6.5F, 5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.0349F));
        left_leg.addOrReplaceChild("left_knee", CubeListBuilder.create().texOffs(64, 0).addBox(-2.5F, 5F, -3F, 5F, 2F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        right_leg.addOrReplaceChild("right_thigh_plate", CubeListBuilder.create().texOffs(0, 0).addBox(-2.25F, -0.25F, -2.5F, 4.5F, 6.5F, 5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.0349F));
        right_leg.addOrReplaceChild("right_knee", CubeListBuilder.create().texOffs(64, 0).addBox(-2.5F, 5F, -3F, 5F, 2F, 2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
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
