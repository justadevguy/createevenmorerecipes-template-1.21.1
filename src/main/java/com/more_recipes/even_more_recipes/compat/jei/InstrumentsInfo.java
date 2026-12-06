package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.infrastructure.instruments.Instruments;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of the Infrastructure stage I2 (Fluid Instruments). The numbers in that text (needle scale, 20-tick
 * average, 80 percent default, 1000 mB sub-tanks, 100 mB pushes) are copied by hand from {@code FlowMeterBlockEntity},
 * {@code ReliefValveBlockEntity} and {@code FluidManifoldBlockEntity}: update both together.
 */
final class InstrumentsInfo {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Instruments.PRESSURE_GAUGE_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "pressure_gauge"));
        registration.addItemStackInfo(Instruments.FLOW_METER_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "flow_meter"));
        registration.addItemStackInfo(Instruments.RELIEF_VALVE_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "relief_valve"));
        registration.addItemStackInfo(Instruments.FLUID_MANIFOLD_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "fluid_manifold"));
    }

    private InstrumentsInfo() {}
}
