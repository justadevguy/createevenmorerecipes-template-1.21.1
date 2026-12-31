package com.more_recipes.even_more_recipes.trolley;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Timetable Depot: a Trolley Depot with a slot for a Route Card (click with a card to put it in, an empty sneaking hand
 * takes it out) that stamps the card on every trolley it sends. Wrench: Manual (a redstone pulse sends), then Auto on a
 * clock of {@code TimetableDepotBlockEntity.CLOCKS} (1 s, 10 s, 1 min, 5 min), then Manual again.
 */
public class TimetableDepotBlock extends TrolleyDepotBlock {

    public TimetableDepotBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof RouteCardItem))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        TimetableDepotBlockEntity depot = getBlockEntity(level, pos) instanceof TimetableDepotBlockEntity timetable ? timetable : null;
        if (depot == null)
            return ItemInteractionResult.FAIL;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack previous = depot.swapCard(stack.copyWithCount(1));
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        if (!previous.isEmpty())
            player.getInventory().placeItemBackInInventory(previous);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty()
            && getBlockEntity(level, pos) instanceof TimetableDepotBlockEntity depot && depot.hasCard()) {
            if (!level.isClientSide)
                player.getInventory().placeItemBackInInventory(depot.swapCard(ItemStack.EMPTY));
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.isClientSide && getBlockEntity(level, pos) instanceof TimetableDepotBlockEntity depot) {
            level.setBlockAndUpdate(pos, state.setValue(AUTO, depot.nextClock(state.getValue(AUTO))));
            withBlockEntityDo(level, pos, PneumaticNodeBlockEntity::invalidateNetwork);
            IWrenchable.playRotateSound(level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntityType<? extends TrolleyDepotBlockEntity> getBlockEntityType() {
        return Trolleys.TIMETABLE_BE.get();
    }
}
