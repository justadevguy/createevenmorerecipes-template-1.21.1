package com.more_recipes.even_more_recipes.kinetic.transmission;

import java.util.List;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A clutch that trips when its network's usage reaches the threshold, or the network is overstressed: the downstream
 * modifier is then 0, as an engaged Clutch gives. It resets after {@link #RESET_TICKS}; if the load is still too high
 * it trips again.
 */
public class OverloadBreakerBlockEntity extends TransmissionBlockEntity {

    public static final int RESET_TICKS = 200;
    public static final int MIN_THRESHOLD = 50, MAX_THRESHOLD = 100;

    private TransmissionSetting threshold;
    private int resetTimer;

    public OverloadBreakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        threshold = new TransmissionSetting(Component.translatable("createevenmorerecipes.transmission.breaker.label"), this,
            new CenteredSideValueBoxTransform((state, face) -> face.getAxis() != state.getValue(RotatedPillarKineticBlock.AXIS)),
            MIN_THRESHOLD, MAX_THRESHOLD, 10, MAX_THRESHOLD, v -> v + "%");
        behaviours.add(threshold);
    }

    public boolean isTripped() {
        return getBlockState().getValue(OverloadBreakerBlock.TRIPPED);
    }

    public float thresholdUsage() {
        return threshold.getValue() / 100f;
    }

    public int resetTicksLeft() {
        return resetTimer;
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        return isDownstream(face) && isTripped() ? 0 : 1;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (isTripped()) {
            if (--resetTimer <= 0)
                reset();
        } else if (hasSource() && (isOverStressed() || usage() >= thresholdUsage())) {
            trip();
        }
    }

    private void trip() {
        resetTimer = RESET_TICKS;
        setTripped(true);
        if (level instanceof ServerLevel server) {
            double x = worldPosition.getX() + .5, y = worldPosition.getY() + .5, z = worldPosition.getZ() + .5;
            server.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1f, 1.6f);
            server.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, .6f, 1.4f);
            server.sendParticles(ParticleTypes.SMOKE, x, y + .3, z, 14, .3, .3, .3, .02);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + .4, z, 3, .2, .2, .2, .01);
        }
    }

    private void reset() {
        resetTimer = 0;
        setTripped(false);
        if (level != null)
            level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, .6f, .8f);
    }

    /** Sets the state first (so the modifier already has its new value), then re-propagates like a Clutch. */
    private void setTripped(boolean tripped) {
        level.setBlock(worldPosition, getBlockState().setValue(OverloadBreakerBlock.TRIPPED, tripped), Block.UPDATE_ALL);
        sendData();
        setChanged();
        if (getBlockState().getBlock() instanceof TransmissionBlock block)
            // Tripping: the downstream side stays cut off. Resetting: it is added back next tick.
            block.detachKinetics(level, worldPosition, !tripped);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("ResetTimer", resetTimer);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        resetTimer = compound.getInt("ResetTimer");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        title(tooltip);
        boolean tripped = isTripped();
        line(tooltip, "createevenmorerecipes.transmission.breaker.state", tripped ? ChatFormatting.RED : ChatFormatting.GREEN,
            Component.translatable(tripped ? "createevenmorerecipes.transmission.breaker.tripped"
                : "createevenmorerecipes.transmission.breaker.closed"));
        line(tooltip, "createevenmorerecipes.transmission.usage", usage() >= thresholdUsage() ? ChatFormatting.GOLD : ChatFormatting.AQUA,
            percent(usage()));
        line(tooltip, "createevenmorerecipes.transmission.breaker.threshold", ChatFormatting.AQUA, percent(thresholdUsage()));
        if (tripped)
            line(tooltip, "createevenmorerecipes.transmission.breaker.reset", ChatFormatting.GOLD,
                String.format(java.util.Locale.ROOT, "%.1f", resetTimer / 20f));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
