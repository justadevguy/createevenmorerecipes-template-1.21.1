package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedFluidBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Keeps compressed and normal pipe networks apart. Every pipe-network block (pipe, glass/encased pipe, pump,
 * smart pipe, valve) answers "can fluid flow out of this side?" through canHaveFlowToward. Create uses that
 * answer for pump pressure, flow, and rims, so saying "no" towards a pipe-network block of the other kind
 * disconnects the two everywhere.
 */
@Mixin(targets = {
    "com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity$StandardPipeFluidTransportBehaviour",
    "com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity$StraightPipeFluidTransportBehaviour",
    "com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity$SmartPipeBehaviour",
    "com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity$ValvePipeBehaviour",
    "com.simibubi.create.content.fluids.pump.PumpBlockEntity$PumpFluidTransferBehaviour"
})
public abstract class PipeNetworkSeparationMixin {

    @ModifyReturnValue(method = "canHaveFlowToward", at = @At("RETURN"), remap = false)
    private boolean createevenmorerecipes$separateNetworks(boolean canFlow, BlockState state, Direction direction) {
        if (!canFlow)
            return false;
        BlockEntityBehaviour self = (BlockEntityBehaviour) (Object) this;
        Level level = self.getWorld();
        if (level == null)
            return true;
        BlockPos neighbourPos = self.getPos().relative(direction);
        if (!level.isLoaded(neighbourPos))
            return true;
        return !CompressedFluidBlock.isOtherNetwork(CompressedFluidBlock.isCompressed(state), level, neighbourPos,
            level.getBlockState(neighbourPos));
    }
}
