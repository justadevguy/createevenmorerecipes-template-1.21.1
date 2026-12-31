package com.more_recipes.even_more_recipes.pyro.upgrades;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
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
 * Pyro chat 10 (guide {@code guide/systems/pyro.md}): the engine upgrades (Turbocharger, Nitrous Injector, Exhaust Recuperator,
 * Catalytic Converter) and the decor set. An upgrade works from any face of a fuel engine (the Recuperator only from on top) and
 * never stacks with a second one of its own kind. Numbers are mirrored by {@code tools/pyro/gen_pyro_chat10.py}.
 */
public final class PyroUpgrades {

    /** Turbocharger: stress capacity and fuel use. */
    public static final float TURBO_CAPACITY = 1.5f;
    public static final int TURBO_FUEL = 2;
    /** Nitrous Injector: RPM, oxygen used per 10 ticks. */
    public static final float NITRO_RPM = 1.5f;
    public static final int NITRO_MB = 5;

    private static BlockBehaviour.Properties metal(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3f, 6f).sound(SoundType.METAL).requiresCorrectToolForDrops()
            .noOcclusion().isRedstoneConductor((s, l, p) -> false);
    }

    public static final DeferredBlock<Block> TURBOCHARGER = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("turbocharger",
        metal(MapColor.METAL));
    public static final DeferredBlock<NitrousInjectorBlock> NITROUS_INJECTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock("nitrous_injector",
        NitrousInjectorBlock::new, metal(MapColor.COLOR_BLUE));
    public static final DeferredBlock<ExhaustRecuperatorBlock> EXHAUST_RECUPERATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "exhaust_recuperator", ExhaustRecuperatorBlock::new, metal(MapColor.COLOR_ORANGE));
    public static final DeferredBlock<Block> CATALYTIC_CONVERTER = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("catalytic_converter",
        metal(MapColor.COLOR_LIGHT_GRAY));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NitrousInjectorBlockEntity>> NITROUS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("nitrous_injector", () -> BlockEntityType.Builder.of(
            (pos, state) -> new NitrousInjectorBlockEntity(PyroUpgrades.NITROUS_BE.get(), pos, state), NITROUS_INJECTOR.get()).build(null));

    public static final DeferredBlock<DecorBlock> FIRE_GRATE = decor("fire_grate", DecorBlock.Shape.GRATE, MapColor.METAL, SoundType.METAL);
    public static final DeferredBlock<DecorBlock> ANDIRONS = decor("andirons", DecorBlock.Shape.ANDIRONS, MapColor.COLOR_BLACK, SoundType.METAL);
    public static final DeferredBlock<DecorBlock> STOVE_PIPE = decor("stove_pipe", DecorBlock.Shape.PIPE, MapColor.COLOR_GRAY, SoundType.METAL);
    public static final DeferredBlock<DecorBlock> CINDER_BLOCK = decor("cinder_block", DecorBlock.Shape.CUBE, MapColor.STONE, SoundType.STONE);
    public static final DeferredBlock<DecorBlock> FIREBRICK_HEARTH = decor("firebrick_hearth", DecorBlock.Shape.HEARTH, MapColor.COLOR_RED,
        SoundType.STONE);

    private static DeferredBlock<DecorBlock> decor(String id, DecorBlock.Shape shape, MapColor colour, SoundType sound) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of().mapColor(colour).strength(2f, 6f).sound(sound)
            .requiresCorrectToolForDrops();
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, p -> new DecorBlock(p, shape),
            shape == DecorBlock.Shape.CUBE ? props : props.noOcclusion());
    }

    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    static {
        for (DeferredBlock<? extends Block> block : List.of(TURBOCHARGER, NITROUS_INJECTOR, EXHAUST_RECUPERATOR, CATALYTIC_CONVERTER,
            FIRE_GRATE, ANDIRONS, STOVE_PIPE, CINDER_BLOCK, FIREBRICK_HEARTH))
            ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
    }

    private PyroUpgrades() {}

    /** Called from {@code Pyro.init()}: loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, NITROUS_BE.get(), (be, side) -> be.fluidHandler());
    }

    /** True if a Catalytic Converter touches the burner at {@code pos}: it leaves no soot. */
    public static boolean scrubbed(BlockGetter level, BlockPos pos) {
        for (Direction dir : Direction.values())
            if (level.getBlockState(pos.relative(dir)).is(CATALYTIC_CONVERTER.get()))
                return true;
        return false;
    }

    public static List<ItemStack> tabItems() {
        return ITEMS.stream().map(DeferredItem::toStack).toList();
    }
}
