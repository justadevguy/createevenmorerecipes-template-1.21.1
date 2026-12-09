package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidDecay;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Fluid Expansion corrosion / gas leaks / melting: Create's fluid blocks (pipes, encased and glass pipes, pumps,
 * smart pipes, valves, tanks, and our tiered subclasses) random-tick. Vanilla caches this per block state when the
 * registries are baked, after the mod constructor sets {@link FluidDecay#active}, so it costs nothing per tick.
 * The tick itself is {@link FluidDecayRandomTickMixin}.
 */
@Mixin(BlockBehaviour.class)
public abstract class FluidDecayTickingMixin {

    @ModifyReturnValue(method = "isRandomlyTicking", at = @At("RETURN"))
    private boolean createevenmorerecipes$fluidDecayTicks(boolean original) {
        return original || FluidDecay.active && (Object) this instanceof Block block && FluidDecay.handles(block);
    }
}
