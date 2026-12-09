package com.more_recipes.even_more_recipes.tiered_fluids.client;

import java.util.EnumMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.mixin.client.FluidTankModelAccessor;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidSet;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.TransparentStraightPipeRenderer;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveRenderer;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveVisual;
import com.simibubi.create.content.fluids.pipes.GlassPipeVisual;
import com.simibubi.create.content.fluids.tank.FluidTankRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineRenderer;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineVisual;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration for every FluidSet: models, renderers, Flywheel visuals and connected textures. */
public final class TieredFluidsClient {

    /** Connected textures of one tier: the tank's (side, top, inner) and the encased pipe's recoloured Copper Casing. */
    private record Textures(CTSpriteShiftEntry tankSide, CTSpriteShiftEntry tankTop, CTSpriteShiftEntry tankInner,
                            CTSpriteShiftEntry casing) {}

    private static final Map<FluidTier, Textures> TEXTURES = new EnumMap<>(FluidTier.class);

    static {
        for (FluidTier tier : FluidTier.values())
            TEXTURES.put(tier, new Textures(
                ct(AllCTTypes.RECTANGLE, tier, "fluid_tank/fluid_tank"),
                ct(AllCTTypes.RECTANGLE, tier, "fluid_tank/fluid_tank_top"),
                ct(AllCTTypes.RECTANGLE, tier, "fluid_tank/fluid_tank_inner"),
                ct(AllCTTypes.OMNIDIRECTIONAL, tier, "fluid_pipe/copper_casing")));
    }

    /** Each plain texture plus its 4x4 "_connected" sheet, e.g. block/iron_fluid_tank/fluid_tank(_connected). */
    private static CTSpriteShiftEntry ct(AllCTTypes type, FluidTier tier, String path) {
        String full = "block/" + tier.prefix + path;
        return CTSpriteShifter.getCT(type,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, full),
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, full + "_connected"));
    }

    /**
     * Must run during client mod construction: partials and sprite shifts have to exist before models and atlases
     * load, and model swaps are registered here too.
     */
    public static void init() {
        TieredFluidPartials.init();
        var models = CreateClient.MODEL_SWAPPER.getCustomBlockModels();
        for (FluidSet set : FluidSet.all()) {
            TieredFluidPartials partials = TieredFluidPartials.of(set.tier);
            Textures textures = TEXTURES.get(set.tier);

            // Pipe-network blocks: add the recoloured rims, drains and junction bulges (Create's PipeAttachmentModel).
            models.register(set.pipe.getId(), model -> new TieredPipeAttachmentModel(model, partials));
            models.register(set.glassPipe.getId(), model -> new TieredPipeAttachmentModel(model, partials));
            models.register(set.pump.getId(), model -> new TieredPipeAttachmentModel(model, partials));
            models.register(set.smartPipe.getId(), model -> new TieredPipeAttachmentModel(model, partials));
            models.register(set.valve.getId(), model -> new TieredPipeAttachmentModel(model, partials));
            // Encased pipe: casing textures join up with neighbouring casings, then the pipe attachments.
            models.register(set.encasedPipe.getId(), model -> new CTModel(model, new EncasedCTBehaviour(textures.casing())));
            models.register(set.encasedPipe.getId(), model -> new TieredPipeAttachmentModel(model, partials));

            // Create's tank model: joins textures across a multiblock tank and hides inner faces.
            models.register(set.tank.getId(), model -> FluidTankModelAccessor.createevenmorerecipes$create(
                model, textures.tankSide(), textures.tankTop(), textures.tankInner()));
        }
    }

    /** Fallback rendering, used when Flywheel instancing is turned off (and for what Flywheel doesn't draw). */
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (FluidSet set : FluidSet.all()) {
            TieredFluidPartials partials = TieredFluidPartials.of(set.tier);
            // Draws the fluid inside the tank.
            event.registerBlockEntityRenderer(set.tankBe.get(), FluidTankRenderer::new);
            // Engine piston and linkage (SteamEngineRendererMixin picks the recoloured parts).
            if (set.engineBe != null)
                event.registerBlockEntityRenderer(set.engineBe.get(), SteamEngineRenderer::new);
            // Fluid inside glass pipes, and the pump cog.
            event.registerBlockEntityRenderer(set.glassPipeBe.get(), TransparentStraightPipeRenderer::new);
            event.registerBlockEntityRenderer(set.pumpBe.get(), context -> new TieredPumpRenderer(context, partials));
            // Smart pipe filter slot, and the valve's shaft and pointer (FluidValveRendererMixin picks the recoloured pointer).
            event.registerBlockEntityRenderer(set.smartPipeBe.get(), SmartBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(set.valveBe.get(), FluidValveRenderer::new);
        }
    }

    /** Flywheel rendering (the normal path): kinetic renderers stop drawing whenever Flywheel is active. */
    public static void registerVisuals(FMLClientSetupEvent event) {
        for (FluidSet set : FluidSet.all()) {
            TieredFluidPartials partials = TieredFluidPartials.of(set.tier);
            // Engine piston and linkage (SteamEngineVisualMixin picks the recoloured parts).
            if (set.engineBe != null)
                SimpleBlockEntityVisualizer.builder(set.engineBe.get())
                    .factory(SteamEngineVisual::new)
                    .skipVanillaRender(be -> true)
                    .apply();
            // Fluid inside glass pipes.
            SimpleBlockEntityVisualizer.builder(set.glassPipeBe.get())
                .factory(GlassPipeVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
            // Spinning pump cog.
            SimpleBlockEntityVisualizer.builder(set.pumpBe.get())
                .factory(SingleAxisRotatingVisual.ofZ(partials.pumpCog))
                .skipVanillaRender(be -> false)
                .apply();
            // Valve shaft and pointer (FluidValveVisualMixin picks the recoloured pointer).
            SimpleBlockEntityVisualizer.builder(set.valveBe.get())
                .factory(FluidValveVisual::new)
                .skipVanillaRender(be -> false)
                .apply();

            // Encased pipe casings join with neighbouring casings, except on sides where a pipe comes out.
            CTSpriteShiftEntry casing = TEXTURES.get(set.tier).casing();
            event.enqueueWork(() -> CreateClient.CASING_CONNECTIVITY.make(set.encasedPipe.get(), casing,
                (state, face) -> !state.getValue(EncasedPipeBlock.FACING_TO_PROPERTY_MAP.get(face))));
        }
    }

    private TieredFluidsClient() {}
}
