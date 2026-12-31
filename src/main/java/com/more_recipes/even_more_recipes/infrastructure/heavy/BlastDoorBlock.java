package com.more_recipes.even_more_recipes.infrastructure.heavy;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * One of the nine parts of the Blast Door, a 3x3 steel door that slides sideways into the wall (see
 * {@code guide/systems/infrastructure.md}). PART is {@code column * 3 + row}: column 0 is the viewer's left (seen from the
 * front, the side FACING points to), row 0 the bottom; the bottom-middle part ({@link #CONTROLLER}) holds the block entity.
 * OPEN is the target state (empty collision when true), MOVING is set on all nine parts while the panel slides (the parts draw
 * nothing then and the controller's renderer draws the two halves).
 */
public class BlastDoorBlock extends Block implements EntityBlock, IWrenchable {

    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 8);
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING =
        HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty MOVING = BooleanProperty.create("moving");

    public static final int CONTROLLER = 3;
    /** Ticks the panel takes to open or close. */
    public static final int ANIMATION_TICKS = 20;

    private static final VoxelShape SLAB_Z = Block.box(0, 0, 5, 16, 16, 11);
    private static final VoxelShape SLAB_X = Block.box(5, 0, 0, 11, 16, 16);

    public BlastDoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART, CONTROLLER).setValue(FACING, Direction.NORTH)
            .setValue(OPEN, false).setValue(MOVING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, FACING, OPEN, MOVING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        // The column counts from the viewer's left, which a mirror swaps.
        int part = state.getValue(PART);
        return Rotations.facing(state, FACING, mirror).setValue(PART, mirror == Mirror.NONE ? part : (2 - part / 3) * 3 + part % 3);
    }

    /** The direction of the viewer's right, seen from the front. */
    private static Direction right(Direction facing) {
        return facing.getCounterClockWise();
    }

    public static BlockPos partPos(BlockPos controller, Direction facing, int part) {
        return controller.relative(right(facing), part / 3 - 1).above(part % 3);
    }

    public static BlockPos controllerPos(BlockPos pos, BlockState state) {
        int part = state.getValue(PART);
        return pos.relative(right(state.getValue(FACING)), -(part / 3 - 1)).below(part % 3);
    }

    // ---- placement and removal ----

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        Level level = context.getLevel();
        BlockPos controller = context.getClickedPos();
        for (int part = 0; part < 9; part++) {
            BlockPos pos = partPos(controller, facing, part);
            if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos))
                return null;
            if (part != CONTROLLER && !level.getBlockState(pos).canBeReplaced())
                return null;
        }
        return defaultBlockState().setValue(FACING, facing).setValue(PART, CONTROLLER);
    }

    private boolean isPart(BlockState state, Direction facing, int part) {
        return state.is(this) && state.getValue(PART) == part && state.getValue(FACING) == facing;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        if (level.isClientSide || newState.is(this))
            return;
        Direction facing = state.getValue(FACING);
        BlockPos controller = controllerPos(pos, state);
        // The first part to go (not the controller, whose loot table drops the door) drops the door; the rest follow silently.
        if (state.getValue(PART) != CONTROLLER && isPart(level.getBlockState(controller), facing, CONTROLLER))
            Block.popResource(level, pos, new ItemStack(asItem()));
        removeOthers(level, controller, facing, pos);
    }

    private void removeOthers(Level level, BlockPos controller, Direction facing, BlockPos except) {
        for (int part = 0; part < 9; part++) {
            BlockPos other = partPos(controller, facing, part);
            if (other.equals(except) || !isPart(level.getBlockState(other), facing, part))
                continue;
            level.setBlock(other, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && state.getValue(PART) != CONTROLLER) {
            // The controller's loot table drops the door only when it is the part that is broken, so drop it here.
            BlockPos controller = controllerPos(pos, state);
            BlockState controllerState = level.getBlockState(controller);
            if (isPart(controllerState, state.getValue(FACING), CONTROLLER) && !player.isCreative()
                && player.hasCorrectToolForDrops(state))
                Block.popResource(level, pos, new ItemStack(asItem()));
            // Remove the controller first: its cascade removes every other part without a second drop.
            level.setBlock(controller, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(asItem());
    }

    // ---- shape ----

    private static VoxelShape slab(BlockState state) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? SLAB_Z : SLAB_X;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return slab(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : slab(state);
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0f;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    // ---- opening, closing, locking ----

    /** Sets the target state of the whole door and starts the slide. Server side. */
    public static void setOpen(Level level, BlockPos controller, boolean open) {
        BlockState state = level.getBlockState(controller);
        if (!(state.getBlock() instanceof BlastDoorBlock) || state.getValue(PART) != CONTROLLER
            || state.getValue(OPEN) == open)
            return;
        Direction facing = state.getValue(FACING);
        for (int part = 0; part < 9; part++) {
            BlockPos pos = partPos(controller, facing, part);
            BlockState partState = level.getBlockState(pos);
            if (partState.getBlock() instanceof BlastDoorBlock)
                level.setBlock(pos, partState.setValue(OPEN, open).setValue(MOVING, true),
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        level.playSound(null, controller.above(), open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE,
            SoundSource.BLOCKS, 1.0f, 0.5f);
        level.gameEvent(null, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, controller);
    }

    /** Clears MOVING on the whole door once the slide is done. Server side. */
    static void finishMoving(Level level, BlockPos controller, Direction facing) {
        for (int part = 0; part < 9; part++) {
            BlockPos pos = partPos(controller, facing, part);
            BlockState partState = level.getBlockState(pos);
            if (partState.getBlock() instanceof BlastDoorBlock && partState.getValue(MOVING))
                level.setBlock(pos, partState.setValue(MOVING, false), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    @Nullable
    private BlastDoorBlockEntity controllerEntity(Level level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(controllerPos(pos, state)) instanceof BlastDoorBlockEntity be ? be : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        BlastDoorBlockEntity be = controllerEntity(level, pos, state);
        if (be == null)
            return InteractionResult.PASS;
        if (be.isLocked()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("createevenmorerecipes.blast_door.locked"), true);
                level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.5f, 1.8f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide)
            setOpen(level, be.getBlockPos(), !state.getValue(OPEN));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
                                   boolean isMoving) {
        if (level.isClientSide)
            return;
        BlastDoorBlockEntity be = controllerEntity(level, pos, state);
        if (be == null)
            return;
        Direction facing = state.getValue(FACING);
        boolean powered = false;
        for (int part = 0; part < 9 && !powered; part++)
            powered = level.hasNeighborSignal(partPos(be.getBlockPos(), facing, part));
        if (powered == be.isPowered())
            return;
        be.setPowered(powered);
        setOpen(level, be.getBlockPos(), powered);
    }

    // ---- wrench ----

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    /** Sneak + wrench on any part toggles the lock (instead of dismantling the door). */
    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        BlastDoorBlockEntity be = controllerEntity(level, context.getClickedPos(), state);
        if (be == null)
            return InteractionResult.PASS;
        boolean locked = !be.isLocked();
        be.setLocked(locked);
        if (locked && context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
            com.more_recipes.even_more_recipes.infrastructure.InfrastructureAdvancements.LOCKDOWN.get().trigger(serverPlayer);
        if (context.getPlayer() != null)
            context.getPlayer().displayClientMessage(Component.translatable(
                locked ? "createevenmorerecipes.blast_door.locking" : "createevenmorerecipes.blast_door.unlocking"), true);
        level.playSound(null, context.getClickedPos(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8f, 1.5f);
        return InteractionResult.SUCCESS;
    }

    // ---- block entity ----

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == CONTROLLER
            ? new BlastDoorBlockEntity(HeavySteel.BLAST_DOOR_BE.get(), pos, state) : null;
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != HeavySteel.BLAST_DOOR_BE.get() || state.getValue(PART) != CONTROLLER)
            return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<BlastDoorBlockEntity>) (lvl, pos, st, be) -> be.tick();
    }
}
