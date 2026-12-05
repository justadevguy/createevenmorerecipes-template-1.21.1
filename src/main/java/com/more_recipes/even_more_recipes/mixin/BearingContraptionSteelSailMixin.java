package com.more_recipes.even_more_recipes.mixin;

import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.kinetic.SteelSailBlock;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.bearing.BearingContraption;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * Create counts every block of the {@code create:windmill_sails} tag as one sail when a windmill is assembled. A Steel
 * Sail is in that tag (so it counts once there) and gets one more here: it counts as two sails.
 */
@Mixin(BearingContraption.class)
public abstract class BearingContraptionSteelSailMixin {

    @Shadow(remap = false)
    private int sailBlocks;

    @Inject(method = "addBlock", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$steelSailCountsDouble(Level level, BlockPos pos,
                                                             Pair<StructureBlockInfo, BlockEntity> capture, CallbackInfo ci) {
        Contraption self = (Contraption) (Object) this;
        // Same condition as Create's own count: a block that wasn't added yet.
        if (!self.getBlocks().containsKey(pos.subtract(self.anchor))
            && capture.getKey().state().getBlock() instanceof SteelSailBlock)
            sailBlocks++;
    }
}
