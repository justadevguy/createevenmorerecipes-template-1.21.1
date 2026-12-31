package com.more_recipes.even_more_recipes.logext.link;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Link Alarm: a redstone signal (15, on every side and to a comparator) while the Stock Link's packager holds less than a
 * threshold of the chosen item. Two boxes on the plate: a ghost filter (an item, a Filter or an Attribute Filter; everything
 * the filter lets through is added up) and the threshold (scroll, {@value #STEP} to {@value #STEP}x{@value #MAX_STEPS},
 * default {@value #DEFAULT_STEPS}x{@value #STEP}). An empty filter gives no alarm. It reads the packager's own stock (what is
 * physically there, before any Reserve or Quota) once a second, from Create's cached summary.
 */
public class LinkAlarmBlockEntity extends LinkExtBlockEntity {

    public static final int STEP = 16;
    public static final int MAX_STEPS = 64;
    public static final int DEFAULT_STEPS = 4;
    public static final int CHECK_TICKS = 20;

    private FilteringBehaviour filtering;
    private ScrollValueBehaviour threshold;
    private int signal;
    private int stock;
    private int checkIn = 1;

    public LinkAlarmBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new VaultFilterBlockEntity.PlateSlot(10.5));
        filtering.withCallback(filter -> checkIn = 1);
        threshold = new ScrollValueBehaviour(Component.translatable(KEY + "alarm.label"), this, new VaultFilterBlockEntity.PlateSlot(4.5)) {
            { value = DEFAULT_STEPS; }
        };
        threshold.between(1, MAX_STEPS);
        threshold.withFormatter(v -> String.valueOf(v * STEP));
        threshold.withCallback(v -> checkIn = 1);
        behaviours.add(filtering);
        behaviours.add(threshold);
    }

    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    public int limit() {
        return (threshold == null ? DEFAULT_STEPS : threshold.getValue()) * STEP;
    }

    @Override
    public int redstoneSignal() {
        return signal;
    }

    @Override
    public int comparatorSignal() {
        return signal;
    }

    /** What the packager holds of everything the filter lets through (0 without a packager). */
    private int countStock() {
        PackagerLinkBlockEntity link = link();
        PackagerBlockEntity packager = link == null ? null : link.getPackager();
        if (packager == null)
            return 0;
        long total = 0;
        for (BigItemStack entry : packager.getAvailableItems().getStacks())
            if (filtering.test(entry.stack))
                total += entry.count;
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --checkIn > 0)
            return;
        checkIn = CHECK_TICKS;
        boolean active = filtering != null && !filter().isEmpty() && link() != null;
        int newStock = active ? countStock() : 0;
        int now = active && newStock < limit() ? 15 : 0;
        boolean changed = newStock != stock || now != signal;
        stock = newStock;
        if (now != signal) {
            signal = now;
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (changed) {
            setChanged();
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
        tag.putInt("Stock", stock);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
        stock = tag.getInt("Stock");
    }

    private MutableComponent state() {
        ItemStack filter = filter();
        if (filter.isEmpty())
            return Component.translatable(KEY + "alarm.choose");
        return Component.translatable(KEY + (signal > 0 ? "alarm.low" : "alarm.ok"), filter.getHoverName(), stock, limit());
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(state());
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(state(), signal > 0 ? ChatFormatting.RED : ChatFormatting.GREEN));
    }
}
