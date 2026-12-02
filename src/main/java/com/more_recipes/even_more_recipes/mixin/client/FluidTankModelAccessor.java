package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.fluids.tank.FluidTankModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;

import net.minecraft.client.resources.model.BakedModel;

/**
 * FluidTankModel (the connected-texture model for tanks) has a private constructor and only offers
 * Create's own textures. This calls the constructor with our textures.
 */
@Mixin(FluidTankModel.class)
public interface FluidTankModelAccessor {
    @Invoker(value = "<init>", remap = false)
    static FluidTankModel createevenmorerecipes$create(BakedModel originalModel, CTSpriteShiftEntry side,
                                                        CTSpriteShiftEntry top, CTSpriteShiftEntry inner) {
        throw new AssertionError();
    }
}
