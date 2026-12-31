package com.more_recipes.even_more_recipes.logext.link;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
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
 * Link Quota: the Stock Link sends at most this many items (set on the plate, 1 to 64 x 16 = 16 to 1024, default 128) per
 * minute (1200 ticks, counted from the first item sent). What is left is also the most it offers of any item. With several
 * Quotas the smallest amount left counts. The count is saved.
 */
public class LinkQuotaBlockEntity extends LinkExtBlockEntity {

    public static final int STEP = 16;
    public static final int MAX_STEPS = 64;
    public static final int DEFAULT_STEPS = 8;
    public static final int WINDOW_TICKS = 1200;

    private ScrollValueBehaviour amount;
    private int sent;
    private long windowStart = Long.MIN_VALUE;
    private boolean dirty;
    private int syncIn;

    public LinkQuotaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        amount = new ScrollValueBehaviour(Component.translatable(KEY + "quota.label"), this, new VaultFilterBlockEntity.PlateSlot()) {
            { value = DEFAULT_STEPS; }
        };
        amount.between(1, MAX_STEPS);
        amount.withFormatter(v -> String.valueOf(v * STEP));
        behaviours.add(amount);
    }

    public int cap() {
        return (amount == null ? DEFAULT_STEPS : amount.getValue()) * STEP;
    }

    private void rollWindow() {
        if (level != null && level.getGameTime() - windowStart >= WINDOW_TICKS) {
            sent = 0;
            windowStart = level.getGameTime();
        }
    }

    public int used() {
        if (level != null && level.getGameTime() - windowStart >= WINDOW_TICKS)
            return 0;
        return sent;
    }

    @Override
    public int quotaLeft() {
        rollWindow();
        return Math.max(0, cap() - sent);
    }

    @Override
    public void sent(ItemStack stack, int count) {
        rollWindow();
        sent += count;
        dirty = true;
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide && dirty && --syncIn <= 0) {
            syncIn = 20;
            dirty = false;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("QuotaSent", sent);
        tag.putLong("QuotaStart", windowStart);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        sent = tag.getInt("QuotaSent");
        windowStart = tag.contains("QuotaStart") ? tag.getLong("QuotaStart") : Long.MIN_VALUE;
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + "quota.readout", used(), cap()));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "quota.goggles", used(), cap()), ChatFormatting.GOLD));
    }
}
