package com.more_recipes.even_more_recipes.quartz.smoky;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureBand;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Turns the heat of the {@link TemperatureSource} it looks at into rotation: {@value #RPM} RPM with a stress capacity of
 * {@code temperature / 1700 x 128} SU per RPM (4096 SU at the 1700 C maximum), nothing while the source is Cold. The
 * host is read every {@value #INTERVAL} ticks and {@code updateGeneratedRotation} runs only when the capacity changes.
 */
public class ThermocoupleBlockEntity extends GeneratingKineticBlockEntity {

    public static final int RPM = 32;
    public static final int MAX_CAPACITY = 128;
    public static final int INTERVAL = 20;

    /** Capacity in SU per RPM (0 while idle), and the temperature it was worked out from. */
    private int capacity;
    private int temperature;
    private int timer = 1;

    public ThermocoupleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** SU per RPM for a temperature: 0 while Cold, else {@code temperature / 1700 x 128} (at least 1). */
    public static int capacityFor(int temperature) {
        if (TemperatureBand.of(temperature) == TemperatureBand.COLD)
            return 0;
        return Math.max(1, Math.min(MAX_CAPACITY, Math.round(temperature * (float) MAX_CAPACITY / Temperature.MAX)));
    }

    private @Nullable TemperatureSource source() {
        if (level == null)
            return null;
        Direction facing = getBlockState().getValue(DirectionalKineticBlock.FACING);
        return level.getBlockEntity(worldPosition.relative(facing)) instanceof TemperatureSource source ? source : null;
    }

    @Override
    public float getGeneratedSpeed() {
        return capacity > 0 ? RPM : 0;
    }

    @Override
    public float calculateAddedStressCapacity() {
        lastCapacityProvided = capacity;
        return capacity;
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
        if (level == null || level.isClientSide || --timer > 0)
            return;
        timer = INTERVAL;
        TemperatureSource source = source();
        int newTemperature = source == null ? 0 : source.temperature();
        int newCapacity = capacityFor(newTemperature);
        temperature = newTemperature;
        if (newCapacity == capacity)
            return;
        capacity = newCapacity;
        updateGeneratedRotation();
        sendData();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Capacity", capacity);
        compound.putInt("Temperature", temperature);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        capacity = compound.getInt("Capacity");
        temperature = compound.getInt("Temperature");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (level != null && source() == null && capacity == 0) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.thermocouple.no_source")
                .withStyle(ChatFormatting.RED)));
        } else {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.thermocouple.temperature")
                    .withStyle(ChatFormatting.GRAY)).append(" ")
                .append(Component.literal(temperature + "°C").withStyle(ChatFormatting.GOLD))
                .append(Component.literal(" (").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.translatable(TemperatureBand.of(temperature).langKey()).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(")").withStyle(ChatFormatting.DARK_GRAY)));
        }
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
