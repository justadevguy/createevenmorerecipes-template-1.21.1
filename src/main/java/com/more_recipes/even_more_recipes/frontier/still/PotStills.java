package com.more_recipes.even_more_recipes.frontier.still;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Frontier FR7: the Pot Still and the Compressed Pot Still (see {@link PotStillBlockEntity}), their recipe type
 * {@code createevenmorerecipes:pot_distilling} and Spent Grain.
 */
public final class PotStills {

    /** Create's standard processing JSON, in {@code recipe/pot_distilling/}. */
    public static final WorkshopRecipeType POT_DISTILLING = WorkshopRecipeType.create("pot_distilling", PotDistillingRecipe::new);

    public static final Machine<PotStillBlock, PotStillBlockEntity> STILL = WorkshopMachines.register("pot_still",
        props -> new PotStillBlock(props, FrontierTier.BASE),
        (type, pos, state) -> new PotStillBlockEntity(type, pos, state, FrontierTier.BASE),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<PotStillBlock, PotStillBlockEntity> CALLOY_STILL = WorkshopMachines.register(
        "calloy_pot_still",
        props -> new PotStillBlock(props, FrontierTier.CALLOY),
        (type, pos, state) -> new PotStillBlockEntity(type, pos, state, FrontierTier.CALLOY),
        WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final Machine<PotStillBlock, PotStillBlockEntity> COMPRESSED_STILL = WorkshopMachines.register(
        "compressed_pot_still",
        props -> new PotStillBlock(props, FrontierTier.COMPRESSED),
        (type, pos, state) -> new PotStillBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
        WorkshopMachines.properties(MapColor.TERRACOTTA_ORANGE));

    /** What stays behind after distilling Mash: furnace fuel (50 ticks) and drum compost. */
    public static final DeferredItem<SpentGrainItem> SPENT_GRAIN = CreateEvenMoreRecipes.ITEMS.registerItem(
        "spent_grain", SpentGrainItem::new, new Item.Properties());

    static {
        // The arm takes the Spent Grain out of the output buffer.
        WorkshopMachines.armPoint("pot_still", STILL.block());
        WorkshopMachines.armPoint("calloy_pot_still", CALLOY_STILL.block());
        WorkshopMachines.armPoint("compressed_pot_still", COMPRESSED_STILL.block());
    }

    private PotStills() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** From {@code Frontier.register}: nothing to bind (the recipe type and arm points ride on the Workshop's registers). */
    public static void register(IEventBus modEventBus) {}

    /** Nothing to set up (the Still is not kinetic); kept so every stage has the same four hooks. */
    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<PotStillBlockEntity> type : List.of(STILL.type().get(), CALLOY_STILL.type().get(), COMPRESSED_STILL.type().get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(STILL.stack(), CALLOY_STILL.stack(), COMPRESSED_STILL.stack(), SPENT_GRAIN.toStack());
    }
}
