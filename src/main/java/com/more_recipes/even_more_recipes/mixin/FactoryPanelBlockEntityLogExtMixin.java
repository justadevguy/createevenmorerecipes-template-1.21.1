package com.more_recipes.even_more_recipes.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.more_recipes.even_more_recipes.logext.gauge.GaugeExt;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeExtHolder;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;

/** Logistics Extensions: a Factory Gauge block keeps the extensions on it ({@link GaugeExtHolder}). */
@Mixin(value = FactoryPanelBlockEntity.class, remap = false)
public abstract class FactoryPanelBlockEntityLogExtMixin implements GaugeExtHolder {

    @Unique
    private GaugeExt createevenmorerecipes$ext;

    @Override
    public GaugeExt logext$gaugeExt() {
        if (createevenmorerecipes$ext == null)
            createevenmorerecipes$ext = new GaugeExt((FactoryPanelBlockEntity) (Object) this);
        return createevenmorerecipes$ext;
    }

    @Override
    public @Nullable GaugeExt logext$gaugeExtIfAny() {
        return createevenmorerecipes$ext;
    }
}
