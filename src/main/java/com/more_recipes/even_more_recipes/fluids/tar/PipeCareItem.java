package com.more_recipes.even_more_recipes.fluids.tar;

import com.more_recipes.even_more_recipes.fluids.mechanics.CorrosionData;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidDecay;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Oakum (seals: clears a corroded or leaking pipe or tank) and Tar Coating (waterproofs: the block is safe from mild
 * corrosion until broken). One item per block.
 */
public class PipeCareItem extends Item {

    private final boolean coating;

    public PipeCareItem(Properties properties, boolean coating) {
        super(properties);
        this.coating = coating;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos pos = context.getClickedPos();
        if (!FluidDecay.handles(context.getLevel().getBlockState(pos).getBlock()))
            return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel level))
            return InteractionResult.SUCCESS;
        CorrosionData data = CorrosionData.get(level);
        if (coating ? data.isCoated(pos) || data.isPlated(pos) : data.stage(pos) == 0)
            return InteractionResult.FAIL;
        if (coating)
            data.coat(pos);
        else
            data.seal(pos);
        level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0f, 0.8f);
        if (context.getPlayer() != null)
            context.getPlayer().displayClientMessage(
                Component.translatable("createevenmorerecipes.tar." + (coating ? "coated" : "sealed")), true);
        context.getItemInHand().consume(1, context.getPlayer());
        return InteractionResult.CONSUME;
    }
}
