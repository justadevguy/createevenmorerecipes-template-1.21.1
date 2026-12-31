package com.more_recipes.even_more_recipes.trades.fine;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Locked Gate (chat 8, Locksmith's Bench): a 4 pixel thick iron gate, along X or Z. Without a lock it opens and closes with a
 * click. Right-click it with an unbound Brass Key and a fresh lock number binds to both; after that only a key with that number opens
 * it (sneak with the key removes the lock). It does not stop a pickaxe: it is a door, not a vault.
 */
public class LockedGateBlock extends Block implements IBE<LockedGateBlockEntity> {

    public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    private static final VoxelShape CLOSED_X = Block.box(0, 0, 6, 16, 16, 10);
    private static final VoxelShape CLOSED_Z = Block.box(6, 0, 0, 10, 16, 16);
    private static final VoxelShape OPEN_X = Shapes.or(Block.box(0, 0, 6, 2, 16, 10), Block.box(14, 0, 6, 16, 16, 10));
    private static final VoxelShape OPEN_Z = Shapes.or(Block.box(6, 0, 0, 10, 16, 2), Block.box(6, 0, 14, 10, 16, 16));

    public LockedGateBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Axis.X).setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, OPEN);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.axis(state, AXIS, rotation);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean x = state.getValue(AXIS) == Axis.X;
        return state.getValue(OPEN) ? (x ? OPEN_X : OPEN_Z) : (x ? CLOSED_X : CLOSED_Z);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof BrassKeyItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof LockedGateBlockEntity be) {
            long gate = be.lock();
            long key = BrassKeyItem.lockOf(stack);
            if (gate == 0L && key == 0L) {
                long fresh = level.random.nextLong() | 1L;
                be.setLock(fresh);
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
                player.getInventory().placeItemBackInInventory(BrassKeyItem.bound(fresh));
                message(player, "createevenmorerecipes.locked_gate.bound", BrassKeyItem.label(fresh));
            } else if (gate == 0L) {
                toggle(level, pos, state);
            } else if (key == gate) {
                if (player.isShiftKeyDown()) {
                    be.setLock(0L);
                    message(player, "createevenmorerecipes.locked_gate.unlocked", "");
                } else {
                    toggle(level, pos, state);
                }
            } else {
                message(player, "createevenmorerecipes.locked_gate.wrong_key", "");
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof LockedGateBlockEntity be) {
            if (be.lock() == 0L)
                toggle(level, pos, state);
            else
                message(player, "createevenmorerecipes.locked_gate.locked", "");
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void toggle(Level level, BlockPos pos, BlockState state) {
        boolean open = !state.getValue(OPEN);
        level.setBlock(pos, state.setValue(OPEN, open), 3);
        level.playSound(null, pos, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private static void message(Player player, String key, String arg) {
        player.displayClientMessage(Component.translatable(key, arg), true);
    }

    @Override
    public Class<LockedGateBlockEntity> getBlockEntityClass() {
        return LockedGateBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LockedGateBlockEntity> getBlockEntityType() {
        return Finecraft.LOCKED_GATE_BE.get();
    }
}
