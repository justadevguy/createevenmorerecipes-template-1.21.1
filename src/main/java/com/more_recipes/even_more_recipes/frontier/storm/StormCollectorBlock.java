package com.more_recipes.even_more_recipes.frontier.storm;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Storm Collector (see {@link StormCollectorBlockEntity}): a copper coil drum on a casing base with a contact on
 * top for a Lightning Rod. {@code CHARGE_LEVEL} (0 to 4, the glowing bars of its window) follows the stored charge.
 * An item click puts the item in the input slot, an empty-handed click takes the output (or else the input back). It
 * is a comparator source: {@code charge / 4000 x 15}.
 */
public class StormCollectorBlock extends Block implements IBE<StormCollectorBlockEntity>, IWrenchable {

    public static final IntegerProperty CHARGE_LEVEL = IntegerProperty.create("charge_level", 0, 4);

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    public StormCollectorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CHARGE_LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(CHARGE_LEVEL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        boolean[] inserted = {false};
        withBlockEntityDo(level, pos, collector -> {
            ItemStack rest = collector.itemHandler().insertItem(StormCollectorBlockEntity.INPUT, stack.copy(), false);
            if (rest.getCount() != stack.getCount()) {
                inserted[0] = true;
                if (!player.getAbilities().instabuild)
                    stack.setCount(rest.getCount());
            }
        });
        if (!inserted[0])
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        level.playSound(null, pos, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 0.5f, 1.4f);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, collector -> {
            // The output first; with nothing there, the input back.
            ItemStack taken = collector.takeStack(StormCollectorBlockEntity.OUTPUT);
            if (taken.isEmpty())
                taken = collector.takeStack(StormCollectorBlockEntity.INPUT);
            if (!taken.isEmpty())
                ItemHandlerHelper.giveItemToPlayer(player, taken);
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** {@code charge / 4000 x 15}. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(StormCollectorBlockEntity::signal).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<StormCollectorBlockEntity> getBlockEntityClass() {
        return StormCollectorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StormCollectorBlockEntity> getBlockEntityType() {
        return StormCollectors.STORM_COLLECTOR_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
