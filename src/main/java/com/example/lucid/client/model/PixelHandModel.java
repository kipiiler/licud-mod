package com.example.lucid.client.model;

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
        remapCubeUvs(parts.apply("geometry_2"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {14F, 4F, 4F, 14F}),
                Map.entry(Direction.WEST, new float[] {26F, 4F, 18F, 14F}),
                Map.entry(Direction.SOUTH, new float[] {30F, 4F, 40F, 14F}),
                Map.entry(Direction.EAST, new float[] {44F, 4F, 52F, 14F}),
                Map.entry(Direction.UP, new float[] {56F, 4F, 66F, 12F}),
                Map.entry(Direction.DOWN, new float[] {70F, 4F, 80F, 12F})));
        remapCubeUvs(parts.apply("geometry_4"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {100F, 4F, 84F, 14F}),
                Map.entry(Direction.WEST, new float[] {113F, 4F, 104F, 14F}),
                Map.entry(Direction.SOUTH, new float[] {117F, 4F, 133F, 14F}),
                Map.entry(Direction.EAST, new float[] {137F, 4F, 146F, 14F}),
                Map.entry(Direction.UP, new float[] {150F, 4F, 166F, 13F}),
                Map.entry(Direction.DOWN, new float[] {170F, 4F, 186F, 13F})));
        remapCubeUvs(parts.apply("geometry_5"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {73F, 19F, 65F, 29F}),
                Map.entry(Direction.WEST, new float[] {83F, 19F, 77F, 29F}),
                Map.entry(Direction.SOUTH, new float[] {87F, 19F, 95F, 29F}),
                Map.entry(Direction.EAST, new float[] {99F, 19F, 105F, 29F}),
                Map.entry(Direction.UP, new float[] {109F, 19F, 117F, 25F}),
                Map.entry(Direction.DOWN, new float[] {121F, 19F, 129F, 25F})));
        remapCubeUvs(parts.apply("geometry_7"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {210F, 4F, 190F, 15F}),
                Map.entry(Direction.WEST, new float[] {223F, 4F, 214F, 15F}),
                Map.entry(Direction.SOUTH, new float[] {227F, 4F, 247F, 15F}),
                Map.entry(Direction.EAST, new float[] {4F, 19F, 13F, 30F}),
                Map.entry(Direction.UP, new float[] {17F, 19F, 37F, 28F}),
                Map.entry(Direction.DOWN, new float[] {41F, 19F, 61F, 28F})));
        remapCubeUvs(parts.apply("geometry_9"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {139F, 19F, 133F, 30F}),
                Map.entry(Direction.WEST, new float[] {150F, 19F, 143F, 30F}),
                Map.entry(Direction.SOUTH, new float[] {154F, 19F, 160F, 30F}),
                Map.entry(Direction.EAST, new float[] {164F, 19F, 171F, 30F}),
                Map.entry(Direction.UP, new float[] {175F, 19F, 181F, 26F}),
                Map.entry(Direction.DOWN, new float[] {185F, 19F, 191F, 26F})));
        remapCubeUvs(parts.apply("geometry_11"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {200F, 19F, 195F, 28F}),
                Map.entry(Direction.WEST, new float[] {210F, 19F, 204F, 28F}),
                Map.entry(Direction.SOUTH, new float[] {214F, 19F, 219F, 28F}),
                Map.entry(Direction.EAST, new float[] {223F, 19F, 229F, 28F}),
                Map.entry(Direction.UP, new float[] {233F, 19F, 238F, 25F}),
                Map.entry(Direction.DOWN, new float[] {242F, 19F, 247F, 25F})));
        remapCubeUvs(parts.apply("geometry_13"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {9F, 34F, 4F, 42F}),
                Map.entry(Direction.WEST, new float[] {19F, 34F, 13F, 42F}),
                Map.entry(Direction.SOUTH, new float[] {23F, 34F, 28F, 42F}),
                Map.entry(Direction.EAST, new float[] {32F, 34F, 38F, 42F}),
                Map.entry(Direction.UP, new float[] {42F, 34F, 47F, 40F}),
                Map.entry(Direction.DOWN, new float[] {51F, 34F, 56F, 40F})));
        remapCubeUvs(parts.apply("geometry_15"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {65F, 34F, 60F, 42F}),
                Map.entry(Direction.WEST, new float[] {75F, 34F, 69F, 42F}),
                Map.entry(Direction.SOUTH, new float[] {79F, 34F, 84F, 42F}),
                Map.entry(Direction.EAST, new float[] {88F, 34F, 94F, 42F}),
                Map.entry(Direction.UP, new float[] {98F, 34F, 103F, 40F}),
                Map.entry(Direction.DOWN, new float[] {107F, 34F, 112F, 40F})));
        remapCubeUvs(parts.apply("geometry_17"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {120F, 34F, 116F, 41F}),
                Map.entry(Direction.WEST, new float[] {130F, 34F, 124F, 41F}),
                Map.entry(Direction.SOUTH, new float[] {134F, 34F, 138F, 41F}),
                Map.entry(Direction.EAST, new float[] {142F, 34F, 148F, 41F}),
                Map.entry(Direction.UP, new float[] {152F, 34F, 156F, 40F}),
                Map.entry(Direction.DOWN, new float[] {160F, 34F, 164F, 40F})));
        remapCubeUvs(parts.apply("geometry_19"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {172F, 34F, 168F, 40F}),
                Map.entry(Direction.WEST, new float[] {181F, 34F, 176F, 40F}),
                Map.entry(Direction.SOUTH, new float[] {185F, 34F, 189F, 40F}),
                Map.entry(Direction.EAST, new float[] {193F, 34F, 198F, 40F}),
                Map.entry(Direction.UP, new float[] {202F, 34F, 206F, 39F}),
                Map.entry(Direction.DOWN, new float[] {210F, 34F, 214F, 39F})));
        remapCubeUvs(parts.apply("geometry_21"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {224F, 34F, 218F, 42F}),
                Map.entry(Direction.WEST, new float[] {234F, 34F, 228F, 42F}),
                Map.entry(Direction.SOUTH, new float[] {238F, 34F, 244F, 42F}),
                Map.entry(Direction.EAST, new float[] {248F, 34F, 254F, 42F}),
                Map.entry(Direction.UP, new float[] {4F, 46F, 10F, 52F}),
                Map.entry(Direction.DOWN, new float[] {14F, 46F, 20F, 52F})));
        remapCubeUvs(parts.apply("geometry_23"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {30F, 46F, 24F, 54F}),
                Map.entry(Direction.WEST, new float[] {40F, 46F, 34F, 54F}),
                Map.entry(Direction.SOUTH, new float[] {44F, 46F, 50F, 54F}),
                Map.entry(Direction.EAST, new float[] {54F, 46F, 60F, 54F}),
                Map.entry(Direction.UP, new float[] {64F, 46F, 70F, 52F}),
                Map.entry(Direction.DOWN, new float[] {74F, 46F, 80F, 52F})));
        remapCubeUvs(parts.apply("geometry_25"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {89F, 46F, 84F, 52F}),
                Map.entry(Direction.WEST, new float[] {98F, 46F, 93F, 52F}),
                Map.entry(Direction.SOUTH, new float[] {102F, 46F, 107F, 52F}),
                Map.entry(Direction.EAST, new float[] {111F, 46F, 116F, 52F}),
                Map.entry(Direction.UP, new float[] {120F, 46F, 125F, 51F}),
                Map.entry(Direction.DOWN, new float[] {129F, 46F, 134F, 51F})));
        remapCubeUvs(parts.apply("geometry_27"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {144F, 46F, 138F, 54F}),
                Map.entry(Direction.WEST, new float[] {154F, 46F, 148F, 54F}),
                Map.entry(Direction.SOUTH, new float[] {158F, 46F, 164F, 54F}),
                Map.entry(Direction.EAST, new float[] {168F, 46F, 174F, 54F}),
                Map.entry(Direction.UP, new float[] {178F, 46F, 184F, 52F}),
                Map.entry(Direction.DOWN, new float[] {188F, 46F, 194F, 52F})));
        remapCubeUvs(parts.apply("geometry_29"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {204F, 46F, 198F, 53F}),
                Map.entry(Direction.WEST, new float[] {214F, 46F, 208F, 53F}),
                Map.entry(Direction.SOUTH, new float[] {218F, 46F, 224F, 53F}),
                Map.entry(Direction.EAST, new float[] {228F, 46F, 234F, 53F}),
                Map.entry(Direction.UP, new float[] {238F, 46F, 244F, 52F}),
                Map.entry(Direction.DOWN, new float[] {248F, 46F, 254F, 52F})));
        remapCubeUvs(parts.apply("geometry_31"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {9F, 58F, 4F, 63F}),
                Map.entry(Direction.WEST, new float[] {18F, 58F, 13F, 63F}),
                Map.entry(Direction.SOUTH, new float[] {22F, 58F, 27F, 63F}),
                Map.entry(Direction.EAST, new float[] {31F, 58F, 36F, 63F}),
                Map.entry(Direction.UP, new float[] {40F, 58F, 45F, 63F}),
                Map.entry(Direction.DOWN, new float[] {49F, 58F, 54F, 63F})));
        remapCubeUvs(parts.apply("geometry_33"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {64F, 58F, 58F, 67F}),
                Map.entry(Direction.WEST, new float[] {75F, 58F, 68F, 67F}),
                Map.entry(Direction.SOUTH, new float[] {79F, 58F, 85F, 67F}),
                Map.entry(Direction.EAST, new float[] {89F, 58F, 96F, 67F}),
                Map.entry(Direction.UP, new float[] {100F, 58F, 106F, 65F}),
                Map.entry(Direction.DOWN, new float[] {110F, 58F, 116F, 65F})));
        remapCubeUvs(parts.apply("geometry_35"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {126F, 58F, 120F, 66F}),
                Map.entry(Direction.WEST, new float[] {136F, 58F, 130F, 66F}),
                Map.entry(Direction.SOUTH, new float[] {140F, 58F, 146F, 66F}),
                Map.entry(Direction.EAST, new float[] {150F, 58F, 156F, 66F}),
                Map.entry(Direction.UP, new float[] {160F, 58F, 166F, 64F}),
                Map.entry(Direction.DOWN, new float[] {170F, 58F, 176F, 64F})));
        remapCubeUvs(parts.apply("geometry_37"), Map.ofEntries(
                Map.entry(Direction.NORTH, new float[] {185F, 58F, 180F, 64F}),
                Map.entry(Direction.WEST, new float[] {195F, 58F, 189F, 64F}),
                Map.entry(Direction.SOUTH, new float[] {199F, 58F, 204F, 64F}),
                Map.entry(Direction.EAST, new float[] {208F, 58F, 214F, 64F}),
                Map.entry(Direction.UP, new float[] {218F, 58F, 223F, 64F}),
                Map.entry(Direction.DOWN, new float[] {227F, 58F, 232F, 64F})));
        this.idleAnimation = PixelHandAnimations.IDLE.bake(root);
        this.idleToPunchAnimation = PixelHandAnimations.IDLE_TO_PUNCH.bake(root);
        this.punchAnimation = PixelHandAnimations.PUNCH.bake(root);
        this.punchToIdleAnimation = PixelHandAnimations.PUNCH_TO_IDLE.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition root_0 = root.addOrReplaceChild("hand_root", CubeListBuilder.create(), PartPose.offsetAndRotation(2F, 24F, 0F, 0F, 3.14159F, 0F));
        PartDefinition wrist_1 = root_0.addOrReplaceChild("wrist", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition wrist_2 = wrist_1.addOrReplaceChild("geometry_2", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -4.5F, -2F, 8F, 5F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition palm_3 = wrist_1.addOrReplaceChild("palm", CubeListBuilder.create(), PartPose.offsetAndRotation(0.6F, -4.2F, 0F, 0F, 0F, 0F));
        PartDefinition palm_heel_4 = palm_3.addOrReplaceChild("geometry_4", CubeListBuilder.create().texOffs(0, 0).addBox(-3.6F, -4.3F, -2.25F, 9F, 5F, 4.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.06981F));
        PartDefinition thumb_pad_5 = palm_3.addOrReplaceChild("geometry_5", CubeListBuilder.create().texOffs(0, 0).addBox(-2.8F, -4.2F, -0.9F, 4F, 5F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.8F, -2.1F, 0.4F, 0.13963F, 0F, -0.24435F));
        PartDefinition palm_upper_6 = palm_3.addOrReplaceChild("palm_upper", CubeListBuilder.create(), PartPose.offsetAndRotation(0.9F, -4.3F, 0F, 0F, 0F, 0F));
        PartDefinition palm_core_7 = palm_upper_6.addOrReplaceChild("geometry_7", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -3.25F, -2.25F, 10F, 5.5F, 4.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.05236F));
        PartDefinition index_proximal_8 = palm_upper_6.addOrReplaceChild("index_proximal", CubeListBuilder.create(), PartPose.offsetAndRotation(2.7F, -2F, 0F, 0F, 0F, 0F));
        PartDefinition index_proximal_9 = index_proximal_8.addOrReplaceChild("geometry_9", CubeListBuilder.create().texOffs(0, 0).addBox(-1.7F, -5.25F, -1.75F, 3F, 5.5F, 3.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.17453F));
        PartDefinition index_middle_10 = index_proximal_8.addOrReplaceChild("index_middle", CubeListBuilder.create(), PartPose.offsetAndRotation(0.9F, -4.9F, 0F, 0.30543F, 0F, 0F));
        PartDefinition index_middle_11 = index_middle_10.addOrReplaceChild("geometry_11", CubeListBuilder.create().texOffs(0, 0).addBox(-1.35F, -4.35F, -1.5F, 2.5F, 4.5F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.12217F));
        PartDefinition index_distal_12 = index_middle_10.addOrReplaceChild("index_distal", CubeListBuilder.create(), PartPose.offsetAndRotation(0.6F, -4.6F, 0F, 0F, 0F, 0F));
        PartDefinition index_distal_13 = index_distal_12.addOrReplaceChild("geometry_13", CubeListBuilder.create().texOffs(0, 0).addBox(-1.45F, -3.5F, -1.5F, 2.5F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.17453F, 0F, 0.08727F));
        PartDefinition little_proximal_14 = palm_upper_6.addOrReplaceChild("little_proximal", CubeListBuilder.create(), PartPose.offsetAndRotation(4.9F, -1.7F, 0F, 0F, 0F, 0F));
        PartDefinition little_proximal_15 = little_proximal_14.addOrReplaceChild("geometry_15", CubeListBuilder.create().texOffs(0, 0).addBox(-1.15F, -3.8F, -1.5F, 2.5F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.2618F));
        PartDefinition little_middle_16 = little_proximal_14.addOrReplaceChild("little_middle", CubeListBuilder.create(), PartPose.offsetAndRotation(1.1F, -4.1F, 0F, 0.30543F, 0F, 0F));
        PartDefinition little_middle_17 = little_middle_16.addOrReplaceChild("geometry_17", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -3.45F, -1.5F, 2F, 3.5F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.20944F));
        PartDefinition little_distal_18 = little_middle_16.addOrReplaceChild("little_distal", CubeListBuilder.create(), PartPose.offsetAndRotation(0.7F, -3.5F, 0F, 0F, 0F, 0F));
        PartDefinition little_distal_19 = little_distal_18.addOrReplaceChild("geometry_19", CubeListBuilder.create().texOffs(0, 0).addBox(-1.2F, -2.7F, -1.25F, 2F, 3F, 2.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.30543F, 0F, 0.17453F));
        PartDefinition middle_knuckle_20 = palm_upper_6.addOrReplaceChild("middle_knuckle", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -2.5F, 0F, 0F, 0F, 0F));
        PartDefinition middle_knuckle_21 = middle_knuckle_20.addOrReplaceChild("geometry_21", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -0.2F, 0F, 0.03491F, 0F, 0F));
        PartDefinition middle_middle_22 = middle_knuckle_20.addOrReplaceChild("middle_middle", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -5F, -0.25F, 0.04363F, 0F, 0F));
        PartDefinition middle_fold_23 = middle_middle_22.addOrReplaceChild("geometry_23", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.12713F, -2.13923F, 0.02664F, 0.17193F, -0.03016F, 0.06721F));
        PartDefinition middle_distal_24 = middle_middle_22.addOrReplaceChild("middle_distal", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.25F, -3.75F, -0.75F, 0F, 0F, 0F));
        PartDefinition middle_fingertip_25 = middle_distal_24.addOrReplaceChild("geometry_25", CubeListBuilder.create().texOffs(0, 0).addBox(-0.35F, -0.2F, -1.05F, 2.5F, 4F, 2.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.15F, -3.6951F, -0.58477F, 0.40857F, -0.01815F, -0.03584F));
        PartDefinition ring_knuckle_26 = palm_upper_6.addOrReplaceChild("ring_knuckle", CubeListBuilder.create(), PartPose.offsetAndRotation(-3F, -2F, 0F, -0.08727F, 0F, 0F));
        PartDefinition ring_knuckle_27 = ring_knuckle_26.addOrReplaceChild("geometry_27", CubeListBuilder.create().texOffs(0, 0).addBox(-1.3F, -4.7F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.2F, -0.3F, 0F, -0.03026F, -0.13256F, -0.28701F));
        PartDefinition ring_middle_28 = ring_knuckle_26.addOrReplaceChild("ring_middle", CubeListBuilder.create(), PartPose.offsetAndRotation(-1F, -4.875F, -0.25F, 0.08727F, 0F, 0F));
        PartDefinition ring_fold_29 = ring_middle_28.addOrReplaceChild("geometry_29", CubeListBuilder.create().texOffs(0, 0).addBox(-1.3F, -0.25F, -1.5F, 3F, 3.5F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.2F, -2.98515F, -0.34359F, 0.16326F, -0.28796F, -0.22236F));
        PartDefinition ring_distal_30 = ring_middle_28.addOrReplaceChild("ring_distal", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.25F, -3.375F, -0.5F, 0.1309F, 0F, 0F));
        PartDefinition ring_fingertip_31 = ring_distal_30.addOrReplaceChild("geometry_31", CubeListBuilder.create().texOffs(0, 0).addBox(-1.25F, -2.75F, -1.25F, 2.5F, 3.5F, 2.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.2213F, -0.62615F, -0.08365F, 0.32949F, -0.38878F, -0.1248F));
        PartDefinition thumb_proximal_32 = palm_3.addOrReplaceChild("thumb_proximal", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.8F, -2.9F, 0F, 0F, 0F, 0F));
        PartDefinition thumb_proximal_33 = thumb_proximal_32.addOrReplaceChild("geometry_33", CubeListBuilder.create().texOffs(0, 0).addBox(-1.3F, -4.15F, -1.75F, 3F, 4.5F, 3.5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.95993F));
        PartDefinition thumb_distal_34 = thumb_proximal_32.addOrReplaceChild("thumb_distal", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.7F, -2.7F, 0F, 0.18859F, -0.38641F, -0.0718F));
        PartDefinition thumb_distal_35 = thumb_distal_34.addOrReplaceChild("geometry_35", CubeListBuilder.create().texOffs(0, 0).addBox(-1.6F, -3.7F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.7854F));
        PartDefinition thumb_tip_36 = thumb_distal_34.addOrReplaceChild("thumb_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.8F, -2.8F, 0F, 0F, 0F, 0F));
        PartDefinition thumb_tip_37 = thumb_tip_36.addOrReplaceChild("geometry_37", CubeListBuilder.create().texOffs(0, 0).addBox(-1.05F, -2.9F, -1.5F, 2.5F, 3F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.61087F));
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
