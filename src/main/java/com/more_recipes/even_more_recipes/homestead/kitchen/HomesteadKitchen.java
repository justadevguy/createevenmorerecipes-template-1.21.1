package com.more_recipes.even_more_recipes.homestead.kitchen;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * H5 Field Kitchen & Preservation: Campfire Tripod Kettle and Smokehouse (+ Compressed Smokehouse).
 */
public final class HomesteadKitchen {

    public static final WorkshopRecipeType KETTLE_COOKING =
        WorkshopRecipeType.create("kettle_cooking", KettleCookingRecipe::new);
    public static final WorkshopRecipeType HOMESTEAD_SMOKING =
        WorkshopRecipeType.create("homestead_smoking", HomesteadSmokingRecipe::new);

    public static final DeferredBlock<TripodKettleBlock> TRIPOD_KETTLE =
        CreateEvenMoreRecipes.BLOCKS.register("tripod_kettle",
            () -> new TripodKettleBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_ORANGE).strength(2.0f).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredItem<BlockItem> TRIPOD_KETTLE_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("tripod_kettle",
            () -> new BlockItem(TRIPOD_KETTLE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TripodKettleBlockEntity>> TRIPOD_KETTLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("tripod_kettle",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new TripodKettleBlockEntity(HomesteadKitchen.TRIPOD_KETTLE_BE.get(), pos, state),
                TRIPOD_KETTLE.get()).build(null));

    public static final Machine<SmokehouseBlock, SmokehouseBlockEntity> SMOKEHOUSE =
        WorkshopMachines.register("smokehouse",
            props -> new SmokehouseBlock(props, false),
            (type, pos, state) -> new SmokehouseBlockEntity(type, pos, state, false),
            WorkshopMachines.properties(MapColor.COLOR_BROWN));

    public static final Machine<SmokehouseBlock, SmokehouseBlockEntity> COMPRESSED_SMOKEHOUSE =
        WorkshopMachines.register("compressed_smokehouse",
            props -> new SmokehouseBlock(props, true),
            (type, pos, state) -> new SmokehouseBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("smokehouse", SMOKEHOUSE.block());
        WorkshopMachines.armPoint("compressed_smokehouse", COMPRESSED_SMOKEHOUSE.block());
    }

    private HomesteadKitchen() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(SMOKEHOUSE.block(), SmokehouseBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_SMOKEHOUSE.block(), SmokehouseBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.register(SMOKEHOUSE.block().get(), List.of(Workshop.MACHINE_DISPLAY_SOURCE.get()));
        DisplaySource.BY_BLOCK.register(COMPRESSED_SMOKEHOUSE.block().get(), List.of(Workshop.MACHINE_DISPLAY_SOURCE.get()));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, SMOKEHOUSE.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_SMOKEHOUSE.type().get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TRIPOD_KETTLE_BE.get(),
            (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TRIPOD_KETTLE_BE.get(),
            (be, side) -> be.fluidHandler());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(TRIPOD_KETTLE_ITEM.toStack());
        items.add(SMOKEHOUSE.stack());
        items.add(COMPRESSED_SMOKEHOUSE.stack());
    }
}
