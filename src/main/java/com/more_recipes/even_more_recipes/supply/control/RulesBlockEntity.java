package com.more_recipes.even_more_recipes.supply.control;

import com.more_recipes.even_more_recipes.supply.FluidMarkerItem;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.more_recipes.even_more_recipes.supply.NetworkBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.BigItemStack;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** A network block with a short list of rows, each a stack and up to two numbers (mB for a fluid stand-in). */
public abstract class RulesBlockEntity extends NetworkBlockEntity implements IHaveGoggleInformation {

    public static final int ROWS = 6;
    public static final int MAX_ITEMS = 99999;
    public static final int MAX_MB = 1_000_000;

    public static class Row {
        public final ItemStack stack;
        public int first;
        public int second;
        /** Priority 0-2, used by boards with priorities. */
        public int level;

        Row(ItemStack stack, int first, int second) {
            this.stack = stack;
            this.first = first;
            this.second = second;
        }
    }

    protected final List<Row> rows = new ArrayList<>();

    protected RulesBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public List<Row> rows() {
        return rows;
    }

    /** A row for the held stack (a fluid marker names its fluid); false when there is no room or it is listed. */
    public boolean addRow(ItemStack held) {
        ItemStack stack = held.copyWithCount(1);
        if (held.getItem() instanceof FluidMarkerItem) {
            if (FluidStock.fluid(held).isEmpty())
                return false;
            stack = FluidStock.of(FluidStock.fluid(held));
        }
        if (stack.isEmpty() || rows.size() >= maxRows())
            return false;
        for (Row row : rows)
            if (ItemStack.isSameItemSameComponents(row.stack, stack))
                return false;
        rows.add(newRow(stack));
        changed();
        return true;
    }

    protected Row newRow(ItemStack stack) {
        return new Row(stack, FluidStock.is(stack) ? 1000 : 1, 0);
    }

    public int maxRows() {
        return ROWS;
    }

    public void cycleLevel(int index) {
        if (index < 0 || index >= rows.size())
            return;
        rows.get(index).level = (rows.get(index).level + 1) % 3;
        changed();
    }

    public void removeRow(int index) {
        if (index < 0 || index >= rows.size())
            return;
        rows.remove(index);
        changed();
    }

    public void adjust(int index, boolean second, int delta) {
        if (index < 0 || index >= rows.size())
            return;
        Row row = rows.get(index);
        int max = FluidStock.is(row.stack) ? MAX_MB : MAX_ITEMS;
        int next = (int) Math.max(0, Math.min(max, (long) (second ? row.second : row.first) + delta));
        if (second)
            row.second = next;
        else
            row.first = next;
        changed();
    }

    protected void changed() {
        notifyUpdate();
    }

    /** What the screen shows; subclasses add their own fields and the stock of each row. */
    public void screenData(CompoundTag data) {
        data.put("Rows", writeRows(level.registryAccess()));
    }

    public static String amount(ItemStack stack, int count) {
        return FluidStock.is(stack) ? FluidStock.format(count) : Integer.toString(count);
    }

    public static Component name(ItemStack stack) {
        return FluidStock.is(stack) ? FluidStock.fluid(stack).getHoverName() : stack.getHoverName();
    }

    protected ListTag writeRows(HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Row row : rows) {
            CompoundTag tag = StackRows.row(row.stack, row.first, registries);
            tag.putInt("Second", row.second);
            if (row.level > 0)
                tag.putInt("Level", row.level);
            list.add(tag);
        }
        return list;
    }

    protected Component title() {
        return getBlockState().getBlock().getName();
    }

    protected void goggleLines(List<Component> lines) {
        for (Row row : rows)
            lines.add(Component.translatable("createevenmorerecipes.control.goggle_row", name(row.stack),
                amount(row.stack, row.first)));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        List<Component> lines = new ArrayList<>();
        goggleLines(lines);
        tooltip.add(Component.literal("    ").append(title()));
        lines.forEach(line -> tooltip.add(Component.literal("    ").append(line.copy().withStyle(ChatFormatting.GRAY))));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Rows", writeRows(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        rows.clear();
        for (Tag each : tag.getList("Rows", Tag.TAG_COMPOUND)) {
            CompoundTag row = (CompoundTag) each;
            ItemStack stack = StackRows.stack(row, registries);
            if (stack.isEmpty())
                continue;
            Row read = new Row(stack, row.getInt("Count"), row.getInt("Second"));
            read.level = row.getInt("Level");
            rows.add(read);
        }
    }

    protected static List<BigItemStack> stacks(List<Row> rows) {
        return rows.stream().filter(row -> row.first > 0).map(row -> new BigItemStack(row.stack.copy(), row.first)).toList();
    }
}
