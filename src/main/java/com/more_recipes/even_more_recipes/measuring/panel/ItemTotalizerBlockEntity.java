package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lifetime counts, by item, of what passed on the block behind. The face shows the total, the goggles the
 * {@value #SHOWN} biggest; past {@value #MAX_TYPES} kinds only the total grows. A sneaking empty hand clears it.
 */
public class ItemTotalizerBlockEntity extends SensorPanelBlockEntity {

    public static final int MAX_TYPES = 64;
    public static final int SHOWN = 5;

    private final Map<Item, Long> counts = new LinkedHashMap<>();
    private long total;

    public ItemTotalizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false);
    }

    @Override
    protected void onFlow(ItemStack stack, int count) {
        total += count;
        Item item = stack.getItem();
        if (counts.containsKey(item) || counts.size() < MAX_TYPES)
            counts.merge(item, (long) count, Long::sum);
        setChanged();
    }

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (!player.isShiftKeyDown())
            return false;
        if (level != null && !level.isClientSide) {
            counts.clear();
            total = 0;
            setChanged();
            refresh();
        }
        return true;
    }

    @Override
    protected Reading measure() {
        List<Component> lines = new ArrayList<>();
        lines.add(line("total", total));
        counts.entrySet().stream()
            .sorted(Map.Entry.<Item, Long>comparingByValue().reversed())
            .limit(SHOWN)
            .forEach(e -> lines.add(Component.literal(e.getValue() + " x ")
                .withStyle(ChatFormatting.AQUA)
                .append(e.getKey().getDescription())));
        if (counts.size() > SHOWN)
            lines.add(line("more_kinds", counts.size() - SHOWN));
        // One level per doubling: 1 item = 1, 16384 and more = 15.
        int comparator = total <= 0 ? 0 : Math.min(15, 64 - Long.numberOfLeadingZeros(total));
        return new Reading(Float.NaN, InstrumentBlockEntity.compact(total), comparator, false, false, lines);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (!clientPacket) {
            CompoundTag tag = new CompoundTag();
            counts.forEach((item, n) -> tag.putLong(BuiltInRegistries.ITEM.getKey(item).toString(), n));
            compound.put("Counts", tag);
            compound.putLong("Total", total);
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (!clientPacket) {
            counts.clear();
            CompoundTag tag = compound.getCompound("Counts");
            for (String key : tag.getAllKeys()) {
                ResourceLocation id = ResourceLocation.tryParse(key);
                if (id != null)
                    BuiltInRegistries.ITEM.getOptional(id).ifPresent(item -> counts.put(item, tag.getLong(key)));
            }
            total = compound.getLong("Total");
        }
        super.read(compound, registries, clientPacket);
    }
}
