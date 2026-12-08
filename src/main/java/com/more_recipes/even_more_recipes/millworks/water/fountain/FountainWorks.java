package com.more_recipes.even_more_recipes.millworks.water.fountain;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** M5b Fountains (Bronze): Water Propeller, Potion Fountain, Diving Bell. See {@code guide/systems/millworks.md}. */
public final class FountainWorks {

    public static final Machine<WaterPropellerBlock, WaterPropellerBlockEntity> WATER_PROPELLER =
        WorkshopMachines.register("water_propeller", WaterPropellerBlock::new, WaterPropellerBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<PotionFountainBlock, PotionFountainBlockEntity> POTION_FOUNTAIN =
        WorkshopMachines.register("potion_fountain", PotionFountainBlock::new, PotionFountainBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<DivingBellBlock, DivingBellBlockEntity> DIVING_BELL =
        WorkshopMachines.register("diving_bell", DivingBellBlock::new, DivingBellBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    private FountainWorks() {}

    /** Called from {@code Millworks.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: the Propeller's 4 SU per RPM. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(WATER_PROPELLER.block().get(), () -> WaterPropellerBlockEntity.STRESS_IMPACT);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, POTION_FOUNTAIN.type().get(),
            (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DIVING_BELL.type().get(), (be, side) -> be.items());
    }

    public static List<ItemStack> tabItems() {
        return List.of(WATER_PROPELLER.stack(), POTION_FOUNTAIN.stack(), DIVING_BELL.stack());
    }
}
