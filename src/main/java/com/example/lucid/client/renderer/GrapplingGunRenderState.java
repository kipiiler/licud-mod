package com.example.lucid.client.renderer;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class GrapplingGunRenderState extends EntityRenderState {
    public Action action = Action.IDLE;
    public float animationTimeSeconds;

    public enum Action {
        IDLE,
        FIRE,
        RECOIL,
        RELOAD_RETRACT
    }
}
