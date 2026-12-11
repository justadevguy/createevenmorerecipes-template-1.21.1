package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import java.util.List;

import com.more_recipes.even_more_recipes.kinetic.transmission.RatioGearboxBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionSetting;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Hydraulic Motor's generator. Every {@value #SAMPLE_TICKS} ticks it reads its network ({@link HydraulicNetwork}):
 * the unit speed S (power / total impact), the total impact I, its efficiency e and the number of consumers N. With the
 * ratio r from the value box (1/2, 1 or 2, limited so the speed stays within the tier cap and Create's maximum) it turns
 * at S x r and offers I x e / N / r SU per RPM: its power is the network's power times e, split between the consumers.
 * It only calls {@code updateGeneratedRotation} when the rounded speed or the capacity really changed.
 */
public class MotorBlockEntity extends GeneratingKineticBlockEntity {

    public static final int SAMPLE_TICKS = 5;
    public static final float[] RATIOS = {0.5f, 1f, 2f};
    public static final String[] LABELS = {"1/2", "1", "2"};
    public static final int DEFAULT_INDEX = 1;

    /** What the motor is doing (goggles). */
    public enum State { RUNNING, HOLDING, NO_DRIVE, NO_LINE, OVERSIZE }

    private TransmissionSetting ratio;
    private int timer;
    /** The generated speed (whole RPM) and the stress capacity (SU per RPM) the last sample set. */
    private int targetSpeed;
    private float capacity;
    private State state = State.NO_LINE;
    private int efficiencyPercent;
    private int consumers = 1;
    private int inputRpm;

    public MotorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        timer = Math.floorMod(pos.hashCode(), SAMPLE_TICKS);
    }

    public HydraulicTier tier() {
        return ((MotorBlock) getBlockState().getBlock()).tier();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        ratio = new TransmissionSetting(Component.translatable("createevenmorerecipes.hydraulics.ratio.label"), this,
            new CenteredSideValueBoxTransform((state, face) -> face.getAxis() != state.getValue(RotatedPillarKineticBlock.AXIS)),
            0, RATIOS.length - 1, 1, DEFAULT_INDEX, i -> LABELS[i]);
        ratio.withCallback(i -> timer = SAMPLE_TICKS);
        behaviours.add(ratio);
    }

    /** The ratio chosen in the value box, before any limit. */
    public float configuredRatio() {
        return RATIOS[Math.max(0, Math.min(RATIOS.length - 1, ratio.getValue()))];
    }

    @Override
    public float getGeneratedSpeed() {
        return targetSpeed;
    }

    @Override
    public float calculateAddedStressCapacity() {
        lastCapacityProvided = targetSpeed > 0 ? capacity : 0;
        return lastCapacityProvided;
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
        if (++timer < SAMPLE_TICKS)
            return;
        timer = 0;
        sample();
    }

    private void sample() {
        HydraulicNetwork net = HydraulicNetworks.get(level, worldPosition);
        State next = State.NO_LINE;
        int speed = 0;
        float cap = 0;
        int eff = 0;
        int n = 1;
        int in = 0;
        if (net != null) {
            net.update(level.getGameTime());
            n = net.consumers();
            if (net.lineCount() == 0) {
                next = State.NO_LINE;
            } else if (net.isOversize()) {
                next = State.OVERSIZE;
            } else if (net.rpm() <= 0) {
                next = State.NO_DRIVE;
            } else {
                float s = net.rpm();
                float max = Math.min(tier().maxMotorRpm, AllConfigs.server().kinetics.maxRotationSpeed.get());
                float r = RatioGearboxBlockEntity.limit(configuredRatio(), s, max);
                speed = Math.max(1, Math.round(s * r));
                float e = net.efficiencyAt(worldPosition);
                cap = net.impact() * e * s / (n * speed);
                eff = Math.round(e * 100);
                in = Math.round(s);
                next = net.isHolding() ? State.HOLDING : State.RUNNING;
            }
        }
        boolean changed = speed != targetSpeed || Math.abs(cap - capacity) > 0.02f * Math.max(cap, capacity);
        boolean shown = next != state || eff != efficiencyPercent || n != consumers || in != inputRpm;
        state = next;
        efficiencyPercent = eff;
        consumers = n;
        inputRpm = in;
        if (changed) {
            targetSpeed = speed;
            capacity = cap;
            updateGeneratedRotation();
        } else if (shown) {
            sendData();
        }
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("TargetSpeed", targetSpeed);
        compound.putFloat("Capacity", capacity);
        compound.putInt("State", state.ordinal());
        compound.putInt("Efficiency", efficiencyPercent);
        compound.putInt("Consumers", consumers);
        compound.putInt("Input", inputRpm);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        targetSpeed = compound.getInt("TargetSpeed");
        capacity = compound.getFloat("Capacity");
        state = State.values()[Math.max(0, Math.min(State.values().length - 1, compound.getInt("State")))];
        efficiencyPercent = compound.getInt("Efficiency");
        consumers = compound.getInt("Consumers");
        inputRpm = compound.getInt("Input");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        HydraulicGoggles.title(tooltip, getBlockState());
        switch (state) {
            case RUNNING -> HydraulicGoggles.line(tooltip, "state.running", ChatFormatting.AQUA);
            case HOLDING -> HydraulicGoggles.line(tooltip, "state.holding", ChatFormatting.YELLOW);
            case NO_DRIVE -> HydraulicGoggles.line(tooltip, "state.no_drive", ChatFormatting.GOLD);
            case NO_LINE -> HydraulicGoggles.line(tooltip, "state.no_line", ChatFormatting.DARK_GRAY);
            case OVERSIZE -> HydraulicGoggles.line(tooltip, "state.oversize", ChatFormatting.RED);
        }
        HydraulicGoggles.line(tooltip, "ratio", ChatFormatting.AQUA, LABELS[Math.max(0, Math.min(LABELS.length - 1, ratio.getValue()))]);
        if (targetSpeed > 0) {
            HydraulicGoggles.line(tooltip, "pressure", ChatFormatting.GRAY, inputRpm);
            HydraulicGoggles.line(tooltip, "efficiency", ChatFormatting.GRAY, efficiencyPercent);
            HydraulicGoggles.line(tooltip, "consumers", ChatFormatting.GRAY, consumers);
        }
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
