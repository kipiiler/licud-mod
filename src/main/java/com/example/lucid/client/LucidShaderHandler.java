package com.example.lucid.client;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

import com.example.lucid.LucidMod;

/**
 * Registers a toggle keybind ("Toggle Lucid Dream Shader", default N) that
 * applies a full-screen post-processing shader giving the world a blurry,
 * pixelated, dreamy look.
 */
@EventBusSubscriber(modid = LucidMod.MODID, value = Dist.CLIENT)
public final class LucidShaderHandler {
    // assets/lucid/post_effect/lucid_dream.json
    private static final Identifier LUCID_DREAM_EFFECT = Identifier.fromNamespaceAndPath(LucidMod.MODID, "lucid_dream");

    private static KeyMapping toggleKey;
    private static boolean shaderEnabled = true;

    private LucidShaderHandler() {}

    /**
     * Called from {@code LucidModClient} on the mod event bus to register the keybind.
     */
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        toggleKey = new KeyMapping(
                "key.lucid.toggle_shader",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                KeyMapping.Category.MISC);
        event.register(toggleKey);
    }

    // Game (NeoForge) event bus.
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (toggleKey == null) {
            return;
        }

        while (toggleKey.consumeClick()) {
            shaderEnabled = !shaderEnabled;
            if (!shaderEnabled) {
                minecraft.gameRenderer.clearPostEffect();
            }
        }

        // Only run the effect while in a world.
        if (shaderEnabled && minecraft.level != null && minecraft.player != null) {
            minecraft.gameRenderer.setPostEffect(LUCID_DREAM_EFFECT);
        }
    }
}
