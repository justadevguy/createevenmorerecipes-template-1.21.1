package com.more_recipes.even_more_recipes.deepfreeze;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.fluids3.earth.Earth;
import com.more_recipes.even_more_recipes.fluids3.power.Power;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Deep Freeze chat 5: the Boil-Off Turbine and its Compressed twin (a {@link TankGeneratorBlock} like the Binary-Cycle Turbine, so
 * the block, the tanks, the goggles, the shaft renderer and the Compressed rules are the fluids3 ones). Called from {@link DeepFreeze}.
 */
public final class BoilOff {

    public static final Machine<TankGeneratorBlock, BoilOffTurbineBlockEntity> TURBINE = turbine("boil_off_turbine", false);
    public static final Machine<TankGeneratorBlock, BoilOffTurbineBlockEntity> COMPRESSED_TURBINE = turbine("compressed_boil_off_turbine", true);

    private static Machine<TankGeneratorBlock, BoilOffTurbineBlockEntity> turbine(String id, boolean compressed) {
        @SuppressWarnings("unchecked")
        Machine<TankGeneratorBlock, BoilOffTurbineBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(id,
            p -> new TankGeneratorBlock(p, ParticleTypes.SNOWFLAKE, () -> self[0].type().get(), compressed),
            BoilOffTurbineBlockEntity::new, Power.props(MapColor.ICE));
        return self[0];
    }

    private BoilOff() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        generator(TURBINE, BoilOffTurbineBlockEntity.CAPACITY);
        generator(COMPRESSED_TURBINE, BoilOffTurbineBlockEntity.CAPACITY * Tiered.FACTOR);
        for (Machine<?, ?> machine : List.of(TURBINE, COMPRESSED_TURBINE))
            DisplaySource.BY_BLOCK.add(machine.block().get(), Earth.MACHINE_DISPLAY.get());
    }

    private static void generator(Machine<TankGeneratorBlock, ?> machine, double capacity) {
        BlockStressValues.CAPACITIES.register(machine.block().get(), () -> capacity);
        BlockStressValues.RPM.register(machine.block().get(), new BlockStressValues.GeneratedRpm(BoilOffTurbineBlockEntity.RPM, true));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TURBINE.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_TURBINE.type().get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(TURBINE.stack(), COMPRESSED_TURBINE.stack());
    }
}
