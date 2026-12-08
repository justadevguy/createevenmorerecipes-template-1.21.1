package com.more_recipes.even_more_recipes.millworks.gas;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Gas Street Light: a post three blocks tall (bottom, middle, top lantern). Only the bottom block has the block entity
 * and tank; it copies LIT onto the other two. Redstone on any of the three blocks switches it off.
 */
public class GasStreetLightBlock extends Block implements EntityBlock {

    public enum Part implements StringRepresentable {
        BOTTOM, MIDDLE, TOP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final VoxelShape POST = Block.box(6, 0, 6, 10, 16, 10);
    private static final VoxelShape BASE = Block.box(4, 0, 4, 12, 3, 12);
    private static final VoxelShape HEAD = Block.box(4, 4, 4, 12, 14, 12);
    private static final VoxelShape BOTTOM_SHAPE = Shapes.or(POST, BASE);
    private static final VoxelShape TOP_SHAPE = Shapes.or(Block.box(6, 0, 6, 10, 4, 10), HEAD);

    public GasStreetLightBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART, Part.BOTTOM).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(PART)) {
            case BOTTOM -> BOTTOM_SHAPE;
            case MIDDLE -> POST;
            case TOP -> TOP_SHAPE;
        };
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() > level.getMaxBuildHeight() - 3 || !level.getBlockState(pos.above()).canBeReplaced(context)
            || !level.getBlockState(pos.above(2)).canBeReplaced(context))
            return null;
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(PART, Part.MIDDLE), Block.UPDATE_ALL);
        level.setBlock(pos.above(2), state.setValue(PART, Part.TOP), Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof GasLampBlockEntity be)
            be.refresh();
    }

    @Override
    protected boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        Part part = state.getValue(PART);
        if (part == Part.BOTTOM)
            return true;
        BlockState below = level.getBlockState(pos.below());
        return below.is(this) && below.getValue(PART) == (part == Part.TOP ? Part.MIDDLE : Part.BOTTOM);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        Part part = state.getValue(PART);
        if (direction == Direction.UP && part != Part.TOP) {
            Part wanted = part == Part.BOTTOM ? Part.MIDDLE : Part.TOP;
            if (!neighborState.is(this) || neighborState.getValue(PART) != wanted)
                return Blocks.AIR.defaultBlockState();
        }
        if (direction == Direction.DOWN && part != Part.BOTTOM && !canSurvive(state, level, pos))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    public static BlockPos bottomOf(BlockState state, BlockPos pos) {
        return switch (state.getValue(PART)) {
            case BOTTOM -> pos;
            case MIDDLE -> pos.below();
            case TOP -> pos.below(2);
        };
    }

    public static boolean isPowered(Level level, BlockPos bottom) {
        return level.hasNeighborSignal(bottom) || level.hasNeighborSignal(bottom.above()) || level.hasNeighborSignal(bottom.above(2));
    }

    /** Copies LIT to the three blocks of the post that starts at {@code bottom}. */
    public static void setLit(Level level, BlockPos bottom, BlockState bottomState, boolean lit) {
        if (bottomState.getValue(LIT) == lit)
            return;
        level.setBlock(bottom, bottomState.setValue(LIT, lit), Block.UPDATE_ALL);
        for (int i = 1; i <= 2; i++) {
            BlockState s = level.getBlockState(bottom.above(i));
            if (s.is(bottomState.getBlock()))
                level.setBlock(bottom.above(i), s.setValue(LIT, lit), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (!level.isClientSide && level.getBlockEntity(bottomOf(state, pos)) instanceof GasLampBlockEntity be)
            be.refresh();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(PART) == Part.TOP && state.getValue(LIT) && random.nextInt(8) == 0)
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.1, pos.getY() + 0.5,
                pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.1, 0, 0.002, 0);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == Part.BOTTOM ? new GasLampBlockEntity(GasWorks.GAS_STREET_LIGHT_BE.get(), pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != GasWorks.GAS_STREET_LIGHT_BE.get() ? null
            : (lvl, pos, st, be) -> ((GasLampBlockEntity) be).serverTick();
    }
}
