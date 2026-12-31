package com.more_recipes.even_more_recipes.linkkit;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.fluidindustry.plumbing.PlumbingText;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/** One end of a link: knows its partner; the sending end does the work. The ends may stand on different Sable contraptions. */
public class LinkEndBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int ITEM_INTERVAL = 8;
    private static final int CHECK_INTERVAL = 20;

    private final LinkSpec spec;
    private @Nullable BlockPos partner;
    private int lines; // this end's half of the line items: whichever end finds itself alone drops its own
    private boolean sending;
    private boolean moving;
    private int signal;

    public LinkEndBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        spec = ((LinkEndBlock) state.getBlock()).spec();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public LinkSpec spec() {
        return spec;
    }

    public @Nullable BlockPos partner() {
        return partner;
    }

    public boolean isSending() {
        return sending;
    }

    /** What the receiving end of a redstone link gives out. */
    public int signal() {
        return sending ? 0 : signal;
    }

    /** One of the two draws the line. */
    public boolean drawsLine() {
        return partner != null && spec.colour() >= 0 && worldPosition.asLong() < partner.asLong();
    }

    private Direction facing() {
        return getBlockState().getValue(LinkEndBlock.FACING);
    }

    /** The other end when it is loaded and points back here. */
    private @Nullable LinkEndBlockEntity other() {
        return partner != null && level != null && level.isLoaded(partner) && level.getBlockEntity(partner) instanceof LinkEndBlockEntity end
            && worldPosition.equals(end.partner) ? end : null;
    }

    /** Joins two free ends of the same kind; {@code from} sends. */
    public static void link(LinkEndBlockEntity from, LinkEndBlockEntity to, int lines) {
        from.partner = to.worldPosition;
        to.partner = from.worldPosition;
        from.lines = lines - lines / 2;
        to.lines = lines / 2;
        from.sending = true;
        to.sending = false;
        from.changed();
        to.changed();
    }

    /** Takes the line off both ends; its items drop here. */
    public void unlink() {
        if (partner == null || level == null || level.isClientSide)
            return;
        LinkEndBlockEntity other = other();
        int count = lines + (other == null ? 0 : other.lines);
        clear();
        if (other != null)
            other.clear();
        Item line = ((LinkEndBlock) getBlockState().getBlock()).line();
        for (; count > 0; count -= line.getDefaultMaxStackSize())
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                new ItemStack(line, Math.min(count, line.getDefaultMaxStackSize())));
    }

    private void clear() {
        partner = null;
        lines = 0;
        moving = false;
        setSignal(0);
        changed();
    }

    /** Turns the flow round: this end sends or receives, the other one does the opposite. */
    public void setSending(boolean send) {
        LinkEndBlockEntity other = other();
        if (partner != null && other == null)
            return;
        turn(send);
        if (other != null)
            other.turn(!send);
    }

    private void turn(boolean send) {
        sending = send;
        moving = false;
        signal = 0;
        changed();
        updateSignal();
    }

    private void setSignal(int now) {
        if (signal == now)
            return;
        signal = now;
        updateSignal();
    }

    private void updateSignal() {
        if (level != null && spec.carries() == LinkSpec.Carries.REDSTONE && !isRemoved())
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        setChanged();
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide)
            sendData();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || partner == null || !level.isLoaded(partner))
            return;
        boolean check = Math.floorMod(level.getGameTime() + worldPosition.hashCode(), CHECK_INTERVAL) == 0;
        LinkEndBlockEntity other = other();
        if (other == null) {
            // a contraption took the other end, or it broke while this one was not loaded
            if (check)
                unlink();
            return;
        }
        if (!sending)
            return;
        if (check && SableCompat.distanceSqr(level, worldPosition, partner) > Mth.square(spec.range() * 1.25 + 1)) {
            unlink(); // torn off
            return;
        }
        boolean moved = switch (spec.carries()) {
            case FLUID -> fluid(other);
            case ITEMS -> level.getGameTime() % ITEM_INTERVAL == 0 ? items(other) : moving;
            case REDSTONE -> {
                int power = level.getBestNeighborSignal(worldPosition);
                other.setSignal(power);
                yield power > 0;
            }
        };
        if (moved != moving && (check || spec.carries() == LinkSpec.Carries.REDSTONE)) {
            moving = moved;
            sendData();
        }
    }

    private <T> @Nullable T behind(BlockCapability<T, Direction> capability) {
        return level.getCapability(capability, worldPosition.relative(facing()), facing().getOpposite());
    }

    private boolean fluid(LinkEndBlockEntity other) {
        IFluidHandler source = behind(Capabilities.FluidHandler.BLOCK);
        IFluidHandler target = source == null ? null : other.behind(Capabilities.FluidHandler.BLOCK);
        return target != null && !FluidUtil.tryFluidTransfer(target, source, spec.rate(), true).isEmpty();
    }

    private boolean items(LinkEndBlockEntity other) {
        IItemHandler source = behind(Capabilities.ItemHandler.BLOCK);
        IItemHandler target = source == null ? null : other.behind(Capabilities.ItemHandler.BLOCK);
        if (target == null)
            return false;
        int left = spec.rate();
        for (int slot = 0; slot < source.getSlots() && left > 0; slot++) {
            ItemStack stack = source.extractItem(slot, left, true);
            if (stack.isEmpty())
                continue;
            int fits = stack.getCount() - ItemHandlerHelper.insertItemStacked(target, stack, true).getCount();
            if (fits <= 0)
                continue;
            ItemStack taken = source.extractItem(slot, fits, false);
            left -= taken.getCount();
            ItemStack rest = ItemHandlerHelper.insertItemStacked(target, taken, false);
            if (!rest.isEmpty())
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, rest);
        }
        return left < spec.rate();
    }

    @Override
    public void destroy() {
        super.destroy();
        unlink();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (partner != null)
            tag.putLong("Partner", partner.asLong());
        tag.putInt("Lines", lines);
        tag.putBoolean("Sending", sending);
        tag.putBoolean("Moving", moving);
        tag.putInt("Signal", signal);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        partner = tag.contains("Partner") ? BlockPos.of(tag.getLong("Partner")) : null;
        lines = tag.getInt("Lines");
        sending = tag.getBoolean("Sending");
        moving = tag.getBoolean("Moving");
        signal = tag.getInt("Signal");
    }

    List<MutableComponent> statusLines() {
        return List.of(Component.translatable(LinkKit.KEY + (partner == null ? "no_line" : moving ? "moving" : "waiting")));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        PlumbingText.line(tooltip, statusLines().get(0), partner == null ? ChatFormatting.GOLD : ChatFormatting.GREEN);
        if (partner != null)
            PlumbingText.line(tooltip, Component.translatable(LinkKit.KEY + (sending ? "sends" : "receives")), ChatFormatting.GRAY);
        return true;
    }
}
