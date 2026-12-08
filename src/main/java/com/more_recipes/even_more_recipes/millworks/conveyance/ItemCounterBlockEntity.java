package com.more_recipes.even_more_recipes.millworks.conveyance;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Counts the items going INTO whatever the counter faces and emits a {@link ItemCounterBlock#PULSE_TICKS}-tick redstone pulse
 * every N items (a value box, {@link #MIN_THRESHOLD} to {@link #MAX_THRESHOLD}).
 *
 * Belts and depots (anything with a {@link TransportedItemStackHandlerBehaviour}): every {@link #BELT_INTERVAL} ticks it
 * remembers the stacks on the faced segment and counts the stacks that are gone at the next look. Everything else (chutes,
 * chests, tanks of items...): it sums the item handler of the faced block and counts increases only; a one-slot handler (a
 * chute) is read every tick, a bigger one every {@link #INVENTORY_INTERVAL} ticks. No world scans.
 */
public class ItemCounterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MIN_THRESHOLD = 1, MAX_THRESHOLD = 1024, DEFAULT_THRESHOLD = 16;
    public static final int BELT_INTERVAL = 2;
    public static final int INVENTORY_INTERVAL = 4;
    /** Seconds of the rolling window of items per minute. */
    public static final int WINDOW_SECONDS = 60;

    private ScrollValueBehaviour threshold;

    private long total;
    private int progress;
    /** Items counted per second of game time, as a ring (not saved). */
    private final int[] perSecond = new int[WINDOW_SECONDS];
    private long ringSecond = Long.MIN_VALUE;

    private final Map<TransportedItemStack, Integer> beltStacks = new IdentityHashMap<>();
    private final Map<TransportedItemStack, Integer> nextBeltStacks = new IdentityHashMap<>();
    private boolean beltPrimed;
    private int lastInventoryTotal = -1;
    private @Nullable BlockCapabilityCache<IItemHandler, Direction> cache;
    private @Nullable Direction cacheFacing;
    /** Client copy for the goggles. */
    private int syncedPerMinute;
    private boolean syncDirty;

    public ItemCounterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        threshold = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.millworks.item_counter.threshold"),
            this, new CenteredSideValueBoxTransform((state, face) ->
                face == (state.getValue(ItemCounterBlock.FACING).getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP))) {
            { value = DEFAULT_THRESHOLD; }
        };
        threshold.between(MIN_THRESHOLD, MAX_THRESHOLD);
        threshold.withFormatter(v -> v + " items");
        behaviours.add(threshold);
    }

    public int threshold() {
        return threshold == null ? DEFAULT_THRESHOLD : threshold.getValue();
    }

    public long total() {
        return total;
    }

    /** Items counted over the last {@link #WINDOW_SECONDS} seconds, scaled to a minute. */
    public int perMinute() {
        if (level != null && level.isClientSide)
            return syncedPerMinute;
        advanceRing();
        int sum = 0;
        for (int v : perSecond)
            sum += v;
        return sum * 60 / WINDOW_SECONDS;
    }

    /** Wrench: back to zero. */
    public void reset() {
        total = 0;
        progress = 0;
        java.util.Arrays.fill(perSecond, 0);
        notifyUpdate();
    }

    private void advanceRing() {
        long second = level.getGameTime() / 20;
        if (ringSecond == Long.MIN_VALUE) {
            ringSecond = second;
            return;
        }
        long steps = Math.min(second - ringSecond, WINDOW_SECONDS);
        for (long i = 1; i <= steps; i++)
            perSecond[(int) Math.floorMod(ringSecond + i, (long) WINDOW_SECONDS)] = 0;
        ringSecond = second;
    }

    private void count(int items) {
        if (items <= 0)
            return;
        advanceRing();
        perSecond[(int) Math.floorMod(ringSecond, (long) WINDOW_SECONDS)] += items;
        total += items;
        int n = threshold();
        progress += items;
        if (progress >= n) {
            progress %= n;
            if (getBlockState().getBlock() instanceof ItemCounterBlock block)
                block.pulse(level, worldPosition, getBlockState());
        }
        setChanged();
        syncDirty = true;
    }

    // ---- sampling ------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel serverLevel))
            return;
        Direction facing = getBlockState().getValue(ItemCounterBlock.FACING);
        BlockPos target = worldPosition.relative(facing);
        long time = level.getGameTime();
        if (syncDirty && time % 20 == 0) {
            syncDirty = false;
            sendData();
        }

        TransportedItemStackHandlerBehaviour belt = BlockEntityBehaviour.get(level, target, TransportedItemStackHandlerBehaviour.TYPE);
        if (belt != null) {
            lastInventoryTotal = -1;
            if (time % BELT_INTERVAL == 0)
                sampleBelt(belt);
            return;
        }
        beltPrimed = false;
        beltStacks.clear();

        if (cache == null || cacheFacing != facing) {
            cache = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, serverLevel, target, facing.getOpposite());
            cacheFacing = facing;
            lastInventoryTotal = -1;
        }
        IItemHandler inv = cache.getCapability();
        if (inv == null) {
            lastInventoryTotal = -1;
            return;
        }
        if (inv.getSlots() > 1 && time % INVENTORY_INTERVAL != 0)
            return;
        int sum = 0;
        for (int slot = 0; slot < inv.getSlots(); slot++)
            sum += inv.getStackInSlot(slot).getCount();
        if (lastInventoryTotal >= 0 && sum > lastInventoryTotal)
            count(sum - lastInventoryTotal);
        lastInventoryTotal = sum;
    }

    private void sampleBelt(TransportedItemStackHandlerBehaviour belt) {
        nextBeltStacks.clear();
        belt.handleProcessingOnAllItems(stack -> {
            nextBeltStacks.put(stack, stack.stack.getCount());
            return TransportedResult.doNothing();
        });
        if (beltPrimed) {
            int left = 0;
            for (Map.Entry<TransportedItemStack, Integer> entry : beltStacks.entrySet())
                if (!nextBeltStacks.containsKey(entry.getKey()))
                    left += entry.getValue();
            count(left);
        }
        beltStacks.clear();
        beltStacks.putAll(nextBeltStacks);
        beltPrimed = true;
    }

    // ---- persistence / goggles ----------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Total", total);
        tag.putInt("Progress", progress);
        if (clientPacket)
            tag.putInt("PerMinute", level == null || level.isClientSide ? syncedPerMinute : perMinute());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        total = tag.getLong("Total");
        progress = tag.getInt("Progress");
        if (clientPacket)
            syncedPerMinute = tag.getInt("PerMinute");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.item_counter.";
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.item_counter")));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "total", total)
            .withStyle(ChatFormatting.GOLD)));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "per_minute", perMinute())
            .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "progress", progress, threshold())
            .withStyle(ChatFormatting.DARK_GRAY)));
        return true;
    }
}
