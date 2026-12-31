package com.more_recipes.even_more_recipes.fluids.recovery;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Oil Expansion chat 3, well stream and recovery: Live Crude from drilled wells, the Three-Phase Separator, the Produced
 * Water Treater, the Injection Well and the Gas Lift Valve. See {@code guide/systems/oil-expansion.md}.
 */
public final class RecoveryWorks {

    public static final String KEY = "createevenmorerecipes.fluids.";

    public static final ExpansionFluid LIVE_CRUDE = ExpansionFluids.def("live_crude:OILY:2A1E14:F,V2");
    public static final ExpansionFluid SOUR_LIVE_CRUDE = ExpansionFluids.def("sour_live_crude:OILY:34301A:F,V2,C1");
    public static final ExpansionFluid PRODUCED_WATER = ExpansionFluids.def("produced_water:WATERY:8A8470:C1");
    public static final ExpansionFluid INJECTION_WATER = ExpansionFluids.def("injection_water:WATERY:9AC4D8");

    private static BlockBehaviour.Properties castIron() {
        return WorkshopMachines.properties(MapColor.COLOR_GRAY).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    public static final Machine<ChemKineticBlock<ThreePhaseSeparatorBlockEntity>, ThreePhaseSeparatorBlockEntity> SEPARATOR =
        separator("three_phase_separator", false);
    public static final Machine<ChemKineticBlock<ThreePhaseSeparatorBlockEntity>, ThreePhaseSeparatorBlockEntity> COMPRESSED_SEPARATOR =
        separator("compressed_three_phase_separator", true);
    public static final Machine<ChemKineticBlock<ProducedWaterTreaterBlockEntity>, ProducedWaterTreaterBlockEntity> TREATER =
        treater("produced_water_treater", false);
    public static final Machine<ChemKineticBlock<ProducedWaterTreaterBlockEntity>, ProducedWaterTreaterBlockEntity> COMPRESSED_TREATER =
        treater("compressed_produced_water_treater", true);
    public static final Machine<InjectionWellBlock, InjectionWellBlockEntity> INJECTION_WELL = WorkshopMachines.register(
        "injection_well", InjectionWellBlock::new, InjectionWellBlockEntity::new, castIron());
    public static final Machine<GasLiftValveBlock, GasLiftValveBlockEntity> GAS_LIFT_VALVE = WorkshopMachines.register(
        "gas_lift_valve", GasLiftValveBlock::new, GasLiftValveBlockEntity::new, castIron());

    private static Machine<ChemKineticBlock<ThreePhaseSeparatorBlockEntity>, ThreePhaseSeparatorBlockEntity> separator(
        String id, boolean compressed) {
        return WorkshopMachines.register(id,
            p -> new ChemKineticBlock<>(p, ThreePhaseSeparatorBlockEntity.class, () -> compressed
                ? RecoveryWorks.COMPRESSED_SEPARATOR.type().get() : RecoveryWorks.SEPARATOR.type().get()),
            (t, pos, s) -> new ThreePhaseSeparatorBlockEntity(t, pos, s, compressed), castIron());
    }

    private static Machine<ChemKineticBlock<ProducedWaterTreaterBlockEntity>, ProducedWaterTreaterBlockEntity> treater(
        String id, boolean compressed) {
        return WorkshopMachines.register(id,
            p -> new ChemKineticBlock<>(p, ProducedWaterTreaterBlockEntity.class, () -> compressed
                ? RecoveryWorks.COMPRESSED_TREATER.type().get() : RecoveryWorks.TREATER.type().get()),
            (t, pos, s) -> new ProducedWaterTreaterBlockEntity(t, pos, s, compressed), castIron());
    }

    private RecoveryWorks() {}

    /** Loading the class adds the blocks, items, fluids and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        OilRecovery.ATTACHMENTS.register(modEventBus);
    }

    public static void commonSetup() {
        WorkshopMachines.stress(SEPARATOR.block(), ThreePhaseSeparatorBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_SEPARATOR.block(), ThreePhaseSeparatorBlockEntity.STRESS, true);
        WorkshopMachines.stress(TREATER.block(), ProducedWaterTreaterBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_TREATER.block(), ProducedWaterTreaterBlockEntity.STRESS, true);
        WorkshopMachines.stress(INJECTION_WELL.block(), InjectionWellBlockEntity.STRESS, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var separator : List.of(SEPARATOR, COMPRESSED_SEPARATOR)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, separator.type().get(), (be, side) -> be.core().fluidHandler);
        }
        for (var treater : List.of(TREATER, COMPRESSED_TREATER)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, treater.type().get(), (be, side) -> be.core().fluidHandler);
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, INJECTION_WELL.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, GAS_LIFT_VALVE.type().get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SEPARATOR.stack(), COMPRESSED_SEPARATOR.stack(), TREATER.stack(), COMPRESSED_TREATER.stack(),
            INJECTION_WELL.stack(), GAS_LIFT_VALVE.stack());
    }
}
