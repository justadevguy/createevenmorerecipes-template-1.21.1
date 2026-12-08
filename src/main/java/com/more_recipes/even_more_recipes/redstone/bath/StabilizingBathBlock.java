package com.more_recipes.even_more_recipes.redstone.bath;

import java.util.function.Supplier;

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
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Stabilizing Bath (see {@link StabilizingBathBlockEntity}): an open steel tub. Clicking with a part it can use
 * dips it in; an empty hand takes the finished part.
 */
public class StabilizingBathBlock extends Block implements IBE<StabilizingBathBlockEntity>, IWrenchable {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

    private final Supplier<? extends BlockEntityType<? extends StabilizingBathBlockEntity>> type;

    public StabilizingBathBlock(Properties properties) {
        this(properties, () -> StabilizingBaths.BATH_BE.get());
    }

    /** A tier of the bath: the same block under its own block entity type. */
    public StabilizingBathBlock(Properties properties, Supplier<? extends BlockEntityType<? extends StabilizingBathBlockEntity>> type) {
        super(properties);
        this.type = type;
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
        withBlockEntityDo(level, pos, bath -> {
            IItemHandler handler = bath.itemHandler(null);
            ItemStack rest = handler.insertItem(StabilizingBathBlockEntity.INPUT_SLOT, stack.copy(), false);
            if (rest.getCount() != stack.getCount()) {
                inserted[0] = true;
                if (!player.getAbilities().instabuild)
                    stack.setCount(rest.getCount());
            }
        });
        if (!inserted[0])
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.3f, 1.4f);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, bath -> {
            ItemStack out = bath.outputInv.getStackInSlot(0);
            if (out.isEmpty())
                return;
            player.getInventory().placeItemBackInInventory(out.copy());
            bath.outputInv.setStackInSlot(0, ItemStack.EMPTY);
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(StabilizingBathBlockEntity::comparatorSignal).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<StabilizingBathBlockEntity> getBlockEntityClass() {
        return StabilizingBathBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StabilizingBathBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
