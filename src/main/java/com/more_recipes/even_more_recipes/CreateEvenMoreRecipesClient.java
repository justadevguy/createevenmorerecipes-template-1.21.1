package com.more_recipes.even_more_recipes;

import com.more_recipes.even_more_recipes.compressed_engine.CompressedEnginePartials;
import com.more_recipes.even_more_recipes.fan_extension.FanExtensionRenderer;
import com.more_recipes.even_more_recipes.mixin.client.FluidTankModelAccessor;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.fluids.tank.FluidTankRenderer;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineRenderer;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineVisual;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.SimpleCTBehaviour;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = CreateEvenMoreRecipes.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID, value = Dist.CLIENT)
public class CreateEvenMoreRecipesClient {
    // Connected textures for the Compressed Fluid Tank: each plain texture plus its 4x4 "_connected" sheet.
    private static final CTSpriteShiftEntry COMPRESSED_TANK_SIDE = tankCT("fluid_tank");
    private static final CTSpriteShiftEntry COMPRESSED_TANK_TOP = tankCT("fluid_tank_top");
    private static final CTSpriteShiftEntry COMPRESSED_TANK_INNER = tankCT("fluid_tank_inner");

    private static CTSpriteShiftEntry tankCT(String name) {
        return CTSpriteShifter.getCT(AllCTTypes.RECTANGLE,
                ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/compressed_fluid_tank/" + name),
                ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/compressed_fluid_tank/" + name + "_connected"));
    }

    public CreateEvenMoreRecipesClient(ModContainer container, IEventBus modEventBus) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modEventBus.addListener(CreateEvenMoreRecipesClient::registerRenderers);
        modEventBus.addListener(CreateEvenMoreRecipesClient::registerVisuals);

        // The engine's recoloured moving parts have to be known before models load.
        CompressedEnginePartials.init();

        // Create's tank model: joins textures across a multiblock tank and hides inner faces.
        CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(
                CreateEvenMoreRecipes.COMPRESSED_FLUID_TANK.getId(),
                model -> FluidTankModelAccessor.createevenmorerecipes$create(
                        model, COMPRESSED_TANK_SIDE, COMPRESSED_TANK_TOP, COMPRESSED_TANK_INNER));
    }

    // Fallback shaft rendering, used when Flywheel instancing is turned off.
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.FAN_EXTENSION_BE.get(), FanExtensionRenderer::new);
        // Draws the fluid inside the tank.
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_FLUID_TANK_BE.get(), FluidTankRenderer::new);
        // Engine piston and linkage when Flywheel is off (SteamEngineRendererMixin picks the recoloured parts).
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_STEAM_ENGINE_BE.get(), SteamEngineRenderer::new);
    }

    // Flywheel shaft rendering (the normal path). Without this the shaft is invisible,
    // because Create's renderer stops drawing whenever Flywheel is active.
    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.FAN_EXTENSION_BE.get())
                .factory(FanExtensionRenderer.visual())
                .skipVanillaRender(be -> true)
                .apply();
        // Engine piston and linkage (SteamEngineVisualMixin picks the recoloured parts).
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_STEAM_ENGINE_BE.get())
                .factory(SteamEngineVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
    }

    private static void registerConnectedTextures(String blockName, CTSpriteShiftEntry ct) {
        CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(
                ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, blockName),
                // SimpleCTBehaviour connects to neighbours that are the same block.
                // (EncasedCTBehaviour would also need Create's casing-connectivity registration.)
                model -> new CTModel(model, new SimpleCTBehaviour(ct)));
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        CreateEvenMoreRecipes.LOGGER.info("HELLO FROM CLIENT SETUP");
        CreateEvenMoreRecipes.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
}
