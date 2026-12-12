package com.more_recipes.even_more_recipes.millworks.conveyance;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.more_recipes.even_more_recipes.transport.chute.TierChuteBlock;

import net.minecraft.world.level.block.state.BlockState;

/** The Steel tier of the metal chutes (Millworks M7b; the other tiers live in {@code transport/}). */
public class SteelChuteBlock extends TierChuteBlock {

    public SteelChuteBlock(Properties properties) {
        super(properties, TransportTier.STEEL, Conveyance.STEEL_CHUTE_BE);
    }

    public static boolean isSteelChute(BlockState state) {
        return state.getBlock() instanceof SteelChuteBlock;
    }
}
