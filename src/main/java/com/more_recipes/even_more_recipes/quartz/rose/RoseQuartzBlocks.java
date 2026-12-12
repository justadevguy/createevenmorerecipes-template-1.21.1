package com.more_recipes.even_more_recipes.quartz.rose;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Quartz stage Q4 (Rose): the Quartz Oscillator and the Quartz Sequencer (see {@code guide/systems/quartz.md}). Hooked
 * into the mod with one line each for {@code init}, {@code register} and {@code tabItems}.
 */
public final class RoseQuartzBlocks {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateEvenMoreRecipes.MODID);

    private static BlockBehaviour.Properties plate() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.5f).sound(SoundType.STONE).noOcclusion();
    }

    public static final DeferredBlock<QuartzOscillatorBlock> OSCILLATOR =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("quartz_oscillator", QuartzOscillatorBlock::new, plate());
    public static final DeferredBlock<QuartzSequencerBlock> SEQUENCER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("quartz_sequencer", QuartzSequencerBlock::new, plate());

    public static final DeferredItem<BlockItem> OSCILLATOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(OSCILLATOR);
    public static final DeferredItem<BlockItem> SEQUENCER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SEQUENCER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuartzOscillatorBlockEntity>> OSCILLATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("quartz_oscillator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new QuartzOscillatorBlockEntity(RoseQuartzBlocks.OSCILLATOR_BE.get(), pos, state), OSCILLATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuartzSequencerBlockEntity>> SEQUENCER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("quartz_sequencer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new QuartzSequencerBlockEntity(RoseQuartzBlocks.SEQUENCER_BE.get(), pos, state), SEQUENCER.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<QuartzSequencerMenu>> SEQUENCER_MENU =
        MENUS.register("quartz_sequencer", () -> IMenuTypeExtension.create(QuartzSequencerMenu::fromNetwork));

    private RoseQuartzBlocks() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    public static List<ItemStack> tabItems() {
        return List.of(OSCILLATOR_ITEM.toStack(), SEQUENCER_ITEM.toStack());
    }
}
