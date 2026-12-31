package com.more_recipes.even_more_recipes.components.gadgets;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.infrastructure.instruments.FluidReading;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Multimeter: right-click any block to read it without goggles. Rotation (speed, the stress it adds, how loaded its network
 * is), everything the block's goggle readout says (progress, fluids, heat, fitted upgrades), the fluid it holds or the pipe
 * pressure, the Blaze Burner heat and the redstone signal reaching it.
 */
public class MultimeterItem extends GadgetItem {

    static final String KEY = "createevenmorerecipes.multimeter.";

    public MultimeterItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void readBlock(ServerPlayer player, ServerLevel level, BlockPos pos, Direction face, BlockState state) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "header", state.getBlock().getName()).withStyle(ChatFormatting.GOLD));
        BlockEntity be = level.getBlockEntity(pos);

        if (be instanceof KineticBlockEntity kinetic) {
            float speed = Math.abs(kinetic.getSpeed());
            lines.add(line(KEY + "speed", Math.round(speed)));
            float impact = kinetic.calculateStressApplied() * speed;
            float capacity = kinetic.calculateAddedStressCapacity() * speed;
            if (impact > 0)
                lines.add(line(KEY + "impact", Math.round(impact)));
            if (capacity > 0)
                lines.add(line(KEY + "capacity", Math.round(capacity)));
            if (kinetic.hasNetwork()) {
                KineticNetwork network = kinetic.getOrCreateNetwork();
                float total = network.calculateCapacity();
                float used = network.calculateStress();
                lines.add(total <= 0 ? line(KEY + "load_none", network.getSize())
                    : line(KEY + "load", Math.round(used / total * 100), network.getSize()));
                if (kinetic.isOverStressed())
                    lines.add(Component.translatable(KEY + "overstressed").withStyle(ChatFormatting.RED));
            }
        }

        if (be instanceof IHaveGoggleInformation goggles) {
            List<Component> tip = new ArrayList<>();
            try {
                goggles.addToGoggleTooltip(tip, player.isShiftKeyDown());
            } catch (RuntimeException e) {
                tip.clear();
            }
            lines.addAll(tip);
        }

        FluidReading fluid = FluidReading.read(level, pos, face);
        if (fluid != null && fluid.capacity() > 0) {
            lines.add(fluid.pipe() ? line(KEY + "pipe", fluid.fluidName(), fluid.amount(), FluidReading.PIPE_FULL_SCALE)
                : line(KEY + "fluid", fluid.fluidName(), fluid.amount(), fluid.capacity(), fluid.percent()));
        }

        BlazeBurnerBlock.HeatLevel heat = BlazeBurnerBlock.getHeatLevelOf(state);
        if (heat != BlazeBurnerBlock.HeatLevel.NONE) {
            String name = ExtremeBlazeBurnerBlock.isUltra(state) ? "ultra" : heat.name().toLowerCase(Locale.ROOT);
            lines.add(line(KEY + "heat", Component.translatable("createevenmorerecipes.gadget.heat." + name)));
        }

        int signal = level.getBestNeighborSignal(pos);
        if (signal > 0)
            lines.add(line(KEY + "signal", signal));

        say(player, lines);
    }
}
