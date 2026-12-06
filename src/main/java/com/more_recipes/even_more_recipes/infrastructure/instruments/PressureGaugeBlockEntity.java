package com.more_recipes.even_more_recipes.infrastructure.instruments;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Reads the host behind the plate every {@link #CHECK_INTERVAL} ticks (server side), sets the READING blockstate (the
 * needle), tells comparators when the signal changed and syncs the reading to clients for the goggles and the Display Source.
 */
public class PressureGaugeBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_INTERVAL = 10;
    static final String KEY = "createevenmorerecipes.pressure_gauge.";

    private FluidReading reading = FluidReading.NONE;
    private boolean hasHost;

    public PressureGaugeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Direction facing() {
        return getBlockState().getValue(DirectionalBlock.FACING);
    }

    /** The last reading (synced to clients). */
    public FluidReading reading() {
        return reading;
    }

    public boolean hasHost() {
        return hasHost;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % CHECK_INTERVAL != 0)
            return;
        FluidReading now = FluidReading.read(level, worldPosition.relative(facing().getOpposite()), facing());
        boolean host = now != null;
        if (now == null)
            now = FluidReading.NONE;
        int oldSignal = reading.signal();
        if (now.equals(reading) && host == hasHost)
            return;
        reading = now;
        hasHost = host;
        BlockState state = getBlockState();
        if (state.getValue(PressureGaugeBlock.READING) != now.needle())
            level.setBlock(worldPosition, state.setValue(PressureGaugeBlock.READING, now.needle()), Block.UPDATE_CLIENTS);
        if (oldSignal != now.signal())
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Reading", reading.save());
        tag.putBoolean("HasHost", hasHost);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        reading = FluidReading.load(tag.getCompound("Reading"));
        hasHost = tag.getBoolean("HasHost");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.pressure_gauge")));
        if (!hasHost) {
            tooltip.add(indent(Component.translatable(KEY + "no_host").withStyle(ChatFormatting.RED)));
            return true;
        }
        tooltip.add(indent(Component.translatable(KEY + "fluid").withStyle(ChatFormatting.GRAY)).append(" ")
            .append(reading.fluidName().copy().withStyle(ChatFormatting.AQUA)));
        if (reading.pipe()) {
            tooltip.add(indent(Component.translatable(KEY + "pressure").withStyle(ChatFormatting.GRAY)).append(" ")
                .append(Component.literal(reading.amount() + " / " + reading.capacity()).withStyle(ChatFormatting.GOLD)));
            return true;
        }
        tooltip.add(indent(Component.translatable(KEY + "fill").withStyle(ChatFormatting.GRAY)).append(" ")
            .append(Component.literal(reading.amount() + " / " + reading.capacity() + " mB").withStyle(ChatFormatting.GOLD))
            .append(Component.literal(" (" + reading.percent() + "%)").withStyle(ChatFormatting.DARK_GRAY)));
        if (reading.boilerEngines() >= 0) {
            tooltip.add(indent(Component.translatable(KEY + "boiler_heat").withStyle(ChatFormatting.GRAY)).append(" ")
                .append(Component.literal(String.valueOf(reading.boilerHeat())).withStyle(ChatFormatting.RED)));
            tooltip.add(indent(Component.translatable(KEY + "boiler_engines").withStyle(ChatFormatting.GRAY)).append(" ")
                .append(Component.literal(String.valueOf(reading.boilerEngines())).withStyle(ChatFormatting.YELLOW)));
        }
        return true;
    }

    private static MutableComponent indent(Component text) {
        return Component.literal("    ").append(text);
    }
}
