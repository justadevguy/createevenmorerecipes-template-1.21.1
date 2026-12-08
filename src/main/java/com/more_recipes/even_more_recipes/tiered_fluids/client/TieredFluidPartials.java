package com.more_recipes.even_more_recipes.tiered_fluids.client;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * Recoloured copies, for one FluidTier, of the extra pieces Create draws on top of its fluid blocks: pipe rims,
 * drains and junction bulges, the pump cog, the valve pointer, and the steam engine's moving parts.
 * Models live under block/<tier prefix><create block name>/, e.g. block/iron_fluid_pipe/rim/up.
 */
public final class TieredFluidPartials {

    private static final Map<FluidTier, TieredFluidPartials> BY_TIER = new EnumMap<>(FluidTier.class);

    static {
        for (FluidTier tier : FluidTier.values())
            BY_TIER.put(tier, new TieredFluidPartials(tier));
    }

    /** Rims, drains and connectors at the ends of pipes, one per type per side (like AllPartialModels.PIPE_ATTACHMENTS). */
    public final Map<ComponentPartials, Map<Direction, PartialModel>> attachments = new EnumMap<>(ComponentPartials.class);
    /** The bulge drawn where 3+ pipes meet. */
    public final PartialModel casing;
    public final PartialModel pumpCog;
    public final PartialModel valvePointer;
    /** Create's engine piston, linkage and shaft connector, mapped to this tier's recoloured copies. */
    private final Map<PartialModel, PartialModel> engineSwaps;

    private TieredFluidPartials(FluidTier tier) {
        for (ComponentPartials type : ComponentPartials.values()) {
            Map<Direction, PartialModel> bySide = new EnumMap<>(Direction.class);
            for (Direction d : Direction.values())
                bySide.put(d, partial(tier, "fluid_pipe/" + type.name().toLowerCase(Locale.ROOT) + "/" + d.getSerializedName()));
            attachments.put(type, bySide);
        }
        casing = partial(tier, "fluid_pipe/casing");
        pumpCog = partial(tier, "mechanical_pump/cog");
        valvePointer = partial(tier, "fluid_valve/pointer");
        engineSwaps = !tier.hasSteamEngine() ? Map.of() : Map.of(
            AllPartialModels.ENGINE_PISTON, partial(tier, "steam_engine/piston"),
            AllPartialModels.ENGINE_LINKAGE, partial(tier, "steam_engine/linkage"),
            AllPartialModels.ENGINE_CONNECTOR, partial(tier, "steam_engine/shaft_connector"));
    }

    public static TieredFluidPartials of(FluidTier tier) {
        return BY_TIER.get(tier);
    }

    /** This tier's version of one of Create's engine partials (or the same partial if there is none). */
    public PartialModel engine(PartialModel original) {
        return engineSwaps.getOrDefault(original, original);
    }

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    private static PartialModel partial(FluidTier tier, String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + tier.prefix + path));
    }
}
