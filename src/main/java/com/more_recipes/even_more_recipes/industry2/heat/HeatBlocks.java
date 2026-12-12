package com.more_recipes.even_more_recipes.industry2.heat;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerBlock;
import com.more_recipes.even_more_recipes.industry.flare.FlareStackBlock;
import com.more_recipes.even_more_recipes.industry.flare.FlareStackBlockEntity;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.api.boiler.BoilerHeater;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Industry II heat blocks. The Compressed Heat Exchanger is a Heat Exchanger with a 16,000 mB fuel tank that burns
 * 25% less fuel per interval (same heat levels, same byproducts).
 */
public final class HeatBlocks {

    public static final DeferredBlock<CompressedExchangerBlock> COMPRESSED_EXCHANGER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_heat_exchanger", CompressedExchangerBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 10f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops()
            .lightLevel(state -> HeatExchangerBlock.heatOf(state) == BlazeBurnerBlock.HeatLevel.SEETHING ? 13
                : HeatExchangerBlock.isLit(state) ? 10 : 0));
    public static final DeferredItem<BlockItem> COMPRESSED_EXCHANGER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_EXCHANGER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedExchangerBlockEntity>> COMPRESSED_EXCHANGER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_heat_exchanger", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CompressedExchangerBlockEntity(HeatBlocks.COMPRESSED_EXCHANGER_BE.get(), pos, state),
            COMPRESSED_EXCHANGER.get()).build(null));

    public static final DeferredBlock<CompressedFlareBlock> COMPRESSED_FLARE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_flare_stack", CompressedFlareBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.5f, 8f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion()
            .lightLevel(state -> state.getValue(FlareStackBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> COMPRESSED_FLARE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_FLARE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedFlareBlockEntity>> COMPRESSED_FLARE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_flare_stack", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CompressedFlareBlockEntity(HeatBlocks.COMPRESSED_FLARE_BE.get(), pos, state),
            COMPRESSED_FLARE.get()).build(null));

    public static final DeferredBlock<SmartFlareBlock> SMART_FLARE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "smart_flare_stack", SmartFlareBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4f, 7f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion()
            .lightLevel(state -> state.getValue(FlareStackBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> SMART_FLARE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SMART_FLARE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmartFlareBlockEntity>> SMART_FLARE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("smart_flare_stack", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SmartFlareBlockEntity(HeatBlocks.SMART_FLARE_BE.get(), pos, state),
            SMART_FLARE.get()).build(null));

    private static BlockBehaviour.Properties conduit() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3f, 6f).sound(SoundType.COPPER).requiresCorrectToolForDrops().noOcclusion();
    }

    public static final DeferredBlock<HeatPipeBlock> HEAT_PIPE = CreateEvenMoreRecipes.BLOCKS.registerBlock("heat_pipe", HeatPipeBlock::new, conduit());
    public static final DeferredBlock<HeatManifoldBlock> HEAT_MANIFOLD = CreateEvenMoreRecipes.BLOCKS.registerBlock("heat_manifold", HeatManifoldBlock::new, conduit());
    public static final DeferredItem<BlockItem> HEAT_PIPE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HEAT_PIPE);
    public static final DeferredItem<BlockItem> HEAT_MANIFOLD_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HEAT_MANIFOLD);

    private HeatBlocks() {}

    public static void init() {}

    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(COMPRESSED_EXCHANGER.get(), (level, pos, state) -> {
            BlazeBurnerBlock.HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
            return heat == BlazeBurnerBlock.HeatLevel.SEETHING ? 2 : heat == BlazeBurnerBlock.HeatLevel.KINDLED ? 1 : BoilerHeater.NO_HEAT;
        });
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_EXCHANGER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_EXCHANGER_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_FLARE_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SMART_FLARE_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(COMPRESSED_EXCHANGER_ITEM.toStack(), COMPRESSED_FLARE_ITEM.toStack(), SMART_FLARE_ITEM.toStack(), HEAT_PIPE_ITEM.toStack(), HEAT_MANIFOLD_ITEM.toStack());
    }

    public static class CompressedExchangerBlock extends HeatExchangerBlock {
        public CompressedExchangerBlock(Properties properties) {
            super(properties);
        }

        @Override
        public BlockEntityType<? extends HeatExchangerBlockEntity> getBlockEntityType() {
            return COMPRESSED_EXCHANGER_BE.get();
        }
    }

    public static class CompressedExchangerBlockEntity extends HeatExchangerBlockEntity {
        public static final int CAPACITY_BIG = 16000;

        public CompressedExchangerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Override
        protected int capacity() {
            return CAPACITY_BIG;
        }

        @Override
        protected float fuelUse() {
            return 0.75f;
        }
    }

    public static class CompressedFlareBlock extends FlareStackBlock {
        public CompressedFlareBlock(Properties properties) {
            super(properties);
        }

        @Override
        public BlockEntityType<? extends FlareStackBlockEntity> getBlockEntityType() {
            return COMPRESSED_FLARE_BE.get();
        }
    }

    public static class CompressedFlareBlockEntity extends FlareStackBlockEntity {
        public CompressedFlareBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Override
        protected int capacity() {
            return 16000;
        }

        @Override
        protected int burnPerTick() {
            return 250;
        }
    }

    public static class SmartFlareBlock extends FlareStackBlock {
        public SmartFlareBlock(Properties properties) {
            super(properties);
        }

        @Override
        public BlockEntityType<? extends FlareStackBlockEntity> getBlockEntityType() {
            return SMART_FLARE_BE.get();
        }
    }

    /** Burns only the excess: while the tank holds more than 1,000 mB, at 100 mB per tick. The reserve keeps a pilot supply. */
    public static class SmartFlareBlockEntity extends FlareStackBlockEntity {
        public SmartFlareBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Override
        protected int capacity() {
            return 8000;
        }

        @Override
        protected int burnPerTick() {
            return 100;
        }

        @Override
        protected int burnAbove() {
            return 1000;
        }
    }
}
