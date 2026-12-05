package com.more_recipes.even_more_recipes.workshop.coke_oven;


import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A Coke Oven Valve: a shell block that stands in for a Coke Oven Bricks and hands the oven's tanks (and item
 * handler) to pipes, funnels and arms on its own faces. It finds its controller by itself (see
 * {@link CokeOvenValveBlockEntity}).
 */
public class CokeOvenValveBlock extends Block implements EntityBlock {

    private final boolean compressed;

    public CokeOvenValveBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return CokeOvens.valve(compressed).type().get().create(pos, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        CokeOvenStructure.pingControllers(level, pos, compressed);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        CokeOvenStructure.pingControllers(level, pos, compressed);
    }

    /** Hand-feeding works through the valve too. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof CokeOvenValveBlockEntity valve))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        CokeOvenBlockEntity oven = valve.controller();
        if (oven == null || !oven.canInsertStack(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack left = oven.insertInput(stack.copy(), false);
        if (left.getCount() == stack.getCount())
            return ItemInteractionResult.FAIL;
        if (!player.getAbilities().instabuild)
            stack.setCount(left.getCount());
        return ItemInteractionResult.SUCCESS;
    }
}
