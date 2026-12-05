package com.more_recipes.even_more_recipes.kinetic.transmission;

import java.util.List;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Keeps its network out of overstress by slowing the downstream side. Stress scales with RPM, so the downstream
 * modifier steps through {@link #STEPS}. Usage (the network's stress over capacity) comes from the fields Create
 * already pushes into every member, so there is no network walk.
 * <p>
 * At most one step change every {@link #COOLDOWN} ticks. Above the target it steps down; it steps back up only when
 * the usage, scaled as if all of it followed the speed, would still sit 5 points under the target, so it doesn't
 * flap. At the last step it stays put even when still over the target.
 */
public class KineticGovernorBlockEntity extends TransmissionBlockEntity {

    public static final float[] STEPS = {1f, 0.75f, 0.5f, 0.25f};
    public static final String[] STEP_LABELS = {"1", "3/4", "1/2", "1/4"};
    public static final int COOLDOWN = 20;
    public static final int MIN_TARGET = 50, MAX_TARGET = 100, DEFAULT_TARGET = 90;
    /** How far under the target the scaled usage must be before the governor speeds up. */
    public static final float HYSTERESIS = 0.05f;

    private TransmissionSetting target;
    private int step;
    private int cooldown = COOLDOWN;

    public KineticGovernorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        target = new TransmissionSetting(Component.translatable("createevenmorerecipes.transmission.governor.label"), this,
            new CenteredSideValueBoxTransform((state, face) -> face.getAxis() != state.getValue(RotatedPillarKineticBlock.AXIS)),
            MIN_TARGET, MAX_TARGET, 10, DEFAULT_TARGET, v -> v + "%");
        behaviours.add(target);
    }

    public int step() {
        return step;
    }

    public float targetUsage() {
        return target.getValue() / 100f;
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        return isDownstream(face) ? STEPS[step] : 1;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (!hasSource())
            return;

        float usage = usage();
        float goal = targetUsage();
        if (usage > goal && step < STEPS.length - 1)
            setStep(step + 1);
        else if (step > 0 && usage * STEPS[step - 1] / STEPS[step] < goal - HYSTERESIS)
            setStep(step - 1);
    }

    private void setStep(int newStep) {
        step = newStep;
        cooldown = COOLDOWN;
        BlockState state = getBlockState();
        boolean throttled = newStep > 0;
        if (state.getValue(KineticGovernorBlock.THROTTLED) != throttled)
            level.setBlock(worldPosition, state.setValue(KineticGovernorBlock.THROTTLED, throttled), Block.UPDATE_CLIENTS);
        sendData();
        setChanged();
        if (getBlockState().getBlock() instanceof TransmissionBlock block)
            block.detachKinetics(level, worldPosition, true);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("GovernorStep", step);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        step = Math.max(0, Math.min(STEPS.length - 1, compound.getInt("GovernorStep")));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        title(tooltip);
        line(tooltip, "createevenmorerecipes.transmission.governor.step", step > 0 ? ChatFormatting.GOLD : ChatFormatting.GREEN,
            STEP_LABELS[step]);
        line(tooltip, "createevenmorerecipes.transmission.usage", usage() > targetUsage() ? ChatFormatting.GOLD : ChatFormatting.AQUA,
            percent(usage()));
        line(tooltip, "createevenmorerecipes.transmission.governor.target", ChatFormatting.AQUA, percent(targetUsage()));
        line(tooltip, "createevenmorerecipes.transmission.input", ChatFormatting.AQUA, rpm(getTheoreticalSpeed()));
        line(tooltip, "createevenmorerecipes.transmission.output", ChatFormatting.AQUA, rpm(downstreamSpeed()));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
