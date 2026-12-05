package com.more_recipes.even_more_recipes.industry.extractor;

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

/** Registration of the Enchantment Extractor and its recipe type {@code enchantment_extracting}. */
public final class Extractors {

    public static final WorkshopRecipeType EXTRACTING = WorkshopRecipeType.create("enchantment_extracting", ExtractingRecipe::new);

    public static final Machine<EnchantmentExtractorBlock, EnchantmentExtractorBlockEntity> EXTRACTOR = WorkshopMachines.register(
        "enchantment_extractor",
        EnchantmentExtractorBlock::new,
        (type, pos, state) -> new EnchantmentExtractorBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_PURPLE));

    static {
        WorkshopMachines.armPoint("enchantment_extractor", EXTRACTOR.block());
    }

    private Extractors() {}

    /** Called from {@code Industry.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 8 SU per RPM and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(EXTRACTOR.block(), EnchantmentExtractorBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(EXTRACTOR.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, EXTRACTOR.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(EXTRACTOR.stack());
    }
}
