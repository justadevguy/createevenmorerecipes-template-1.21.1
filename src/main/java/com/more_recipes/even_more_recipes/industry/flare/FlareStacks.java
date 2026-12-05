package com.more_recipes.even_more_recipes.industry.flare;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Registration of the Flare Stack (see {@link FlareStackBlockEntity}). */
public final class FlareStacks {

    /** The fluids a Flare Stack burns: creosote, plant oil, biogas, naphtha, ethanol and tar. */
    public static final TagKey<Fluid> FLARE_FUELS =
        TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "flare_fuels"));

    public static final DeferredBlock<FlareStackBlock> FLARE_STACK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "flare_stack", FlareStackBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 6f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion()
            .lightLevel(state -> state.getValue(FlareStackBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> FLARE_STACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLARE_STACK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlareStackBlockEntity>> FLARE_STACK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("flare_stack", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FlareStackBlockEntity(FlareStacks.FLARE_STACK_BE.get(), pos, state),
            FLARE_STACK.get()).build(null));

    private FlareStacks() {}

    /** Called from the mod constructor: loading the class adds the block, item and block entity. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Fill only, flare fuels only (the tank's validator).
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLARE_STACK_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(FLARE_STACK_ITEM.toStack());
    }
}
