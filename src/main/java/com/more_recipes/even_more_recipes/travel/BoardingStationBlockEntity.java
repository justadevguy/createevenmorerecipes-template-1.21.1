package com.more_recipes.even_more_recipes.travel;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.trolley.RailPartBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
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
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A rail part riders board at. Its name is the address of the Package Filter on top; it keeps up to {@link #CAPACITY}
 * spare seats to lend (and to send to other stations when a Rider Call Button is pressed). Trolleys run through it.
 */
public class BoardingStationBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 8;

    private FilteringBehaviour filtering;
    private final List<ItemStack> seats = new ArrayList<>();
    private String lastDestination = "";

    public BoardingStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .withPredicate(stack -> stack.getItem() instanceof PackageFilterItem);
        behaviours.add(filtering);
    }

    /** The filter's address, or the block's position when it has none. */
    public String stationName() {
        if (filtering != null && !filtering.getFilter().isEmpty()) {
            String address = PackageItem.getAddress(filtering.getFilter());
            if (!address.isEmpty())
                return address;
        }
        return worldPosition.getX() + ", " + worldPosition.getY() + ", " + worldPosition.getZ();
    }

    public String lastDestination() {
        return lastDestination;
    }

    public int seatCount() {
        return seats.size();
    }

    /** The next seat to hand out, without taking it. */
    public ItemStack peek() {
        return seats.isEmpty() ? ItemStack.EMPTY : seats.get(seats.size() - 1);
    }

    public ItemStack take() {
        if (seats.isEmpty())
            return ItemStack.EMPTY;
        ItemStack stack = seats.remove(seats.size() - 1);
        notifyUpdate();
        return stack;
    }

    /** Puts one seat away; returns what did not fit. */
    public ItemStack add(ItemStack stack) {
        if (seats.size() >= CAPACITY || !(stack.getItem() instanceof RiderSeatItem))
            return stack;
        seats.add(stack.split(1));
        notifyUpdate();
        return stack;
    }

    /** A player stocks the station with the seat in hand. */
    void store(ItemStack held, ServerPlayer player) {
        if (seats.size() >= CAPACITY) {
            Rides.say(player, "station_full");
            return;
        }
        add(held);
        Rides.say(player, "stored", seats.size(), CAPACITY);
    }

    void giveTo(Player player) {
        ItemStack stack = take();
        if (!stack.isEmpty())
            player.getInventory().placeItemBackInInventory(stack);
    }

    void departed(BlockPos destination) {
        if (level != null && level.getBlockEntity(destination) instanceof BoardingStationBlockEntity other) {
            lastDestination = other.stationName();
            notifyUpdate();
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null)
            for (ItemStack stack : seats)
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
        seats.clear();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        ListTag list = new ListTag();
        for (ItemStack stack : seats)
            list.add(stack.save(registries));
        tag.put("Seats", list);
        tag.putString("LastDestination", lastDestination);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        seats.clear();
        for (Tag entry : tag.getList("Seats", Tag.TAG_COMPOUND))
            ItemStack.parse(registries, entry).ifPresent(seats::add);
        lastDestination = tag.getString("LastDestination");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.travel.goggle_name", stationName())));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.travel.goggle_seats",
            seats.size(), CAPACITY)).withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
