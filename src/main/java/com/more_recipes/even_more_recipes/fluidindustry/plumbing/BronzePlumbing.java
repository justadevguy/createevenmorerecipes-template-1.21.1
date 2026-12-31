package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid and Industry chat 1, Bronze plumbing: the River Intake and Strainer (and Compressed twins), Flow Regulator, Hand
 * Transfer Pump, Safety Shower and Drip Feeder, the fluid Silt Water and the {@code straining} recipe type. See
 * {@code guide/systems/fluid-industry.md}.
 */
public final class BronzePlumbing {

    public static final ExpansionFluid SILT_WATER = ExpansionFluids.def("silt_water:WATERY:8C7A58");

    /** Create's standard processing JSON, in {@code recipe/straining/}. */
    public static final WorkshopRecipeType STRAINING = WorkshopRecipeType.create("straining", StrainingRecipe::new);

    public static final Machine<RiverIntakeBlock, RiverIntakeBlockEntity> RIVER_INTAKE = intake("river_intake", false);
    public static final Machine<RiverIntakeBlock, RiverIntakeBlockEntity> COMPRESSED_RIVER_INTAKE =
        intake("compressed_river_intake", true);

    public static final Machine<StrainerBlock, StrainerBlockEntity> STRAINER = strainer("strainer", false);
    public static final Machine<StrainerBlock, StrainerBlockEntity> COMPRESSED_STRAINER =
        strainer("compressed_strainer", true);

    public static final Machine<FlowRegulatorBlock, FlowRegulatorBlockEntity> FLOW_REGULATOR = WorkshopMachines.register(
        "flow_regulator", FlowRegulatorBlock::new, FlowRegulatorBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final DeferredBlock<HandTransferPumpBlock> HAND_TRANSFER_PUMP = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "hand_transfer_pump", HandTransferPumpBlock::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> HAND_TRANSFER_PUMP_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HAND_TRANSFER_PUMP);

    public static final Machine<SafetyShowerBlock, SafetyShowerBlockEntity> SAFETY_SHOWER = WorkshopMachines.register(
        "safety_shower", SafetyShowerBlock::new, SafetyShowerBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<DripFeederBlock, DripFeederBlockEntity> DRIP_FEEDER = WorkshopMachines.register(
        "drip_feeder", DripFeederBlock::new, DripFeederBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    private BronzePlumbing() {}

    private static Machine<RiverIntakeBlock, RiverIntakeBlockEntity> intake(String id, boolean compressed) {
        return WorkshopMachines.register(id, p -> new RiverIntakeBlock(p, compressed),
            (type, pos, state) -> new RiverIntakeBlockEntity(type, pos, state, compressed),
            WorkshopMachines.properties(compressed ? MapColor.METAL : MapColor.COLOR_ORANGE));
    }

    private static Machine<StrainerBlock, StrainerBlockEntity> strainer(String id, boolean compressed) {
        return WorkshopMachines.register(id, p -> new StrainerBlock(p, compressed),
            (type, pos, state) -> new StrainerBlockEntity(type, pos, state, compressed),
            WorkshopMachines.properties(compressed ? MapColor.METAL : MapColor.COLOR_ORANGE));
    }

    /** Loading the class adds the fluid, blocks, items and block entity types to our registers. */
    public static void init() {}

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(STRAINER.block(), StrainerBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_STRAINER.block(), StrainerBlockEntity.STRESS_IMPACT, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var intake : List.of(RIVER_INTAKE, COMPRESSED_RIVER_INTAKE))
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, intake.type().get(),
                (be, side) -> OneTankFluidHandler.drainOnly(be.tank));
        for (var strainer : List.of(STRAINER, COMPRESSED_STRAINER)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, strainer.type().get(),
                (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, strainer.type().get(),
                (be, side) -> be.itemHandler());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLOW_REGULATOR.type().get(),
            (be, side) -> be.fluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SAFETY_SHOWER.type().get(),
            (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, DRIP_FEEDER.type().get(),
            (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(RIVER_INTAKE.stack(), COMPRESSED_RIVER_INTAKE.stack(), STRAINER.stack(), COMPRESSED_STRAINER.stack(),
            FLOW_REGULATOR.stack(), new ItemStack(HAND_TRANSFER_PUMP_ITEM.get()), SAFETY_SHOWER.stack(), DRIP_FEEDER.stack());
    }
}
