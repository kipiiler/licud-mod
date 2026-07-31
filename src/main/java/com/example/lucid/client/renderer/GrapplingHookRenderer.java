package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;
import com.example.lucid.client.model.GrapplingHookModel;
import com.example.lucid.entity.GrapplingHookEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public final class GrapplingHookRenderer extends EntityRenderer<GrapplingHookEntity, GrapplingHookRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/grappling_hook_projectile.png");
    private static final Identifier ROPE_TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/grappling_rope.png");
    private static final int ROPE_SEGMENTS = 24;
    private static final double HOOK_END_RADIUS = 0.018;
    private static final double HAND_END_RADIUS = 0.004;
    private static final double SOCKET_OFFSET = 0.16;
    private final GrapplingHookModel model;

    public GrapplingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new GrapplingHookModel(context.bakeLayer(GrapplingHookModel.MODEL_LAYER));
    }

    @Override
    public void submit(GrapplingHookRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        Vec3 hookDirection = state.hookDirection.normalize();
        poseStack.mulPose(new Quaternionf().rotationTo(
                -1.0F, 0.0F, 0.0F,
                (float)hookDirection.x, (float)hookDirection.y, (float)hookDirection.z));
        poseStack.scale(0.8F, 0.8F, 0.8F);
        poseStack.translate(0.0F, -1.5F, 0.0F);
        collector.submitModel(model, state, poseStack, model.renderType(TEXTURE), state.lightCoords,
                OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null);
        poseStack.popPose();

        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(ROPE_TEXTURE, false), (pose, buffer) -> {
            for (int i = 0; i < ROPE_SEGMENTS; i++) {
                double a0 = (double)i / ROPE_SEGMENTS;
                double a1 = (double)(i + 1) / ROPE_SEGMENTS;
                ropeSegment(buffer, pose, state.ropeStartOffset, state.lineOriginOffset, a0, a1, state.lightCoords);
            }
        });
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    public GrapplingHookRenderState createRenderState() {
        return new GrapplingHookRenderState();
    }

    @Override
    public void extractRenderState(GrapplingHookEntity entity, GrapplingHookRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.xRot = entity.getXRot(partialTicks);
        state.yRot = entity.getYRot(partialTicks);
        state.hookDirection = entity.getHookDirection();
        state.ropeStartOffset = state.hookDirection.scale(-SOCKET_OFFSET);
        Entity owner = entity.getOwner();
        if (owner instanceof Player player) {
            Vec3 playerPos = getPlayerHandPos(player, partialTicks);
            state.lineOriginOffset = playerPos.subtract(entity.getPosition(partialTicks));
        } else {
            state.lineOriginOffset = Vec3.ZERO;
        }
    }

    @Override
    protected boolean affectedByCulling(GrapplingHookEntity entity) {
        return false;
    }

    private Vec3 getPlayerHandPos(Player owner, float partialTicks) {
        int side = owner.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        if (this.entityRenderDispatcher.options.getCameraType().isFirstPerson() && owner == Minecraft.getInstance().player) {
            float fov = this.entityRenderDispatcher.options.fov().get().intValue();
            return owner.getEyePosition(partialTicks).add(
                    this.entityRenderDispatcher.camera.getNearPlane(fov).getPointOnPlane(side * 0.48F, -0.18F).scale(960.0 / fov));
        }
        float yaw = Mth.lerp(partialTicks, owner.yBodyRotO, owner.yBodyRot) * ((float)Math.PI / 180.0F);
        double sin = Mth.sin(yaw);
        double cos = Mth.cos(yaw);
        return owner.getEyePosition(partialTicks).add(-cos * side * 0.35 - sin * 0.8, -0.45, -sin * side * 0.35 + cos * 0.8);
    }

    private static void ropeSegment(
            VertexConsumer buffer, PoseStack.Pose pose, Vec3 start, Vec3 end,
            double progress0, double progress1, int light) {
        double length = start.distanceTo(end);
        double sag = Math.min(0.35, length * 0.025);
        Vec3 p0 = ropePoint(start, end, progress0, sag);
        Vec3 p1 = ropePoint(start, end, progress1, sag);
        Vec3 tangent = p1.subtract(p0).normalize();
        Vec3 reference = Math.abs(tangent.y) > 0.92 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        double radius = Mth.lerp((progress0 + progress1) * 0.5, HOOK_END_RADIUS, HAND_END_RADIUS);
        Vec3 side = tangent.cross(reference).normalize().scale(radius);
        Vec3 up = tangent.cross(side).normalize().scale(radius);

        ropeQuad(buffer, pose, p0, p1, side, tangent.cross(side).normalize(), light);
        ropeQuad(buffer, pose, p0, p1, up, tangent.cross(up).normalize(), light);
    }

    private static Vec3 ropePoint(Vec3 start, Vec3 end, double progress, double sag) {
        return start.lerp(end, progress).add(0.0, -Math.sin(progress * Math.PI) * sag, 0.0);
    }

    private static void ropeQuad(
            VertexConsumer buffer, PoseStack.Pose pose, Vec3 p0, Vec3 p1,
            Vec3 offset, Vec3 normal, int light) {
        ropeVertex(buffer, pose, p0.subtract(offset), 0.0F, 0.0F, normal, light);
        ropeVertex(buffer, pose, p0.add(offset), 0.0F, 1.0F, normal, light);
        ropeVertex(buffer, pose, p1.add(offset), 1.0F, 1.0F, normal, light);
        ropeVertex(buffer, pose, p1.subtract(offset), 1.0F, 0.0F, normal, light);
    }

    private static void ropeVertex(
            VertexConsumer buffer, PoseStack.Pose pose, Vec3 point,
            float u, float v, Vec3 normal, int light) {
        buffer.addVertex(pose, (float)point.x, (float)point.y, (float)point.z)
                .setColor(0xFFFFFFFF)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
    }
}
