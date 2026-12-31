package com.more_recipes.even_more_recipes.logistics2.inline;

import com.simibubi.create.content.logistics.filter.PackageFilterItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * A filter slot that can live next to another one on the same block entity: Create's {@link FilteringBehaviour} has one
 * shared type and writes its fields straight into the block entity's tag, so two of them would overwrite each other.
 * This one has its own type and keeps its fields in a sub-tag. It only takes Create's Package Filter (the address).
 */
public class TaggedFilteringBehaviour extends FilteringBehaviour {

    private final BehaviourType<TaggedFilteringBehaviour> type;
    private final String key;

    public TaggedFilteringBehaviour(SmartBlockEntity be, ValueBoxTransform slot, BehaviourType<TaggedFilteringBehaviour> type, String key) {
        super(be, slot);
        this.type = type;
        this.key = key;
        withPredicate(stack -> stack.getItem() instanceof PackageFilterItem);
    }

    @Override
    public BehaviourType<?> getType() {
        return type;
    }

    @Override
    public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        CompoundTag sub = new CompoundTag();
        super.write(sub, registries, clientPacket);
        nbt.put(key, sub);
    }

    @Override
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(nbt.getCompound(key), registries, clientPacket);
    }

    /** Whether a Package Filter is set (an empty slot means "no rule"; a blank filter means the empty address). */
    public boolean isSet() {
        return !getFilter().isEmpty();
    }

    /** The address pattern of the Package Filter in the slot, "" for none. */
    public String pattern() {
        ItemStack filter = getFilter();
        return filter.getItem() instanceof PackageFilterItem ? com.simibubi.create.content.logistics.box.PackageItem.getAddress(filter) : "";
    }
}
