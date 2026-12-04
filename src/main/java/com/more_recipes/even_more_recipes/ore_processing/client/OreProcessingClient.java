package com.more_recipes.even_more_recipes.ore_processing.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.Alloys;
import com.more_recipes.even_more_recipes.ore_processing.Gems;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.Refinery;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Slurry rendering: one grayscale still/flowing texture pair, tinted per fluid (Create's renderers apply the tint). */
public final class OreProcessingClient {
    private static final ResourceLocation STILL =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/fluid/slurry_still");
    private static final ResourceLocation FLOW =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/fluid/slurry_flow");

    private static final ResourceLocation MOLTEN_STILL =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/fluid/molten_still");
    private static final ResourceLocation MOLTEN_FLOW =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/fluid/molten_flow");

    private OreProcessingClient() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(OreProcessingClient::registerClientExtensions);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry slurry : OreProcessing.allSlurries())
            registerTinted(event, slurry);
        for (OreProcessing.Slurry slurry : Refinery.fluids())
            registerTinted(event, slurry);
        for (OreProcessing.Slurry slurry : Alloys.slurries())
            registerTinted(event, slurry);
        for (OreProcessing.Slurry slurry : Gems.slurries())
            registerTinted(event, slurry);
        for (OreProcessing.Slurry molten : OreProcessing.allMolten())
            registerTinted(event, molten, MOLTEN_STILL, MOLTEN_FLOW);
    }

    /** Renders a fluid made by {@link OreProcessing#slurry} with the slurry textures in its own tint. */
    public static void registerTinted(RegisterClientExtensionsEvent event, OreProcessing.Slurry slurry) {
        registerTinted(event, slurry, STILL, FLOW);
    }

    /** Renders a fluid with the given grayscale still/flowing textures in its own tint. */
    public static void registerTinted(RegisterClientExtensionsEvent event, OreProcessing.Slurry slurry,
                                      ResourceLocation still, ResourceLocation flow) {
        int tint = slurry.tint();
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return still;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return flow;
            }

            @Override
            public int getTintColor() {
                return tint;
            }
        }, slurry.type().get());
    }
}
