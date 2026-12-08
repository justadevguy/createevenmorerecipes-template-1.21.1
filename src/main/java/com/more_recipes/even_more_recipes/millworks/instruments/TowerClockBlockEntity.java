package com.more_recipes.even_more_recipes.millworks.instruments;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Tower Clock. The hour comes from the day time (tick 0 is 6:00). Two scroll values, the shift start and the shift end
 * (whole hours 0 to 23, defaults 6 and 18), each give a {@value #PULSE}-tick redstone pulse when the clock strikes that
 * hour; a comparator reads {@code round(hour x 15 / 23)}; every full hour it chimes.
 */
public class TowerClockBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Length of the pulse at the two shift hours, in ticks. */
    public static final int PULSE = 10;
    public static final int DEFAULT_START = 6, DEFAULT_END = 18;

    /** Distinct type, so the second scroll value gets its own value box (Create finds boxes through the behaviours list). */
    private static final BehaviourType<ShiftBehaviour> END_TYPE = new BehaviourType<>();

    /** Scroll value whose behaviour type is its own, so two of them can sit on one block entity. */
    private static final class ShiftBehaviour extends ScrollValueBehaviour {
        private final BehaviourType<?> type;

        ShiftBehaviour(Component label, SmartBlockEntity be, FaceSlot slot, BehaviourType<?> type, int initial) {
            super(label, be, slot);
            this.type = type;
            this.value = initial;
        }

        @Override
        public BehaviourType<?> getType() {
            return type;
        }
    }

    private ShiftBehaviour start, end;
    private int lastHour = -1;
    private int pulse;
    /** Hour shown on the face, for the comparator (server) and goggles. */
    private int hour;

    public TowerClockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        start = new ShiftBehaviour(Component.translatable("createevenmorerecipes.millworks.tower_clock.shift_start"), this,
            new FaceSlot(true, 4, 3, 12, .4f), ScrollValueBehaviour.TYPE, DEFAULT_START);
        end = new ShiftBehaviour(Component.translatable("createevenmorerecipes.millworks.tower_clock.shift_end"), this,
            new FaceSlot(false, 12, 3, 12, .4f), END_TYPE, DEFAULT_END);
        for (ShiftBehaviour shift : List.of(start, end)) {
            shift.between(0, 23);
            shift.withFormatter(h -> String.format("%02d:00", h));
            behaviours.add(shift);
        }
    }

    /** Hour of the day (0 to 23) for a day time in ticks. */
    public static int hourOf(long dayTime) {
        return (int) Math.floorMod(dayTime / 1000 + 6, 24L);
    }

    /** Minute (0 to 59) for a day time in ticks. */
    public static int minuteOf(long dayTime) {
        return (int) (Math.floorMod(dayTime, 1000L) * 60 / 1000);
    }

    /** Comparator output: {@code round(hour x 15 / 23)}. */
    public int signal() {
        return Math.round(hour * 15f / 23f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (pulse > 0 && --pulse == 0)
            setPowered(false);
        int now = hourOf(level.getDayTime());
        if (now == lastHour)
            return;
        boolean first = lastHour < 0;
        lastHour = now;
        hour = now;
        if (!first) {
            level.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.0f, 1.0f);
            if (now == start.getValue() || now == end.getValue()) {
                pulse = PULSE;
                setPowered(true);
            }
        }
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
    }

    private void setPowered(boolean powered) {
        BlockState state = getBlockState();
        if (state.getValue(TowerClockBlock.POWERED) == powered)
            return;
        level.setBlock(worldPosition, state.setValue(TowerClockBlock.POWERED, powered), Block.UPDATE_ALL);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Pulse", pulse);
        tag.putInt("Hour", hour);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        pulse = tag.getInt("Pulse");
        hour = tag.getInt("Hour");
        if (!clientPacket)
            lastHour = hour; // no chime on loading
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.tower_clock.";
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "title")));
        long time = level == null ? 0 : level.getDayTime();
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "time",
            Component.literal(String.format("%02d:%02d", hourOf(time), minuteOf(time))).withStyle(ChatFormatting.AQUA))
            .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "shift",
            Component.literal(String.format("%02d:00", start.getValue())).withStyle(ChatFormatting.AQUA),
            Component.literal(String.format("%02d:00", end.getValue())).withStyle(ChatFormatting.AQUA))
            .withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
