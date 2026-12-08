package com.more_recipes.even_more_recipes.millworks.railway;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A three-tall water tower arm: the bottom part holds the tank (and the block entity), the top part's arm points along FACING. */
public class WaterCraneBlock extends StackedBlock implements IBE<WaterCraneBlockEntity> {

    public static final MapCodec<WaterCraneBlock> CODEC = simpleCodec(WaterCraneBlock::new);
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final BooleanProperty FILLING = BooleanProperty.create("filling");

    private static final VoxelShape BOTTOM = Block.box(1, 0, 1, 15, 16, 15);
    private static final VoxelShape MIDDLE = Block.box(4, 0, 4, 12, 16, 12);
    private static final VoxelShaper TOP = VoxelShaper.forHorizontal(
        Shapes.or(Block.box(4, 0, 4, 12, 13, 12), Block.box(5, 7, 0, 11, 13, 4)), Direction.NORTH);

    public WaterCraneBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(PART, Part.BOTTOM)
            .setValue(FILLING, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, FILLING);
    }

    @Override
    protected int parts() {
        return 3;
    }

    @Override
    protected int partOf(BlockState state) {
        return state.getValue(PART).ordinal();
    }

    @Override
    protected BlockState withPart(BlockState state, int part) {
        return state.setValue(PART, Part.values()[part]);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(PART)) {
            case BOTTOM -> BOTTOM;
            case MIDDLE -> MIDDLE;
            case TOP -> TOP.get(state.getValue(FACING));
        };
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return partOf(state) == 0 ? IBE.super.newBlockEntity(pos, state) : null;
    }

    @Override
    public Class<WaterCraneBlockEntity> getBlockEntityClass() {
        return WaterCraneBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WaterCraneBlockEntity> getBlockEntityType() {
        return RailWorks.WATER_CRANE_BE.get();
    }

    public enum Part implements StringRepresentable {
        BOTTOM, MIDDLE, TOP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }
}
