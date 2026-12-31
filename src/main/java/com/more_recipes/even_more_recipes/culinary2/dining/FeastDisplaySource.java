package com.more_recipes.even_more_recipes.culinary2.dining;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a Display Link on a placed Feast shows: the servings left. A Feast has no block entity, so the source reads the block state of
 * the linked position; it refreshes once a second.
 */
public class FeastDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        BlockState state = context.level().getBlockState(context.getSourcePos());
        if (!state.hasProperty(FeastBlock.SERVINGS))
            return EMPTY;
        return List.of(Component.translatable("createevenmorerecipes.display_source.feast.servings",
            state.getValue(FeastBlock.SERVINGS), FeastBlock.MAX_SERVINGS));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
