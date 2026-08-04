package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public final class YhvhRenderer extends WindigoRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/yhvh.png");

    public YhvhRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Identifier getTextureLocation(WindigoRenderState state) {
        return TEXTURE;
    }
}
