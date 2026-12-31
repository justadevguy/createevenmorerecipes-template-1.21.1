package com.more_recipes.even_more_recipes.transport.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.createmod.catnip.math.VecHelper;

/** The flap strip hanging in the openings of the router blocks (Create's belt tunnel flap, lifted to the router's 12x12 hole). */
public final class RouterPartials {
    public static final PartialModel FLAP =
        PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/transport/router_flap"));
    /** Where the flap hangs from: the top of the opening, just inside the face (Create's is {@code (0,10,1)}). */
    public static final Vec3 PIVOT = VecHelper.voxelSpace(0, 14, 1);

    private RouterPartials() {
    }

    /** Loads the partial model; called from the client constructor so it exists before the models bake. */
    public static void init() {
    }
}
