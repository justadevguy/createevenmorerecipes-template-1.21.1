package com.more_recipes.even_more_recipes.indlog.floor;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipData;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Holds one encoded Order Slip and, once a second, counts each ordered item in the inventory it hangs on (a chest, a Racking
 * Bay, a Depot-like buffer: any item handler). The counts are synced only when they change; the renderer
 * ({@code PickingDisplayRenderer}) draws the lines, green once picked. All lines picked: POWERED, comparator = share picked.
 */
public class PickingDisplayBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Lines that fit on the panel; the rest is summarised. */
    public static final int MAX_LINES = 5;

    /** One ordered item: a template (count 1), how many are wanted and how many the inventory has. */
    public record Line(ItemStack stack, int want, int have) {
        public boolean done() {
            return have >= want;
        }
    }

    private ItemStack slip = ItemStack.EMPTY;
    private List<Line> lines = List.of();
    private String address = "";

    public PickingDisplayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public boolean hasSlip() {
        return !slip.isEmpty();
    }

    public List<Line> lines() {
        return lines;
    }

    public String address() {
        return address;
    }

    public Direction facing() {
        return getBlockState().getValue(PickingDisplayBlock.FACING);
    }

    /** Hangs a slip (or removes it with EMPTY) and returns the one that was there. */
    public ItemStack setSlip(ItemStack next) {
        ItemStack old = slip;
        slip = next;
        refresh(true);
        return old;
    }

    public int pickedLines() {
        int n = 0;
        for (Line line : lines)
            if (line.done())
                n++;
        return n;
    }

    /** 0 without a slip, otherwise the share of lines picked as 1 to 15 (15 = all). */
    public int comparator() {
        if (lines.isEmpty())
            return 0;
        int picked = pickedLines();
        return picked == lines.size() ? 15 : picked * 14 / lines.size();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || slip.isEmpty() || level.getGameTime() % 20 != 7)
            return;
        refresh(false);
    }

    private void refresh(boolean force) {
        if (level == null || level.isClientSide)
            return;
        OrderSlipData data = OrderSlips.data(slip);
        List<Line> next = new ArrayList<>();
        if (data != null) {
            Direction facing = facing();
            BlockPos behind = worldPosition.relative(facing.getOpposite());
            IItemHandler inv = level.isLoaded(behind) ? level.getCapability(Capabilities.ItemHandler.BLOCK, behind, facing) : null;
            for (BigItemStack wanted : data.order().stacks())
                next.add(new Line(wanted.stack.copyWithCount(1), wanted.count, inv == null ? 0 : count(inv, wanted.stack)));
            address = data.address();
        } else
            address = "";
        boolean same = sameLines(next, lines);
        lines = next;
        boolean all = !lines.isEmpty() && pickedLines() == lines.size();
        BlockState state = getBlockState();
        if (state.getValue(PickingDisplayBlock.POWERED) != all)
            level.setBlock(worldPosition, state.setValue(PickingDisplayBlock.POWERED, all), Block.UPDATE_ALL);
        if (!same || force) {
            setChanged();
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            sendData();
        }
    }

    /** ItemStack has no equals, so compare line by line. */
    private static boolean sameLines(List<Line> a, List<Line> b) {
        if (a.size() != b.size())
            return false;
        for (int i = 0; i < a.size(); i++) {
            Line x = a.get(i), y = b.get(i);
            if (x.want() != y.want() || x.have() != y.have() || !ItemStack.matches(x.stack(), y.stack()))
                return false;
        }
        return true;
    }

    private static int count(IItemHandler inv, ItemStack wanted) {
        int total = 0;
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, wanted))
                total += stack.getCount();
        }
        return total;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null && !slip.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, slip);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Slip", slip.saveOptional(registries));
        tag.putString("Address", address);
        ListTag list = new ListTag();
        for (Line line : lines) {
            CompoundTag entry = new CompoundTag();
            entry.put("Item", line.stack().saveOptional(registries));
            entry.putInt("Want", line.want());
            entry.putInt("Have", line.have());
            list.add(entry);
        }
        tag.put("Lines", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        slip = ItemStack.parseOptional(registries, tag.getCompound("Slip"));
        address = tag.getString("Address");
        List<Line> read = new ArrayList<>();
        for (Tag t : tag.getList("Lines", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) t;
            read.add(new Line(ItemStack.parseOptional(registries, entry.getCompound("Item")), entry.getInt("Want"), entry.getInt("Have")));
        }
        lines = read;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (lines.isEmpty()) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.picking_display.no_slip"))
                .withStyle(ChatFormatting.DARK_GRAY));
            return true;
        }
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.picking_display.progress",
            pickedLines(), lines.size())).withStyle(ChatFormatting.GOLD));
        for (Line line : lines)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.picking_display.line",
                line.stack().getHoverName(), line.have(), line.want()))
                .withStyle(line.done() ? ChatFormatting.GREEN : line.have() > 0 ? ChatFormatting.YELLOW : ChatFormatting.RED));
        return true;
    }
}
