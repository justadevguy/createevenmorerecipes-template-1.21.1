package com.more_recipes.even_more_recipes.nozzle;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

/** Text shared by the nozzle's goggle tooltip and its Display Source. */
public final class NozzleText {
    public static final String KEY = "createevenmorerecipes.nozzle.";

    private NozzleText() {}

    /**
     * "Bulk Blasting", "Bulk Sweetening", ... from {@code createevenmorerecipes.nozzle.type.<namespace>.<path>}; an
     * add-on's type without a key shows its id. Null shows "Plain air".
     */
    public static MutableComponent typeName(@Nullable FanProcessingType type) {
        if (type == null)
            return Component.translatable(KEY + "type.none");
        ResourceLocation id = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(type);
        if (id == null)
            return Component.translatable(KEY + "type.none");
        return Component.translatableWithFallback(KEY + "type." + id.getNamespace() + "." + id.getPath(), id.toString());
    }
}
