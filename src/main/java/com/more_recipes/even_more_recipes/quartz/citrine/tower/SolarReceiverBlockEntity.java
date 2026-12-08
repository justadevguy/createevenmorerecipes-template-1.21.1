package com.more_recipes.even_more_recipes.quartz.citrine.tower;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Solar Receiver's brain. Heliostats report in every 40 ticks ({@link #report}); the receiver remembers the last
 * report time of each and counts those from the last {@link #REPORT_WINDOW} ticks. While it is day and not
 * raining, 4+ heliostats make the block KINDLED and 8+ SEETHING (Create's {@code HEAT_LEVEL}, set only on a change).
 * <p>
 * Every loaded receiver is kept in a per-level registry (server side) so a heliostat finds one without scanning
 * blocks. Heliostat and receiver positions are only compared with each other (same frame), so a Sable sub-level
 * needs no conversion here: a heliostat in a plot never sees a receiver in the world (the coordinates are millions
 * of blocks apart).
 */
public class SolarReceiverBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** A heliostat counts while its last report is at most this many ticks old (two missed reports). */
    public static final int REPORT_WINDOW = 100;
    public static final int KINDLED_AT = 4;
    public static final int SEETHING_AT = 8;
    /** Heliostat reach, in blocks, horizontally. */
    public static final int RANGE = 16;
    /** After loading, heliostats get this long to report before the receiver changes its heat. */
    private static final int LOAD_GRACE = 60;

    private static final Map<Level, Long2ObjectOpenHashMap<SolarReceiverBlockEntity>> LOADED = new WeakHashMap<>();

    /** Heliostat position -> game time of its last report. */
    private final Long2LongOpenHashMap reports = new Long2LongOpenHashMap();
    private long gracePassed = -1;
    /** Reporting heliostats, kept up to date on the client for the goggles. */
    private int heliostats;

    public SolarReceiverBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    // ---- Registry ----------------------------------------------------------------------------------------------

    @Override
    public void initialize() {
        // The grace comes first: SmartBlockEntity.initialize ends with a lazyTick.
        if (level != null && !level.isClientSide) {
            LOADED.computeIfAbsent(level, l -> new Long2ObjectOpenHashMap<>()).put(worldPosition.asLong(), this);
            gracePassed = level.getGameTime() + LOAD_GRACE;
        }
        super.initialize();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        unregister();
    }

    private void unregister() {
        if (level == null || level.isClientSide)
            return;
        Long2ObjectOpenHashMap<SolarReceiverBlockEntity> map = LOADED.get(level);
        if (map != null)
            map.remove(worldPosition.asLong(), this);
    }

    /** The loaded receiver at {@code pos}, or null. */
    public static SolarReceiverBlockEntity at(Level level, BlockPos pos) {
        Long2ObjectOpenHashMap<SolarReceiverBlockEntity> map = LOADED.get(level);
        SolarReceiverBlockEntity be = map == null ? null : map.get(pos.asLong());
        return be == null || be.isRemoved() ? null : be;
    }

    /** The nearest loaded receiver within {@link #RANGE} blocks horizontally and higher than {@code from}, or null. */
    public static SolarReceiverBlockEntity find(Level level, BlockPos from) {
        Long2ObjectOpenHashMap<SolarReceiverBlockEntity> map = LOADED.get(level);
        if (map == null)
            return null;
        SolarReceiverBlockEntity best = null;
        long bestDist = Long.MAX_VALUE;
        for (var it = map.values().iterator(); it.hasNext();) {
            SolarReceiverBlockEntity be = it.next();
            if (be.isRemoved()) {
                it.remove();
                continue;
            }
            BlockPos p = be.worldPosition;
            if (p.getY() <= from.getY())
                continue;
            long dx = p.getX() - from.getX(), dz = p.getZ() - from.getZ();
            long dist = dx * dx + dz * dz;
            if (dist <= (long) RANGE * RANGE && dist < bestDist) {
                best = be;
                bestDist = dist;
            }
        }
        return best;
    }

    /** A heliostat says it is working (called every 40 ticks by {@link HeliostatBlockEntity}). */
    public void report(BlockPos heliostat, long gameTime) {
        reports.put(heliostat.asLong(), gameTime);
    }

    // ---- Heat --------------------------------------------------------------------------------------------------

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        int count = 0;
        for (var it = reports.long2LongEntrySet().iterator(); it.hasNext();) {
            if (now - it.next().getLongValue() > REPORT_WINDOW)
                it.remove();
            else
                count++;
        }
        if (count != heliostats) {
            heliostats = count;
            notifyUpdate();
        }
        if (now < gracePassed)
            return;

        boolean sunny = level.dimensionType().hasSkyLight() && level.isDay() && !level.isRaining();
        HeatLevel target = !sunny ? HeatLevel.NONE
            : count >= SEETHING_AT ? HeatLevel.SEETHING : count >= KINDLED_AT ? HeatLevel.KINDLED : HeatLevel.NONE;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof SolarReceiverBlock && state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != target)
            level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, target), 3);
    }

    // ---- Save, sync and goggles --------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (clientPacket)
            compound.putInt("Heliostats", heliostats);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (clientPacket)
            heliostats = compound.getInt("Heliostats");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.solar_receiver")));
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.solar_receiver.heliostats").withStyle(ChatFormatting.GRAY))
            .space()
            .add(CreateLang.number(heliostats).style(heliostats >= KINDLED_AT ? ChatFormatting.GOLD : ChatFormatting.RED))
            .text(ChatFormatting.DARK_GRAY, " / " + KINDLED_AT + " / " + SEETHING_AT)
            .forGoggles(tooltip, 1);

        HeatLevel heat = getBlockState().getValue(BlazeBurnerBlock.HEAT_LEVEL);
        String key = heat == HeatLevel.SEETHING ? "seething" : heat == HeatLevel.KINDLED ? "kindled" : "cold";
        ChatFormatting color = heat == HeatLevel.SEETHING ? ChatFormatting.GOLD
            : heat == HeatLevel.KINDLED ? ChatFormatting.YELLOW : ChatFormatting.GRAY;
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.solar_receiver.heat").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.solar_receiver.heat." + key).withStyle(color))
            .forGoggles(tooltip, 1);
        if (heat == HeatLevel.NONE && heliostats >= KINDLED_AT)
            tooltip.add(Component.literal("     ").append(
                Component.translatable("createevenmorerecipes.solar_receiver.no_sun").withStyle(ChatFormatting.DARK_GRAY)));
        return true;
    }
}
