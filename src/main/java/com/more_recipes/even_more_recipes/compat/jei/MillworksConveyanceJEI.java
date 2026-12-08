package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.conveyance.Conveyance;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Info pages of Millworks stage M7b (Conveyance). The numbers in the text are copied by hand from
 * {@code SteelChuteBlockEntity}, {@code BucketElevatorBlockEntity}, {@code PoweredRollerConveyorBlock},
 * {@code RollerConveyorBlock} and {@code ItemCounterBlockEntity}: change both together.
 */
final class MillworksConveyanceJEI {

    private MillworksConveyanceJEI() {}

    static void registerRecipes(IRecipeRegistration registration) {
        for (DeferredItem<?> item : List.of(Conveyance.STEEL_CHUTE_ITEM, Conveyance.BUCKET_ELEVATOR_ITEM,
            Conveyance.COMPRESSED_BUCKET_ELEVATOR_ITEM, Conveyance.ROLLER_CONVEYOR_ITEM,
            Conveyance.POWERED_ROLLER_CONVEYOR_ITEM, Conveyance.ITEM_COUNTER_ITEM))
            registration.addIngredientInfo(new ItemStack(item.get()), VanillaTypes.ITEM_STACK,
                Component.translatable(MillworksJEI.KEY + item.getId().getPath()));
    }
}
