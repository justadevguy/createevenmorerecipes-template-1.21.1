package com.more_recipes.even_more_recipes.components.gadgets;


import com.more_recipes.even_more_recipes.infrastructure.instruments.FluidReading;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Pressure Probe (the handheld cousin of the Pressure Gauge block, which is why it is not called a gauge): right-click a
 * tank, a fluid handler or a Create pipe. A tank reads fluid, amount, capacity and fill; a pipe reads the pressure (the RPM a
 * pump puts on it, full scale {@link FluidReading#PIPE_FULL_SCALE}) and the fluid in it; a boiler tank adds its heat and
 * engines. The same {@link FluidReading} the Pressure Gauge block uses.
 */
public class PressureProbeItem extends GadgetItem {

    static final String KEY = "createevenmorerecipes.pressure_probe.";

    public PressureProbeItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void readBlock(ServerPlayer player, ServerLevel level, BlockPos pos, Direction face, BlockState state) {
        say(player, Component.translatable(KEY + "header", state.getBlock().getName()).withStyle(ChatFormatting.GOLD));
        FluidReading reading = FluidReading.read(level, pos, face);
        if (reading == null) {
            say(player, line(KEY + "none"));
            return;
        }
        if (reading.pipe()) {
            say(player, line(KEY + "pipe", reading.amount(), FluidReading.PIPE_FULL_SCALE,
                (int) Math.min(100, reading.amount() * 100 / FluidReading.PIPE_FULL_SCALE)));
            say(player, line(KEY + "flowing", reading.fluidName()));
            return;
        }
        say(player, line(KEY + "fluid", reading.fluidName()));
        say(player, line(KEY + "fill", reading.amount(), reading.capacity(), reading.percent()));
        if (reading.boilerEngines() >= 0)
            say(player, line(KEY + "boiler", reading.boilerHeat(), reading.boilerEngines()));
    }
}
