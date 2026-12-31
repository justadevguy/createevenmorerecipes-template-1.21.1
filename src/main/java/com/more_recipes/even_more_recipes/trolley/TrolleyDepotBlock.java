package com.more_recipes.even_more_recipes.trolley;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Trolley Depot: stores up to {@value TrolleyDepotBlockEntity#CAPACITY} trolleys (click one in; an empty hand takes
 * the last out) and sends them out. A wrench click switches Manual (a redstone pulse sends the first trolley to the
 * nearest station that takes it) and Auto (it keeps sending its empty trolleys to Load stations that have something
 * waiting). It is where a line ends, so trolleys reach it through a rail branch.
 */
public class TrolleyDepotBlock extends RailPartBlock<TrolleyDepotBlockEntity> {

    public static final BooleanProperty AUTO = BooleanProperty.create("auto");
    private static final VoxelShape CORE = Block.box(2, 2, 2, 14, 14, 14);

    public TrolleyDepotBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AUTO, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AUTO);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof TrolleyItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        TrolleyDepotBlockEntity depot = getBlockEntity(level, pos);
        if (depot == null || !depot.hasRoom())
            return ItemInteractionResult.FAIL;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        depot.store(stack.copy());
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        TrolleyDepotBlockEntity depot = getBlockEntity(level, pos);
        if (depot == null || depot.isEmptyDepot())
            return InteractionResult.PASS;
        if (!level.isClientSide)
            player.getInventory().placeItemBackInInventory(depot.takeLast());
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(AUTO, !state.getValue(AUTO)));
            withBlockEntityDo(level, pos, PneumaticNodeBlockEntity::invalidateNetwork);
            IWrenchable.playRotateSound(level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: how full the depot is (15 at {@value TrolleyDepotBlockEntity#CAPACITY} trolleys). */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(TrolleyDepotBlockEntity::comparatorOutput).orElse(0);
    }

    @Override
    public Class<TrolleyDepotBlockEntity> getBlockEntityClass() {
        return TrolleyDepotBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TrolleyDepotBlockEntity> getBlockEntityType() {
        return Trolleys.DEPOT_BE.get();
    }
}
