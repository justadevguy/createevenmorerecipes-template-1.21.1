package com.more_recipes.even_more_recipes.revolution.bronze;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Holder for Stage R1 Bronze-tier machines.
 */
public final class BronzeMachines {

    public static final Machine<ConeCrusherBlock, ConeCrusherBlockEntity> CONE_CRUSHER =
        WorkshopMachines.register("cone_crusher", ConeCrusherBlock::new, ConeCrusherBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<VibratoryClassifierBlock, VibratoryClassifierBlockEntity> VIBRATORY_CLASSIFIER =
        WorkshopMachines.register("vibratory_classifier", VibratoryClassifierBlock::new, VibratoryClassifierBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<IndexingTableBlock, IndexingTableBlockEntity> INDEXING_TABLE =
        WorkshopMachines.register("indexing_table", IndexingTableBlock::new, IndexingTableBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<RollingMillBlock, RollingMillBlockEntity> ROLLING_MILL =
        WorkshopMachines.register("rolling_mill", RollingMillBlock::new, RollingMillBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<EconomizerBlock, EconomizerBlockEntity> ECONOMIZER =
        WorkshopMachines.register("economizer", EconomizerBlock::new, EconomizerBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<SteamCondenserBlock, SteamCondenserBlockEntity> STEAM_CONDENSER =
        WorkshopMachines.register("steam_condenser", SteamCondenserBlock::new, SteamCondenserBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<BatchCounterBlock, BatchCounterBlockEntity> BATCH_COUNTER =
        WorkshopMachines.register("batch_counter", BatchCounterBlock::new, BatchCounterBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    private BronzeMachines() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(CONE_CRUSHER.block(), ConeCrusherBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(VIBRATORY_CLASSIFIER.block(), VibratoryClassifierBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(INDEXING_TABLE.block(), IndexingTableBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(ROLLING_MILL.block(), RollingMillBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONE_CRUSHER.type().get(), ConeCrusherBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VIBRATORY_CLASSIFIER.type().get(), VibratoryClassifierBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INDEXING_TABLE.type().get(), IndexingTableBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ROLLING_MILL.type().get(), RollingMillBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ROLLING_MILL.type().get(), RollingMillBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ECONOMIZER.type().get(), EconomizerBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEAM_CONDENSER.type().get(), SteamCondenserBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BATCH_COUNTER.type().get(), BatchCounterBlockEntity::getItemHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            CONE_CRUSHER.stack(),
            VIBRATORY_CLASSIFIER.stack(),
            INDEXING_TABLE.stack(),
            ROLLING_MILL.stack(),
            ECONOMIZER.stack(),
            STEAM_CONDENSER.stack(),
            BATCH_COUNTER.stack()
        );
    }
}
