package com.more_recipes.even_more_recipes.logext;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The shared part of every Logistics Extension block entity: it finds its host ({@link LogExtKind#hostAt}), registers
 * with whatever the host resolves to ({@link #resolve}: a vault multiblock's controller) and tells the subclass through
 * {@link #attach} / {@link #detach}. The lookup is cached: it runs when a neighbour changes, once after loading and then
 * every {@value #REFRESH_TICKS} ticks (staggered by position), never as an area scan.
 */
public abstract class LogExtBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int REFRESH_TICKS = 20;
    public static final String KEY = "createevenmorerecipes.logext.";

    private final LogExtKind kind;
    private @Nullable BlockEntity target;
    private int refreshIn;

    protected LogExtBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, LogExtKind kind) {
        super(type, pos, state);
        this.kind = kind;
        this.refreshIn = 1 + (pos.hashCode() & 7);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public LogExtKind kind() {
        return kind;
    }

    /** The direction of the host (the plate's back). */
    public Direction facing() {
        return getBlockState().getValue(LogExtBlock.FACING);
    }

    /** The block in front of the plate (the side away from the host). */
    public BlockPos frontPos() {
        return worldPosition.relative(facing().getOpposite());
    }

    /** The item inventory of the block in front of the plate (its side that touches the plate), or null. */
    public @Nullable IItemHandler frontInventory() {
        return level == null ? null : level.getCapability(Capabilities.ItemHandler.BLOCK, frontPos(), facing());
    }

    /** The host block entity this extension touches, or null. */
    public @Nullable BlockEntity host() {
        return level == null ? null : kind.hostAt(level, worldPosition, facing());
    }

    /** What the host resolves to for this extension (a vault multiblock's controller); the host itself by default. */
    protected @Nullable BlockEntity resolve(@Nullable BlockEntity host) {
        return host;
    }

    /** The thing this extension is registered on (set by the last {@link #refreshHost}), or null. */
    public @Nullable BlockEntity target() {
        return target;
    }

    public boolean isAttached() {
        return target != null && !target.isRemoved();
    }

    protected void attach(BlockEntity newTarget) {}

    protected void detach(BlockEntity oldTarget) {}

    /** Server: look the host up again and re-register when it changed. */
    public void refreshHost() {
        if (level == null || level.isClientSide)
            return;
        BlockEntity now = resolve(host());
        if (now == target)
            return;
        BlockEntity old = target;
        target = now;
        if (old != null)
            detach(old);
        if (now != null)
            attach(now);
        setChanged();
    }

    /** A block-state input of the extension changed (the lock's POWERED). */
    public void onStateChanged() {}

    /** Server: a neighbour changed (after the host lookup); the Gauge Dial reads its analog signal here. */
    public void onNeighborChanged() {}

    /** Redstone signal the plate gives out (only blocks registered as signal sources ask: the Gauge Output). */
    public int redstoneSignal() {
        return 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --refreshIn > 0)
            return;
        refreshIn = REFRESH_TICKS + (worldPosition.hashCode() & 3);
        refreshHost();
    }

    @Override
    public void remove() {
        if (target != null) {
            BlockEntity old = target;
            target = null;
            detach(old);
        }
        super.remove();
    }

    /** Comparator output of the extension block itself (0 unless it reads something). */
    public int comparatorSignal() {
        return 0;
    }

    /** What a Display Link shows, below the host line: one component per line. */
    public List<MutableComponent> readout() {
        return new ArrayList<>();
    }

    /** Goggles: lines under the header; return false to show nothing more. */
    protected void addDetails(List<Component> tooltip) {}

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        BlockEntity host = host();
        if (host == null) {
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "not_attached",
                Component.translatable(KEY + "host." + kind.key()))).withStyle(ChatFormatting.RED));
            return true;
        }
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "on",
            host.getBlockState().getBlock().getName())).withStyle(ChatFormatting.GRAY));
        addDetails(tooltip);
        return true;
    }

    protected static Component line(MutableComponent text, ChatFormatting colour) {
        return Component.literal("    ").append(text.withStyle(colour));
    }
}
