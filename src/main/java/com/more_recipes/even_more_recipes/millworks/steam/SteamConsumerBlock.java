package com.more_recipes.even_more_recipes.millworks.steam;

import com.more_recipes.even_more_recipes.millworks.api.SteamConsumers;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * Base of the Millworks steam consumers (Steam Hammer, Steam Turbine, and their Compressed tiers): a face-attached block
 * placed against a Create fluid tank (any tier) or the lower half of a Vertical Boiler, like Create's Steam Engine. It
 * is registered with {@link SteamConsumers}, so every boiler counts it as an attached engine and shares its steam.
 */
public abstract class SteamConsumerBlock extends FaceAttachedHorizontalDirectionalBlock {

    protected SteamConsumerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACE, AttachFace.WALL).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACE, FACING));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canAttach(level, pos, getConnectedDirection(state).getOpposite());
    }

    public static boolean canAttach(LevelReader level, BlockPos pos, Direction toward) {
        BlockState at = level.getBlockState(pos.relative(toward));
        return at.getBlock() instanceof FluidTankBlock
            || at.getBlock() instanceof VerticalBoilerBlock && at.getValue(VerticalBoilerBlock.HALF) == DoubleBlockHalf.LOWER;
    }

    /** The direction the block faces away from its tank (where a turbine's shaft or a hammer's head is). */
    public static Direction outward(BlockState state) {
        return getConnectedDirection(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        if (getConnectedDirection(state).getOpposite() == direction && !state.canSurvive(level, pos))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        FluidTankBlock.updateBoilerState(state, level, SteamConsumers.sourcePos(pos, state));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.hasBlockEntity() && (!state.is(newState.getBlock()) || !newState.hasBlockEntity()))
            level.removeBlockEntity(pos);
        FluidTankBlock.updateBoilerState(state, level, SteamConsumers.sourcePos(pos, state));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    // ---- Shapes ---------------------------------------------------------------------------------------------------

    /**
     * Boxes written for a block attached to the bottom with its outward direction up (x1, y1, z1, x2, y2, z2), turned to
     * every direction (the shapes are symmetric around the outward axis, so only that axis matters).
     */
    protected static Map<Direction, VoxelShape> shapesFacingUp(double[]... boxes) {
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values()) {
            VoxelShape shape = Shapes.empty();
            for (double[] b : boxes) {
                double x1 = b[0], y1 = b[1], z1 = b[2], x2 = b[3], y2 = b[4], z2 = b[5];
                shape = Shapes.or(shape, switch (d) {
                    case UP -> Block.box(x1, y1, z1, x2, y2, z2);
                    case DOWN -> Block.box(x1, 16 - y2, z1, x2, 16 - y1, z2);
                    case NORTH -> Block.box(x1, z1, 16 - y2, x2, z2, 16 - y1);
                    case SOUTH -> Block.box(x1, z1, y1, x2, z2, y2);
                    case EAST -> Block.box(y1, z1, x1, y2, z2, x2);
                    case WEST -> Block.box(16 - y2, z1, x1, 16 - y1, z2, x2);
                });
            }
            map.put(d, shape);
        }
        return map;
    }
}
