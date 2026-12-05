package com.more_recipes.even_more_recipes.thermal.monitor;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.thermal.monitor.BoilerReport.Limit;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Reads the boiler behind the plate. Server side it re-checks the comparator signal every {@link #CHECK_INTERVAL}
 * ticks and tells neighbouring comparators when it changed; the goggle tooltip works from the same {@link BoilerReport}.
 */
public class BoilerMonitorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_INTERVAL = 20;

    private static final String KEY = "createevenmorerecipes.boiler_monitor.";

    private int lastSignal = -1;

    public BoilerMonitorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Direction facing() {
        return getBlockState().getValue(DirectionalBlock.FACING);
    }

    /** The tank controller of the tank behind the plate, or null. */
    @Nullable
    public FluidTankBlockEntity controller() {
        if (level == null)
            return null;
        return level.getBlockEntity(worldPosition.relative(facing().getOpposite())) instanceof FluidTankBlockEntity tank
            ? tank.getControllerBE() : null;
    }

    /** The boiler report right now, or null with no tank behind the plate. */
    @Nullable
    public BoilerReport report() {
        FluidTankBlockEntity controller = controller();
        return controller == null ? null : BoilerReport.of(controller);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % CHECK_INTERVAL != 0)
            return;
        BoilerReport report = report();
        int signal = report == null ? 0 : report.signal();
        if (signal == lastSignal)
            return;
        lastSignal = signal;
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.boiler_monitor")));
        BoilerReport report = report();
        if (report == null) {
            tooltip.add(indent(Component.translatable(KEY + "no_tank").withStyle(ChatFormatting.RED)));
            return true;
        }

        tooltip.add(line("tank", report.tank().getName().withStyle(ChatFormatting.WHITE)));
        tooltip.add(line("level", report.passive()
            ? Component.translatable(KEY + "passive").withStyle(ChatFormatting.GREEN)
            : Component.translatable(KEY + "level_of", report.level(), BoilerReport.MAX_LEVEL).withStyle(ChatFormatting.GREEN)));
        tooltip.add(indent(bar(report.level(), BoilerReport.MAX_LEVEL, ChatFormatting.GREEN)));
        tooltip.add(limitLine("heat", report.heat(), report.level(), report.limit() == Limit.HEAT || report.limit() == Limit.ULTRA_HEAT));
        tooltip.add(limitLine("water", report.waterLimit(), report.level(), report.limit() == Limit.WATER));
        tooltip.add(limitLine("size", report.sizeLimit(), report.level(), report.limit() == Limit.SIZE));
        tooltip.add(line("engines", Component.literal(String.valueOf(report.engines())).withStyle(ChatFormatting.GOLD)
            .append(Component.literal("  ").append(Component.translatable(KEY + "efficiency",
                Math.round(report.efficiency() * 100)).withStyle(ChatFormatting.DARK_GRAY)))));
        if (report.engines() > 0)
            tooltip.add(line("output", CreateLang.number(report.stress()).translate("generic.unit.stress")
                .style(ChatFormatting.AQUA).component()));

        MutableComponent limited = Component.translatable(KEY + "limited_by", Component.translatable(KEY + "limit." + report.limit().key()))
            .withStyle(report.limit() == Limit.NONE ? ChatFormatting.GREEN : ChatFormatting.GOLD);
        tooltip.add(Component.empty());
        tooltip.add(indent(limited));
        tooltip.add(indent(Component.translatable(KEY + "hint." + report.limit().key()).withStyle(ChatFormatting.DARK_GRAY)));
        return true;
    }

    private static Component limitLine(String key, int value, int level, boolean binding) {
        return line(key, Component.literal(value + " / " + BoilerReport.MAX_LEVEL)
            .withStyle(binding ? ChatFormatting.GOLD : ChatFormatting.GRAY));
    }

    private static MutableComponent bar(int filled, int max, ChatFormatting colour) {
        return Component.literal("|".repeat(filled)).withStyle(colour)
            .append(Component.literal("|".repeat(Math.max(0, max - filled))).withStyle(ChatFormatting.DARK_GRAY));
    }

    private static MutableComponent indent(Component text) {
        return Component.literal("    ").append(text);
    }

    private static MutableComponent line(String key, Component value) {
        return indent(Component.translatable(KEY + key).withStyle(ChatFormatting.GRAY)).append(" ").append(value);
    }
}
