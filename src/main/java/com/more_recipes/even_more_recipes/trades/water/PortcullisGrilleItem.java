package com.more_recipes.even_more_recipes.trades.water;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;

/** The grille's item: sneaking with a stack on a Portcullis Winch reaches the winch, which takes the whole stack. */
public class PortcullisGrilleItem extends BlockItem {

    public PortcullisGrilleItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return level.getBlockState(pos).getBlock() instanceof PortcullisWinchBlock;
    }
}
