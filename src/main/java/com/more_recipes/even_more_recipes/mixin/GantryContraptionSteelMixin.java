package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.gantry.GantryContraption;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/**
 * A gantry contraption skips the neighbour update for its carriage when it is placed back (Create's carriage, by
 * identity); the Steel Gantry Carriage too, or the update could break it off its shaft mid-placement.
 */
@Mixin(GantryContraption.class)
public abstract class GantryContraptionSteelMixin {

    @WrapOperation(method = "shouldUpdateAfterMovement",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$steelCarriage(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        if (entry == AllBlocks.GANTRY_CARRIAGE && SteelMovers.isSteelCarriage(state))
            return true;
        return original.call(entry, state);
    }
}
