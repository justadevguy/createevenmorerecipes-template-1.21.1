package com.more_recipes.even_more_recipes.logext.vault;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Vault Ledger: counts what the vault holds. Every {@value #SCAN_TICKS} ticks (staggered) it adds up the whole
 * multiblock once, keeps the {@value #ROWS} biggest item kinds and how full the vault is, and only then syncs. The comparator
 * reads the fill (like Create's, but against the Vault Stack's real slot size); a Display Link shows the rows
 * ({@link VaultLedgerDisplaySource}); goggles list them. Nothing here scans per tick.
 */
public class VaultLedgerBlockEntity extends VaultExtBlockEntity {

    public static final int SCAN_TICKS = 20;
    public static final int ROWS = 8;

    /** One row: the item (count 1) and how many the vault holds. */
    public record Row(ItemStack stack, int count) {}

    private List<Row> rows = List.of();
    private int signal;
    private int percent;
    private int scanIn;

    public VaultLedgerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.scanIn = 1 + Math.floorMod(pos.hashCode(), SCAN_TICKS);
    }

    public List<Row> rows() {
        return rows;
    }

    public int percent() {
        return percent;
    }

    @Override
    public int comparatorSignal() {
        return signal;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --scanIn > 0)
            return;
        scanIn = SCAN_TICKS;
        scan();
    }

    private void scan() {
        ItemVaultBlockEntity vault = vault();
        IItemHandler inventory = vault == null ? null
            : level.getCapability(Capabilities.ItemHandler.BLOCK, vault.getBlockPos(), null);
        List<Row> newRows = new ArrayList<>();
        int newSignal = 0;
        int newPercent = 0;
        if (inventory != null) {
            VaultTally.Result tally = VaultTally.scan(inventory, VaultExt.of(vault));
            if (inventory.getSlots() > 0) {
                newSignal = Mth.lerpDiscrete(tally.fill(), 0, 15);
                newPercent = Math.round(tally.fill() * 100);
            }
            for (int i = 0; i < Math.min(ROWS, tally.kinds().size()); i++)
                newRows.add(new Row(tally.kinds().get(i).stack(), tally.kinds().get(i).count()));
        }
        boolean rowsChanged = newRows.size() != rows.size();
        for (int i = 0; !rowsChanged && i < newRows.size(); i++)
            rowsChanged = newRows.get(i).count() != rows.get(i).count()
                || !ItemStack.isSameItemSameComponents(newRows.get(i).stack(), rows.get(i).stack());
        if (newSignal != signal) {
            signal = newSignal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (rowsChanged || newPercent != percent) {
            rows = newRows;
            percent = newPercent;
            notifyUpdate();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
        tag.putInt("Percent", percent);
        ListTag list = new ListTag();
        for (Row row : rows) {
            CompoundTag entry = new CompoundTag();
            entry.put("Item", row.stack().save(registries));
            entry.putInt("N", row.count());
            list.add(entry);
        }
        tag.put("Rows", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
        percent = tag.getInt("Percent");
        List<Row> loaded = new ArrayList<>();
        ListTag list = tag.getList("Rows", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            ItemStack.parse(registries, entry.getCompound("Item")).ifPresent(stack -> loaded.add(new Row(stack, entry.getInt("N"))));
        }
        rows = loaded;
    }

    @Override
    public List<MutableComponent> readout() {
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "ledger.full", percent));
        return lines;
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "ledger.full", percent), ChatFormatting.GREEN));
        if (rows.isEmpty()) {
            tooltip.add(line(Component.translatable(KEY + "ledger.empty"), ChatFormatting.DARK_GRAY));
            return;
        }
        for (Row row : rows)
            tooltip.add(line(Component.literal(row.count() + " x ").append(row.stack().getHoverName()), ChatFormatting.GRAY));
    }
}
