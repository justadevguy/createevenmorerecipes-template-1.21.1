package com.more_recipes.even_more_recipes.frontier.copper_tools.client;

import com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTool;
import com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTools;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** The {@code createevenmorerecipes:oxidation} item property (0 to 3) that picks a Copper Tool's verdigris model. */
public final class CopperToolsClient {

    private static final ResourceLocation OXIDATION =
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "oxidation");

    private CopperToolsClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CopperToolsClient::clientSetup);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var tool : CopperTools.tools()) {
                Item item = tool.get();
                ItemProperties.register(item, OXIDATION, (stack, level, entity, seed) -> CopperTool.stage(stack));
            }
        });
    }
}
