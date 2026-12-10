package com.more_recipes.even_more_recipes.nature.client;

import com.more_recipes.even_more_recipes.nature.bed.GrowingBeds;
import com.more_recipes.even_more_recipes.nature.farm.CropMachines;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Nature update: each stage adds its lines here (partial models, renderers, Flywheel visuals). */
public final class NatureClient {

    // Stage 2: each area machine spins one partial (blades, dibbler, flinger, impeller) named <id>/spin
    private static final java.util.Map<String, PartialModel> SPINS = new java.util.LinkedHashMap<>();

    static {
        for (String id : CropMachines.ids())
            SPINS.put(id, SpinningPartRenderer.partial(id + "/spin"));
        SPINS.put("sawmill", SpinningPartRenderer.partial("sawmill/spin"));
        SPINS.put("compressed_sawmill", SpinningPartRenderer.partial("compressed_sawmill/spin"));
        for (var bed : GrowingBeds.all())
            SPINS.put(bed.block().getId().getPath(), SpinningPartRenderer.partial(bed.block().getId().getPath() + "/spin"));
    }

    private NatureClient() {}

    /** From the client mod constructor: partial models must exist before models load (the static fields above). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(NatureClient::registerRenderers);
        modEventBus.addListener(NatureClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (CropMachines.Pair<?> pair : pairs()) {
            SpinningPartRenderer.register(event, (net.minecraft.world.level.block.entity.BlockEntityType<com.simibubi.create.content.kinetics.base.KineticBlockEntity>) pair.base().type().get(),
                SPINS.get(pair.base().block().getId().getPath()));
            SpinningPartRenderer.register(event, (net.minecraft.world.level.block.entity.BlockEntityType<com.simibubi.create.content.kinetics.base.KineticBlockEntity>) pair.compressed().type().get(),
                SPINS.get(pair.compressed().block().getId().getPath()));
        }
        SpinningPartRenderer.register(event, com.more_recipes.even_more_recipes.nature.timber.Sawmills.SAWMILL.type().get(), SPINS.get("sawmill"));
        SpinningPartRenderer.register(event, com.more_recipes.even_more_recipes.nature.timber.Sawmills.COMPRESSED_SAWMILL.type().get(), SPINS.get("compressed_sawmill"));
        for (var bed : GrowingBeds.all())
            SpinningPartRenderer.register(event, bed.type().get(), SPINS.get(bed.block().getId().getPath()));
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (CropMachines.Pair<?> pair : pairs()) {
                SpinningPartRenderer.visual((net.minecraft.world.level.block.entity.BlockEntityType<com.simibubi.create.content.kinetics.base.KineticBlockEntity>) pair.base().type().get(),
                    SPINS.get(pair.base().block().getId().getPath()));
                SpinningPartRenderer.visual((net.minecraft.world.level.block.entity.BlockEntityType<com.simibubi.create.content.kinetics.base.KineticBlockEntity>) pair.compressed().type().get(),
                    SPINS.get(pair.compressed().block().getId().getPath()));
            }
            SpinningPartRenderer.visual(com.more_recipes.even_more_recipes.nature.timber.Sawmills.SAWMILL.type().get(), SPINS.get("sawmill"));
            SpinningPartRenderer.visual(com.more_recipes.even_more_recipes.nature.timber.Sawmills.COMPRESSED_SAWMILL.type().get(), SPINS.get("compressed_sawmill"));
            for (var bed : GrowingBeds.all())
                SpinningPartRenderer.visual(bed.type().get(), SPINS.get(bed.block().getId().getPath()));
        });
    }

    private static java.util.List<CropMachines.Pair<?>> pairs() {
        return java.util.List.of(CropMachines.HARVESTER, CropMachines.PLANTER, CropMachines.TREE_PLANTER, CropMachines.CANE_CUTTER,
            CropMachines.SPREADER, CropMachines.BREEDER, CropMachines.MILKER, CropMachines.SHEARER, CropMachines.EGG_COLLECTOR,
            CropMachines.APIARY, CropMachines.PUMP);
    }
}
