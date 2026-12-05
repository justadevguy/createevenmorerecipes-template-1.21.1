package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.kinetic.bearing.SteelMechanicalBearingBlock;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.Contraption;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.createmod.catnip.config.ConfigBase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * When a contraption carries a windmill bearing, Create stops the windmill and takes its sails along, but only for its
 * own bearing block. Treat the Compressed Windmill Bearing the same. The same goes for a carried Mechanical Bearing,
 * which Create turns into a stabilised sub-contraption: the Steel Mechanical Bearing counts too.
 * <p>
 * Steel movers: a carried Steel Gantry Carriage drags its shaft like Create's (and a carried shaft its steel
 * carriages), and a carried Steel Rope Pulley drags up to its own (doubled) length of rope.
 */
@Mixin(Contraption.class)
public abstract class ContraptionMixin {

    @WrapOperation(method = "moveBlock",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$compressedWindmill(BlockEntry<?> entry, BlockState state,
                                                             Operation<Boolean> original) {
        if (entry == AllBlocks.WINDMILL_BEARING && state.is(CreateEvenMoreRecipes.COMPRESSED_WINDMILL_BEARING.get()))
            return true;
        // A carried Steel Mechanical Bearing makes a stabilised sub-contraption, like Create's.
        if (entry == AllBlocks.MECHANICAL_BEARING && state.getBlock() instanceof SteelMechanicalBearingBlock)
            return true;
        // A carried Steel Gantry Carriage takes the shaft it sits on along.
        if (entry == AllBlocks.GANTRY_CARRIAGE && SteelMovers.isSteelCarriage(state))
            return true;
        return original.call(entry, state);
    }

    @WrapOperation(method = "moveGantryShaft",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$shaftCarriesSteelCarriage(BlockEntry<?> entry, BlockState state,
                                                                    Operation<Boolean> original) {
        if (entry == AllBlocks.GANTRY_CARRIAGE && SteelMovers.isSteelCarriage(state))
            return true;
        return original.call(entry, state);
    }

    @WrapOperation(method = "movePulley",
        at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"),
        remap = false)
    private Object createevenmorerecipes$steelPulleyRope(ConfigBase.ConfigInt config, Operation<Object> original,
                                                         @Local(argsOnly = true) Level world,
                                                         @Local(argsOnly = true) BlockPos pos) {
        Object value = original.call(config);
        if (value instanceof Integer length && SteelMovers.isSteelPulley(world.getBlockState(pos)))
            return length * SteelMovers.REACH_MULTIPLIER;
        return value;
    }
}
