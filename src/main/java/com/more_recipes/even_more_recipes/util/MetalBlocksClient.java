package com.more_recipes.even_more_recipes.util;

import net.neoforged.bus.api.IEventBus;

/** Connected textures, renderers and visuals of every {@link MetalBlocks} set. */
public final class MetalBlocksClient {

    private MetalBlocksClient() {}

    public static void init(IEventBus modEventBus) {
        MetalBlocks.all().forEach((id, set) -> EncasedCasingClient.init(modEventBus, id,
            set.casing, set.shaft, set.cogwheel, set.largeCogwheel, set.shaftBe, set.cogwheelBe, set.largeCogwheelBe));
    }
}
