package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;
import com.example.lucid.client.model.GrapplingGunModel;
import com.example.lucid.entity.GrapplingHookEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = LucidMod.MODID, value = Dist.CLIENT)
public final class GrapplingGunRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/grappling_gun.png");
    private static final float FIRE_TICKS = 0.28F * 20.0F;
    private static final float RECOIL_TICKS = 0.5F * 20.0F;
    private static final float RELOAD_TICKS = 1.4F * 20.0F;

    private static GrapplingGunModel model;
    private static GrapplingGunRenderState.Action action = GrapplingGunRenderState.Action.IDLE;
    private static float actionStartTick = Float.NEGATIVE_INFINITY;

    private GrapplingGunRenderer() {}

    public static void initialize(ModelPart root) {
        model = new GrapplingGunModel(root);
    }

    @SubscribeEvent
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null
                || event.getHand() != InteractionHand.MAIN_HAND
                || !event.isUseItem()
                || !minecraft.player.getMainHandItem().is(LucidMod.GRAPPLING_GUN.get())) {
            return;
        }

        startAction(minecraft, hasActiveHook(minecraft)
                ? GrapplingGunRenderState.Action.RELOAD_RETRACT
                : GrapplingGunRenderState.Action.FIRE);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        float elapsed = minecraft.player.tickCount - actionStartTick;
        if (action == GrapplingGunRenderState.Action.FIRE && elapsed >= FIRE_TICKS) {
            startAction(minecraft, GrapplingGunRenderState.Action.RECOIL);
        } else if ((action == GrapplingGunRenderState.Action.RECOIL && elapsed >= RECOIL_TICKS)
                || (action == GrapplingGunRenderState.Action.RELOAD_RETRACT && elapsed >= RELOAD_TICKS)) {
            startAction(minecraft, GrapplingGunRenderState.Action.IDLE);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (model == null
                || minecraft.player == null
                || minecraft.options.getCameraType() != CameraType.FIRST_PERSON
                || event.getHand() != InteractionHand.MAIN_HAND
                || !event.getItemStack().is(LucidMod.GRAPPLING_GUN.get())) {
            return;
        }

        float now = minecraft.player.tickCount + event.getPartialTick();
        GrapplingGunRenderState state = new GrapplingGunRenderState();
        state.action = action;
        state.animationTimeSeconds = action == GrapplingGunRenderState.Action.IDLE
                ? now / 20.0F
                : Math.max(0.0F, (now - actionStartTick) / 20.0F);
        state.lightCoords = event.getPackedLight();

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(0.72F, -0.12F + event.getEquipProgress() * 0.5F, -0.9F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(4.0F));
        poseStack.scale(0.28F, 0.28F, 0.28F);
        event.getSubmitNodeCollector().submitModel(
                model, state, poseStack, model.renderType(TEXTURE), event.getPackedLight(),
                OverlayTexture.NO_OVERLAY, -1, null, 0, null);
        poseStack.popPose();
        event.setCanceled(true);
    }

    private static void startAction(Minecraft minecraft, GrapplingGunRenderState.Action nextAction) {
        action = nextAction;
        actionStartTick = minecraft.player.tickCount;
    }

    private static boolean hasActiveHook(Minecraft minecraft) {
        return !minecraft.level.getEntitiesOfClass(
                GrapplingHookEntity.class,
                minecraft.player.getBoundingBox().inflate(128.0),
                hook -> hook.isOwnedBy(minecraft.player)).isEmpty();
    }
}
