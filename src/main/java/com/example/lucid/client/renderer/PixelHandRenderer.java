package com.example.lucid.client.renderer;

import com.example.lucid.LucidMod;
import com.example.lucid.client.model.PixelHandModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = LucidMod.MODID, value = Dist.CLIENT)
public final class PixelHandRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            LucidMod.MODID, "textures/entity/pixel_hand_ily.png");
    private static final float IDLE_TO_PUNCH_TICKS = 0.29167F * 20.0F;
    private static final float PUNCH_SECONDS = 0.41667F;
    private static final float PUNCH_TO_IDLE_TICKS = 0.25F * 20.0F;

    private static PixelHandModel model;
    private static PixelHandRenderState.Action action = PixelHandRenderState.Action.IDLE;
    private static float actionStartTick = Float.NEGATIVE_INFINITY;

    private PixelHandRenderer() {}

    public static void initialize(ModelPart root) {
        model = new PixelHandModel(root);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !hasEmptyHands(minecraft)) {
            action = PixelHandRenderState.Action.IDLE;
            actionStartTick = Float.NEGATIVE_INFINITY;
            return;
        }

        updateAction(minecraft, minecraft.options.keyAttack.isDown());
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (model == null
                || minecraft.player == null
                || minecraft.options.getCameraType() != CameraType.FIRST_PERSON
                || event.getHand() != InteractionHand.MAIN_HAND
                || !event.getItemStack().isEmpty()
                || !hasEmptyHands(minecraft)
                || minecraft.player.isInvisible()) {
            return;
        }

        float now = minecraft.player.tickCount + event.getPartialTick();
        float elapsedTicks = Math.max(0.0F, now - actionStartTick);

        PixelHandRenderState state = new PixelHandRenderState();
        state.action = action;
        state.animationTimeSeconds = switch (action) {
            case IDLE -> now / 20.0F;
            case PUNCH -> (elapsedTicks / 20.0F) % PUNCH_SECONDS;
            case IDLE_TO_PUNCH, PUNCH_TO_IDLE -> elapsedTicks / 20.0F;
        };
        state.lightCoords = event.getPackedLight();

        float handDirection = minecraft.player.getMainArm() == HumanoidArm.LEFT ? -1.0F : 1.0F;
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(0.48F * handDirection, 0.02F + event.getEquipProgress() * 0.38F, -0.82F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(172.0F * handDirection));
        poseStack.scale(0.40F * handDirection, 0.40F, 0.40F);
        event.getSubmitNodeCollector().submitModel(
                model,
                state,
                poseStack,
                model.renderType(TEXTURE),
                event.getPackedLight(),
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                0,
                null);
        poseStack.popPose();
        event.setCanceled(true);
    }

    private static void updateAction(Minecraft minecraft, boolean punchHeld) {
        float elapsedTicks = minecraft.player.tickCount - actionStartTick;
        switch (action) {
            case IDLE -> {
                if (punchHeld) {
                    startAction(minecraft, PixelHandRenderState.Action.IDLE_TO_PUNCH);
                }
            }
            case IDLE_TO_PUNCH -> {
                if (elapsedTicks >= IDLE_TO_PUNCH_TICKS) {
                    startAction(minecraft, punchHeld
                            ? PixelHandRenderState.Action.PUNCH
                            : PixelHandRenderState.Action.PUNCH_TO_IDLE);
                }
            }
            case PUNCH -> {
                if (!punchHeld) {
                    startAction(minecraft, PixelHandRenderState.Action.PUNCH_TO_IDLE);
                }
            }
            case PUNCH_TO_IDLE -> {
                if (elapsedTicks >= PUNCH_TO_IDLE_TICKS) {
                    startAction(minecraft, punchHeld
                            ? PixelHandRenderState.Action.IDLE_TO_PUNCH
                            : PixelHandRenderState.Action.IDLE);
                }
            }
        }
    }

    private static void startAction(Minecraft minecraft, PixelHandRenderState.Action nextAction) {
        action = nextAction;
        actionStartTick = minecraft.player.tickCount;
    }

    private static boolean hasEmptyHands(Minecraft minecraft) {
        return minecraft.player.getMainHandItem().isEmpty()
                && minecraft.player.getOffhandItem().isEmpty();
    }
}
