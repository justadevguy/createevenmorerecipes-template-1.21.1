package com.more_recipes.even_more_recipes.logistics2.orders;

import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlockEntity;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The reader's network ({@code Freq}, from the tuned item like the Stock Sensor), its mode and the last result. The
 * order is sent after the slip has been accepted by whatever is in front, so a blocked line never sends twice.
 */
public class OrderReaderBlockEntity extends InlineBlockEntity implements IHaveGoggleInformation {

    private UUID network;
    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private ScrollOptionBehaviour<ReaderMode> mode;
    private OrderSlips.Result last;
    private int signal;

    public OrderReaderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        network = UUID.randomUUID();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        mode = new ScrollOptionBehaviour<>(ReaderMode.class, Component.translatable("createevenmorerecipes.order_reader.mode"), this,
            new CenteredSideValueBoxTransform((state, face) -> face == Direction.UP));
        behaviours.add(mode);
    }

    public UUID network() {
        return network;
    }

    public int signal() {
        return signal;
    }

    @Override
    protected boolean accepts(ItemStack stack) {
        return OrderSlips.isSlip(stack);
    }

    @Override
    protected void passed(ItemStack in, ItemStack out) {
        read(in);
    }

    /** A player used a slip on the reader: read it, keep it. */
    void readBy(Player player, ItemStack slip) {
        OrderSlips.Result result = read(slip);
        player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_reader." + result.name().toLowerCase())
            .withStyle(result == OrderSlips.Result.NOT_IN_STOCK || result == OrderSlips.Result.EMPTY ? ChatFormatting.RED : ChatFormatting.GOLD), true);
    }

    private OrderSlips.Result read(ItemStack slip) {
        OrderSlipData data = OrderSlips.data(slip);
        OrderSlips.Result result = data == null ? OrderSlips.Result.EMPTY
            : OrderSlips.send(network, data, mode() == ReaderMode.PARTIAL, RequestType.REDSTONE);
        last = result;
        int newSignal = switch (result) {
            case SENT -> 15;
            case SENT_PARTIAL -> 5;
            case NOT_IN_STOCK -> 1;
            case EMPTY -> 0;
        };
        boolean ok = result == OrderSlips.Result.SENT || result == OrderSlips.Result.SENT_PARTIAL;
        if (ok)
            AllSoundEvents.STOCK_TICKER_REQUEST.playOnServer(level, worldPosition);
        else if (result == OrderSlips.Result.NOT_IN_STOCK)
            AllSoundEvents.DENY.playOnServer(level, worldPosition);
        if (newSignal != signal) {
            signal = newSignal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        notifyUpdate();
        return result;
    }

    public ReaderMode mode() {
        return mode == null ? ReaderMode.ALL_OR_NOTHING : mode.get();
    }

    @Nullable
    public OrderSlips.Result last() {
        return last;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putUUID("Freq", network);
        tag.putInt("Signal", signal);
        tag.putInt("Last", last == null ? -1 : last.ordinal());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.hasUUID("Freq"))
            network = tag.getUUID("Freq");
        signal = tag.getInt("Signal");
        int ordinal = tag.getInt("Last");
        last = ordinal >= 0 && ordinal < OrderSlips.Result.values().length ? OrderSlips.Result.values()[ordinal] : null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.order_reader")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.order_reader.goggles.mode",
            Component.translatable(mode().getTranslationKey()).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY)));
        if (last != null)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.order_reader.goggles.last",
                Component.translatable("message.createevenmorerecipes.order_reader." + last.name().toLowerCase()).withStyle(ChatFormatting.GOLD))
                .withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
