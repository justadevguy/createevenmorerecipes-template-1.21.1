package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.workshop.honey.ApiaryFrames;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Every vanilla harvest of a hive (shears, glass bottle, dispenser versions of both) ends in {@code resetHoneyLevel},
 * which is where a hive's Apiary Frame turns into a Full Apiary Frame.
 */
@Mixin(value = BeehiveBlock.class, remap = false)
public abstract class BeehiveBlockMixin {

    @Inject(method = "resetHoneyLevel", at = @At("HEAD"))
    private void createevenmorerecipes$fillFrame(Level level, BlockState state, BlockPos pos, CallbackInfo ci) {
        ApiaryFrames.onHarvest(level, pos);
    }
}
