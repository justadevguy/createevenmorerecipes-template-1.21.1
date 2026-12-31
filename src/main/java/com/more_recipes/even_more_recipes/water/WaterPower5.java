package com.more_recipes.even_more_recipes.water;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.fluids3.earth.Earth;
import com.more_recipes.even_more_recipes.fluids3.power.Power;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlock;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.device.KineticDeviceBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion V chat 3: the Salinity Power Unit (and Compressed) and the Chain Pump. */
public final class WaterPower5 {
    public static final Machine<TankGeneratorBlock, SalinityUnitBlockEntity> SALINITY_UNIT = unit("salinity_power_unit", false);
    public static final Machine<TankGeneratorBlock, SalinityUnitBlockEntity> COMPRESSED_SALINITY_UNIT = unit("compressed_salinity_power_unit", true);

    public static final BlockKit<KineticDeviceBlock<ChainPumpBlockEntity>, ChainPumpBlockEntity> CHAIN_PUMP = chainPump();

    private static Machine<TankGeneratorBlock, SalinityUnitBlockEntity> unit(String id, boolean compressed) {
        @SuppressWarnings("unchecked")
        Machine<TankGeneratorBlock, SalinityUnitBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(id,
            p -> new TankGeneratorBlock(p, ParticleTypes.BUBBLE_POP, () -> self[0].type().get(), compressed),
            SalinityUnitBlockEntity::new, Power.props(MapColor.WATER));
        return self[0];
    }

    private static BlockKit<KineticDeviceBlock<ChainPumpBlockEntity>, ChainPumpBlockEntity> chainPump() {
        List<Supplier<BlockEntityType<ChainPumpBlockEntity>>> self = new ArrayList<>();
        BlockKit<KineticDeviceBlock<ChainPumpBlockEntity>, ChainPumpBlockEntity> kit = BlockKit
            .block("chain_pump", p -> new KineticDeviceBlock<>(p, ChainPumpBlockEntity.class, () -> self.get(0).get()),
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion())
            .<ChainPumpBlockEntity>entity(ChainPumpBlockEntity::new)
            .stress(8)
            .twins()
            .device()
            .tab();
        self.add(kit::type);
        return kit;
    }

    public static void init() {}

    public static void commonSetup() {
        for (Machine<TankGeneratorBlock, SalinityUnitBlockEntity> unit : List.of(SALINITY_UNIT, COMPRESSED_SALINITY_UNIT)) {
            double capacity = SalinityUnitBlockEntity.CAPACITY * (unit == SALINITY_UNIT ? 1 : Tiered.FACTOR);
            BlockStressValues.CAPACITIES.register(unit.block().get(), () -> capacity);
            BlockStressValues.RPM.register(unit.block().get(), new BlockStressValues.GeneratedRpm(SalinityUnitBlockEntity.RPM, true));
            DisplaySource.BY_BLOCK.add(unit.block().get(), Earth.MACHINE_DISPLAY.get());
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SALINITY_UNIT.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_SALINITY_UNIT.type().get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SALINITY_UNIT.stack(), COMPRESSED_SALINITY_UNIT.stack());
    }

    private WaterPower5() {}
}
