package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.filter.PackageFilterItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An Addressed Station / Package Stop. Its Package Filter holds the station's address (a glob like a Tube Port's; empty
 * = a fallback that takes any addressed trolley no other station takes). A trolley's address is its name (anvil) or the
 * address of the first package in its cargo ({@link TrolleyItem#address}). In Unload mode it takes a trolley that has
 * cargo addressed to it and unloads only that cargo; the rest of the cargo stays and the trolley is sent on. A trolley it
 * does not take passes through ({@link #passThrough}). The Package Stop only loads and unloads packages.
 */
public class AddressedStationBlockEntity extends LoadingStationBlockEntity {

    private FilteringBehaviour filtering;
    private String lastAddress = "";

    public AddressedStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == filterSide(state)))
            .withPredicate(stack -> stack.getItem() instanceof PackageFilterItem)
            .withCallback(stack -> invalidateNetwork());
        behaviours.add(filtering);
    }

    static Direction filterSide(BlockState state) {
        Direction facing = state.getValue(LoadingStationBlock.FACING);
        return facing.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
    }

    public boolean packageStop() {
        return getBlockState().getBlock() instanceof AddressedStationBlock block && block.packageStop();
    }

    public boolean hasAddress() {
        return filtering != null && !filtering.getFilter().isEmpty();
    }

    /** The address pattern of the filter ("" for a blank filter or none). */
    public String address() {
        return hasAddress() ? PackageItem.getAddress(filtering.getFilter()) : "";
    }

    public String lastAddress() {
        return lastAddress;
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean isFallback() {
        return mode() == StationMode.UNLOAD && !hasAddress();
    }

    @Override
    protected boolean cargoAllowed(ItemStack stack) {
        return !packageStop() || PackageItem.isPackage(stack);
    }

    @Override
    protected boolean addressAccepted(ItemStack trolley) {
        return true;
    }

    @Override
    protected boolean unloadsHere(ItemStack trolley, ItemStack cargo) {
        if (!cargoAllowed(cargo))
            return false;
        String address = TrolleyItem.cargoAddress(trolley, cargo);
        if (hasAddress())
            return PackageItem.matchAddress(address, address());
        // A fallback takes anything addressed (a Package Stop also takes unaddressed packages: it is a plain package drop).
        return packageStop() || !address.isEmpty();
    }

    @Override
    protected boolean lockAllows(ItemStack trolley, ItemStack cargo) {
        String address = TrolleyItem.cargoAddress(trolley, cargo);
        return hasAddress() && !address.isEmpty() && PackageItem.matchAddress(address, address());
    }

    @Override
    protected void unloaded(ItemStack trolley, ItemStack cargo) {
        lastAddress = TrolleyItem.cargoAddress(trolley, cargo);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!lastAddress.isEmpty())
            tag.putString("LastAddress", lastAddress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        lastAddress = tag.getString("LastAddress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(hasAddress()
            ? Component.translatable("createevenmorerecipes.logistics2.tube.address", address())
            : Component.translatable("createevenmorerecipes.logistics2.tube.fallback")).withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
