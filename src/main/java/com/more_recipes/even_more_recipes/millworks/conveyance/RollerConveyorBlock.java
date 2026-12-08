package com.more_recipes.even_more_recipes.millworks.conveyance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A half-height Cast Iron Roller Conveyor: whatever stands on it (players, mobs, item entities) is carried along FACING at
 * {@link #SPEED} blocks per tick. The movement is applied in {@code stepOn}, which the game calls for the entity on top (every
 * tick for anything moving), so nothing is scanned. An item entity reaching the front edge goes into the inventory in front, if
 * there is one. {@link PoweredRollerConveyorBlock} shares {@link #carry}.
 */
public class RollerConveyorBlock extends Block {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Blocks per tick (quoted in the lang text). */
    public static final double SPEED = 0.1;
    public static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 8, 16);
    /** How far past the centre (in blocks) an item must be to try the inventory in front. */
    private static final double EDGE = 0.28;

    public RollerConveyorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        carry(level, pos, entity, state.getValue(FACING), SPEED);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** Pushes {@code entity} along {@code dir} at {@code speed} blocks per tick, and feeds item entities at the edge. */
    public static void carry(Level level, BlockPos pos, Entity entity, Direction dir, double speed) {
        if (speed <= 0 || entity.isSpectator())
            return;
        Vec3 motion = entity.getDeltaMovement();
        double sx = dir.getStepX(), sz = dir.getStepZ();
        double along = motion.x * sx + motion.z * sz;
        if (entity instanceof LivingEntity) {
            // Ground friction keeps a walking entity near 0.55 of what we add; top up towards the belt speed.
            if (along < speed)
                entity.setDeltaMovement(motion.x + sx * Math.min(speed - along, speed * 0.8), motion.y,
                    motion.z + sz * Math.min(speed - along, speed * 0.8));
            return;
        }
        // Everything else (item entities, minecarts, falling blocks): ride at belt speed, drift sideways to the centre line.
        double lx = (pos.getX() + 0.5 - entity.getX()) * Math.abs(sz) * 0.1;
        double lz = (pos.getZ() + 0.5 - entity.getZ()) * Math.abs(sx) * 0.1;
        entity.setDeltaMovement(sx * speed + lx + (sz != 0 ? motion.x * 0.5 : 0), motion.y,
            sz * speed + lz + (sx != 0 ? motion.z * 0.5 : 0));
        if (level.isClientSide || !(entity instanceof ItemEntity item) || !item.isAlive())
            return;
        double rel = (entity.getX() - (pos.getX() + 0.5)) * sx + (entity.getZ() - (pos.getZ() + 0.5)) * sz;
        if (rel < EDGE)
            return;
        IItemHandler inv = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(dir), dir.getOpposite());
        if (inv == null)
            return;
        ItemStack stack = item.getItem();
        ItemStack rest = ItemHandlerHelper.insertItemStacked(inv, stack, false);
        if (rest.isEmpty())
            item.discard();
        else if (rest.getCount() != stack.getCount())
            item.setItem(rest);
    }
}
