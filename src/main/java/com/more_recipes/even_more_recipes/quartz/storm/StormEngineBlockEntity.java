package com.more_recipes.even_more_recipes.quartz.storm;

import java.util.List;

import com.more_recipes.even_more_recipes.frontier.storm.StormCollectorBlockEntity;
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
 * The Storm Engine's generator: {@value #RPM} RPM at {@value #CAPACITY} SU per RPM (16,384 SU) while it has charge.
 * Every {@value #DRAW_TICKS} ticks it takes {@value #DRAW} charge from a Storm Collector touching it on any side
 * ({@link StormCollectorBlockEntity#drawCharge}); each draw keeps it running for the next {@value #DRAW_TICKS}
 * ticks, and a draw that fails (no collector, or no charge) is retried every {@value #DRAW_TICKS} ticks. The block
 * entity lookups happen only on a draw, never on the ticks in between.
 */
public class StormEngineBlockEntity extends GeneratingKineticBlockEntity {

    public static final int RPM = 64;
    public static final int CAPACITY = 256;
    public static final int DRAW = 1;
    public static final int DRAW_TICKS = 10;

    /** Ticks of output left from the last draw. */
    private int fuel;
    /** Ticks until the next try after a failed draw. */
    private int retry;

    public StormEngineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public float getGeneratedSpeed() {
        return fuel > 0 ? RPM : 0;
    }

    @Override
    public float calculateAddedStressCapacity() {
        lastCapacityProvided = CAPACITY;
        return CAPACITY;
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

        boolean wasOn = fuel > 0;
        if (fuel > 0)
            fuel--;
        if (fuel == 0) {
            if (retry > 0)
                retry--;
            else if (draw())
                fuel = DRAW_TICKS;
            else
                retry = DRAW_TICKS;
        }
        if (wasOn != fuel > 0) {
            updateGeneratedRotation();
            sendData();
        }
    }

    /** Takes one charge from the first Storm Collector around that has any. */
    private boolean draw() {
        for (Direction side : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof StormCollectorBlockEntity collector
                && collector.drawCharge(DRAW))
                return true;
        return false;
    }

    public boolean isGenerating() {
        return fuel > 0;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Fuel", fuel);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        fuel = compound.getInt("Fuel");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component state = Component.translatable(fuel > 0 ? "createevenmorerecipes.storm_engine.running" : "createevenmorerecipes.storm_engine.starved")
            .withStyle(fuel > 0 ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY);
        tooltip.add(Component.literal("    ").append(state));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
