package com.more_recipes.even_more_recipes.industry2.castiron.potstill;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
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

/** Industry II B: the Cast Iron Pot Still, a three-level Distillation Column (see {@link PotStillBlockEntity}). */
public final class PotStills {

    public static final DeferredBlock<PotStillBlock> POT_STILL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_pot_still", PotStillBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> POT_STILL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(POT_STILL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PotStillBlockEntity>> POT_STILL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cast_iron_pot_still", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PotStillBlockEntity(PotStills.POT_STILL_BE.get(), pos, state), POT_STILL.get()).build(null));

    private PotStills() {}

    public static void init() {}

    public static void commonSetup() {
        com.simibubi.create.api.behaviour.display.DisplaySource.BY_BLOCK.add(POT_STILL.get(),
            com.more_recipes.even_more_recipes.industry.Industry.DISTILLATION_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, POT_STILL_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, POT_STILL_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(POT_STILL_ITEM.toStack());
    }
}
