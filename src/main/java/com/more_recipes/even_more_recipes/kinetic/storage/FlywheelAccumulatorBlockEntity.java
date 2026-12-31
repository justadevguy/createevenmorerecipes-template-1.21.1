package com.more_recipes.even_more_recipes.kinetic.storage;

import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.capabilities.Capabilities;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Flywheel Accumulator, Compressed Flywheel Accumulator and Clockwork Spring: stress storage, in SU·ticks.
 * <p>
 * <b>Member mode</b> (something else drives the network). The block's stress impact per RPM
 * ({@link #calculateStressApplied}) is dynamic: positive while it charges (it is a load) and <i>negative</i> while it
 * discharges. {@code KineticNetwork} just adds up its members' stress, so a negative member lowers the network's
 * stress, which is how the accumulator adds capacity without a mixin. Every {@value #REGULATE_INTERVAL} ticks (and
 * every tick while overstressed) it reads the network's stress and capacity from the fields Create pushes into every
 * member, takes out its own share, and:
 * <ul>
 * <li>discharges once the rest of the network goes above {@value #HIGH} of capacity (and keeps going while it is above
 * {@value #LOW}), by what brings it back down to {@value #LOW}, up to its discharge rate;</li>
 * <li>charges while the rest is below {@value #LOW}, by the headroom up to {@value #LOW}, up to its charge rate.</li>
 * </ul>
 * The gap between the two lines is the hysteresis. Accumulators update one after another (Create re-syncs the
 * network's stress into every member at once), so the second one sees the first one's share and several on one
 * network don't fight. Rates move in steps of {@link AccumulatorKind#step()} and the network is only told when the
 * value changes. Energy moves by exactly what the network counts for the block each tick, and nothing moves while
 * the network is stopped or overstressed. A network whose only sources are accumulators in backup is never charged
 * from (that would just shuffle charge around).
 * <p>
 * <b>Backup mode.</b> When the block loses its source (Create's {@code removeSource}, which also happens when the
 * driving generator stops) it waits {@value #BACKUP_DELAY} ticks: Create re-propagates a changed network (a motor's
 * new speed, a Gearshift flipping) within a tick, and taking over a line that is about to be re-driven, maybe the
 * other way round, would make Create pop a block. If it is still sourceless and charged after that, it becomes a
 * generator at the last speed it turned at (sign included), offering capacity up to its discharge rate, and drains by
 * the network's stress each tick. Empty, it stops (Create's own "generator stopped" path). If another source joins:
 * <ul>
 * <li>one at least as fast takes the line over (the accumulator gets a source), and the accumulator quietly drops
 * back to member mode on its next tick, removing its capacity entry;</li>
 * <li>a slower one is overpowered by the accumulator and joins its network as a second source; the accumulator then
 * stops generating, the line halts for a tick and the other source restarts it at its own speed.</li>
 * </ul>
 * A source joining with the opposite direction still makes Create break a block, exactly as two motors would.
 * <p>
 * The Clockwork Spring (the {@link AccumulatorKind#manual} kind) only charges while unpowered and only discharges
 * (peak shaving and backup) while powered; powered, idle and wound, it starts turning at its wind speed by itself.
 */
public class FlywheelAccumulatorBlockEntity extends GeneratingKineticBlockEntity {

    public static final int REGULATE_INTERVAL = 4;
    public static final int BACKUP_DELAY = 3;
    /** Charging fills the network up to this share of its capacity; discharging brings it back down to it. */
    public static final float LOW = 0.9f;
    /** Discharging starts once the rest of the network is above this share of its capacity. */
    public static final float HIGH = 0.95f;
    private static final int SYNC_INTERVAL = 20;

    public enum Mode { IDLE, CHARGING, DISCHARGING, BACKUP }

    // Assigned after super(): Create's constructor runs before this class's fields exist.
    private final AccumulatorKind kind;

    private long stored;
    /** SU per RPM reported to the network in member mode: positive while charging, negative while discharging. */
    private float impact;
    private boolean backup;
    /** The last speed the block turned at while something else drove it (the backup and spring speed). */
    private float lastSpeed;
    /** Ticks until a lost source turns this into a generator (0: nothing pending). */
    private int backupDelay;
    /** SU moved last tick: positive charging, negative discharging (goggles). */
    private float rate;
    private boolean powered;

    private int lastComparator = -1;
    private int syncTimer;
    private long lastSyncedStored = -1;
    private boolean dirtySync;

    public FlywheelAccumulatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, AccumulatorKind kind) {
        super(type, pos, state);
        this.kind = kind;
    }

    // ---- State --------------------------------------------------------------------------------------------------

    public AccumulatorKind kind() {
        return kind;
    }

    public long stored() {
        return stored;
    }

    public long storageCapacity() {
        return limit();
    }

    /** Sets the charge directly (clamped), e.g. from a test or the placed item. */
    public void setStored(long stored) {
        this.stored = Mth.clamp(stored, 0, limit());
        dirtySync = true;
        setChanged();
    }

    public float fraction() {
        return limit() == 0 ? 0 : stored / (float) limit();
    }

    public boolean isBackup() {
        return backup;
    }

    public float rate() {
        return rate;
    }

    public Mode mode() {
        if (backup)
            return Mode.BACKUP;
        if (rate > 0 || (rate == 0 && impact > 0))
            return Mode.CHARGING;
        if (rate < 0 || impact < 0)
            return Mode.DISCHARGING;
        return Mode.IDLE;
    }

    /** 0 when empty, then 1 to 15. */
    public int comparatorLevel() {
        if (stored <= 0)
            return 0;
        return Math.min(15, 1 + (int) (fraction() * 14));
    }

    /** The blockstate's lamp segments: 0 when empty, 1 to 4. */
    public int chargeLevel() {
        if (stored <= 0)
            return 0;
        return Math.min(4, 1 + (int) (fraction() * 4));
    }

    // ---- Kinetics -----------------------------------------------------------------------------------------------

    @Override
    public float calculateStressApplied() {
        float value = backup ? 0 : impact;
        lastStressApplied = value;
        return value;
    }

    @Override
    public float calculateAddedStressCapacity() {
        float value = backup && stored > 0 && lastSpeed != 0 ? kind.maxDischarge / Math.abs(lastSpeed) : 0;
        lastCapacityProvided = value;
        return value;
    }

    @Override
    public float getGeneratedSpeed() {
        return backup ? lastSpeed : 0;
    }

    @Override
    public void initialize() {
        super.initialize();
        // Loaded while generating: re-assert the source, as Create's motors do.
        if (backup && !hasSource())
            updateGeneratedRotation();
    }

    @Override
    public void removeSource() {
        float previous = getTheoreticalSpeed();
        boolean hadSource = hasSource();
        if (backup && hadSource) {
            // Overpowered a moment ago and not yet back in member mode: leave the capacity entry behind cleanly.
            backup = false;
            if (hasNetwork())
                getOrCreateNetwork().sources.remove(this);
        }
        super.removeSource();
        impact = 0;
        rate = 0;
        if (level == null || level.isClientSide)
            return;
        if (hadSource && previous != 0) {
            lastSpeed = previous;
            if (!backup)
                backupDelay = BACKUP_DELAY;
        }
        dirtySync = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (kind == AccumulatorKind.PUMPED && level.getGameTime() % 20 == 0)
            survey();

        powered = kind.manual && level.hasNeighborSignal(worldPosition);
        if (backup)
            tickBackup();
        else
            tickMember();
        updateIndicators();
    }

    /** How far up a Pumped Storage looks for its reservoir. */
    public static final int RESERVOIR_HEIGHT = 24;
    /** SU·ticks of capacity per mB of water and block of height. */
    public static final long PER_MB_PER_BLOCK = 16;

    private long reservoirLimit;

    private long limit() {
        return kind == AccumulatorKind.PUMPED ? reservoirLimit : kind.capacity;
    }

    /** The first fluid container above (air and pipes pass) holding water: more water and more height, more storage. */
    private void survey() {
        long found = 0;
        for (int height = 1; height <= RESERVOIR_HEIGHT; height++) {
            BlockPos at = worldPosition.above(height);
            if (!level.isLoaded(at))
                break;
            IFluidHandler tank = level.getCapability(Capabilities.FluidHandler.BLOCK, at, Direction.DOWN);
            if (tank == null)
                continue;
            long water = 0;
            for (int i = 0; i < tank.getTanks(); i++)
                if (tank.getFluidInTank(i).getFluid().is(FluidTags.WATER))
                    water += tank.getFluidInTank(i).getAmount();
            if (water > 0) {
                found = Math.min(kind.capacity, water * height * PER_MB_PER_BLOCK);
                break;
            }
        }
        if (found != reservoirLimit) {
            reservoirLimit = found;
            stored = Math.min(stored, found);
            setChanged();
            sendData();
        }
    }

    private boolean mayCharge() {
        return !kind.manual || !powered;
    }

    private boolean mayDischarge() {
        return !kind.manual || powered;
    }

    private boolean canBackup() {
        return stored > 0 && lastSpeed != 0 && mayDischarge();
    }

    private void tickMember() {
        float speed = getTheoreticalSpeed();
        if (hasSource() && speed != 0)
            lastSpeed = speed;

        if (backupDelay > 0 && --backupDelay == 0 && !hasSource() && speed == 0 && canBackup()) {
            startBackup();
            return;
        }
        // A wound spring with a signal and nothing else turning it starts by itself.
        if (kind.manual && backupDelay == 0 && !hasSource() && speed == 0 && canBackup()) {
            startBackup();
            return;
        }

        if (speed == 0 || !hasNetwork()) {
            rate = 0;
            if (hasNetwork())
                setImpact(0);
            else
                impact = 0;
            return;
        }

        boolean regulateNow = overStressed;
        float moved = 0;
        if (!overStressed && impact != 0) {
            moved = impact * Math.abs(speed);
            long delta;
            if (moved > 0) {
                delta = Math.min((long) Math.floor(moved), Math.max(0, limit() - stored));
            } else {
                delta = -Math.min((long) Math.ceil(-moved), stored);
            }
            stored += delta > 0 ? (long) Math.floor(delta * kind.efficiency()) : delta;
            moved = delta;
            if ((impact > 0 && stored >= limit()) || (impact < 0 && stored <= 0))
                regulateNow = true;
        }
        if (moved > 0 && kind.manual && level.getGameTime() % 6 == 0)
            // The ratchet clicking while the spring winds.
            level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, .12f, 1.9f);
        if (Math.signum(moved) != Math.signum(rate))
            dirtySync = true;
        rate = moved;

        if (regulateNow || Math.floorMod(level.getGameTime() + worldPosition.hashCode(), REGULATE_INTERVAL) == 0)
            regulate();
    }

    /** Picks the charge or discharge rate from the rest of the network's load (see the class comment). */
    private void regulate() {
        float speed = Math.abs(getTheoreticalSpeed());
        if (speed == 0 || !StressImpact.isEnabled()) {
            setImpact(0);
            return;
        }
        float own = impact * speed;
        float others = stress - own;
        float low = capacity * LOW;
        float high = capacity * HIGH;
        float step = kind.step();
        float target = 0;
        if (mayDischarge() && stored > 0 && others > low && (impact < 0 || others > high)) {
            float want = Math.min(others - low, kind.maxDischarge);
            target = -Math.min(kind.maxDischarge, (float) Math.ceil(want / step) * step);
        } else if (mayCharge() && stored < limit() && others < low && !onlyBackupSources()) {
            float want = Math.min(low - others, kind.maxCharge);
            target = (float) Math.floor(want / step) * step;
        }
        setImpact(target / speed);
    }

    /** True when every source of the network is an accumulator in backup (or the network has none loaded). */
    private boolean onlyBackupSources() {
        for (KineticBlockEntity source : getOrCreateNetwork().sources.keySet())
            if (!(source instanceof FlywheelAccumulatorBlockEntity accumulator && accumulator.backup))
                return false;
        return true;
    }

    private void setImpact(float value) {
        if (value == impact)
            return;
        impact = value;
        if (hasNetwork())
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
        dirtySync = true;
    }

    private void startBackup() {
        backupDelay = 0;
        impact = 0;
        backup = true;
        reActivateSource = false;
        updateGeneratedRotation();
        dirtySync = true;
        if (level instanceof ServerLevel server)
            FanAdvancements.awardNear(server, Vec3.atCenterOf(worldPosition), "kinetic/backup_power");
    }

    private void tickBackup() {
        if (hasSource()) {
            // A source at least as fast took the line over: carry on as an ordinary member.
            leaveBackup();
            return;
        }
        boolean otherSource = false;
        if (hasNetwork())
            for (KineticBlockEntity source : getOrCreateNetwork().sources.keySet())
                if (source != this && source.isSource()) {
                    otherSource = true;
                    break;
                }
        if (stored <= 0 || otherSource || !mayDischarge()) {
            stopBackup();
            return;
        }
        float draw = 0;
        if (!overStressed && getTheoreticalSpeed() != 0) {
            draw = Math.min(Math.max(stress, 0), kind.maxDischarge);
            stored = Math.max(0, stored - (long) Math.ceil(draw));
        }
        rate = -draw;
        if (stored <= 0)
            stopBackup();
    }

    /** Back to member mode, still driven by the source that took over. */
    private void leaveBackup() {
        backup = false;
        reActivateSource = false;
        if (hasNetwork()) {
            KineticNetwork network = getOrCreateNetwork();
            network.sources.remove(this);
            lastCapacityProvided = 0;
            network.updateCapacity();
            network.updateStressFor(this, calculateStressApplied());
        }
        rate = 0;
        dirtySync = true;
    }

    /** Stops generating: Create's own path for a generator whose speed drops to 0 (the line halts). */
    private void stopBackup() {
        backup = false;
        reActivateSource = false;
        rate = 0;
        if (hasNetwork())
            getOrCreateNetwork().sources.remove(this);
        updateGeneratedRotation();
        dirtySync = true;
    }

    // ---- Indicators and sync ------------------------------------------------------------------------------------

    private void updateIndicators() {
        BlockState state = getBlockState();
        int charge = chargeLevel();
        if (state.getBlock() instanceof FlywheelAccumulatorBlock && state.getValue(FlywheelAccumulatorBlock.CHARGE) != charge)
            level.setBlock(worldPosition, state.setValue(FlywheelAccumulatorBlock.CHARGE, charge), Block.UPDATE_ALL);
        int comparator = comparatorLevel();
        if (comparator != lastComparator) {
            lastComparator = comparator;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        syncTimer++;
        if (dirtySync || (syncTimer >= SYNC_INTERVAL && stored != lastSyncedStored)) {
            dirtySync = false;
            syncTimer = 0;
            lastSyncedStored = stored;
            sendData();
            setChanged();
        }
    }

    // ---- Saving and the item component --------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putLong("Stored", stored);
        compound.putFloat("Impact", impact);
        compound.putBoolean("Backup", backup);
        compound.putFloat("LastSpeed", lastSpeed);
        compound.putInt("BackupDelay", backupDelay);
        if (clientPacket) {
            compound.putFloat("Rate", rate);
            compound.putBoolean("Powered", powered);
        }
        compound.putLong("Reservoir", reservoirLimit);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        stored = compound.getLong("Stored");
        impact = compound.getFloat("Impact");
        backup = compound.getBoolean("Backup");
        lastSpeed = compound.getFloat("LastSpeed");
        backupDelay = compound.getInt("BackupDelay");
        if (clientPacket) {
            rate = compound.getFloat("Rate");
            powered = compound.getBoolean("Powered");
        }
        reservoirLimit = compound.getLong("Reservoir");
        super.read(compound, registries, clientPacket);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        StoredStress charge = input.get(KineticTier.STORED_STRESS.get());
        if (charge != null) {
            stored = Mth.clamp(charge.stored(), 0, kind.capacity);
            lastSpeed = charge.speed();
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (stored > 0)
            components.set(KineticTier.STORED_STRESS.get(), new StoredStress(stored, lastSpeed));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("Stored");
        tag.remove("LastSpeed");
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        line(tooltip, Component.translatable("createevenmorerecipes.accumulator.stored",
            Component.literal(String.format(Locale.ROOT, "%.0f%%", fraction() * 100)).withStyle(ChatFormatting.AQUA),
            Component.literal(suMinutes(stored)).withStyle(ChatFormatting.AQUA),
            Component.literal(suMinutes(limit())).withStyle(ChatFormatting.DARK_GRAY)), ChatFormatting.GRAY);
        Mode mode = mode();
        ChatFormatting colour = switch (mode) {
            case CHARGING -> ChatFormatting.GREEN;
            case DISCHARGING -> ChatFormatting.GOLD;
            case BACKUP -> ChatFormatting.LIGHT_PURPLE;
            case IDLE -> ChatFormatting.DARK_GRAY;
        };
        String modeKey = kind.manual && mode == Mode.CHARGING ? "winding" : mode.name().toLowerCase(Locale.ROOT);
        line(tooltip, Component.translatable("createevenmorerecipes.accumulator.mode",
            Component.translatable("createevenmorerecipes.accumulator.mode." + modeKey).withStyle(colour)), ChatFormatting.GRAY);
        if (rate != 0)
            line(tooltip, Component.translatable("createevenmorerecipes.accumulator.rate",
                Component.literal(String.format(Locale.ROOT, "%,.0f su", Math.abs(rate))).withStyle(ChatFormatting.AQUA)),
                ChatFormatting.GRAY);
        if (kind.manual)
            line(tooltip, Component.translatable(powered ? "createevenmorerecipes.accumulator.spring.releasing"
                : "createevenmorerecipes.accumulator.spring.winding"), ChatFormatting.DARK_GRAY);
        return true;
    }

    private static String suMinutes(long stored) {
        return String.format(Locale.ROOT, "%,.0f su·min", AccumulatorKind.suMinutes(stored));
    }

    private static void line(List<Component> tooltip, Component text, ChatFormatting colour) {
        tooltip.add(Component.literal("    ").append(text).withStyle(colour));
    }
}
