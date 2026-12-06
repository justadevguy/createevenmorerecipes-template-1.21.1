package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.nozzle.NozzleOutlet;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * A pushing nozzle outlet starts with the processing type its feed carried in: the first block past the nozzle reads as
 * that type's catalyst unless it holds a catalyst of its own. {@code rebuild} keeps the last type found for the rest of
 * the current, so the carried type runs until another catalyst replaces it, as in Create. {@code findAffectedHandlers}
 * reads the same block, so belts and depots right in front of the nozzle agree.
 */
@Mixin(value = AirCurrent.class, remap = false)
public abstract class AirCurrentNozzleMixin {

    @WrapOperation(method = {"rebuild", "findAffectedHandlers"}, at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;getAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;"))
    private FanProcessingType createevenmorerecipes$carriedType(Level level, BlockPos pos,
                                                                  Operation<FanProcessingType> original) {
        FanProcessingType type = original.call(level, pos);
        AirCurrent self = (AirCurrent) (Object) this;
        if (type == null && self.source instanceof NozzleOutlet outlet && self.pushing
            && pos.equals(outlet.getAirCurrentPos().relative(self.direction)))
            return outlet.inheritedType();
        return type;
    }
}
