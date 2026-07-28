package com.example.lucid.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import com.example.lucid.LucidMod;

/** Replaces the vanilla hearts with a compact numeric health badge. */
@EventBusSubscriber(modid = LucidMod.MODID, value = Dist.CLIENT)
public final class HealthHudOverlay {
    private static final Identifier HEALTH_BADGE =
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "textures/gui/health_badge.png");
    private static final int BADGE_SIZE = 24;

    private HealthHudOverlay() {}

    @SubscribeEvent
    public static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        event.setCanceled(true);

        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        float health = player.getHealth();
        int displayValue = (int) Math.ceil(health / 2.0F);
        int screenCenter = graphics.guiWidth() / 2;
        int left = screenCenter - 118;
        int top = graphics.guiHeight() - 23;
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                HEALTH_BADGE,
                left,
                top,
                0.0F,
                0.0F,
                BADGE_SIZE,
                BADGE_SIZE,
                BADGE_SIZE,
                BADGE_SIZE);

        String text = Integer.toString(displayValue);
        int textX = left + (BADGE_SIZE - minecraft.font.width(text)) / 2;
        int textY = top + (BADGE_SIZE - minecraft.font.lineHeight) / 2 + 1;
        graphics.text(minecraft.font, text, textX, textY, 0xFFFBE9F0, true);
    }
}
