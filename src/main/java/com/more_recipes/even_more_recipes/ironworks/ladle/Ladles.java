package com.more_recipes.even_more_recipes.ironworks.ladle;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration of the Ladle (Iron Works I3): an item and movable block that carries
 * Molten Cast Iron, Molten Slag, or Molten Glass and pours into Sand Casters / Mold Rows.
 */
public final class Ladles {

    public static final DeferredBlock<LadleBlock> LADLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "ladle", LadleBlock::new,
        WorkshopMachines.properties(MapColor.COLOR_GRAY).strength(2.5f, 5f));

    public static final DeferredItem<LadleItem> LADLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "ladle", props -> new LadleItem(LADLE.get(), props.stacksTo(1)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LadleBlockEntity>> LADLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("ladle", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LadleBlockEntity(Ladles.LADLE_BE.get(), pos, state),
            LADLE.get()).build(null));

    private Ladles() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, LADLE_BE.get(), (be, side) -> be.tank);
    }

    public static List<ItemStack> tabItems() {
        return List.of(LADLE_ITEM.toStack());
    }
}
