package com.more_recipes.even_more_recipes.millworks.railway;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A two-tall Cast Iron post with a signal arm that mirrors a Create Train Signal: the lower half owns the block entity, both
 * halves carry ASPECT (clear / caution / stop), the upper one draws the arm. The comparator reads the lower half.
 */
public class SemaphoreSignalBlock extends StackedBlock implements IBE<SemaphoreSignalBlockEntity> {

    public static final MapCodec<SemaphoreSignalBlock> CODEC = simpleCodec(SemaphoreSignalBlock::new);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final EnumProperty<Aspect> ASPECT = EnumProperty.create("aspect", Aspect.class);

    /** The arm points east in the model; the shapers turn it. */
    private static final VoxelShaper UPPER = VoxelShaper.forHorizontal(
        Shapes.or(Block.box(6, 0, 6, 10, 14, 10), Block.box(10, 3, 6, 16, 12, 10)), Direction.EAST);
    private static final VoxelShape LOWER = Shapes.or(Block.box(4, 0, 4, 12, 3, 12), Block.box(6, 3, 6, 10, 16, 10));

    public SemaphoreSignalBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER)
            .setValue(ASPECT, Aspect.STOP));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, ASPECT);
    }

    @Override
    protected int parts() {
        return 2;
    }

    @Override
    protected int partOf(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? 0 : 1;
    }

    @Override
    protected BlockState withPart(BlockState state, int part) {
        return state.setValue(HALF, part == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return partOf(state) == 0 ? LOWER : UPPER.get(state.getValue(FACING));
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(ASPECT).signal;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return partOf(state) == 0 ? IBE.super.newBlockEntity(pos, state) : null;
    }

    @Override
    public Class<SemaphoreSignalBlockEntity> getBlockEntityClass() {
        return SemaphoreSignalBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SemaphoreSignalBlockEntity> getBlockEntityType() {
        return RailWorks.SEMAPHORE_SIGNAL_BE.get();
    }

    /** The three arm positions; the comparator output is {@link #signal} (0, 7, 15). */
    public enum Aspect implements StringRepresentable {
        CLEAR("clear", 0), CAUTION("caution", 7), STOP("stop", 15);

        public final String id;
        public final int signal;

        Aspect(String id, int signal) {
            this.id = id;
            this.signal = signal;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }
}
