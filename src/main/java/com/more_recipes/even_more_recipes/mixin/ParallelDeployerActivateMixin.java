package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.parallel.ParallelRow;
import com.more_recipes.even_more_recipes.parallel.deployer.ParallelDeployerBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * A Parallel Deployer's hand acts in front of all three lanes: Create's {@code DeployerHandler.activate} (use / punch
 * at one position) runs again at each side lane. Belt and depot lanes are skipped (Create's belt callbacks handle
 * those, as in {@code DeployerBlockEntity.activate}). {@code mode} is Create's package-private {@code Mode}.
 */
@Mixin(value = DeployerBlockEntity.class, remap = false)
public abstract class ParallelDeployerActivateMixin {

    @WrapOperation(method = "activate", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/deployer/DeployerHandler;activate(Lcom/simibubi/create/content/kinetics/deployer/DeployerFakePlayer;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/Vec3;Lcom/simibubi/create/content/kinetics/deployer/DeployerBlockEntity$Mode;)V"))
    private void createevenmorerecipes$everyLane(DeployerFakePlayer player, Vec3 center, BlockPos clickedPos,
                                                 Vec3 extension, @Coerce Object mode, Operation<Void> original) {
        original.call(player, center, clickedPos, extension, mode);
        DeployerBlockEntity self = (DeployerBlockEntity) (Object) this;
        if (!(self instanceof ParallelDeployerBlockEntity))
            return;
        Direction.Axis axis = ParallelRow.axisOf(self.getBlockState());
        if (axis == null)
            return;
        Direction facing = self.getBlockState().getValue(com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING);
        for (int lane : ParallelRow.LANES) {
            if (lane == 0)
                continue;
            BlockPos target = ParallelRow.lane(clickedPos, axis, lane);
            if (facing == Direction.DOWN
                && BlockEntityBehaviour.get(self.getLevel(), target, TransportedItemStackHandlerBehaviour.TYPE) != null)
                continue;
            Vec3 shift = Vec3.atLowerCornerOf(ParallelRow.lane(BlockPos.ZERO, axis, lane));
            original.call(player, center.add(shift), target, extension, mode);
        }
    }
}
