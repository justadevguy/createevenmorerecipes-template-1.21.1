package com.more_recipes.even_more_recipes.fluids.sprayer;

import com.more_recipes.even_more_recipes.util.ActorFacing;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Contraption {@link MovementBehaviour} for the Liquid Sprayer: when mounted on a moving contraption, it pulls
 * sprayable fluid (Liquid Concrete, Bitumen, Varnish, or Liquid Fertilizer) from the contraption's fluid tanks (or its
 * own internal tank) and applies it to the block in front of its facing direction once per visited block position.
 */
public class LiquidSprayerMovementBehaviour implements MovementBehaviour {

    @Override
    public void tick(MovementContext context) {
        Level level = context.world;
        if (level == null || level.isClientSide || context.contraption == null
            || context.motion == null || context.motion.lengthSqr() == 0)
            return;

        CompoundTag data = context.blockEntityData;
        if (data == null || !context.state.hasProperty(LiquidSprayerBlock.FACING))
            return;

        Direction facing = ActorFacing.world(context, context.state.getValue(LiquidSprayerBlock.FACING));
        BlockPos worldPos = BlockPos.containing(context.position).relative(facing);
        long packed = worldPos.asLong();
        if (data.contains("LastSprayPos") && data.getLong("LastSprayPos") == packed)
            return;

        HolderLookup.Provider registries = level.registryAccess();
        DyeColor colour = readDye(registries, data);

        // Try contraption shared fluid storage first, then the sprayer's own carried tank
        IFluidHandler contraptionFluids = context.contraption.getStorage().getFluids();
        if (contraptionFluids != null && tryApplyFrom(level, worldPos, facing, colour, contraptionFluids)) {
            data.putLong("LastSprayPos", packed);
            return;
        }

        FluidTank local = new FluidTank(LiquidSprayerBlockEntity.CAPACITY, LiquidSprayerBlockEntity::isSprayable)
            .readFromNBT(registries, data.getCompound("Tank"));
        if (tryApplyFrom(level, worldPos, facing, colour, local)) {
            data.put("Tank", local.writeToNBT(registries, new CompoundTag()));
            data.putLong("LastSprayPos", packed);
        }
    }

    private static DyeColor readDye(HolderLookup.Provider registries, CompoundTag data) {
        if (!data.contains("Dye"))
            return DyeColor.LIGHT_GRAY;
        ItemStackHandler inv = new ItemStackHandler(1);
        inv.deserializeNBT(registries, data.getCompound("Dye"));
        ItemStack stack = inv.getStackInSlot(0);
        return stack.getItem() instanceof DyeItem dye ? dye.getDyeColor() : DyeColor.LIGHT_GRAY;
    }

    private static boolean tryApplyFrom(Level level, BlockPos target, Direction facing, DyeColor colour, IFluidHandler handler) {
        for (int t = 0; t < handler.getTanks(); t++) {
            FluidStack fs = handler.getFluidInTank(t);
            if (fs.isEmpty() || !LiquidSprayerBlockEntity.isSprayable(fs))
                continue;
            int cost = LiquidSprayerBlockEntity.costFor(fs.getFluid());
            if (cost <= 0)
                continue;
            FluidStack sim = handler.drain(new FluidStack(fs.getFluid(), cost), IFluidHandler.FluidAction.SIMULATE);
            if (sim.getAmount() < cost)
                continue;
            if (LiquidSprayerBlockEntity.applyAt(level, target, facing, fs.getFluid(), colour, true)) {
                handler.drain(new FluidStack(fs.getFluid(), cost), IFluidHandler.FluidAction.EXECUTE);
                return true;
            }
        }
        return false;
    }
}
