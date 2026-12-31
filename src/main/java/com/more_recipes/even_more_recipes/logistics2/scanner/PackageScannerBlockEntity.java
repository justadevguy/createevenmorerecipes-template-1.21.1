package com.more_recipes.even_more_recipes.logistics2.scanner;

import java.util.List;

import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.inline.TaggedFilteringBehaviour;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Remembers the packages that pass: how many matched, the last address and how full the last one was. The filter (a
 * Package Filter on top; empty = every package) picks which packages count. Everything is also what the Display Link
 * sources read. Clients are updated at most twice a second however many packages pass.
 */
public class PackageScannerBlockEntity extends InlineBlockEntity implements IHaveGoggleInformation {

    /** How long the pulse of the Pulse mode lasts, in ticks. */
    public static final int PULSE_TICKS = 4;

    private static final BehaviourType<TaggedFilteringBehaviour> FILTER = new BehaviourType<>("scanner_filter");

    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private TaggedFilteringBehaviour filter;
    private ScrollOptionBehaviour<ScannerMode> mode;

    private int count;
    private String lastAddress = "";
    private int lastFilled;
    private int signal;
    private boolean dirty;

    public PackageScannerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(10);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filter = new TaggedFilteringBehaviour(this, new CenteredSideValueBoxTransform((state, face) -> face == Direction.UP), FILTER, "Filter");
        filter.setLabel(Component.translatable("createevenmorerecipes.package_scanner.filter"));
        behaviours.add(filter);

        mode = new ScrollOptionBehaviour<>(ScannerMode.class, Component.translatable("createevenmorerecipes.package_scanner.mode"), this,
            new CenteredSideValueBoxTransform((state, face) -> face == state.getValue(HorizontalDirectionalBlock.FACING).getClockWise()));
        behaviours.add(mode);
    }

    public ScannerMode mode() {
        return mode == null ? ScannerMode.PULSE : mode.get();
    }

    public int count() {
        return count;
    }

    public String lastAddress() {
        return lastAddress;
    }

    public int lastFilled() {
        return lastFilled;
    }

    public int signal() {
        return signal;
    }

    @Override
    protected void passed(ItemStack in, ItemStack out) {
        if (!PackageItem.isPackage(in) || level == null)
            return;
        String address = PackageItem.getAddress(in);
        if (filter != null && filter.isSet() && !PackageItem.matchAddress(address, filter.pattern()))
            return;
        count++;
        lastAddress = address;
        ItemStackHandler contents = PackageItem.getContents(in);
        int filled = 0;
        for (int i = 0; i < contents.getSlots(); i++)
            if (!contents.getStackInSlot(i).isEmpty())
                filled++;
        lastFilled = filled;
        dirty = true;
        if (mode() == ScannerMode.PULSE) {
            setSignal(15);
            level.scheduleTick(worldPosition, getBlockState().getBlock(), PULSE_TICKS);
        } else {
            setSignal(Math.max(1, (int) Math.ceil(15.0 * filled / 9)));
        }
        setChanged();
    }

    /** Sneak-use with an empty hand: counts from zero again. */
    void resetCount() {
        count = 0;
        dirty = true;
        setChanged();
    }

    /** Called by the block when the scheduled pulse ends (a Contents scanner holds its strength). */
    void endPulse() {
        if (mode() == ScannerMode.PULSE)
            setSignal(0);
    }

    private void setSignal(int value) {
        if (value == signal)
            return;
        signal = value;
        BlockState state = getBlockState();
        boolean lit = value > 0;
        if (state.getValue(PackageScannerBlock.POWERED) != lit)
            level.setBlock(worldPosition, state.setValue(PackageScannerBlock.POWERED, lit), 3);
        level.updateNeighborsAt(worldPosition, state.getBlock());
        for (Direction side : Direction.values())
            level.updateNeighborsAt(worldPosition.relative(side), state.getBlock());
        dirty = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide && dirty) {
            dirty = false;
            notifyUpdate();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Count", count);
        tag.putString("LastAddress", lastAddress);
        tag.putInt("LastFilled", lastFilled);
        tag.putInt("Signal", signal);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        count = tag.getInt("Count");
        lastAddress = tag.getString("LastAddress");
        lastFilled = tag.getInt("LastFilled");
        signal = tag.getInt("Signal");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.package_scanner")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.package_scanner.goggles.count",
            Component.literal(String.valueOf(count)).withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.package_scanner.goggles.last",
            Component.literal(lastAddress.isBlank() ? "-" : lastAddress).withStyle(ChatFormatting.AQUA),
            Component.literal(String.valueOf(lastFilled)).withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
