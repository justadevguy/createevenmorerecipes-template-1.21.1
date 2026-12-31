package com.more_recipes.even_more_recipes.fluids2.painter;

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
 * Contraption behaviour of the Spray Painter: on a moving contraption it paints the square in front of it with paint
 * from the contraption's fluid tanks (or its own tank), once per visited block position.
 */
public class SprayPainterMovementBehaviour implements MovementBehaviour {

    @Override
    public void tick(MovementContext context) {
        Level level = context.world;
        if (level == null || level.isClientSide || context.contraption == null
            || context.motion == null || context.motion.lengthSqr() == 0)
            return;
        CompoundTag data = context.blockEntityData;
        if (data == null || !context.state.hasProperty(SprayPainterBlock.FACING))
            return;

        Direction facing = ActorFacing.world(context, context.state.getValue(SprayPainterBlock.FACING));
        BlockPos worldPos = BlockPos.containing(context.position).relative(facing);
        long packed = worldPos.asLong();
        if (data.contains("LastSprayPos") && data.getLong("LastSprayPos") == packed)
            return;
        int radius = SprayPainterBlockEntity.AREAS[Math.floorMod(data.getInt("Area"), SprayPainterBlockEntity.AREAS.length)];

        IFluidHandler shared = context.contraption.getStorage().getFluids();
        if (shared != null && SprayPainterBlockEntity.paintArea(level, worldPos, facing, radius, shared) > 0) {
            data.putLong("LastSprayPos", packed);
            return;
        }
        FluidTank local = new FluidTank(SprayPainterBlockEntity.CAPACITY, SprayPainterBlockEntity::isPaint)
            .readFromNBT(level.registryAccess(), data.getCompound("Tank"));
        if (SprayPainterBlockEntity.paintArea(level, worldPos, facing, radius, local) > 0) {
            data.put("Tank", local.writeToNBT(level.registryAccess(), new CompoundTag()));
            data.putLong("LastSprayPos", packed);
        }
    }
}
