package com.more_recipes.even_more_recipes.fluids2.foam;

import com.more_recipes.even_more_recipes.util.ActorFacing;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Contraption behaviour of the Foam Sprayer: on a moving contraption it takes PU Foam Mix from the contraption's fluid
 * tanks (or its own tank) and fills the air block in front, once per visited block position.
 */
public class FoamSprayerMovementBehaviour implements MovementBehaviour {

    @Override
    public void tick(MovementContext context) {
        Level level = context.world;
        if (level == null || level.isClientSide || context.contraption == null
            || context.motion == null || context.motion.lengthSqr() == 0)
            return;
        CompoundTag data = context.blockEntityData;
        if (data == null || !context.state.hasProperty(FoamSprayerBlock.FACING))
            return;

        Direction facing = ActorFacing.world(context, context.state.getValue(FoamSprayerBlock.FACING));
        BlockPos worldPos = BlockPos.containing(context.position).relative(facing);
        long packed = worldPos.asLong();
        if (data.contains("LastSprayPos") && data.getLong("LastSprayPos") == packed)
            return;

        IFluidHandler shared = context.contraption.getStorage().getFluids();
        if (shared != null && FoamSprayerBlockEntity.fillLine(level, worldPos, facing, 1, shared)) {
            data.putLong("LastSprayPos", packed);
            return;
        }
        FluidTank local = new FluidTank(FoamSprayerBlockEntity.CAPACITY, FoamSprayerBlockEntity::isFoam)
            .readFromNBT(level.registryAccess(), data.getCompound("Tank"));
        if (FoamSprayerBlockEntity.fillLine(level, worldPos, facing, 1, local)) {
            data.put("Tank", local.writeToNBT(level.registryAccess(), new CompoundTag()));
            data.putLong("LastSprayPos", packed);
        }
    }
}
