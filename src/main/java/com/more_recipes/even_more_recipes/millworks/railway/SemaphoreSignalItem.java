package com.more_recipes.even_more_recipes.millworks.railway;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.AllBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Click a Train Signal with the item to store its position (like a Display Link), then place the semaphore within
 * {@link SemaphoreSignalBlockEntity#MAX_RANGE} blocks of it. Clicking a placed semaphore with a bound item re-binds it.
 */
public class SemaphoreSignalItem extends BlockItem {

    private static final String TAG = "SemaphoreTarget";
    private static final String KEY = "createevenmorerecipes.millworks.semaphore_signal.";

    public SemaphoreSignalItem(SemaphoreSignalBlock block, Properties properties) {
        super(block, properties);
    }

    @Nullable
    private static BlockPos targetOf(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(TAG) ? BlockPos.of(data.copyTag().getLong(TAG)) : null;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (AllBlocks.TRACK_SIGNAL.has(state)) {
            if (!level.isClientSide) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putLong(TAG, pos.asLong()));
                if (player != null)
                    player.displayClientMessage(Component.translatable(KEY + "bound", pos.toShortString()), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        BlockPos target = targetOf(stack);
        if (target != null && state.is(RailWorks.SEMAPHORE_SIGNAL.get())) {
            if (!level.isClientSide) {
                BlockPos base = state.getValue(SemaphoreSignalBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
                bindMessage(player, level.getBlockEntity(base) instanceof SemaphoreSignalBlockEntity be && be.bind(target));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        BlockPos target = targetOf(context.getItemInHand());
        InteractionResult result = super.place(context);
        Level level = context.getLevel();
        if (result.consumesAction() && target != null && !level.isClientSide)
            bindMessage(context.getPlayer(),
                level.getBlockEntity(context.getClickedPos()) instanceof SemaphoreSignalBlockEntity be && be.bind(target));
        return result;
    }

    private static void bindMessage(@Nullable Player player, boolean ok) {
        if (player != null)
            player.displayClientMessage(Component.translatable(KEY + (ok ? "linked" : "too_far")), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BlockPos target = targetOf(stack);
        if (target != null)
            tooltip.add(Component.translatable(KEY + "bound", target.toShortString()));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
