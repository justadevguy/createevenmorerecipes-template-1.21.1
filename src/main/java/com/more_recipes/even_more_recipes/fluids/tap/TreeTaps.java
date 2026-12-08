package com.more_recipes.even_more_recipes.fluids.tap;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion B1 (F3a): the Tree Tap and its recipe type {@code createevenmorerecipes:tree_tapping}. */
public final class TreeTaps {

    public static final WorkshopRecipeType TREE_TAPPING =
        WorkshopRecipeType.create("tree_tapping", () -> new TreeTapRecipe.Serializer());

    public static final Machine<TreeTapBlock, TreeTapBlockEntity> TAP = WorkshopMachines.register("tree_tap",
        TreeTapBlock::new, (type, pos, state) -> new TreeTapBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_BROWN).strength(2f, 4f));

    private TreeTaps() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TAP.type().get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(TAP.stack());
    }
}
