package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;
import com.example.lucid.client.model.ManikinModel;
import com.example.lucid.entity.ManikinEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.resources.Identifier;

public class ManikinRenderer extends MobRenderer<ManikinEntity, ManikinRenderState, ManikinModel> {
    public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "manikin"), "main");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/manikin.png");

    public ManikinRenderer(EntityRendererProvider.Context context) {
        super(context, new ManikinModel(context.bakeLayer(MODEL_LAYER)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    @Override
    public ManikinRenderState createRenderState() {
        return new ManikinRenderState();
    }

    @Override
    public void extractRenderState(ManikinEntity entity, ManikinRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTicks);
    }

    @Override
    public Identifier getTextureLocation(ManikinRenderState state) {
        return TEXTURE;
    }
}
