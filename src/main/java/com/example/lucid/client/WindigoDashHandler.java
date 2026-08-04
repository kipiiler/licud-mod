package com.example.lucid.client;

import org.lwjgl.glfw.GLFW;

import com.example.lucid.LucidMod;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

@EventBusSubscriber(modid = LucidMod.MODID, value = Dist.CLIENT)
public final class WindigoDashHandler {
    private static KeyMapping dashKey;

    private WindigoDashHandler() {
    }

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        dashKey = new KeyMapping(
                "key.lucid.windigo_dash",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                KeyMapping.Category.MISC);
        event.register(dashKey);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (dashKey == null || minecraft.player == null || minecraft.player.connection == null) {
            return;
        }
        while (dashKey.consumeClick()) {
            minecraft.player.connection.sendCommand("lucid windigodash");
        }
    }
}
