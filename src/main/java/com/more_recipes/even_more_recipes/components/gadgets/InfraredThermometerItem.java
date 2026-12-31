package com.more_recipes.even_more_recipes.components.gadgets;

import java.util.Locale;

import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Infrared Thermometer: right-click a block for its temperature in degrees C. In order: a Foundry furnace (its
 * {@link TemperatureSource}), a Blaze Burner or the burner under the block (Create's heat level, as degrees), a Cold Plate
 * (its cold level) and the fluid in a tank (the fluid type's own temperature). The numbers for burners are the Foundry's
 * band starts ({@link Temperature}): Smouldering = Warm, Kindled (Heated) = Hot, Seething (Superheated) = White-hot.
 */
public class InfraredThermometerItem extends GadgetItem {

    static final String KEY = "createevenmorerecipes.thermometer.";

    /** Smouldering, Fading, Kindled, Seething, Ultra in degrees C (Foundry bands: Warm 400, Hot 800, White-hot 1400, max 1700). */
    static final int[] BURNER = {Temperature.WARM, 600, Temperature.HOT, Temperature.WHITE_HOT, Temperature.MAX};
    /** Chilled, Frozen, Cryogenic, Absolute in degrees C. */
    static final int[] COLD = {0, -40, -150, -250};

    public InfraredThermometerItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void readBlock(ServerPlayer player, ServerLevel level, BlockPos pos, Direction face, BlockState state) {
        say(player, Component.translatable(KEY + "header", state.getBlock().getName()).withStyle(ChatFormatting.GOLD));
        boolean found = false;

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TemperatureSource source) {
            say(player, line(KEY + "furnace", source.temperature(), Component.translatable(source.band().langKey())));
            if (source.targetTemperature() != source.temperature())
                say(player, line(KEY + "target", source.targetTemperature()));
            found = true;
        }

        for (BlockPos at : new BlockPos[] {pos, pos.below()}) {
            BlockState burner = level.getBlockState(at);
            HeatLevel heat = BlazeBurnerBlock.getHeatLevelOf(burner);
            if (heat == HeatLevel.NONE)
                continue;
            boolean ultra = ExtremeBlazeBurnerBlock.isUltra(burner);
            int degrees = ultra ? BURNER[4] : BURNER[Math.max(0, heat.ordinal() - 1)];
            String name = ultra ? "ultra" : heat.name().toLowerCase(Locale.ROOT);
            say(player, line(KEY + (at.equals(pos) ? "burner" : "burner_below"), degrees,
                Component.translatable("createevenmorerecipes.gadget.heat." + name)));
            found = true;
            break;
        }

        ColdLevel cold = ColdLevel.of(state);
        if (cold == ColdLevel.NONE)
            cold = ColdLevel.around(level, pos);
        if (cold != ColdLevel.NONE) {
            say(player, line(KEY + "cold", COLD[cold.ordinal() - 1], Component.translatable("createevenmorerecipes.gadget.cold." + cold.key())));
            found = true;
        }

        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, face);
        if (handler != null) {
            for (int i = 0; i < handler.getTanks(); i++) {
                FluidStack stack = handler.getFluidInTank(i);
                if (stack.isEmpty())
                    continue;
                int celsius = Math.round(stack.getFluidType().getTemperature(stack) - 273.15f);
                say(player, line(KEY + "fluid", stack.getHoverName(), celsius));
                found = true;
                break;
            }
        }

        if (!found)
            say(player, line(KEY + "ambient", Temperature.AMBIENT));
    }
}
