package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;
import com.example.lucid.client.model.FruitFemmeModel;
import com.example.lucid.entity.FruitFemmeEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public final class FruitFemmeRenderer extends MobRenderer<FruitFemmeEntity, LivingEntityRenderState, FruitFemmeModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/fruit_femme.png");

    public FruitFemmeRenderer(EntityRendererProvider.Context context) {
        super(context, new FruitFemmeModel(), 0.38F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
