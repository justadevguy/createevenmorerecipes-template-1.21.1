package com.more_recipes.even_more_recipes.drivekit;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.kinetic.transmission.RatioGearboxBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionBlock;
import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionSetting;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.infrastructure.config.AllConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class DriveBlockEntity extends TransmissionBlockEntity {

    private TransmissionSetting setting;
    /** An overload clutch stays open until a redstone pulse. */
    private boolean tripped;

    public DriveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private DriveSpec spec() {
        return ((DriveBlock) getBlockState().getBlock()).spec();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        DriveSpec spec = spec();
        if (spec.values().length < 2)
            return;
        setting = new TransmissionSetting(Component.translatable("createevenmorerecipes.drive." + key(spec.mode())), this,
            new CenteredSideValueBoxTransform((state, face) -> face.getAxis() != state.getValue(RotatedPillarKineticBlock.AXIS)),
            0, spec.values().length - 1, 1, 0, i -> label(spec, spec.values()[i]));
        setting.withCallback(i -> {
            if (level != null && !level.isClientSide && getBlockState().getBlock() instanceof TransmissionBlock block)
                block.detachKinetics(level, worldPosition, true);
        });
        behaviours.add(setting);
    }

    private static String key(DriveSpec.Mode mode) {
        return mode.name().toLowerCase(Locale.ROOT);
    }

    private static String label(DriveSpec spec, float value) {
        if (spec.mode() == DriveSpec.Mode.GOVERNOR)
            return Math.round(value) + " RPM";
        if (value < 1 && Math.abs(1 / value - Math.round(1 / value)) < 0.001f)
            return "1/" + Math.round(1 / value);
        return value == Math.round(value) ? "x" + Math.round(value) : "x" + value;
    }

    private float chosen() {
        float[] values = spec().values();
        if (values.length == 0)
            return 1;
        return values[setting == null ? 0 : Math.max(0, Math.min(values.length - 1, setting.getValue()))];
    }

    /** Whether a clutch is open, a ratio drive reversed or stopped, or a governor holding the speed down. */
    private boolean active() {
        DriveSpec spec = spec();
        boolean powered = getBlockState().getValue(DriveBlock.POWERED);
        float input = Math.abs(getTheoreticalSpeed());
        return switch (spec.mode()) {
            case RATIO -> powered && !spec.rule().equals("none");
            case GOVERNOR -> input > chosen();
            case CLUTCH -> switch (spec.rule()) {
                case "powered" -> powered;
                case "!powered" -> !powered;
                case "faster" -> input > spec.limit();
                case "slower" -> input > 0 && input < spec.limit();
                default -> tripped;
            };
        };
    }

    private float modifier() {
        float input = Math.abs(getTheoreticalSpeed());
        return switch (spec().mode()) {
            case RATIO -> {
                float ratio = RatioGearboxBlockEntity.limit(chosen(), input, AllConfigs.server().kinetics.maxRotationSpeed.get());
                yield !active() ? ratio : spec().rule().equals("stop") ? 0 : -ratio;
            }
            case GOVERNOR -> active() ? RatioGearboxBlockEntity.limit(chosen() / input, input, chosen()) : 1;
            case CLUTCH -> active() ? 0 : 1;
        };
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        return isDownstream(face) ? modifier() : 1;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        DriveSpec spec = spec();
        if (!tripped && spec.rule().equals("overloaded") && !getBlockState().getValue(DriveBlock.POWERED) && hasSource()
            && (isOverStressed() || usage() * 100 >= spec.limit()))
            setTripped(true);
        boolean active = active();
        if (getBlockState().getValue(DriveBlock.ACTIVE) != active)
            level.setBlock(worldPosition, getBlockState().setValue(DriveBlock.ACTIVE, active), Block.UPDATE_CLIENTS);
    }

    public void reset() {
        if (tripped)
            setTripped(false);
    }

    private void setTripped(boolean now) {
        tripped = now;
        sendData();
        setChanged();
        if (getBlockState().getBlock() instanceof TransmissionBlock block)
            block.detachKinetics(level, worldPosition, true);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("Tripped", tripped);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tripped = compound.getBoolean("Tripped");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        title(tooltip);
        boolean active = active();
        line(tooltip, "createevenmorerecipes.drive." + (active ? "active." : "idle.") + key(spec().mode()),
            active ? ChatFormatting.GOLD : ChatFormatting.GREEN);
        line(tooltip, "createevenmorerecipes.transmission.input", ChatFormatting.AQUA, rpm(getTheoreticalSpeed()));
        line(tooltip, "createevenmorerecipes.transmission.output", ChatFormatting.AQUA, rpm(downstreamSpeed()));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
