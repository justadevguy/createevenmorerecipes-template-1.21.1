package com.more_recipes.even_more_recipes.revolution.cast_iron;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Holder for Stage R2 Cast Iron-tier machines.
 */
public final class CastIronMachines {

    public static final Machine<RotaryKilnBlock, RotaryKilnBlockEntity> ROTARY_KILN =
        WorkshopMachines.register("rotary_kiln", RotaryKilnBlock::new, RotaryKilnBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final DeferredBlock<RotaryKilnDrumBlock> ROTARY_KILN_DRUM =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("rotary_kiln_drum", RotaryKilnDrumBlock::new,
            WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> ROTARY_KILN_DRUM_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem("rotary_kiln_drum", ROTARY_KILN_DRUM);

    public static final Machine<BallMillBlock, BallMillBlockEntity> BALL_MILL =
        WorkshopMachines.register("ball_mill", BallMillBlock::new, BallMillBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final Machine<FilterPressBlock, FilterPressBlockEntity> FILTER_PRESS =
        WorkshopMachines.register("filter_press", FilterPressBlock::new, FilterPressBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final Machine<HydraulicHammerBlock, HydraulicHammerBlockEntity> HYDRAULIC_HAMMER =
        WorkshopMachines.register("hydraulic_hammer", HydraulicHammerBlock::new, HydraulicHammerBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final Machine<PartsTumblerBlock, PartsTumblerBlockEntity> PARTS_TUMBLER =
        WorkshopMachines.register("parts_tumbler", PartsTumblerBlock::new, PartsTumblerBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final Machine<ProducerGasifierBlock, ProducerGasifierBlockEntity> PRODUCER_GASIFIER =
        WorkshopMachines.register("producer_gasifier", ProducerGasifierBlock::new, ProducerGasifierBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final Machine<CamSequencerBlock, CamSequencerBlockEntity> CAM_SEQUENCER =
        WorkshopMachines.register("cam_sequencer", CamSequencerBlock::new, CamSequencerBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    private CastIronMachines() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(ROTARY_KILN.block(), RotaryKilnBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(BALL_MILL.block(), BallMillBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(FILTER_PRESS.block(), FilterPressBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(HYDRAULIC_HAMMER.block(), HydraulicHammerBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(PARTS_TUMBLER.block(), PartsTumblerBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(CAM_SEQUENCER.block(), CamSequencerBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ROTARY_KILN.type().get(), RotaryKilnBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BALL_MILL.type().get(), BallMillBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FILTER_PRESS.type().get(), FilterPressBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FILTER_PRESS.type().get(), FilterPressBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HYDRAULIC_HAMMER.type().get(), HydraulicHammerBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HYDRAULIC_HAMMER.type().get(), HydraulicHammerBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PARTS_TUMBLER.type().get(), PartsTumblerBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PRODUCER_GASIFIER.type().get(), ProducerGasifierBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PRODUCER_GASIFIER.type().get(), ProducerGasifierBlockEntity::getFluidHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            ROTARY_KILN.stack(),
            ROTARY_KILN_DRUM_ITEM.toStack(),
            BALL_MILL.stack(),
            FILTER_PRESS.stack(),
            HYDRAULIC_HAMMER.stack(),
            PARTS_TUMBLER.stack(),
            PRODUCER_GASIFIER.stack(),
            CAM_SEQUENCER.stack()
        );
    }
}
