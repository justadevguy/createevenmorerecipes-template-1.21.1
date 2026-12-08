package com.more_recipes.even_more_recipes.redstone.gadget;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tilt 0 to 90 degrees = 0 to 15 (rounded down, past 90 = 15). The angle is between the block's up ({@code FACING}) and world up;
 * on a Sable sub-level it includes the sub-level's rotation ({@link SableCompat#tiltDegrees}). The value is cached and
 * recomputed on the first tick, then every {@value #SUB_LEVEL_INTERVAL} ticks on a sub-level and every {@value #IDLE_INTERVAL}
 * ticks off one (it cannot change there, the slow check only notices an assembly). Neighbours update only on a change.
 */
public class MercuryTiltSwitchBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int SUB_LEVEL_INTERVAL = 10;
    public static final int IDLE_INTERVAL = 40;

    private int signal;
    private int degrees;
    private boolean onSubLevel;
    private boolean fresh = true;

    public MercuryTiltSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int signal() {
        return signal;
    }

    /** Angle (degrees, 0 to 180) to signal: 0 to 90 spread over 0 to 15, rounded down. */
    static int signalOf(double degrees) {
        return Math.max(0, Math.min(15, (int) (degrees / 90.0 * 15.0)));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int interval = onSubLevel ? SUB_LEVEL_INTERVAL : IDLE_INTERVAL;
        if (!fresh && level.getGameTime() % interval != 0)
            return;
        fresh = false;
        Direction up = getBlockState().getValue(DirectionalBlock.FACING);
        double angle = SableCompat.tiltDegrees(level, worldPosition, up);
        onSubLevel = angle >= 0;
        if (!onSubLevel)
            angle = up == Direction.UP ? 0 : 180 * (up == Direction.DOWN ? 1 : 0.5);
        degrees = (int) Math.round(angle);
        int newSignal = signalOf(angle);
        if (newSignal == signal && getBlockState().getValue(MercuryTiltSwitchBlock.TILT) == newSignal / 4)
            return;
        boolean changed = newSignal != signal;
        signal = newSignal;
        setChanged();
        BlockState state = getBlockState();
        if (state.getValue(MercuryTiltSwitchBlock.TILT) != newSignal / 4)
            level.setBlock(worldPosition, state.setValue(MercuryTiltSwitchBlock.TILT, newSignal / 4), Block.UPDATE_ALL);
        if (changed) {
            level.updateNeighborsAt(worldPosition, state.getBlock());
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
        tag.putInt("Degrees", degrees);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
        degrees = tag.getInt("Degrees");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.mercury_tilt_switch")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.mercury_tilt_switch.goggles.tilt",
            Component.literal(degrees + "°").withStyle(ChatFormatting.AQUA),
            Component.literal(String.valueOf(signal)).withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
