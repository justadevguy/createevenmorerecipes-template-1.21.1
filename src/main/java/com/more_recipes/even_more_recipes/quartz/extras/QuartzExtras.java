package com.more_recipes.even_more_recipes.quartz.extras;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Quartz update Q15: Fused Quartz glass and pane, the Quartz Sandpaper and the Crystal Chimes (the armor trim
 * materials are pure data). Loading the class (from {@link #init()}) registers everything; see
 * {@code guide/systems/quartz.md}, "Q15 Fused Quartz and extras".
 */
public final class QuartzExtras {
    /** Create's sandpaper has 8 uses; the Quartz one has 4x. */
    public static final int SANDPAPER_DURABILITY = 32;

    private static final List<DeferredItem<? extends Item>> ITEMS = new ArrayList<>();

    /** Clear glass with blast resistance 600. Drops itself. */
    public static final DeferredBlock<TransparentBlock> FUSED_QUARTZ_GLASS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fused_quartz_glass", TransparentBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(0.3f, 600f));
    public static final DeferredBlock<IronBarsBlock> FUSED_QUARTZ_GLASS_PANE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fused_quartz_glass_pane", IronBarsBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS_PANE).strength(0.3f, 600f));
    public static final DeferredBlock<CrystalChimesBlock> CRYSTAL_CHIMES = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "crystal_chimes", CrystalChimesBlock::new, CrystalChimesBlock.chimesProperties());

    public static final DeferredItem<BlockItem> FUSED_QUARTZ_GLASS_ITEM = block(FUSED_QUARTZ_GLASS);
    public static final DeferredItem<BlockItem> FUSED_QUARTZ_GLASS_PANE_ITEM = block(FUSED_QUARTZ_GLASS_PANE);
    public static final DeferredItem<QuartzSandpaperItem> QUARTZ_SANDPAPER = item(
        CreateEvenMoreRecipes.ITEMS.registerItem("quartz_sandpaper", QuartzSandpaperItem::new, new Item.Properties()));
    public static final DeferredItem<BlockItem> CRYSTAL_CHIMES_ITEM = block(CRYSTAL_CHIMES);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrystalChimesBlockEntity>> CRYSTAL_CHIMES_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("crystal_chimes",
            () -> BlockEntityType.Builder.of(CrystalChimesBlockEntity::new, CRYSTAL_CHIMES.get()).build(null));

    private QuartzExtras() {}

    private static <I extends Item> DeferredItem<I> item(DeferredItem<I> item) {
        ITEMS.add(item);
        return item;
    }

    private static <B extends Block> DeferredItem<BlockItem> block(DeferredBlock<B> block) {
        return item(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
    }

    /** Called from {@code CreateEvenMoreRecipes}: loading the class adds the blocks and items to our registers. */
    public static void init() {}

    /** Mod bus hook: the Quartz Sandpaper's durability (Create's constructor fixes 8, so it is patched afterwards). */
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(QuartzExtras::modifyDefaultComponents);
    }

    private static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        event.modify(QUARTZ_SANDPAPER.get(), builder -> builder.set(DataComponents.MAX_DAMAGE, SANDPAPER_DURABILITY));
    }

    /** Creative tab entries, in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> stacks = new ArrayList<>();
        for (DeferredItem<? extends Item> item : ITEMS)
            stacks.add(item.toStack());
        return stacks;
    }
}
