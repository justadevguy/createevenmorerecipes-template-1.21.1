package com.more_recipes.even_more_recipes.revolution.power;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Holder for Stage R4 Steel power, heat recovery, exhaust scrubbing, and factory control blocks.
 */
public final class SteelPower {

    public static final Machine<CompoundTurbineBlock, CompoundTurbineBlockEntity> COMPOUND_TURBINE =
        WorkshopMachines.register("compound_turbine", CompoundTurbineBlock::new, CompoundTurbineBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    public static final DeferredBlock<TurbineStageBlock> TURBINE_STAGE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("turbine_stage", TurbineStageBlock::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));
    public static final DeferredItem<BlockItem> TURBINE_STAGE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem("turbine_stage", TURBINE_STAGE);

    public static final Machine<HrsgBoilerBlock, HrsgBoilerBlockEntity> HRSG_BOILER =
        WorkshopMachines.register("hrsg_boiler", HrsgBoilerBlock::new, HrsgBoilerBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    public static final Machine<InductionFurnaceBlock, InductionFurnaceBlockEntity> INDUCTION_FURNACE =
        WorkshopMachines.register("induction_furnace", InductionFurnaceBlock::new, InductionFurnaceBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    public static final Machine<BaghouseBlock, BaghouseBlockEntity> BAGHOUSE =
        WorkshopMachines.register("baghouse", BaghouseBlock::new, BaghouseBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    public static final Machine<IndustrialPlcBlock, IndustrialPlcBlockEntity> INDUSTRIAL_PLC =
        WorkshopMachines.register("industrial_plc", IndustrialPlcBlock::new, IndustrialPlcBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    public static final Machine<OpticalScannerBlock, OpticalScannerBlockEntity> OPTICAL_SCANNER =
        WorkshopMachines.register("optical_scanner", OpticalScannerBlock::new, OpticalScannerBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    private SteelPower() {}

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.CAPACITIES.register(COMPOUND_TURBINE.block().get(), () -> CompoundTurbineBlockEntity.BASE_CAPACITY * 5.0);
        BlockStressValues.RPM.register(COMPOUND_TURBINE.block().get(), new BlockStressValues.GeneratedRpm(64, false));
        BoilerHeater.REGISTRY.register(HRSG_BOILER.block().get(), BoilerHeater.BLAZE_BURNER);
        WorkshopMachines.stress(INDUCTION_FURNACE.block(), InductionFurnaceBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPOUND_TURBINE.type().get(), CompoundTurbineBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HRSG_BOILER.type().get(), HrsgBoilerBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INDUCTION_FURNACE.type().get(), InductionFurnaceBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BAGHOUSE.type().get(), BaghouseBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, OPTICAL_SCANNER.type().get(), OpticalScannerBlockEntity::getItemHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            COMPOUND_TURBINE.stack(),
            TURBINE_STAGE_ITEM.toStack(),
            HRSG_BOILER.stack(),
            INDUCTION_FURNACE.stack(),
            BAGHOUSE.stack(),
            INDUSTRIAL_PLC.stack(),
            OPTICAL_SCANNER.stack()
        );
    }
}
