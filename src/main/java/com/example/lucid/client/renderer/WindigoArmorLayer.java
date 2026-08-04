package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;
import com.example.lucid.client.model.WindigoArmorModel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public class WindigoArmorLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/equipment/windigo_armor_runtime.png");
    private final WindigoArmorModel model;

    public WindigoArmorLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer, WindigoArmorModel model) {
        super(renderer);
        this.model = model;
    }

    @Override
    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            AvatarRenderState state,
            float yRot,
            float xRot) {
        boolean helmet = state.headEquipment.is(LucidMod.WINDIGO_HELMET.get());
        boolean chestplate = state.chestEquipment.is(LucidMod.WINDIGO_CHESTPLATE.get());
        boolean leggings = state.legsEquipment.is(LucidMod.WINDIGO_LEGGINGS.get());
        if (!helmet && !chestplate && !leggings) {
            return;
        }

        this.model.setPieceVisibility(helmet, chestplate, leggings);
        coloredCutoutModelCopyLayerRender(
                this.model, TEXTURE, poseStack, submitNodeCollector, lightCoords, state, -1, 1);
    }
}
