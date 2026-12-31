package com.more_recipes.even_more_recipes.pyro.weapons;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbineBlockEntity;
import com.more_recipes.even_more_recipes.pyro.PyroGoggles;
import com.more_recipes.even_more_recipes.traps.blocks.FluidSprayerTrapBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

/** A Fluid Sprayer tank that only takes fuel: fuel gases and the burning liquids (diesel, kerosene, petrol, naphtha, napalm, oil, lava). */
public class FlameJetBlockEntity extends FluidSprayerTrapBlockEntity implements IHaveGoggleInformation {

    private static final List<String> LIQUIDS = List.of("diesel", "kerosene", "gasoline", "petrol", "naphtha", "napalm", "greek_fire",
        "oil", "lava", "ethanol", "methanol");

    public FlameJetBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank.setValidator(FlameJetBlockEntity::burns);
    }

    public static boolean burns(FluidStack stack) {
        if (GasTurbineBlockEntity.isFuelGas(stack))
            return true;
        String path = BuiltInRegistries.FLUID.getKey(stack.getFluid()).getPath();
        return LIQUIDS.stream().anyMatch(name -> path.equals(name) || path.endsWith("_" + name) || path.equals("flowing_" + name));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PyroGoggles.title(tooltip, "flame_jet");
        PyroGoggles.value(tooltip, "fuel", tank.getFluidAmount() + " / " + tank.getCapacity() + " mB", ChatFormatting.GOLD);
        return true;
    }
}
