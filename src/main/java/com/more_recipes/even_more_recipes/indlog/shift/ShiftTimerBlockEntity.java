package com.more_recipes.even_more_recipes.indlog.shift;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Shift Timer: a redstone window by time of day. Three value boxes on its front: the hour the shift starts (the
 * in-game clock, 06:00 at dawn), how many hours it lasts and how often (every Nth day). While the shift is on it
 * powers all sides. It looks at the clock once a second.
 */
public class ShiftTimerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_INTERVAL = 20;
    public static final int TICKS_PER_HOUR = 1000;
    public static final int TICKS_PER_DAY = 24000;
    /** Day time 0 is 06:00 on the clock: the clock reads (dayTime + 6000) mod 24000. */
    public static final int DAWN_OFFSET = 6000;

    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private ScrollValueBehaviour start;
    private ScrollValueBehaviour length;
    private ScrollValueBehaviour every;
    private int timer;

    public ShiftTimerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        timer = Math.floorMod(pos.hashCode(), CHECK_INTERVAL);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        start = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.shift_timer.start"), this, new FrontBox(4, 11.5f))
            .between(0, 23);
        start.withFormatter(ShiftTimerBlockEntity::clock);
        start.setValue(6);
        length = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.shift_timer.length"), this, new FrontBox(8, 11.5f))
            .between(1, 24);
        length.withFormatter(hours -> hours + "h");
        length.setValue(8);
        every = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.shift_timer.every"), this, new FrontBox(12, 11.5f))
            .between(1, 7);
        every.withFormatter(days -> days == 1 ? "daily" : "/" + days + "d");
        every.setValue(1);
        behaviours.add(start);
        behaviours.add(length);
        behaviours.add(every);
    }

    public static String clock(int hour) {
        return String.format("%02d:00", Math.floorMod(hour, 24));
    }

    public int startHour() {
        return start.getValue();
    }

    public int lengthHours() {
        return length.getValue();
    }

    public int everyDays() {
        return every.getValue();
    }

    /** Whether the shift {@code (start, length, every)} is on at day time {@code dayTime}. Pure, so it is easy to test. */
    public static boolean isOn(long dayTime, int startHour, int lengthHours, int everyDays) {
        long sinceShiftStart = dayTime + DAWN_OFFSET - (long) startHour * TICKS_PER_HOUR;
        long shiftDay = Math.floorDiv(sinceShiftStart, TICKS_PER_DAY);
        long into = Math.floorMod(sinceShiftStart, TICKS_PER_DAY);
        return into < (long) lengthHours * TICKS_PER_HOUR && Math.floorMod(shiftDay, (long) Math.max(1, everyDays)) == 0;
    }

    public boolean isOn() {
        return level != null && isOn(level.getDayTime(), startHour(), lengthHours(), everyDays());
    }

    /** Hours until the shift next starts or ends (a rough read-out for the Display Source), at least 1. */
    public int hoursToChange() {
        if (level == null)
            return 0;
        boolean on = isOn();
        long time = level.getDayTime();
        for (int hours = 1; hours <= 24 * 7; hours++)
            if (isOn(time + (long) hours * TICKS_PER_HOUR, startHour(), lengthHours(), everyDays()) != on)
                return hours;
        return 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer < CHECK_INTERVAL)
            return;
        timer = 0;
        boolean on = isOn();
        BlockState state = getBlockState();
        if (state.getValue(ShiftTimerBlock.POWERED) != on) {
            level.setBlock(worldPosition, state.setValue(ShiftTimerBlock.POWERED, on), 3);
            level.updateNeighborsAt(worldPosition, state.getBlock());
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.shift_timer")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.shift_timer.window",
            clock(startHour()), clock(startHour() + lengthHours()), everyDays()).withStyle(ChatFormatting.WHITE)));
        boolean on = getBlockState().getValue(ShiftTimerBlock.POWERED);
        tooltip.add(Component.literal("    ").append(Component.translatable(on
            ? "createevenmorerecipes.shift_timer.on" : "createevenmorerecipes.shift_timer.off")
            .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY)));
        return true;
    }

    /** A value box on the front face at a voxel position on that face. */
    private static class FrontBox extends ValueBoxTransform.Sided {

        private final float x;
        private final float y;

        FrontBox(float x, float y) {
            this.x = x;
            this.y = y;
        }

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(x, y, 15.5);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return state.getValue(ShiftTimerBlock.FACING) == direction;
        }

        @Override
        public float getScale() {
            return 0.35f;
        }
    }
}
