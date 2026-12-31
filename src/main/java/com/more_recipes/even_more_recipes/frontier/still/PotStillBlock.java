package com.more_recipes.even_more_recipes.frontier.still;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.simibubi.create.foundation.block.IBE;

import com.more_recipes.even_more_recipes.util.ItemStackLists;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Pot Still and Compressed Pot Still: a copper pot on a casing base with a swan-neck pipe that points the way it
 * faces (visual only). It sits on a heater and needs no shaft. An empty-handed click takes everything in the item
 * output buffer; everything else goes through the capabilities (pipes, arms).
 */
public class PotStillBlock extends Block implements IBE<PotStillBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private final FrontierTier tier;

    public PotStillBlock(Properties properties, FrontierTier tier) {
        super(properties);
        this.tier = tier;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public boolean isCompressed() {
        return tier.isCompressed();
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
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, still -> ItemStackLists.takeAll(still.outputInv, player));
        return ItemInteractionResult.SUCCESS;
    }

    /** The burner below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, PotStillBlockEntity::requestHeatScan);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<PotStillBlockEntity> getBlockEntityClass() {
        return PotStillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PotStillBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, switch (tier) {
            case BASE -> PotStills.STILL.type().get();
            case CALLOY -> PotStills.CALLOY_STILL.type().get();
            case COMPRESSED -> PotStills.COMPRESSED_STILL.type().get();
        });
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
