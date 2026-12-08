package com.more_recipes.even_more_recipes.fluids.hose;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Fluid Expansion B9: the Hose Reel block and the Hose item (see {@link HoseReelBlockEntity}). */
public final class Hoses {

    public static final DeferredBlock<HoseReelBlock> REEL = CreateEvenMoreRecipes.BLOCKS.registerBlock("hose_reel",
        HoseReelBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5f, 6f)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> REEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(REEL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HoseReelBlockEntity>> REEL_TYPE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("hose_reel", () -> BlockEntityType.Builder.of(
            (pos, state) -> new HoseReelBlockEntity(Hoses.REEL_TYPE.get(), pos, state), REEL.get()).build(null));
    public static final DeferredItem<HoseItem> HOSE = CreateEvenMoreRecipes.ITEMS.registerItem("hose", HoseItem::new,
        new Item.Properties());

    private Hoses() {}

    /** Called from {@code FluidExpansion.init()}: loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        return List.of(REEL_ITEM.toStack(), HOSE.toStack());
    }
}
