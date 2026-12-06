package com.more_recipes.even_more_recipes.infrastructure.instruments;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity.StraightPipeFluidTransportBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The flow through the segment in mB/t. Create's {@code FluidNetwork} moves {@code max(1, pressure / 2)} mB per tick from
 * its source, where pressure is what the pump put on the pipe (|RPM|, shared between parallel branches). The meter takes
 * the highest pressure on its two open ends and, while a complete outbound flow of fluid is moving through it, reports
 * {@code max(1, pressure / 2)}; with no flow it reports 0. It samples every {@link #SAMPLE_INTERVAL} ticks and averages the
 * last {@link #SAMPLES} samples (20 ticks). The needle spans 0 to {@link #FULL_SCALE} mB/t, a Steel pump (4 x Create's)
 * at 256 RPM.
 */
public class FlowMeterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int SAMPLE_INTERVAL = 5;
    public static final int SAMPLES = 4;
    public static final int PUBLISH_INTERVAL = 10;
    /** Rate that fills the needle and gives signal 15 (mB/t). */
    public static final int FULL_SCALE = 512;
    static final String KEY = "createevenmorerecipes.flow_meter.";

    private final float[] samples = new float[SAMPLES];
    private int sampleIndex;
    private Fluid fluid = Fluids.EMPTY;
    /** Averaged flow in mB/t, synced. */
    private float rate;

    public FlowMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new StraightPipeFluidTransportBehaviour(this));
    }

    public float rate() {
        return rate;
    }

    public Fluid fluid() {
        return fluid;
    }

    public int signal() {
        return (int) Math.min(15, rate * 15 / FULL_SCALE);
    }

    public int needle() {
        return (int) Math.min(8, Math.floor(rate / FULL_SCALE * 8 + 0.5));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long time = level.getGameTime();
        if (time % SAMPLE_INTERVAL == 0)
            sample();
        if (time % PUBLISH_INTERVAL != 0)
            return;
        float sum = 0;
        for (float s : samples)
            sum += s;
        float average = sum / SAMPLES;
        if (Math.abs(average - rate) < 0.01f)
            return;
        int oldSignal = signal();
        rate = average;
        BlockState state = getBlockState();
        if (state.getValue(FlowMeterBlock.READING) != needle())
            level.setBlock(worldPosition, state.setValue(FlowMeterBlock.READING, needle()), Block.UPDATE_CLIENTS);
        if (oldSignal != signal())
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    private void sample() {
        FluidTransportBehaviour pipe = getBehaviour(FluidTransportBehaviour.TYPE);
        float pressure = 0;
        FluidStack moving = FluidStack.EMPTY;
        if (pipe != null && pipe.interfaces != null)
            for (Direction side : pipe.interfaces.keySet()) {
                PipeConnection connection = pipe.interfaces.get(side);
                pressure = Math.max(pressure, Math.max(connection.getPressure().getFirst(), connection.getPressure().getSecond()));
                FluidStack out = connection.provideOutboundFlow();
                if (!out.isEmpty())
                    moving = out;
            }
        float flow = !moving.isEmpty() && pressure > 0 ? Math.max(1, pressure / 2) : 0;
        samples[sampleIndex] = flow;
        sampleIndex = (sampleIndex + 1) % SAMPLES;
        if (!moving.isEmpty() && moving.getFluid() != fluid) {
            fluid = moving.getFluid();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putFloat("Rate", rate);
        tag.putString("Fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        rate = tag.getFloat("Rate");
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("Fluid"));
        fluid = id == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.get(id);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.flow_meter")));
        if (rate <= 0) {
            tooltip.add(indent(Component.translatable(KEY + "idle").withStyle(ChatFormatting.GRAY)));
            return true;
        }
        tooltip.add(indent(Component.translatable(KEY + "flow").withStyle(ChatFormatting.GRAY)).append(" ")
            .append(Component.literal(String.format("%.0f mB/t", rate)).withStyle(ChatFormatting.AQUA))
            .append(Component.literal(String.format(" (%.0f mB/s)", rate * 20)).withStyle(ChatFormatting.DARK_GRAY)));
        if (fluid != Fluids.EMPTY)
            tooltip.add(indent(Component.translatable(KEY + "fluid").withStyle(ChatFormatting.GRAY)).append(" ")
                .append(new FluidStack(fluid, 1).getHoverName().copy().withStyle(ChatFormatting.GOLD)));
        return true;
    }

    private static MutableComponent indent(Component text) {
        return Component.literal("    ").append(text);
    }
}
