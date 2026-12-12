package com.more_recipes.even_more_recipes.industry2.castiron.flare;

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

/** Industry II B: the Cast Iron Flare Stack, a smaller Flare Stack. */
public final class CastIronFlares {

    public static final DeferredBlock<CastIronFlareStackBlock> FLARE_STACK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_flare_stack", CastIronFlareStackBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.5f, 6f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion()
            .lightLevel(state -> state.getValue(CastIronFlareStackBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> FLARE_STACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLARE_STACK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastIronFlareStackBlockEntity>> FLARE_STACK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cast_iron_flare_stack", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CastIronFlareStackBlockEntity(CastIronFlares.FLARE_STACK_BE.get(), pos, state),
            FLARE_STACK.get()).build(null));

    private CastIronFlares() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLARE_STACK_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(FLARE_STACK_ITEM.toStack());
    }
}
