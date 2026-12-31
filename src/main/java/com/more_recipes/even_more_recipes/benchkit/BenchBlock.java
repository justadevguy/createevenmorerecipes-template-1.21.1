package com.more_recipes.even_more_recipes.benchkit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Right-click to lay an ingredient on it, again (empty hand, or the tool) to work it; sneak with an empty hand to take back. */
public class BenchBlock extends HorizontalFacingBlock implements EntityBlock {

    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 14, 16);

    private final BenchSpec spec;
    private final Supplier<BlockEntityType<BenchBlockEntity>> type;

    public BenchBlock(Properties properties, BenchSpec spec, Supplier<BlockEntityType<BenchBlockEntity>> type) {
        super(properties);
        this.spec = spec;
        this.type = type;
    }

    public BenchSpec spec() {
        return spec;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return type.get().create(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof BenchBlockEntity bench))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        boolean tool = bench.isTool(stack);
        if (!tool && !bench.takes(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            if (tool)
                bench.work(player, stack);
            else
                bench.lay(player, stack);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof BenchBlockEntity bench))
            return InteractionResult.PASS;
        if (player.isSecondaryUseActive())
            bench.takeBack(player);
        else
            bench.work(player, ItemStack.EMPTY);
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof BenchBlockEntity bench)
            for (ItemStack stack : bench.items())
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        super.onRemove(state, level, pos, newState, moving);
    }
}
