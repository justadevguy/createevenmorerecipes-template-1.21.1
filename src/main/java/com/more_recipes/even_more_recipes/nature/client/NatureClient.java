package com.more_recipes.even_more_recipes.nature.client;

import com.more_recipes.even_more_recipes.nature.bed.GrowingBeds;
import com.more_recipes.even_more_recipes.nature.farm.CropMachines;
import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3b;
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
        for (var machine : com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines.all())
            SPINS.put(machine.block().getId().getPath(), SpinningPartRenderer.partial(machine.block().getId().getPath() + "/spin"));
        SPINS.put("sawmill", SpinningPartRenderer.partial("sawmill/spin"));
        SPINS.put("compressed_sawmill", SpinningPartRenderer.partial("compressed_sawmill/spin"));
        SPINS.put("supercompressed_sawmill", SpinningPartRenderer.partial("supercompressed_sawmill/spin"));
        for (var machine : SupercompressedMachines3b.spinning())
            SPINS.put(machine.block().getId().getPath(), SpinningPartRenderer.partial(machine.block().getId().getPath() + "/spin"));
        for (var bed : GrowingBeds.all())
            SPINS.put(bed.block().getId().getPath(), SpinningPartRenderer.partial(bed.block().getId().getPath() + "/spin"));
    }

    private NatureClient() {}

    /** From the client mod constructor: partial models must exist before models load (the static fields above). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(NatureClient::registerRenderers);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NatureClient::onTooltip);
        modEventBus.addListener(NatureClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (CropMachines.Pair<?> pair : pairs()) {
            SpinningPartRenderer.register(event, (net.minecraft.world.level.block.entity.BlockEntityType<com.simibubi.create.content.kinetics.base.KineticBlockEntity>) pair.base().type().get(),
                SPINS.get(pair.base().block().getId().getPath()));
            SpinningPartRenderer.register(event, (net.minecraft.world.level.block.entity.BlockEntityType<com.simibubi.create.content.kinetics.base.KineticBlockEntity>) pair.compressed().type().get(),
                SPINS.get(pair.compressed().block().getId().getPath()));
        }
        for (var machine : com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines.all())
            SpinningPartRenderer.register(event, machine.type().get(), SPINS.get(machine.block().getId().getPath()));
        SpinningPartRenderer.register(event, com.more_recipes.even_more_recipes.nature.timber.Sawmills.SAWMILL.type().get(), SPINS.get("sawmill"));
        SpinningPartRenderer.register(event, com.more_recipes.even_more_recipes.nature.timber.Sawmills.COMPRESSED_SAWMILL.type().get(), SPINS.get("compressed_sawmill"));
        SpinningPartRenderer.register(event, com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.SAWMILL.type().get(), SPINS.get("supercompressed_sawmill"));
        for (var machine : SupercompressedMachines3b.spinning())
            SpinningPartRenderer.register(event, (net.minecraft.world.level.block.entity.BlockEntityType<com.simibubi.create.content.kinetics.base.KineticBlockEntity>) machine.type().get(),
                SPINS.get(machine.block().getId().getPath()));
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
            for (var machine : com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines.all())
                SpinningPartRenderer.visual(machine.type().get(), SPINS.get(machine.block().getId().getPath()));
            SpinningPartRenderer.visual(com.more_recipes.even_more_recipes.nature.timber.Sawmills.SAWMILL.type().get(), SPINS.get("sawmill"));
            SpinningPartRenderer.visual(com.more_recipes.even_more_recipes.nature.timber.Sawmills.COMPRESSED_SAWMILL.type().get(), SPINS.get("compressed_sawmill"));
            SpinningPartRenderer.visual(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.SAWMILL.type().get(), SPINS.get("supercompressed_sawmill"));
            for (var machine : SupercompressedMachines3b.spinning())
                SpinningPartRenderer.visual((net.minecraft.world.level.block.entity.BlockEntityType<com.simibubi.create.content.kinetics.base.KineticBlockEntity>) machine.type().get(),
                    SPINS.get(machine.block().getId().getPath()));
            for (var bed : GrowingBeds.all())
                SpinningPartRenderer.visual(bed.type().get(), SPINS.get(bed.block().getId().getPath()));
        });
    }

    /** Seeds with vigor show it. */
    private static void onTooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        int vigor = com.more_recipes.even_more_recipes.nature.genetics.Genetics.vigorOf(event.getItemStack());
        if (vigor > 0)
            event.getToolTip().add(net.minecraft.network.chat.Component.translatable("createevenmorerecipes.nature.genetics.vigor", vigor)
                .withStyle(net.minecraft.ChatFormatting.GREEN));
    }

    private static java.util.List<CropMachines.Pair<?>> pairs() {
        return java.util.List.of(CropMachines.HARVESTER, CropMachines.PLANTER, CropMachines.TREE_PLANTER, CropMachines.CANE_CUTTER,
            CropMachines.SPREADER, CropMachines.BREEDER, CropMachines.MILKER, CropMachines.SHEARER, CropMachines.EGG_COLLECTOR,
            CropMachines.APIARY, CropMachines.PUMP);
    }
}
