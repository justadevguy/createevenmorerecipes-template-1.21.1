package com.more_recipes.even_more_recipes.frontier.catwalk;

import java.util.EnumMap;
import java.util.Map;

import javax.annotation.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Catwalk (FR17): a 2 px grate floor with a railing on every open side. A side has a railing when the neighbour there
 * is not a Catwalk or Catwalk Stairs (connecting) and not a sturdy block; the state is recomputed when a neighbour
 * changes. A Wrench click on an edge toggles that side's railing by hand and locks it ({@code <side>_locked}); a second
 * click unlocks it again and goes back to the automatic railing.
 */
public class CatwalkBlock extends Block implements IWrenchable, SimpleWaterloggedBlock {

    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final Map<Direction, BooleanProperty> RAIL = new EnumMap<>(Direction.class);
    public static final Map<Direction, BooleanProperty> LOCKED = new EnumMap<>(Direction.class);
    private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static final VoxelShape[] SHAPES = new VoxelShape[16];
    private static final VoxelShape[] COLLISIONS = new VoxelShape[16];

    static {
        RAIL.put(Direction.NORTH, BlockStateProperties.NORTH);
        RAIL.put(Direction.EAST, BlockStateProperties.EAST);
        RAIL.put(Direction.SOUTH, BlockStateProperties.SOUTH);
        RAIL.put(Direction.WEST, BlockStateProperties.WEST);
        for (Direction d : SIDES)
            LOCKED.put(d, BooleanProperty.create(d.getName() + "_locked"));
        for (int mask = 0; mask < 16; mask++) {
            VoxelShape shape = Shapes.box(0, 0, 0, 1, 2 / 16.0, 1);
            VoxelShape collision = shape;
            for (int i = 0; i < 4; i++) {
                if ((mask & (1 << i)) == 0)
                    continue;
                shape = Shapes.or(shape, CatwalkShapes.rail(SIDES[i], 2, 16));
                collision = Shapes.or(collision, CatwalkShapes.rail(SIDES[i], 0, CatwalkShapes.RAIL_COLLISION));
            }
            SHAPES[mask] = shape.optimize();
            COLLISIONS[mask] = collision.optimize();
        }
    }

    public CatwalkBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any().setValue(WATERLOGGED, false);
        for (Direction d : SIDES)
            state = state.setValue(RAIL.get(d), false).setValue(LOCKED.get(d), false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
        for (Direction d : SIDES)
            builder.add(RAIL.get(d), LOCKED.get(d));
    }

    /** Whether the side `d` of a catwalk at `pos` wants an automatic railing. */
    static boolean wantsRail(BlockGetter level, BlockPos pos, Direction d) {
        BlockPos np = pos.relative(d);
        BlockState n = level.getBlockState(np);
        if (n.getBlock() instanceof CatwalkBlock)
            return false;
        if (n.getBlock() instanceof CatwalkStairsBlock)
            // a stair rising towards this catwalk stands against it: closed; any other stair is a low end or a side: open
            return n.getValue(CatwalkStairsBlock.FACING) == d.getOpposite();
        // the top end of a stair one block lower on that side opens onto this catwalk
        BlockState below = level.getBlockState(np.below());
        if (below.getBlock() instanceof CatwalkStairsBlock && below.getValue(CatwalkStairsBlock.FACING) == d.getOpposite())
            return false;
        return !n.isFaceSturdy(level, np, d.getOpposite());
    }

    /** Recomputes the automatic (unlocked) railings of the catwalk at `pos`, if there is one. */
    static void refresh(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CatwalkBlock))
            return;
        BlockState next = state;
        for (Direction d : SIDES)
            if (!state.getValue(LOCKED.get(d)))
                next = next.setValue(RAIL.get(d), wantsRail(level, pos, d));
        if (next != state)
            level.setBlock(pos, next, 2);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = defaultBlockState()
            .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
        for (Direction d : SIDES)
            state = state.setValue(RAIL.get(d), wantsRail(level, pos, d));
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (dir.getAxis().isHorizontal() && !state.getValue(LOCKED.get(dir)))
            state = state.setValue(RAIL.get(dir), wantsRail(level, pos, dir));
        return state;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction side = nearestSide(context.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ()));
        BlockState next;
        if (state.getValue(LOCKED.get(side)))
            next = state.setValue(LOCKED.get(side), false).setValue(RAIL.get(side), wantsRail(level, pos, side));
        else
            next = state.setValue(LOCKED.get(side), true).setValue(RAIL.get(side), !state.getValue(RAIL.get(side)));
        if (!level.isClientSide) {
            level.setBlock(pos, next, 3);
            IWrenchable.playRotateSound(level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    /** The horizontal side of the block closest to a hit position given in block-local coordinates. */
    static Direction nearestSide(Vec3 hit) {
        Direction best = Direction.NORTH;
        double bestDist = hit.z;
        if (1 - hit.x < bestDist) {
            best = Direction.EAST;
            bestDist = 1 - hit.x;
        }
        if (1 - hit.z < bestDist) {
            best = Direction.SOUTH;
            bestDist = 1 - hit.z;
        }
        if (hit.x < bestDist)
            best = Direction.WEST;
        return best;
    }

    private static int mask(BlockState state) {
        int mask = 0;
        for (int i = 0; i < 4; i++)
            if (state.getValue(RAIL.get(SIDES[i])))
                mask |= 1 << i;
        return mask;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[mask(state)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISIONS[mask(state)];
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return !state.getValue(WATERLOGGED);
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
