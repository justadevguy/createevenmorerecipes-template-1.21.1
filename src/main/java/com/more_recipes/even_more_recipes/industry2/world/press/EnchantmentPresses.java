package com.more_recipes.even_more_recipes.industry2.world.press;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Registration of the Enchantment Press and its recipe type {@code enchantment_pressing}. */
public final class EnchantmentPresses {

    public static final WorkshopRecipeType PRESSING = WorkshopRecipeType.create("enchantment_pressing", EnchantPressingRecipe::new);

    public static final Machine<EnchantmentPressBlock, EnchantmentPressBlockEntity> PRESS = WorkshopMachines.register(
        "enchantment_press",
        EnchantmentPressBlock::new,
        (type, pos, state) -> new EnchantmentPressBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_PURPLE));

    static {
        WorkshopMachines.armPoint("enchantment_press", PRESS.block());
    }

    private EnchantmentPresses() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(PRESS.block(), EnchantmentPressBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(PRESS.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, PRESS.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PRESS.stack());
    }
}
