package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Air Compressor's block entity: the speed it gives its network is {@code |RPM| / 32} blocks per tick (cap 8), and
 * nothing below {@value #MIN_RPM} RPM. The network speed and stacks in flight shown in goggles are synced to the client
 * once a second, and only when they change.
 */
public class AirCompressorBlockEntity extends KineticBlockEntity implements IHaveGoggleInformation {

    public static final float MIN_RPM = 32;
    public static final float RPM_PER_SPEED = 32;
    public static final float MAX_SPEED = 8;

    private float netSpeed;
    private int netFlight;

    public AirCompressorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Blocks per tick this compressor gives the tubes in front of it. */
    public float provided() {
        float rpm = Math.abs(getSpeed());
        return rpm < MIN_RPM ? 0 : Math.min(MAX_SPEED, rpm / RPM_PER_SPEED);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || (level.getGameTime() + worldPosition.asLong()) % 20 != 0)
            return;
        PneumaticNodeBlockEntity tube = PneumaticNodeBlockEntity.at(level,
            worldPosition.relative(getBlockState().getValue(AirCompressorBlock.FACING)));
        float speed = 0;
        int flight = 0;
        if (tube != null) {
            PneumaticNetwork network = tube.network();
            speed = network.speed(level);
            flight = network.inFlight;
        }
        if (speed != netSpeed || flight != netFlight) {
            netSpeed = speed;
            netFlight = flight;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (clientPacket) {
            compound.putFloat("NetSpeed", netSpeed);
            compound.putInt("NetFlight", netFlight);
        }
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (clientPacket) {
            netSpeed = compound.getFloat("NetSpeed");
            netFlight = compound.getInt("NetFlight");
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.pneumatic.speed",
            String.format("%.2f", netSpeed))).withStyle(netSpeed > 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.pneumatic.in_flight",
            netFlight, PneumaticNodeBlockEntity.MAX_IN_FLIGHT)).withStyle(ChatFormatting.GRAY));
        if (provided() <= 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.millworks.air_compressor.too_slow", (int) MIN_RPM)).withStyle(ChatFormatting.GOLD));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
