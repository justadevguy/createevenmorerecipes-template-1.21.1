package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import com.more_recipes.even_more_recipes.measuring.InstrumentSource;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Base of the wall panels. Every {@value #SAMPLE_TICKS} ticks the server rebuilds the {@link Cell}s of its slots from
 * the linked sources and lets the subclass fold them into one {@link Reading} (comparator, signal, goggle and Display
 * Link lines), syncing when either changed.
 */
public abstract class PanelBlockEntity extends SmartBlockEntity implements InstrumentSource, IHaveGoggleInformation {

    public static final int SAMPLE_TICKS = 10;
    protected static final String KEY = "createevenmorerecipes.panel.";

    /** What one slot shows. {@code dial} is {@code NaN} for a digits-only source. */
    public record Cell(boolean linked, String label, float dial, String readout, boolean on, boolean offline) {
        public static final Cell EMPTY = new Cell(false, "", Float.NaN, "", false, false);
    }

    private final Link[] links;
    private final Cell[] cells;
    private Reading reading = Reading.EMPTY;

    protected PanelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        links = new Link[slots];
        cells = new Cell[slots];
        Arrays.fill(cells, Cell.EMPTY);
    }

    /** Server side: the whole panel's reading, after the cells were refreshed. */
    protected abstract Reading measure();

    /** The slot a click at {@code u} (viewer's left to right) and {@code v} (top to bottom), both 0..1, falls on. */
    public int slotAt(float u, float v) {
        return 0;
    }

    /** What the renderer may draw outside the block space. */
    public AABB getRenderBox() {
        return new AABB(worldPosition);
    }

    /** Dial marks (0..1) drawn on the first slot's dial. */
    public float[] markers() {
        return new float[0];
    }

    public boolean onEmptyHandUse(Player player) {
        return false;
    }

    /** A panel with linked slots that still draws its own reading instead of slot 0. */
    public boolean showsOwn() {
        return links.length == 0;
    }

    public int slots() {
        return links.length;
    }

    public Link link(int slot) {
        return links[slot];
    }

    public Cell cell(int slot) {
        return cells[slot];
    }

    @Override
    public Reading reading() {
        return reading;
    }

    public void setLink(int slot, Link link) {
        links[slot] = link;
        refresh();
        notifyUpdate();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide
            && Math.floorMod(level.getGameTime() + worldPosition.hashCode(), SAMPLE_TICKS) == 0)
            refresh();
    }

    protected void refresh() {
        if (level == null || level.isClientSide)
            return;
        boolean changed = false;
        for (int slot = 0; slot < links.length; slot++) {
            Cell next = links[slot] == null ? Cell.EMPTY : cellOf(links[slot]);
            changed |= !next.equals(cells[slot]);
            cells[slot] = next;
        }
        Reading next = measure();
        Reading old = reading;
        if (!changed && next.equals(old))
            return;
        reading = next;
        setChanged();
        sendData();
        if (next.comparator() != old.comparator())
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (next.output() != old.output())
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
    }

    /** The cell a link shows now. */
    protected Cell cellOf(Link link) {
        Reading source = Readings.read(level, link.pos());
        String label = link.label();
        if (label.isEmpty() && level.isLoaded(link.pos()))
            label = level.getBlockState(link.pos()).getBlock().getName().getString();
        if (source == null)
            return new Cell(true, label, Float.NaN, "--", false, true);
        String readout = source.readout().replace('\n', '/');
        if (link.scaled() && !Float.isNaN(source.dial())) {
            float value = link.min() + source.dial() * (link.max() - link.min());
            boolean fine = Math.abs(link.max() - link.min()) <= 20;
            readout = String.format(Locale.ROOT, fine ? "%.1f" : "%.0f", value) + link.unit();
        }
        boolean on = source.lamp() || source.output();
        return new Cell(true, label, source.dial(), readout, on, false);
    }

    /** The reading of the link in {@code slot}, or null. */
    protected Reading sourceOf(int slot) {
        return links[slot] == null ? null : Readings.read(level, links[slot].pos());
    }

    protected static Component line(String key, Object... args) {
        return Component.translatable(KEY + key, args);
    }

    /** "label: value" for the goggles and the Display Link. */
    protected static Component cellLine(Cell cell) {
        return Component.literal(cell.label() + ": ").append(cell.offline()
            ? line("offline") : Component.literal(cell.readout()).withStyle(ChatFormatting.AQUA));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        ListTag list = new ListTag();
        for (int slot = 0; slot < links.length; slot++) {
            CompoundTag tag = links[slot] == null ? new CompoundTag() : links[slot].save();
            Cell cell = cells[slot];
            if (cell.linked()) {
                tag.putString("Shown", cell.label());
                if (!Float.isNaN(cell.dial()))
                    tag.putFloat("Dial", cell.dial());
                tag.putString("Readout", cell.readout());
                tag.putBoolean("On", cell.on());
                tag.putBoolean("Offline", cell.offline());
            }
            list.add(tag);
        }
        compound.put("Slots", list);
        if (!Float.isNaN(reading.dial()))
            compound.putFloat("Dial", reading.dial());
        compound.putString("Readout", reading.readout());
        compound.putInt("Comparator", reading.comparator());
        compound.putBoolean("Lamp", reading.lamp());
        compound.putBoolean("Output", reading.output());
        ListTag lines = new ListTag();
        for (Component line : reading.lines())
            lines.add(StringTag.valueOf(Component.Serializer.toJson(line, registries)));
        compound.put("Lines", lines);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        ListTag list = compound.getList("Slots", Tag.TAG_COMPOUND);
        for (int slot = 0; slot < links.length; slot++) {
            CompoundTag tag = list.getCompound(slot);
            links[slot] = tag.contains("Pos") ? Link.load(tag) : null;
            cells[slot] = tag.contains("Readout")
                ? new Cell(true, tag.getString("Shown"), tag.contains("Dial") ? tag.getFloat("Dial") : Float.NaN,
                    tag.getString("Readout"), tag.getBoolean("On"), tag.getBoolean("Offline"))
                : Cell.EMPTY;
        }
        List<Component> lines = new ArrayList<>();
        for (Tag tag : compound.getList("Lines", Tag.TAG_STRING)) {
            MutableComponent line = Component.Serializer.fromJson(tag.getAsString(), registries);
            if (line != null)
                lines.add(line);
        }
        reading = new Reading(compound.contains("Dial") ? compound.getFloat("Dial") : Float.NaN,
            compound.getString("Readout"), compound.getInt("Comparator"), compound.getBoolean("Lamp"),
            compound.getBoolean("Output"), lines);
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        for (Component line : reading.lines())
            tooltip.add(Component.literal("    ").append(line).withStyle(ChatFormatting.GRAY));
        return true;
    }
}
