package com.more_recipes.even_more_recipes.advanced_logistics.client;

import java.util.HashMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllPartialModels;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/** Recoloured arm parts, swapped in by ArmRendererMixin / ArmVisualMixin. The cog keeps Create's model. */
public final class AdvancedArmPartials {

    private static final Map<PartialModel, PartialModel> SWAPS = new HashMap<>();

    static {
        swap(AllPartialModels.ARM_BASE, "base");
        swap(AllPartialModels.ARM_LOWER_BODY, "lower_body");
        swap(AllPartialModels.ARM_UPPER_BODY, "upper_body");
        swap(AllPartialModels.ARM_CLAW_BASE, "claw_base");
        swap(AllPartialModels.ARM_CLAW_BASE_GOGGLES, "claw_base_goggles");
        swap(AllPartialModels.ARM_CLAW_GRIP_UPPER, "upper_claw_grip");
        swap(AllPartialModels.ARM_CLAW_GRIP_LOWER, "lower_claw_grip");
    }

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static PartialModel swap(PartialModel original) {
        return SWAPS.getOrDefault(original, original);
    }

    private static void swap(PartialModel create, String name) {
        SWAPS.put(create, PartialModel.of(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/advanced_mechanical_arm/" + name)));
    }

    private AdvancedArmPartials() {}
}
