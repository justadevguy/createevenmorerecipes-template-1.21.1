package com.more_recipes.even_more_recipes.steelvariants.client;

import com.more_recipes.even_more_recipes.steelvariants.Electrical;
import com.more_recipes.even_more_recipes.steelvariants.SteelVariants;
import com.more_recipes.even_more_recipes.steelvariants.WhiteIron;
import com.more_recipes.even_more_recipes.util.EncasedCasingClient;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.logistics.chute.ChuteRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of Steel Variants: casing connectivity of the six sets and the machines' spinning parts. */
public final class SteelVariantsClient {

    /** The Workshop-base machines and the spinning part of each, in {@code SteelVariants.machines()} order. */
    private static final PartialModel[] SPINNING = {
        SpinningPartRenderer.partial("alloy_annealer/drum"), SpinningPartRenderer.partial("pasteuriser/drum"),
        SpinningPartRenderer.partial("hygienic_mixer/paddle"), SpinningPartRenderer.partial("cip_washer/rotor"),
        SpinningPartRenderer.partial("pickling_bath/rack"), SpinningPartRenderer.partial("magnetic_separator/drum")};

    private static final PartialModel JAW_ROTOR = SpinningPartRenderer.partial("white_iron_jaw_crusher/rotor");
    private static final PartialModel BLAST_WHEEL = SpinningPartRenderer.partial("shot_blaster/wheel");

    /** Ids of {@code SteelVariants.SETS}, in order (also the texture prefixes). */
    private static final String[] IDS = {"stainless_steel", "electrical_steel", "weathering_steel", "armour_steel", "white_iron", "silal"};

    private SteelVariantsClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        for (int i = 0; i < IDS.length; i++) {
            var set = SteelVariants.SETS.get(i);
            EncasedCasingClient.init(modEventBus, IDS[i], set.casing, set.shaft, set.cogwheel, set.largeCogwheel,
                set.shaftBe, set.cogwheelBe, set.largeCogwheelBe);
        }
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            var machines = SteelVariants.machines();
            for (int i = 0; i < SPINNING.length; i++)
                SpinningPartRenderer.register(event, machines.get(i).type().get(), SPINNING[i]);
            SpinningPartRenderer.register(event, WhiteIron.JAW_CRUSHER.type().get(), JAW_ROTOR);
            SpinningPartRenderer.register(event, WhiteIron.SHOT_BLASTER.type().get(), BLAST_WHEEL);
            event.registerBlockEntityRenderer(WhiteIron.BALL_MILL.type().get(), ShaftRenderer::new);
            event.registerBlockEntityRenderer(WhiteIron.COMPRESSED_BALL_MILL.type().get(), ShaftRenderer::new);
            event.registerBlockEntityRenderer(WhiteIron.BULK_CHUTE_BE.get(), ChuteRenderer::new);
            event.registerBlockEntityRenderer(Electrical.CRANE_BE.get(), ShaftRenderer::new);
            event.registerBlockEntityRenderer(Electrical.BILLET_HEATER_BE.get(), ShaftRenderer::new);
        });
        modEventBus.addListener((FMLClientSetupEvent event) -> {
            var machines = SteelVariants.machines();
            for (int i = 0; i < SPINNING.length; i++)
                SpinningPartRenderer.visual(machines.get(i).type().get(), SPINNING[i]);
            SpinningPartRenderer.visual(WhiteIron.JAW_CRUSHER.type().get(), JAW_ROTOR);
            SpinningPartRenderer.visual(WhiteIron.SHOT_BLASTER.type().get(), BLAST_WHEEL);
            SimpleBlockEntityVisualizer.builder(WhiteIron.BALL_MILL.type().get()).factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(WhiteIron.COMPRESSED_BALL_MILL.type().get()).factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Electrical.CRANE_BE.get()).factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Electrical.BILLET_HEATER_BE.get()).factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true).apply();
        });
    }
}
