package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;
import com.example.lucid.client.model.WindigoBootsModel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public class WindigoBootsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/equipment/windigo_boots.png");
    private final WindigoBootsModel model;

    public WindigoBootsLayer(
            RenderLayerParent<AvatarRenderState, PlayerModel> renderer,
            WindigoBootsModel model) {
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
        if (state.feetEquipment.is(LucidMod.WINDIGO_BOOTS.get())) {
            coloredCutoutModelCopyLayerRender(
                    this.model,
                    TEXTURE,
                    poseStack,
                    submitNodeCollector,
                    lightCoords,
                    state,
                    -1,
                    1);
        }
    }
}
