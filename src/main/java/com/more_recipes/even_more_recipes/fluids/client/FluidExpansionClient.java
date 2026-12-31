package com.more_recipes.even_more_recipes.fluids.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client side of the Fluid Expansion: tinted shared textures per {@link ExpansionFluid.Kind}, translucent layer for placed fluids. */
public final class FluidExpansionClient {
    private FluidExpansionClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FluidExpansionClient::registerFluids);
        modEventBus.addListener(FluidExpansionClient::clientSetup);
        // Pipe Heater: Cast Iron rims and connectors on its pipe ends (must run before models load).
        var partials = com.more_recipes.even_more_recipes.tiered_fluids.client.TieredFluidPartials.of(
            com.more_recipes.even_more_recipes.tiered_fluids.FluidTier.CAST_IRON);
        com.simibubi.create.CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(
            com.more_recipes.even_more_recipes.fluids.mechanics.heater.PipeHeaters.PIPE_HEATER.getId(),
            model -> new com.more_recipes.even_more_recipes.tiered_fluids.client.TieredPipeAttachmentModel(model, partials));
        com.more_recipes.even_more_recipes.fluids.crude.client.CrudeWorksClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.drilling.client.DrillingClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.loading.client.SteelCClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.reactor.client.ReactorClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.reactor.client.ReactorTiersClient.init(modEventBus);
        CastIronBClient.init(modEventBus); // F4b
        com.more_recipes.even_more_recipes.fluids.hose.client.HoseClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.bottler.client.BottlerClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.client.BronzeAClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.steelb.client.SteelBClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.settling.client.SettlingTankClient.init(modEventBus); // F3b
        com.more_recipes.even_more_recipes.fluids.dip.client.DipTankClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.vulcanizer.client.VulcanizerClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.airintake.client.AirIntakeClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.dip.client.DipRowClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.reformer.client.ReformerClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.turbine.client.GasTurbineClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.cryo_quench.client.CryoQuenchClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.extractor.client.SolventExtractorClient.init(modEventBus);
        com.more_recipes.even_more_recipes.oilworks.client.OilWorksClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids2.client.FluidExpansion2Client.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids3.client.FluidExpansion3Client.init(modEventBus);
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/fluid/" + name);
    }

    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            String base = switch (fluid.kind()) {
                case WATERY -> "slurry";
                case MOLTEN -> "molten";
                case OILY -> "oily";
                case GAS -> "gas";
                case CRYO -> "cryo";
            };
            ResourceLocation still = tex(base + "_still");
            ResourceLocation flow = tex(base + "_flow");
            int tint = fluid.tint();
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
            }, fluid.type().get());
        }
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(
                com.more_recipes.even_more_recipes.fluids.decor.SlagDecor.SLAG_GLASS.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(
                com.more_recipes.even_more_recipes.fluids.decor.SlagDecor.SLAG_GLASS_PANE.get(), RenderType.translucent());
            for (ExpansionFluid fluid : ExpansionFluids.all()) {
                if (!fluid.placeable()) continue;
                ItemBlockRenderTypes.setRenderLayer(fluid.source().get(), RenderType.translucent());
                ItemBlockRenderTypes.setRenderLayer(fluid.flowing().get(), RenderType.translucent());
            }
        });
    }
}
