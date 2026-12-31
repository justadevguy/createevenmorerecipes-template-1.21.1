package com.more_recipes.even_more_recipes.trades.crafts;

import com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTools;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Scythe: a Copper-tier hoe that, right-clicked on a ripe crop, cuts every ripe {@link CropBlock} in the 3x3 around it and
 * replants them (one durability per crop). On anything else it tills like a hoe. Only block positions are read, so Sable is fine.
 */
public class ScytheItem extends HoeItem {

    public static final int RADIUS = 1;

    public ScytheItem(Item.Properties properties) {
        super(CopperTools.TIER, properties.attributes(HoeItem.createAttributes(CopperTools.TIER, 2.0F, -2.6F)));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        BlockState clicked = level.getBlockState(origin);
        if (!(clicked.getBlock() instanceof CropBlock first) || !first.isMaxAge(clicked))
            return super.useOn(context);
        if (!level.isClientSide) {
            Player player = context.getPlayer();
            ItemStack stack = context.getItemInHand();
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-RADIUS, 0, -RADIUS), origin.offset(RADIUS, 0, RADIUS))) {
                BlockPos pos = p.immutable();
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
                    level.destroyBlock(pos, true, player);
                    level.setBlock(pos, crop.getStateForAge(0), 3);
                    if (player != null)
                        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
                    if (stack.isEmpty())
                        break;
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
