package com.more_recipes.even_more_recipes.quartz.storm;

import java.util.List;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Piezo Generator's generator. Each strike of a Mechanical Press standing 2 blocks above it (the press hammers
 * the block under its head: this one) makes it generate {@value #RPM} RPM at {@value #CAPACITY} SU per RPM for
 * {@value #GRACE_TICKS} ticks; another strike inside that window restarts it. A press 3 blocks above works too, when
 * the block between (a Depot, Basin or belt) takes the hit and passes it on.
 * <p>
 * No mixin: every tick it reads the press's {@link PressingBehaviour#runningTicks} (one block entity lookup) and
 * counts a strike when that crosses {@code CYCLE / 2}, the tick Create applies the press. It only calls
 * {@code updateGeneratedRotation} when the output starts or stops.
 */
public class PiezoGeneratorBlockEntity extends GeneratingKineticBlockEntity {

    public static final int RPM = 32;
    /** SU per RPM: 8, so 256 SU in all at {@link #RPM}. */
    public static final int CAPACITY = 8;
    public static final int GRACE_TICKS = 60;
    private static final int STRIKE_AT = PressingBehaviour.CYCLE / 2;

    /** Ticks of output left. */
    private int remaining;
    /** The press's runningTicks last tick, or -1 when it was not running (or not known yet). */
    private int lastRunning = -1;
    private boolean known;

    public PiezoGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public float getGeneratedSpeed() {
        return remaining > 0 ? RPM : 0;
    }

    @Override
    public float calculateAddedStressCapacity() {
        lastCapacityProvided = CAPACITY;
        return CAPACITY;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean struck = checkPress();
        boolean wasOn = remaining > 0;
        if (struck)
            remaining = GRACE_TICKS;
        else if (remaining > 0)
            remaining--;
        if (wasOn != remaining > 0) {
            updateGeneratedRotation();
            sendData();
        }
    }

    /** True on the tick the press above passes its strike point. */
    private boolean checkPress() {
        PressingBehaviour press = pressAbove();
        int now = press != null && press.running && press.specifics.getKineticSpeed() != 0 ? press.runningTicks : -1;
        boolean struck = known && now >= STRIKE_AT && lastRunning < STRIKE_AT;
        lastRunning = now;
        known = true;
        return struck;
    }

    private PressingBehaviour pressAbove() {
        BlockEntity be = level.getBlockEntity(worldPosition.above(2));
        if (be instanceof MechanicalPressBlockEntity press)
            return press.getPressingBehaviour();
        // Three up: the press works on the block above this one (a Depot, Basin or belt) and the hit goes through it.
        if (!level.getBlockState(worldPosition.above()).isAir()
            && level.getBlockEntity(worldPosition.above(3)) instanceof MechanicalPressBlockEntity press)
            return press.getPressingBehaviour();
        return null;
    }

    public boolean isGenerating() {
        return remaining > 0;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Remaining", remaining);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        remaining = compound.getInt("Remaining");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component state = Component.translatable(remaining > 0 ? "createevenmorerecipes.piezo.struck" : "createevenmorerecipes.piezo.idle")
            .withStyle(remaining > 0 ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY);
        tooltip.add(Component.literal("    ").append(state));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
