package com.example.lucid;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.IEventBus;

import com.example.lucid.client.LucidShaderHandler;
import com.example.lucid.client.model.WindigoBootsModel;
import com.example.lucid.client.model.WindigoModel;
import com.example.lucid.client.model.PixelHandModel;
import com.example.lucid.client.model.GrapplingGunModel;
import com.example.lucid.client.model.GrapplingHookModel;
import com.example.lucid.client.renderer.GrapplingGunRenderer;
import com.example.lucid.client.renderer.GrapplingHookRenderer;
import com.example.lucid.client.renderer.PixelHandRenderer;
import com.example.lucid.client.renderer.WindigoBootsLayer;
import com.example.lucid.client.renderer.WindigoRenderer;

import net.minecraft.client.renderer.entity.NoopRenderer;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = LucidMod.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = LucidMod.MODID, value = Dist.CLIENT)
public class LucidModClient {
    public LucidModClient(ModContainer container, IEventBus modEventBus) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        // Register our keybind on the mod event bus.
        modEventBus.addListener(LucidShaderHandler::registerKeyMappings);
        modEventBus.addListener(this::registerRenderers);
        modEventBus.addListener(this::registerLayerDefinitions);
        modEventBus.addListener(this::addLayers);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(LucidMod.WINDIGO.get(), WindigoRenderer::new);
        event.registerEntityRenderer(LucidMod.WINDIGO_SLASH_FIELD.get(), NoopRenderer::new);
        event.registerEntityRenderer(LucidMod.GRAPPLING_HOOK.get(), GrapplingHookRenderer::new);
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WindigoRenderer.MODEL_LAYER, WindigoModel::createBodyLayer);
        event.registerLayerDefinition(WindigoBootsModel.MODEL_LAYER, WindigoBootsModel::createBodyLayer);
        event.registerLayerDefinition(PixelHandModel.MODEL_LAYER, PixelHandModel::createBodyLayer);
        event.registerLayerDefinition(GrapplingGunModel.MODEL_LAYER, GrapplingGunModel::createBodyLayer);
        event.registerLayerDefinition(GrapplingHookModel.MODEL_LAYER, GrapplingHookModel::createBodyLayer);
    }

    private void addLayers(EntityRenderersEvent.AddLayers event) {
        PixelHandRenderer.initialize(event.getContext().bakeLayer(PixelHandModel.MODEL_LAYER));
        GrapplingGunRenderer.initialize(event.getContext().bakeLayer(GrapplingGunModel.MODEL_LAYER));
        for (var skin : event.getSkins()) {
            var playerRenderer = event.getPlayerRenderer(skin);
            if (playerRenderer != null) {
                playerRenderer.addLayer(new WindigoBootsLayer(
                        playerRenderer,
                        new WindigoBootsModel(event.getContext().bakeLayer(WindigoBootsModel.MODEL_LAYER))));
            }

            var mannequinRenderer = event.getMannequinRenderer(skin);
            if (mannequinRenderer != null) {
                mannequinRenderer.addLayer(new WindigoBootsLayer(
                        mannequinRenderer,
                        new WindigoBootsModel(event.getContext().bakeLayer(WindigoBootsModel.MODEL_LAYER))));
            }
        }
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        LucidMod.LOGGER.info("HELLO FROM CLIENT SETUP");
        LucidMod.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
}
