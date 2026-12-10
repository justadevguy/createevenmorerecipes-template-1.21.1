package com.more_recipes.even_more_recipes.fluids.crude;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Pumpjack (Cast Iron or Steel): a kinetic block two blocks tall, set directly on a Wellhead. This lower block takes
 * the shaft (along FACING's axis) and owns the block entity; the {@link PumpjackTopBlock} above holds the walking beam
 * (drawn by the block entity's renderer). Place it on a Wellhead.
 */
public class PumpjackBlock extends HorizontalKineticBlock implements IBE<PumpjackBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 14, 16);

    private final boolean steel;

    public PumpjackBlock(Properties properties, boolean steel) {
        super(properties);
        this.steel = steel;
    }

    public boolean steel() {
        return steel;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockState(pos.below()).getBlock() instanceof WellheadBlock))
            return null;
        if (pos.getY() + 2 > level.getMaxBuildHeight() || !level.getBlockState(pos.above()).canBeReplaced(context))
            return null;
        return super.getStateForPlacement(context);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), (steel ? CrudeWorks.STEEL_PUMPJACK_TOP : CrudeWorks.PUMPJACK_TOP).get().defaultBlockState()
            .setValue(PumpjackTopBlock.FACING, state.getValue(HORIZONTAL_FACING)), Block.UPDATE_ALL);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos,
                                     BlockPos neighborPos) {
        if (direction == Direction.UP && !(neighbor.getBlock() instanceof PumpjackTopBlock))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).getBlock() instanceof WellheadBlock;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public Class<PumpjackBlockEntity> getBlockEntityClass() {
        return PumpjackBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PumpjackBlockEntity> getBlockEntityType() {
        return steel ? CrudeWorks.STEEL_PUMPJACK_BE.get() : CrudeWorks.PUMPJACK_BE.get();
    }
}
