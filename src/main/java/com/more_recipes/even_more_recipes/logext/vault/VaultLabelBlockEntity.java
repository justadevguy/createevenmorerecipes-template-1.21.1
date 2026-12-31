package com.more_recipes.even_more_recipes.logext.vault;

import java.util.List;

import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Vault Label: draws what the vault holds on its plate, an item icon and the count underneath ({@code VaultLabelRenderer}).
 * With nothing chosen it shows the item the vault holds most of; a ghost filter slot picks one item (or every item a filter
 * lets through, counted together). Counts the vault once a second ({@link VaultTally}) and only syncs when the picture changes.
 */
public class VaultLabelBlockEntity extends VaultFilteredExtBlockEntity {

    public static final int SCAN_TICKS = 20;

    private ItemStack shown = ItemStack.EMPTY;
    private int count;
    private int scanIn;

    public VaultLabelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.scanIn = 1 + Math.floorMod(pos.hashCode(), SCAN_TICKS);
    }

    /** The item drawn (count 1), empty when the vault has nothing to show. */
    public ItemStack shown() {
        return shown;
    }

    public int count() {
        return count;
    }

    @Override
    protected void onFilterChanged() {
        scanIn = 1;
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
        ItemStack newShown = ItemStack.EMPTY;
        int newCount = 0;
        if (inventory != null) {
            VaultTally.Result tally = VaultTally.scan(inventory, VaultExt.of(vault));
            if (!hasChoice()) {
                if (!tally.kinds().isEmpty()) {
                    newShown = tally.kinds().get(0).stack();
                    newCount = tally.kinds().get(0).count();
                }
            } else {
                for (VaultTally.Entry kind : tally.kinds())
                    if (filtering.test(kind.stack())) {
                        if (newShown.isEmpty())
                            newShown = kind.stack();
                        newCount += kind.count();
                    }
                if (newShown.isEmpty()) {
                    ItemStack choice = chosen();
                    newShown = choice.getItem() instanceof com.simibubi.create.content.logistics.filter.FilterItem
                        ? ItemStack.EMPTY : choice.copyWithCount(1);
                }
            }
        }
        if (newCount != count || !ItemStack.isSameItemSameComponents(newShown, shown) || newShown.isEmpty() != shown.isEmpty()) {
            shown = newShown;
            count = newCount;
            notifyUpdate();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Count", count);
        if (!shown.isEmpty())
            tag.put("Shown", shown.save(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        count = tag.getInt("Count");
        shown = tag.contains("Shown") ? ItemStack.parseOptional(registries, tag.getCompound("Shown")) : ItemStack.EMPTY;
    }

    /** 999, 1.2K, 15K, 1.5M: what fits under an icon. */
    public static String compact(int n) {
        if (n < 1000)
            return Integer.toString(n);
        if (n < 10_000)
            return (n / 100) / 10.0 + "K";
        if (n < 1_000_000)
            return (n / 1000) + "K";
        if (n < 10_000_000)
            return (n / 100_000) / 10.0 + "M";
        return (n / 1_000_000) + "M";
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(shown.isEmpty() ? Component.translatable(KEY + "label.empty")
            : Component.translatable(KEY + "label.shows", count, shown.getHoverName()));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(shown.isEmpty() ? Component.translatable(KEY + "label.empty")
            : Component.translatable(KEY + "label.shows", count, shown.getHoverName()), ChatFormatting.GREEN));
    }
}
