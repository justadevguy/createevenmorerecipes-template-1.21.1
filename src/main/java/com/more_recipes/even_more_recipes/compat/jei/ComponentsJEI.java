package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.components.Components;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI pages of the Small Items update, hooked into {@link FabricationJEI} (one line per method). */
final class ComponentsJEI {

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // machine id -> its recipe type (the JEI category id)
        categories.add(ComponentMachineCategory.create("component_assembler", "component_assembly"));
        categories.add(ComponentMachineCategory.create("precision_assembler", "precision_assembly"));
        categories.add(ComponentMachineCategory.create("vacuum_sealer", "vacuum_sealing"));
        categories.add(ComponentMachineCategory.create("photonics_bench", "photonic_assembly"));
        categories.add(ComponentCatalogCategory.create());
    }

    static void registerRecipes(IRecipeRegistration registration) {
        Components.MACHINES.forEach((id, machine) -> registration.addItemStackInfo(machine.stack(),
            Component.translatable("createevenmorerecipes.info.components." + id)));
        // chat 4: the gadgets, valve and light pipe (the Servo / Governor Kits get their page from HardwareJEI)
        com.more_recipes.even_more_recipes.components.gadgets.ComponentGadgets.tabItems().forEach(stack ->
            registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.components.gadget."
                + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath())));
    }

    private ComponentsJEI() {}
}
