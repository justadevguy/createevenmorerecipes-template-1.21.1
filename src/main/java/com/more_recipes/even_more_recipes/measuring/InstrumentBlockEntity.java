package com.more_recipes.even_more_recipes.measuring;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base of the kinetic instruments. Every {@value #SAMPLE_TICKS} ticks the server asks the subclass for a
 * {@link Reading} (from the capacity, stress and speed Create already pushes into every network member, so nothing
 * walks the network) and syncs it when it changed. The client eases the needle towards the reading. The same text
 * lines serve the goggles and the Display Link.
 */
public abstract class InstrumentBlockEntity extends KineticBlockEntity implements InstrumentSource {

    public static final int SAMPLE_TICKS = 5;
    protected static final String KEY = "createevenmorerecipes.instrument.";

    /**
     * @param dial       needle position 0..1, {@code NaN} for a digits-only face
     * @param readout    the digits on the face; a newline splits two rows
     * @param comparator comparator level 0..15
     * @param lamp       the {@code LIT} block state
     * @param output     full redstone signal from the block
     * @param lines      goggle and Display Link text
     */
    public record Reading(float dial, String readout, int comparator, boolean lamp, boolean output, List<Component> lines) {
        public static final Reading EMPTY = new Reading(Float.NaN, "", 0, false, false, List.of());
    }

    private Reading reading = Reading.EMPTY;
    private float needle, previousNeedle;

    protected InstrumentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Server side: what the face shows now. */
    protected abstract Reading measure();

    /** Dial marks (0..1) of a switch's thresholds; empty for other instruments. Read on the client. */
    public float[] markers() {
        return new float[0];
    }

    /** A click with an empty hand (reset buttons); true when the instrument used it. */
    public boolean onEmptyHandUse(Player player) {
        return false;
    }

    @Override
    public Reading reading() {
        return reading;
    }

    public int comparatorLevel() {
        return reading.comparator();
    }

    public boolean redstoneOutput() {
        return reading.output();
    }

    public float needle(float partialTicks) {
        return Mth.lerp(partialTicks, previousNeedle, needle);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            previousNeedle = needle;
            float target = Float.isNaN(reading.dial()) ? 0 : reading.dial();
            needle += (target - needle) * 0.3f;
            return;
        }
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), SAMPLE_TICKS) == 0)
            refresh();
    }

    /** Takes a new reading now (server side). */
    protected void refresh() {
        if (level == null || level.isClientSide)
            return;
        Reading next = measure();
        Reading old = reading;
        if (next.equals(old))
            return;
        reading = next;
        setChanged();
        sendData();
        if (next.comparator() != old.comparator())
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (next.output() != old.output())
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        if (getBlockState().getValue(InstrumentBlock.LIT) != next.lamp())
            KineticBlockEntity.switchToBlockState(level, worldPosition, getBlockState().setValue(InstrumentBlock.LIT, next.lamp()));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (!Float.isNaN(reading.dial()))
            compound.putFloat("Dial", reading.dial()); // absent = digits only (NaN does not survive a round trip)
        compound.putString("Readout", reading.readout());
        compound.putInt("Comparator", reading.comparator());
        compound.putBoolean("Lamp", reading.lamp());
        compound.putBoolean("Output", reading.output());
        if (clientPacket) {
            ListTag lines = new ListTag();
            for (Component line : reading.lines())
                lines.add(StringTag.valueOf(Component.Serializer.toJson(line, registries)));
            compound.put("Lines", lines);
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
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

    // ---- Shared formatting --------------------------------------------------------------------------------------

    protected static Component line(String key, Object... args) {
        return Component.translatable(KEY + key, args);
    }

    protected static Component value(String text) {
        return Component.literal(text).withStyle(ChatFormatting.AQUA);
    }

    /** A number short enough for a face: 9,999 / 12.3k / 4.5M. */
    public static String compact(double number) {
        if (number < 10_000)
            return String.format(Locale.ROOT, "%.0f", number);
        if (number < 1_000_000)
            return String.format(Locale.ROOT, "%.1fk", number / 1000);
        return String.format(Locale.ROOT, "%.1fM", number / 1_000_000);
    }

    protected static String su(double number) {
        return String.format(Locale.ROOT, "%,.0f", number);
    }

    /** Usage of the network this block is on, live: 0 when off a network, 1 while overstressed. */
    protected float usage() {
        if (!hasNetwork())
            return 0;
        if (isOverStressed())
            return 1;
        return capacity > 0 ? stress / capacity : stress > 0 ? 1 : 0;
    }

    protected float networkCapacity() {
        return hasNetwork() ? capacity : 0;
    }

    protected float networkStress() {
        return hasNetwork() ? stress : 0;
    }

    protected static int scale(float fraction) {
        return fraction <= 0 ? 0 : Math.max(1, Math.min(15, Math.round(fraction * 15)));
    }
}
