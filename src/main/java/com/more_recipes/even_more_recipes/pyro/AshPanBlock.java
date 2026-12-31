package com.more_recipes.even_more_recipes.pyro;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** The Ash Pan: a low iron tray that catches the ash and soot of the burner standing on it. Right-click empties it. */
public class AshPanBlock extends Block implements EntityBlock {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 5, 16);

    public AshPanBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof AshPanBlockEntity pan) {
            boolean any = false;
            for (int slot = 0; slot < pan.items().getSlots(); slot++) {
                ItemStack stack = pan.items().getStackInSlot(slot);
                if (stack.isEmpty())
                    continue;
                pan.items().setStackInSlot(slot, ItemStack.EMPTY);
                ItemHandlerHelper.giveItemToPlayer(player, stack);
                any = true;
            }
            if (any)
                pan.sync();
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof AshPanBlockEntity pan)
            for (int slot = 0; slot < pan.items().getSlots(); slot++)
                Block.popResource(level, pos, pan.items().getStackInSlot(slot));
        super.onRemove(state, level, pos, newState, moving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AshPanBlockEntity(Pyro.ASH_PAN_BE.get(), pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != Pyro.ASH_PAN_BE.get() ? null : (lvl, pos, st, be) -> ((AshPanBlockEntity) be).serverTick();
    }
}
