package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Timetable Depot: a depot (16 trolleys, empty ones only) with a Route Card slot. Every trolley it sends without a route
 * of its own gets a copy of the card's route (from the first stop). In Auto it sends on a clock ({@link #CLOCKS} ticks per
 * wrench step) instead of every second.
 */
public class TimetableDepotBlockEntity extends TrolleyDepotBlockEntity {

    /** Ticks between two sends in Auto, per wrench step: 1 s, 10 s, 1 min, 5 min. */
    public static final int[] CLOCKS = {20, 200, 1200, 6000};

    private ItemStack card = ItemStack.EMPTY;
    private int clock;

    public TimetableDepotBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean hasCard() {
        return !card.isEmpty();
    }

    /** The route on the card (null when the slot is empty or the card is blank). */
    public RouteData cardRoute() {
        RouteData data = Routes.of(card);
        return data == null || data.isEmpty() ? null : data;
    }

    /** Puts {@code next} into the slot and returns what was there. */
    ItemStack swapCard(ItemStack next) {
        ItemStack previous = card;
        card = next;
        setChanged();
        sendData();
        return previous;
    }

    /** The next wrench state: from Manual to Auto (fastest clock), through the slower clocks, then Manual again. Returns the new AUTO value. */
    boolean nextClock(boolean autoNow) {
        if (!autoNow) {
            clock = 0;
            return true;
        }
        if (clock + 1 < CLOCKS.length) {
            clock++;
            setChanged();
            sendData();
            return true;
        }
        clock = 0;
        return false;
    }

    @Override
    protected int autoInterval() {
        return CLOCKS[Math.min(clock, CLOCKS.length - 1)];
    }

    @Override
    protected ItemStack prepare(ItemStack trolley) {
        RouteData data = cardRoute();
        if (data == null || Routes.routed(trolley))
            return trolley;
        ItemStack stamped = trolley.copy();
        Routes.set(stamped, data.restarted());
        return stamped;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server && !card.isEmpty()) {
            Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, card);
            card = ItemStack.EMPTY;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Clock", clock);
        if (!card.isEmpty())
            tag.put("Card", card.save(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        clock = Math.min(tag.getInt("Clock"), CLOCKS.length - 1);
        card = tag.contains("Card") ? ItemStack.parseOptional(registries, tag.getCompound("Card")) : ItemStack.EMPTY;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (auto())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.timetable.clock",
                CLOCKS[clock] / 20)).withStyle(ChatFormatting.AQUA));
        RouteData data = cardRoute();
        tooltip.add(Component.literal("    ").append(data == null ? Component.translatable("createevenmorerecipes.trolley.timetable.nocard")
            : Component.translatable("createevenmorerecipes.trolley.timetable.card", data.stops().size(),
                Component.translatable(data.loop() ? "createevenmorerecipes.trolley.route.loop_word"
                    : "createevenmorerecipes.trolley.route.oneway_word"))).withStyle(ChatFormatting.GRAY));
        return true;
    }
}
