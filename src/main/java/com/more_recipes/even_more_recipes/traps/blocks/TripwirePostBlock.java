package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapOwnerBlockEntity;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Heavy-duty Tripwire Post: detects non-whitelisted entities crossing a 12-block beam in front of it
 * and emits a full 15-strength Redstone signal.
 */
public class TripwirePostBlock extends Block implements EntityBlock, IWrenchable, DisarmableTrap {

    public static final BooleanProperty ARMED = BooleanProperty.create("armed");
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 14, 11);

    public final TrapTier tier;

    public TripwirePostBlock(TrapTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(ARMED, true)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, ARMED, POWERED);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, HorizontalDirectionalBlock.FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, HorizontalDirectionalBlock.FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && state.getValue(ARMED)) {
            level.scheduleTick(pos, this, 5);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        TrapBlockHelper.onTrapPlaced(level, pos, placer);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TrapOwnerBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isArmed(BlockState state) {
        return state.getValue(ARMED);
    }

    @Override
    public boolean disarmWithCutters(BlockState state, Level level, BlockPos pos, @Nullable Player player) {
        if (!state.getValue(ARMED)) {
            return false;
        }
        level.setBlock(pos, state.setValue(ARMED, false).setValue(POWERED, false), Block.UPDATE_ALL);
        if (player != null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.traps.disarmed"), true);
        }
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(ARMED) && stack.isEmpty()) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(ARMED, true), Block.UPDATE_ALL);
                level.scheduleTick(pos, this, 5);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, 1.3f);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.traps.rearmed"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return TrapBlockHelper.handleCommonUse(level, pos, player, stack, tier);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ARMED)) {
            return;
        }
        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
        int range = 12;
        AABB beam = new AABB(pos).expandTowards(facing.getStepX() * range, 0.5, facing.getStepZ() * range);
        boolean tripped = false;
        for (Entity e : level.getEntities(null, beam)) { // perf-ok: scheduled block tick every 5t
            if (TrapBlockHelper.shouldTrigger(level, pos, e)) {
                tripped = true;
                break;
            }
        }
        if (tripped != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, tripped), Block.UPDATE_ALL);
            level.updateNeighborsAt(pos, this);
        }
        level.scheduleTick(pos, this, 5);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }
}
