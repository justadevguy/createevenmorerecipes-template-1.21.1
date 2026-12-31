package com.more_recipes.even_more_recipes.logext.link;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Link Filter: a ghost filter slot on the plate. The Stock Link only offers and sends what the filter lets through (Create's
 * item, list and attribute filters all work). An empty filter answers for everything; several Link Filters add up.
 */
public class LinkFilterBlockEntity extends LinkExtBlockEntity {

    private FilteringBehaviour filtering;

    public LinkFilterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new VaultFilterBlockEntity.PlateSlot());
        behaviours.add(filtering);
    }

    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    @Override
    public boolean isItemFilter() {
        return !filter().isEmpty();
    }

    @Override
    public boolean filterAccepts(ItemStack stack) {
        return filtering == null || filtering.test(stack);
    }

    private Component text() {
        ItemStack filter = filter();
        return filter.isEmpty() ? Component.translatable(KEY + "linkfilter.any")
            : Component.translatable(KEY + "linkfilter.item", filter.getHoverName());
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.empty().append(text()));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.empty().append(text()), ChatFormatting.GREEN));
    }
}
