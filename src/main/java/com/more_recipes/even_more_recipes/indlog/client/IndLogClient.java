package com.more_recipes.even_more_recipes.indlog.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import java.util.List;

import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.indlog.twins.IndTwins;
import com.more_recipes.even_more_recipes.indlog.bulk.IndBulk;
import com.more_recipes.even_more_recipes.indlog.bulk.PumpingStationBlockEntity;
import com.more_recipes.even_more_recipes.indlog.floor.FreightLiftBlockEntity;
import com.more_recipes.even_more_recipes.indlog.floor.IndFloor;
import com.more_recipes.even_more_recipes.indlog.floor.client.PickingDisplayRenderer;
import com.more_recipes.even_more_recipes.network.crate.CargoCrateItem;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportRenderer;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportVisual;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxRenderer;
import com.simibubi.create.content.logistics.packager.PackagerRenderer;
import com.simibubi.create.content.logistics.packager.PackagerVisual;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.more_recipes.even_more_recipes.indlog.freight.FreightKit;

/** Client registration for Industrial Logistics, called from CreateEvenMoreRecipesClient. */
public final class IndLogClient {

    /** Client mod construction, before models load: Create draws packages by item id, so add the freight boxes. */
    public static void init() {
        PartialModel rigging = AllPartialModels.PACKAGE_RIGGING.get(Create.asResource("cardboard_package_12x12"));
        List<String> boxes = new java.util.ArrayList<>(List.of("freight_container", "pallet"));
        boxes.addAll(FreightKit.boxes());
        for (String name : boxes) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name);
            AllPartialModels.PACKAGES.put(id,
                PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "item/" + name)));
            AllPartialModels.PACKAGE_RIGGING.put(id, rigging != null ? rigging : PartialModel.of(CargoCrateItem.STYLE.getRiggingModel()));
        }
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        FreightKit.packagers().forEach(m -> event.registerBlockEntityRenderer(m.type().get(), PackagerRenderer::new));
        // Also draw the product filter and value boxes (a SmartBlockEntityRenderer).
        event.registerBlockEntityRenderer(IndLog.LINE_FEEDER_BE.get(), PackagerRenderer::new);
        event.registerBlockEntityRenderer(IndLog.FLUID_PRODUCTION_PORT_BE.get(), PackagerRenderer::new);
        // Freight: the packagers draw their tray, the frogport its frog and nameplate, the postbox its flag.
        event.registerBlockEntityRenderer(IndLog.CONTAINER_PACKAGER_BE.get(), PackagerRenderer::new);
        event.registerBlockEntityRenderer(IndLog.PALLET_WRAPPER_BE.get(), PackagerRenderer::new);
        event.registerBlockEntityRenderer(IndLog.FREIGHT_FROGPORT_BE.get(), FrogportRenderer::new);
        event.registerBlockEntityRenderer(IndLog.FREIGHT_POSTBOX_BE.get(), PostboxRenderer::new);
        // Pumping Station: the vertical shaft through its body; Fluid Router / racks need no renderer.
        event.registerBlockEntityRenderer(IndBulk.PUMPING_STATION.type().get(), ShaftRenderer<PumpingStationBlockEntity>::new);
        // Freight Lift: the vertical shaft through the cabin; Picking Display: the slip lines.
        event.registerBlockEntityRenderer(IndFloor.FREIGHT_LIFT.type().get(), ShaftRenderer<FreightLiftBlockEntity>::new);
        event.registerBlockEntityRenderer(IndFloor.PICKING_DISPLAY.type().get(), PickingDisplayRenderer::new);
        // Compressed / Supercompressed twins draw like the plain machines.
        for (var type : List.of(IndTwins.COMPRESSED_LINE_FEEDER_BE.get(), IndTwins.SUPERCOMPRESSED_LINE_FEEDER_BE.get()))
            event.registerBlockEntityRenderer(type, PackagerRenderer::new);
        for (var type : List.of(IndTwins.COMPRESSED_CONTAINER_PACKAGER_BE.get(), IndTwins.SUPERCOMPRESSED_CONTAINER_PACKAGER_BE.get()))
            event.registerBlockEntityRenderer(type, PackagerRenderer::new);
        for (var pump : List.of(IndTwins.COMPRESSED_PUMPING_STATION, IndTwins.SUPERCOMPRESSED_PUMPING_STATION))
            event.registerBlockEntityRenderer(pump.type().get(), ShaftRenderer<PumpingStationBlockEntity>::new);
        // The Shift Timer's value boxes.
        event.registerBlockEntityRenderer(IndLog.SHIFT_TIMER_BE.get(), SmartBlockEntityRenderer::new);
    }

    public static void registerVisuals() {
        for (var packager : FreightKit.packagers())
            SimpleBlockEntityVisualizer.builder(packager.type().get()).factory(PackagerVisual::new).skipVanillaRender(be -> false).apply();
        SimpleBlockEntityVisualizer.builder(IndLog.LINE_FEEDER_BE.get())
            .factory(PackagerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        SimpleBlockEntityVisualizer.builder(IndLog.FLUID_PRODUCTION_PORT_BE.get())
            .factory(PackagerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        SimpleBlockEntityVisualizer.builder(IndLog.CONTAINER_PACKAGER_BE.get())
            .factory(PackagerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        SimpleBlockEntityVisualizer.builder(IndLog.PALLET_WRAPPER_BE.get())
            .factory(PackagerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        SimpleBlockEntityVisualizer.builder(IndBulk.PUMPING_STATION.type().get())
            .factory(ShaftVisual<PumpingStationBlockEntity>::new)
            .skipVanillaRender(be -> true)
            .apply();
        for (var type : List.of(IndTwins.COMPRESSED_LINE_FEEDER_BE.get(), IndTwins.SUPERCOMPRESSED_LINE_FEEDER_BE.get()))
            SimpleBlockEntityVisualizer.builder(type).factory(PackagerVisual::new).skipVanillaRender(be -> false).apply();
        for (var type : List.of(IndTwins.COMPRESSED_CONTAINER_PACKAGER_BE.get(), IndTwins.SUPERCOMPRESSED_CONTAINER_PACKAGER_BE.get()))
            SimpleBlockEntityVisualizer.builder(type).factory(PackagerVisual::new).skipVanillaRender(be -> false).apply();
        for (var pump : List.of(IndTwins.COMPRESSED_PUMPING_STATION, IndTwins.SUPERCOMPRESSED_PUMPING_STATION))
            SimpleBlockEntityVisualizer.builder(pump.type().get()).factory(ShaftVisual<PumpingStationBlockEntity>::new)
                .skipVanillaRender(be -> true).apply();
        SimpleBlockEntityVisualizer.builder(IndFloor.FREIGHT_LIFT.type().get())
            .factory(ShaftVisual<FreightLiftBlockEntity>::new)
            .skipVanillaRender(be -> true)
            .apply();
        // Like Create, keep the vanilla renderer on: it draws the address nameplate.
        SimpleBlockEntityVisualizer.builder(IndLog.FREIGHT_FROGPORT_BE.get())
            .factory(FrogportVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }

    private IndLogClient() {}
}
