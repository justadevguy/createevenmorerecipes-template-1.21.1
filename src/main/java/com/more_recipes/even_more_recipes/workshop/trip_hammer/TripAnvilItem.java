package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * The Trip Anvil item. Placed like any block, except that clicking a flat middle belt segment (without sneaking)
 * builds the anvil into the belt, the way a shaft goes into a belt ({@link TripAnvils#insert}). This runs in
 * {@code onItemUseFirst}, before the belt's own click handling.
 */
public class TripAnvilItem extends BlockItem {

    public TripAnvilItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown())
            return InteractionResult.PASS;
        if (!AllBlocks.BELT.has(level.getBlockState(pos)) || !TripAnvils.canHoldAnvil(level.getBlockState(pos)))
            return InteractionResult.PASS;
        BeltBlockEntity belt = BeltHelper.getSegmentBE(level, pos);
        if (belt == null || TripAnvils.hasAnvil(belt))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!TripAnvils.insert(belt))
            return InteractionResult.PASS;
        if (player == null || !player.isCreative())
            stack.shrink(1);
        return InteractionResult.SUCCESS;
    }
}
