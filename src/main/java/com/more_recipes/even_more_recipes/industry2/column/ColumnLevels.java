package com.more_recipes.even_more_recipes.industry2.column;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlock;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;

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
 * Industry II column levels: four {@link DistillationSegmentBlock} variants that stack in a Distillation tower like any
 * level. Side-Draw Tray (big 16 B buffer, +10% speed), Pump-Around (2 extra reflux levels however short the tower),
 * Packed Bed (+35% speed, no Coolant), Reboiler (Heated fuel also runs Superheated recipes at x0.6 speed).
 * They all share one block entity type, {@link ColumnLevelBlockEntity}; the block says which kind it is.
 */
public final class ColumnLevels {

    public enum Kind {
        SIDE_DRAW("distillation_side_draw", 16000, 0.10f, 0, false),
        PUMP_AROUND("distillation_pump_around", 4000, 0f, 2, false),
        PACKED_BED("distillation_packed_bed", 4000, 0.35f, 0, false),
        REBOILER("distillation_reboiler", 4000, 0f, 0, true),
        CONTROLLER("distillation_controller", 4000, 0f, 0, false);

        public final String id;
        public final int capacity;
        public final float speedBonus;
        public final int extraReflux;
        public final boolean reboils;

        Kind(String id, int capacity, float speedBonus, int extraReflux, boolean reboils) {
            this.id = id;
            this.capacity = capacity;
            this.speedBonus = speedBonus;
            this.extraReflux = extraReflux;
            this.reboils = reboils;
        }
    }

    public static class LevelBlock extends DistillationSegmentBlock {
        public final Kind kind;

        public LevelBlock(Properties properties, Kind kind) {
            super(properties);
            this.kind = kind;
        }

        @Override
        public BlockEntityType<? extends DistillationSegmentBlockEntity> getBlockEntityType() {
            return BE.get();
        }
    }

    private static DeferredBlock<LevelBlock> block(Kind kind) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(kind.id, p -> new LevelBlock(p, kind),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    }

    public static final DeferredBlock<LevelBlock> SIDE_DRAW = block(Kind.SIDE_DRAW);
    public static final DeferredBlock<LevelBlock> PUMP_AROUND = block(Kind.PUMP_AROUND);
    public static final DeferredBlock<LevelBlock> PACKED_BED = block(Kind.PACKED_BED);
    public static final DeferredBlock<LevelBlock> REBOILER = block(Kind.REBOILER);

    public static final DeferredBlock<LevelBlock> CONTROLLER = block(Kind.CONTROLLER);
    public static final DeferredItem<BlockItem> CONTROLLER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CONTROLLER);
    public static final DeferredItem<BlockItem> SIDE_DRAW_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SIDE_DRAW);
    public static final DeferredItem<BlockItem> PUMP_AROUND_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PUMP_AROUND);
    public static final DeferredItem<BlockItem> PACKED_BED_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PACKED_BED);
    public static final DeferredItem<BlockItem> REBOILER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(REBOILER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColumnLevelBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("distillation_column_level", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ColumnLevelBlockEntity(ColumnLevels.BE.get(), pos, state),
            SIDE_DRAW.get(), PUMP_AROUND.get(), PACKED_BED.get(), REBOILER.get(), CONTROLLER.get()).build(null));

    private ColumnLevels() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : List.of(SIDE_DRAW_ITEM, PUMP_AROUND_ITEM, PACKED_BED_ITEM, REBOILER_ITEM, CONTROLLER_ITEM))
            items.add(item.toStack());
        return items;
    }

    /** One block entity for all four kinds: reads its kind from the block. */
    public static class ColumnLevelBlockEntity extends DistillationSegmentBlockEntity {

        public ColumnLevelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state, state.getBlock() instanceof LevelBlock b ? b.kind.capacity : CAPACITY);
        }

        private Kind kind() {
            return getBlockState().getBlock() instanceof LevelBlock b ? b.kind : Kind.PUMP_AROUND;
        }

        @Override
        public float speedBonus() {
            return kind().speedBonus;
        }

        @Override
        public int extraRefluxLevels() {
            return kind().extraReflux;
        }

        /** A Column Controller halts the column while it gets a redstone signal. */
        @Override
        public boolean pausesColumn() {
            return kind() == Kind.CONTROLLER && level != null && level.hasNeighborSignal(worldPosition);
        }

        @Override
        public boolean reboils() {
            return kind().reboils;
        }
    }
}
