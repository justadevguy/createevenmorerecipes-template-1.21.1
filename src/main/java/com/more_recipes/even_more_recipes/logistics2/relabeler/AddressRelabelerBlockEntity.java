package com.more_recipes.even_more_recipes.logistics2.relabeler;

import java.util.List;

import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.inline.TaggedFilteringBehaviour;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rewrites the address of every package that passes. Two Package Filter slots (create the filters with Create's
 * Package Filter; its screen has the address box with suggestions): "from" on the left side face (which packages;
 * empty = all, a blank filter = packages without an address) and "to" on the right (the new address; empty = no rule,
 * a blank filter = clear the address). The scroll value on top picks replace / prefix / suffix. Powered by redstone it
 * passes packages unchanged. Other items pass through untouched.
 */
public class AddressRelabelerBlockEntity extends InlineBlockEntity {

    private static final BehaviourType<TaggedFilteringBehaviour> FROM = new BehaviourType<>("relabeler_from");
    private static final BehaviourType<TaggedFilteringBehaviour> TO = new BehaviourType<>("relabeler_to");

    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private TaggedFilteringBehaviour from;
    private TaggedFilteringBehaviour to;
    private ScrollOptionBehaviour<RelabelMode> mode;

    public AddressRelabelerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        from = new TaggedFilteringBehaviour(this, new CenteredSideValueBoxTransform((state, face) -> face == left(state)), FROM, "From");
        from.setLabel(Component.translatable("createevenmorerecipes.address_relabeler.from"));
        behaviours.add(from);

        to = new TaggedFilteringBehaviour(this, new CenteredSideValueBoxTransform((state, face) -> face == right(state)), TO, "To");
        to.setLabel(Component.translatable("createevenmorerecipes.address_relabeler.to"));
        behaviours.add(to);

        mode = new ScrollOptionBehaviour<>(RelabelMode.class, Component.translatable("createevenmorerecipes.address_relabeler.mode"),
            this, new CenteredSideValueBoxTransform((state, face) -> face == Direction.UP));
        behaviours.add(mode);
    }

    private static Direction left(BlockState state) {
        return state.getValue(HorizontalDirectionalBlock.FACING).getCounterClockWise();
    }

    private static Direction right(BlockState state) {
        return state.getValue(HorizontalDirectionalBlock.FACING).getClockWise();
    }

    public RelabelMode mode() {
        return mode == null ? RelabelMode.REPLACE : mode.get();
    }

    public TaggedFilteringBehaviour fromFilter() {
        return from;
    }

    public TaggedFilteringBehaviour toFilter() {
        return to;
    }

    /** The package with its new address, or the package itself when the rule does not apply. */
    @Override
    protected ItemStack process(ItemStack stack) {
        if (from == null || to == null || !PackageItem.isPackage(stack) || !to.isSet() || level.hasNeighborSignal(worldPosition))
            return stack;
        String address = PackageItem.getAddress(stack);
        if (from.isSet() && !AddressRules.matches(from.pattern(), address))
            return stack;
        String newAddress = AddressRules.rewrite(address, from.isSet() ? from.pattern() : "*", to.pattern(), mode());
        if (newAddress.equals(address))
            return stack;
        ItemStack copy = stack.copy();
        if (newAddress.isBlank())
            PackageItem.clearAddress(copy);
        else
            PackageItem.addAddress(copy, newAddress);
        return copy;
    }
}
