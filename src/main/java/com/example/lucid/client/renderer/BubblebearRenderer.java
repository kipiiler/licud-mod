package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;
import com.example.lucid.client.model.BubblebearModel;
import com.example.lucid.entity.BubblebearEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public final class BubblebearRenderer extends MobRenderer<BubblebearEntity, LivingEntityRenderState, BubblebearModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/bubblebear.png");

    public BubblebearRenderer(EntityRendererProvider.Context context) {
        super(context, new BubblebearModel(), 0.35F);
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
