package com.more_recipes.even_more_recipes.fluids3.earth;

import java.util.List;
import java.util.Locale;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on an Aquifer or Geothermal Well shows: the tank, the rate and (aquifer) the water left. */
public class EarthWellDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.earth_well.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof EarthWellBlockEntity well))
            return EMPTY;
        Component fluid = well.tank().isEmpty() ? Component.translatable(KEY + "empty") : well.tank().getFluid().getHoverName();
        MutableComponent tank = Component.translatable(KEY + "tank", fluid, well.tank().getFluidAmount(), well.tank().getCapacity());
        MutableComponent rate = Component.translatable(KEY + "rate", String.format(Locale.ROOT, "%.1f", well.rate()));
        MutableComponent state = Component.translatable(KEY + "status." + well.status().name().toLowerCase(Locale.ROOT));
        return List.of(tank, rate, state);
    }
}
