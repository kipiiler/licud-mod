package com.example.lucid.client.renderer;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class PixelHandRenderState extends EntityRenderState {
    public Action action = Action.IDLE;
    public float animationTimeSeconds;

    public enum Action {
        IDLE,
        IDLE_TO_PUNCH,
        PUNCH,
        PUNCH_TO_IDLE
    }
}
