package com.more_recipes.even_more_recipes.quartz.verdant;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Quartz Q10, Verdant: the Growth Crystal (early), the Verdant Nozzle for the Irrigation Sprinkler (mid) and the
 * Greenhouse Controller (end). Guide: {@code guide/systems/quartz.md}. Loading the class (from {@link #init()})
 * registers everything.
 */
public final class Verdant {

    public static final DeferredBlock<GrowthCrystalBlock> GROWTH_CRYSTAL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "growth_crystal", GrowthCrystalBlock::new, BlockBehaviour.Properties.of()
            .mapColor(MapColor.EMERALD)
            .strength(1.5f)
            .sound(SoundType.AMETHYST)
            .noOcclusion()
            .lightLevel(state -> 5));
    public static final DeferredItem<BlockItem> GROWTH_CRYSTAL_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GROWTH_CRYSTAL);

    /** Fitted to an Irrigation Sprinkler by right-click. */
    public static final DeferredItem<Item> VERDANT_NOZZLE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(
        "verdant_nozzle", new Item.Properties().stacksTo(16));

    public static final Machine<GreenhouseControllerBlock, GreenhouseControllerBlockEntity> GREENHOUSE =
        WorkshopMachines.register("greenhouse_controller", GreenhouseControllerBlock::new,
            GreenhouseControllerBlockEntity::new, WorkshopMachines.properties(MapColor.COLOR_LIGHT_GREEN));

    private Verdant() {}

    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 16 SU per RPM. */
    public static void commonSetup() {
        WorkshopMachines.stress(GREENHOUSE.block(), GreenhouseControllerBlockEntity.STRESS_IMPACT, false);
    }

    /** The output inventory (extract only, every side) and the water tank (fill only, every side but the shaft). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GREENHOUSE.type().get(),
            (be, side) -> be.outputHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, GREENHOUSE.type().get(),
            (be, side) -> side == be.getBlockState().getValue(GreenhouseControllerBlock.FACING).getOpposite()
                ? null : be.fillHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(GROWTH_CRYSTAL_ITEM.toStack(), VERDANT_NOZZLE.toStack(), GREENHOUSE.stack());
    }
}
