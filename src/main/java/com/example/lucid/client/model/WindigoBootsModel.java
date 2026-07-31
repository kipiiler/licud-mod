package com.example.lucid.client.model;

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

/** Wearable geometry generated from the Blockbench windigo_boots.bbmodel leg rig. */
public class WindigoBootsModel extends HumanoidModel<AvatarRenderState> {
    public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "windigo_boots"), "main");

    public WindigoBootsModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));

        root.addOrReplaceChild(
                "right_leg",
                bootGeometry(false),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild(
                "left_leg",
                bootGeometry(true),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static CubeListBuilder bootGeometry(boolean mirror) {
        CubeListBuilder cubes = CubeListBuilder.create();
        if (mirror) {
            cubes.mirror();
        }

        return cubes
                .texOffs(8, 0).addBox(-2.7F, 3.5F, -2.7F, 5.4F, 2.5F, 5.4F, new CubeDeformation(0.0F))
                .texOffs(24, 0).addBox(-2.4F, 5.5F, -2.4F, 4.8F, 5.5F, 4.8F, new CubeDeformation(0.0F))
                .texOffs(8, 18).addBox(-2.6F, 7.6F, -2.6F, 5.2F, 1.4F, 5.2F, new CubeDeformation(0.0F))
                .texOffs(0, 26).addBox(-2.6F, 9.0F, -5.5F, 5.2F, 3.2F, 8.1F, new CubeDeformation(0.0F))
                .texOffs(28, 26).addBox(-2.8F, 9.5F, -5.8F, 5.6F, 2.9F, 3.3F, new CubeDeformation(0.0F))
                .texOffs(0, 45).addBox(-2.9F, 11.8F, -5.9F, 5.8F, 1.0F, 8.8F, new CubeDeformation(0.0F))
                .texOffs(32, 45).addBox(-2.6F, 11.5F, 1.8F, 5.2F, 1.5F, 1.3F, new CubeDeformation(0.0F));
    }
}
