package com.more_recipes.even_more_recipes.util.device;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import java.util.Locale;
import java.util.function.BooleanSupplier;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;

/**
 * Progress of a device: waits for {@code when}, stops for redstone, speed, heat, cold or a full output, then runs {@code then}.
 * <pre>
 * parts.cycle(40).when(() -&gt; hasInputs()).room(() -&gt; outputFits()).then(() -&gt; craft()).minRpm(16).perRpm(32).heated(HeatCondition.HEATED);
 * </pre>
 * {@code minRpm} and {@code perRpm} only mean something on a {@link KineticDevice}.
 */
public final class DeviceCycle {
    public enum State {
        IDLE(ChatFormatting.GRAY), RUNNING(ChatFormatting.GREEN), PAUSED(ChatFormatting.YELLOW), NO_POWER(ChatFormatting.GOLD),
        TOO_SLOW(ChatFormatting.GOLD), NEEDS_HEAT(ChatFormatting.GOLD), NEEDS_COLD(ChatFormatting.AQUA),
        STALLED(ChatFormatting.RED);

        private final ChatFormatting colour;

        State(ChatFormatting colour) {
            this.colour = colour;
        }

        public ChatFormatting colour() {
            return colour;
        }
    }

    private static final int SYNC_TICKS = 10;

    private final SyncedBlockEntity owner;
    private final int ticks;
    private BooleanSupplier ready = () -> true;
    private BooleanSupplier room = () -> true;
    private Runnable done = () -> {};
    private boolean redstonePauses;
    private float minRpm = 1;
    private float perRpm;
    private HeatCondition heat = HeatCondition.NONE;
    private boolean ultra;
    private ColdLevel cold = ColdLevel.NONE;
    private float progress;
    private State state = State.IDLE;

    DeviceCycle(SyncedBlockEntity owner, int ticks) {
        this.owner = owner;
        this.ticks = ticks;
    }

    /** The inputs are there. */
    public DeviceCycle when(BooleanSupplier inputs) {
        ready = inputs;
        return this;
    }

    /** The results fit. */
    public DeviceCycle room(BooleanSupplier outputs) {
        room = outputs;
        return this;
    }

    /** Takes the inputs and makes the results. */
    public DeviceCycle then(Runnable work) {
        done = work;
        return this;
    }

    public DeviceCycle pausedByRedstone() {
        redstonePauses = true;
        return this;
    }

    public DeviceCycle minRpm(float rpm) {
        minRpm = rpm;
        return this;
    }

    /** Progress grows with speed: {@code rpm / reference} steps a tick. Without it one step a tick. */
    public DeviceCycle perRpm(float reference) {
        perRpm = reference;
        return this;
    }

    /** Needs a Blaze Burner of at least this heat below. */
    public DeviceCycle heated(HeatCondition condition) {
        heat = condition;
        return this;
    }

    /** Needs Ultra heat below. */
    public DeviceCycle ultraHeated() {
        heat = HeatCondition.SUPERHEATED;
        ultra = true;
        return this;
    }

    /** Needs a Cold Plate of at least this level on any side. */
    public DeviceCycle cooled(ColdLevel level) {
        cold = level;
        return this;
    }

    public State state() {
        return state;
    }

    public int progressPercent() {
        return Math.min(100, (int) (progress * 100 / ticks));
    }

    public MutableComponent statusLine() {
        String key = "createevenmorerecipes.device.state." + state.name().toLowerCase(Locale.ROOT);
        return state == State.RUNNING ? Component.translatable(key, progressPercent()) : Component.translatable(key);
    }

    private State check() {
        if (!ready.getAsBoolean())
            return State.IDLE;
        if (owner instanceof Device device && device.parts().fittings.missing() != null)
            return State.PAUSED;
        Level level = owner.getLevel();
        BlockPos pos = owner.getBlockPos();
        if (redstonePauses && level.hasNeighborSignal(pos))
            return State.PAUSED;
        if (owner instanceof KineticBlockEntity kinetic) {
            float speed = Math.abs(kinetic.getSpeed());
            if (speed == 0 || kinetic.isOverStressed())
                return State.NO_POWER;
            if (speed < minRpm)
                return State.TOO_SLOW;
        }
        if (heat != HeatCondition.NONE) {
            AutoclaveHeat below = AutoclaveHeat.of(level.getBlockState(pos.below()));
            if (!below.satisfies(heat) || ultra && !below.ultra())
                return State.NEEDS_HEAT;
        }
        if (cold != ColdLevel.NONE && !ColdLevel.around(level, pos).satisfies(cold))
            return State.NEEDS_COLD;
        return room.getAsBoolean() ? State.RUNNING : State.STALLED;
    }

    /** Server only. Losing the inputs resets the progress; every other stop keeps it. */
    void tick() {
        State before = state;
        state = check();
        boolean sync = state != before;
        if (state == State.IDLE) {
            progress = 0;
        } else if (state == State.RUNNING) {
            float tier = WorkshopMachines.twinTier(owner.getBlockState().getBlock()).speedFactor();
            progress += tier * (owner instanceof Device device ? device.parts().fittings.speedFactor() : 1) * (perRpm > 0 && owner instanceof KineticBlockEntity kinetic ? Math.abs(kinetic.getSpeed()) / perRpm : 1);
            if (progress >= ticks) {
                progress = 0;
                done.run();
                if (owner instanceof Device device)
                    device.parts().fittings.used(1);
                sync = true;
            } else {
                sync |= owner.getLevel().getGameTime() % SYNC_TICKS == 0;
            }
            owner.setChanged();
        }
        if (sync) {
            owner.setChanged();
            owner.sendData();
        }
    }

    void write(CompoundTag tag) {
        tag.putFloat("Progress", progress);
        tag.putString("State", state.name());
    }

    void read(CompoundTag tag) {
        progress = tag.getFloat("Progress");
        state = State.IDLE;
        for (State known : State.values())
            if (known.name().equals(tag.getString("State")))
                state = known;
    }
}
