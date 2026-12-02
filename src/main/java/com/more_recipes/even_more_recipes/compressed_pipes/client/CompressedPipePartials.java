package com.more_recipes.even_more_recipes.compressed_pipes.client;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Recoloured copies of the extra pipe pieces Create draws on top of pipe blocks, plus the pump cog and valve pointer. */
public final class CompressedPipePartials {

    /** Rims, drains and connectors at the ends of pipes, one per type per side (like AllPartialModels.PIPE_ATTACHMENTS). */
    public static final Map<ComponentPartials, Map<Direction, PartialModel>> ATTACHMENTS = new EnumMap<>(ComponentPartials.class);
    /** The bulge drawn where 3+ pipes meet. */
    public static final PartialModel CASING = partial("compressed_fluid_pipe/casing");
    public static final PartialModel PUMP_COG = partial("compressed_mechanical_pump/cog");
    public static final PartialModel VALVE_POINTER = partial("compressed_fluid_valve/pointer");

    static {
        for (ComponentPartials type : ComponentPartials.values()) {
            Map<Direction, PartialModel> bySide = new EnumMap<>(Direction.class);
            for (Direction d : Direction.values())
                bySide.put(d, partial("compressed_fluid_pipe/" + type.name().toLowerCase(Locale.ROOT) + "/" + d.getSerializedName()));
            ATTACHMENTS.put(type, bySide);
        }
    }

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path));
    }

    private CompressedPipePartials() {}
}
