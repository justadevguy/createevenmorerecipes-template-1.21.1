package com.more_recipes.even_more_recipes.indlog.floor;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * A warehouse bay with one LANE per item type. A lane holds up to {@link Tier#depth} stacks of ONE item (with its
 * components); an item type lives in at most one lane. Automation (hoppers, Packagers, funnels, arms) fills a free lane with
 * whatever arrives first, and a lane empties out again unless it is pinned (sneak-click with the item). The outside sees one
 * item handler with {@code depth} virtual slots per lane, so a Packager behind it (the Stock Ticker's view) counts every item.
 */
public class RackingBayBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** The size of one bay: the three shipped tiers, plus the racks of storage_table.py. {@code depth}: stacks per lane. */
    public record Tier(String id, int lanes, int depth) {
        public static final Tier STEEL = new Tier("racking_bay", 6, 8);
        public static final Tier HEAVY = new Tier("heavy_racking_bay", 9, 16);
        public static final Tier COMPRESSED = new Tier("compressed_racking_bay", 12, 32);
    }

    /** One lane: the item type (count 1), how many are stored and whether the type is pinned. */
    public static final class Lane {
        public ItemStack proto = ItemStack.EMPTY;
        public int count;
        public boolean pinned;

        public boolean isFree() {
            return proto.isEmpty();
        }
    }

    private static final int SYNC_INTERVAL = 10;

    private final Tier tier;
    private final Lane[] lanes;
    private final IItemHandler handler = new BayHandler();
    private boolean dirty;

    public RackingBayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Tier tier) {
        super(type, pos, state);
        this.tier = tier;
        this.lanes = new Lane[tier.lanes];
        for (int i = 0; i < lanes.length; i++)
            lanes[i] = new Lane();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Tier tier() {
        return tier;
    }

    public IItemHandler handler() {
        return handler;
    }

    public Lane lane(int i) {
        return lanes[i];
    }

    /** Capacity of a lane in items (0 while it is free). */
    public int capacity(Lane lane) {
        return lane.proto.isEmpty() ? 0 : tier.depth * lane.proto.getMaxStackSize();
    }

    /** The lane holding or pinned to this item type, or -1. */
    public int laneOf(ItemStack stack) {
        for (int i = 0; i < lanes.length; i++)
            if (!lanes[i].proto.isEmpty() && ItemStack.isSameItemSameComponents(lanes[i].proto, stack))
                return i;
        return -1;
    }

    private int freeLane() {
        for (int i = 0; i < lanes.length; i++)
            if (lanes[i].isFree())
                return i;
        return -1;
    }

    /** Items in all lanes over the capacity of the used lanes, 0 to 15 (at least 1 with anything inside). */
    public int comparator() {
        long items = 0, cap = 0;
        for (Lane lane : lanes) {
            items += lane.count;
            cap += capacity(lane);
        }
        if (items == 0 || cap == 0)
            return 0;
        return Math.max(1, (int) (items * 15 / cap));
    }

    private void changed() {
        dirty = true;
        setChanged();
    }

    /**
     * Sneak-click with an item: pins its type to its lane (a free lane when it has none), so the lane stays assigned once
     * empty. Returns false when every lane is taken by other types.
     */
    public boolean pin(ItemStack stack) {
        int i = laneOf(stack);
        if (i < 0)
            i = freeLane();
        if (i < 0)
            return false;
        Lane lane = lanes[i];
        if (lane.proto.isEmpty())
            lane.proto = stack.copyWithCount(1);
        lane.pinned = true;
        changed();
        return true;
    }

    /** Sneak-click with an empty hand: unpins every lane and frees the empty ones. */
    public void unpinAll() {
        for (Lane lane : lanes) {
            lane.pinned = false;
            if (lane.count == 0)
                lane.proto = ItemStack.EMPTY;
        }
        changed();
    }

    /** Puts as much of {@code stack} as fits into its lane; returns what is left. */
    public ItemStack insert(ItemStack stack, boolean simulate) {
        if (stack.isEmpty())
            return stack;
        int i = laneOf(stack);
        if (i < 0)
            i = freeLane();
        if (i < 0)
            return stack;
        return insertInto(i, stack, simulate);
    }

    private ItemStack insertInto(int index, ItemStack stack, boolean simulate) {
        Lane lane = lanes[index];
        if (stack.isEmpty())
            return stack;
        if (lane.proto.isEmpty()) {
            if (laneOf(stack) >= 0)
                return stack; // another lane already owns this type
        } else if (!ItemStack.isSameItemSameComponents(lane.proto, stack))
            return stack;
        int cap = tier.depth * stack.getMaxStackSize();
        int moved = Math.min(stack.getCount(), cap - lane.count);
        if (moved <= 0)
            return stack;
        if (!simulate) {
            if (lane.proto.isEmpty())
                lane.proto = stack.copyWithCount(1);
            lane.count += moved;
            changed();
        }
        return moved == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
    }

    private ItemStack extractFrom(int index, int amount, boolean simulate) {
        Lane lane = lanes[index];
        if (lane.proto.isEmpty() || lane.count == 0 || amount < 1)
            return ItemStack.EMPTY;
        int n = Math.min(Math.min(amount, lane.count), lane.proto.getMaxStackSize());
        ItemStack out = lane.proto.copyWithCount(n);
        if (!simulate) {
            lane.count -= n;
            if (lane.count == 0 && !lane.pinned)
                lane.proto = ItemStack.EMPTY;
            changed();
        }
        return out;
    }

    @Override
    public void tick() {
        super.tick();
        if (dirty && level != null && !level.isClientSide && level.getGameTime() % SYNC_INTERVAL == 0) {
            dirty = false;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            sendData();
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level == null)
            return;
        for (Lane lane : lanes) {
            int left = lane.count;
            while (left > 0 && !lane.proto.isEmpty()) {
                int n = Math.min(left, lane.proto.getMaxStackSize());
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, lane.proto.copyWithCount(n));
                left -= n;
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        ListTag list = new ListTag();
        for (Lane lane : lanes) {
            CompoundTag entry = new CompoundTag();
            entry.put("Item", lane.proto.saveOptional(registries));
            entry.putInt("Count", lane.count);
            entry.putBoolean("Pinned", lane.pinned);
            list.add(entry);
        }
        tag.put("Lanes", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        ListTag list = tag.getList("Lanes", Tag.TAG_COMPOUND);
        for (int i = 0; i < lanes.length; i++) {
            Lane lane = lanes[i];
            if (i >= list.size()) {
                lane.proto = ItemStack.EMPTY;
                lane.count = 0;
                lane.pinned = false;
                continue;
            }
            CompoundTag entry = list.getCompound(i);
            lane.proto = ItemStack.parseOptional(registries, entry.getCompound("Item"));
            lane.count = lane.proto.isEmpty() ? 0 : entry.getInt("Count");
            lane.pinned = entry.getBoolean("Pinned");
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        boolean any = false;
        for (Lane lane : lanes) {
            if (lane.proto.isEmpty())
                continue;
            any = true;
            Component line = Component.translatable(lane.pinned ? "createevenmorerecipes.racking_bay.lane_pinned"
                    : "createevenmorerecipes.racking_bay.lane", lane.proto.getHoverName(), String.format("%,d", lane.count),
                String.format("%,d", capacity(lane)));
            tooltip.add(Component.literal("    ").append(line).withStyle(lane.count >= capacity(lane) ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
        if (!any)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.racking_bay.empty"))
                .withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    /** {@code depth} virtual slots per lane (slot / depth is the lane, slot % depth the n-th stack of it). */
    private final class BayHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return tier.lanes * tier.depth;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            Lane lane = lanes[slot / tier.depth];
            if (lane.proto.isEmpty())
                return ItemStack.EMPTY;
            int max = lane.proto.getMaxStackSize();
            int n = Math.min(max, lane.count - (slot % tier.depth) * max);
            return n > 0 ? lane.proto.copyWithCount(n) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return insertInto(slot / tier.depth, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return extractFrom(slot / tier.depth, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            Lane lane = lanes[slot / tier.depth];
            return lane.proto.isEmpty() ? 64 : lane.proto.getMaxStackSize();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return insertInto(slot / tier.depth, stack, true).getCount() < stack.getCount();
        }
    }
}
