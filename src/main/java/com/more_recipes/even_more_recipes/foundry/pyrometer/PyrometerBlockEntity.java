package com.more_recipes.even_more_recipes.foundry.pyrometer;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Reads the {@link TemperatureSource} behind the plate. Server side it polls the host every {@link #CHECK_INTERVAL} ticks,
 * sets the BAND blockstate (needle and lamp) when the band changed and tells neighbouring comparators when the signal changed.
 * Goggles and the Display Source read the host directly.
 */
public class PyrometerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_INTERVAL = 10;

    static final String KEY = "createevenmorerecipes.pyrometer.";

    private int lastSignal = -1;

    public PyrometerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Direction facing() {
        return getBlockState().getValue(DirectionalBlock.FACING);
    }

    /** The temperature source behind the plate, or null. */
    @Nullable
    public TemperatureSource source() {
        if (level == null)
            return null;
        return level.getBlockEntity(worldPosition.relative(facing().getOpposite())) instanceof TemperatureSource source
            ? source : null;
    }

    /** Comparator output: temperature x 15 / MAX, rounded down (0 with no source). */
    public int signal() {
        TemperatureSource source = source();
        return source == null ? 0 : signal(source.temperature());
    }

    static int signal(int temperature) {
        return Math.max(0, Math.min(15, temperature * 15 / Temperature.MAX));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % CHECK_INTERVAL != 0)
            return;
        TemperatureSource source = source();
        int band = source == null ? 0 : source.band().ordinal();
        BlockState state = getBlockState();
        if (state.getValue(PyrometerBlock.BAND) != band)
            level.setBlock(worldPosition, state.setValue(PyrometerBlock.BAND, band), Block.UPDATE_CLIENTS);
        int signal = source == null ? 0 : signal(source.temperature());
        if (signal == lastSignal)
            return;
        lastSignal = signal;
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.pyrometer")));
        TemperatureSource source = source();
        if (source == null) {
            tooltip.add(indent(Component.translatable(KEY + "no_source").withStyle(ChatFormatting.RED)));
            return true;
        }
        tooltip.add(indent(Component.translatable(KEY + "temperature").withStyle(ChatFormatting.GRAY)).append(" ")
            .append(Component.literal(source.temperature() + "°C").withStyle(ChatFormatting.GOLD))
            .append(Component.literal(" (").withStyle(ChatFormatting.DARK_GRAY))
            .append(Component.translatable(source.band().langKey()).withStyle(ChatFormatting.YELLOW))
            .append(Component.literal(")").withStyle(ChatFormatting.DARK_GRAY)));
        tooltip.add(indent(Component.translatable(KEY + "target").withStyle(ChatFormatting.GRAY)).append(" ")
            .append(Component.literal(source.targetTemperature() + "°C").withStyle(ChatFormatting.AQUA)));
        return true;
    }

    private static MutableComponent indent(Component text) {
        return Component.literal("    ").append(text);
    }
}
