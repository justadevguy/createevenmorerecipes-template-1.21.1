package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.millworks.pneumatic.Pneumatics;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of the Pneumatic Tubes (M7a). The numbers in that text are copied by hand from
 * {@code PneumaticNodeBlockEntity} (32 stacks), {@code PneumaticNetwork} (fan {@code RPM / 64} cap 4) and
 * {@code AirCompressorBlockEntity} ({@code RPM / 32} cap 8, 32 RPM minimum): update both together.
 */
final class MillworksPneumaticJEI {

    private MillworksPneumaticJEI() {}

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(Pneumatics.TUBE_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "pneumatic_tube"));
        registration.addItemStackInfo(Pneumatics.JUNCTION_ITEM.toStack(),
            Component.translatable(MillworksJEI.KEY + "pneumatic_tube_junction"));
        registration.addItemStackInfo(Pneumatics.ENDPOINT_ITEM.toStack(),
            Component.translatable(MillworksJEI.KEY + "pneumatic_tube_endpoint"));
        registration.addItemStackInfo(Pneumatics.COMPRESSOR_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "air_compressor"));
    }
}
