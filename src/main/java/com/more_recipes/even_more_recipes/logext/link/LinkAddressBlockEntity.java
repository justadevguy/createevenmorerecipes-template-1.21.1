package com.more_recipes.even_more_recipes.logext.link;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.more_recipes.even_more_recipes.logistics_node.AddressFilter;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.logistics.box.PackageItem;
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
 * Link Address: the Stock Link only answers requests whose address matches the ghost slot: a Package Filter (its address,
 * with Create's wildcards) or a Logistics Filter (allow or block lists, like a Logistics Node). Anything else in the slot, or
 * an empty slot, answers every address. It only guards what the link sends; what it offers is unchanged.
 */
public class LinkAddressBlockEntity extends LinkExtBlockEntity {

    private FilteringBehaviour filtering;

    public LinkAddressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

    /** Whether the slot holds something that can judge an address. */
    private static boolean judges(ItemStack filter) {
        if (filter.isEmpty())
            return false;
        if (AllItems.PACKAGE_FILTER.isIn(filter))
            return !PackageItem.getAddress(filter).isEmpty();
        return !AddressFilter.of(filter).isEmpty();
    }

    @Override
    public boolean isAddressFilter() {
        return judges(filter());
    }

    @Override
    public boolean addressAllows(String address) {
        ItemStack filter = filter();
        if (!judges(filter))
            return true;
        if (AllItems.PACKAGE_FILTER.isIn(filter))
            return PackageItem.matchAddress(address, PackageItem.getAddress(filter));
        return AddressFilter.of(filter).allows(address);
    }

    private Component text() {
        ItemStack filter = filter();
        if (!judges(filter))
            return Component.translatable(KEY + "address.any");
        if (AllItems.PACKAGE_FILTER.isIn(filter))
            return Component.translatable(KEY + "address.only", PackageItem.getAddress(filter));
        return Component.translatable(KEY + "address.list", filter.getHoverName());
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
