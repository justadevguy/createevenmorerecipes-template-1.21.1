package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/**
 * A Gantry Shaft looks for Create's Gantry Carriage by identity when it starts carriages moving (unpowered, turning),
 * when it passes rotation to a carriage (powered), and when it treats a carriage as a kinetic neighbour. The Steel
 * Gantry Carriage counts in all three.
 */
@Mixin(GantryShaftBlockEntity.class)
public abstract class GantryShaftBlockEntitySteelMixin {

    @WrapOperation(method = {"checkAttachedCarriageBlocks", "propagateRotationTo", "isCustomConnection"},
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$steelCarriage(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        if (entry == AllBlocks.GANTRY_CARRIAGE && SteelMovers.isSteelCarriage(state))
            return true;
        return original.call(entry, state);
    }
}
