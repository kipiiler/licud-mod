package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;
import com.example.lucid.client.model.WindigoModel;
import com.example.lucid.entity.WindigoEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class WindigoRenderer extends MobRenderer<WindigoEntity, WindigoRenderState, WindigoModel> {
    public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "windigo"), "main");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/windigo.png");

    public WindigoRenderer(EntityRendererProvider.Context context) {
        super(context, new WindigoModel(context.bakeLayer(MODEL_LAYER)), 0.9F);
    }

    @Override
    public WindigoRenderState createRenderState() {
        return new WindigoRenderState();
    }

    @Override
    public void extractRenderState(WindigoEntity entity, WindigoRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isDashing = entity.isDashing();
        state.dashAnimationTime = entity.getDashAnimationTime(partialTicks);
        state.attackTime = entity.getAttackAnim(partialTicks);
    }

    @Override
    public Identifier getTextureLocation(WindigoRenderState state) {
        return TEXTURE;
    }
}
