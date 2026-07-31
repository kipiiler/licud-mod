package com.example.lucid.client.renderer;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.Vec3;

public final class GrapplingHookRenderState extends EntityRenderState {
    public float xRot;
    public float yRot;
    public Vec3 lineOriginOffset = Vec3.ZERO;
    public Vec3 hookDirection = new Vec3(0.0, 0.0, 1.0);
    public Vec3 ropeStartOffset = Vec3.ZERO;
}
