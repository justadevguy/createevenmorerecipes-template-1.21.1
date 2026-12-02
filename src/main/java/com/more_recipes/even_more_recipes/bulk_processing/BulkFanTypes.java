package com.more_recipes.even_more_recipes.bulk_processing;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers our fan processing types in Create's fan type registry. Create sorts the registry by priority when
 * it is frozen, and each air current block uses the highest-priority type that is valid there.
 */
public final class BulkFanTypes {

    private static final DeferredRegister<FanProcessingType> FAN_TYPES =
        DeferredRegister.create(CreateRegistries.FAN_PROCESSING_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<FanProcessingType, MeltingFanType> MELTING =
        FAN_TYPES.register("melting", MeltingFanType::new);
    public static final DeferredHolder<FanProcessingType, FluxingFanType> FLUXING =
        FAN_TYPES.register("fluxing", FluxingFanType::new);

    public static void register(IEventBus modEventBus) {
        FAN_TYPES.register(modEventBus);
    }

    private BulkFanTypes() {}
}
