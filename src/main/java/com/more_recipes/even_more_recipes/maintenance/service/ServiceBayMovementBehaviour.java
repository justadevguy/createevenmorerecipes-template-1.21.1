package com.more_recipes.even_more_recipes.maintenance.service;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.lubrication.contraption.LubricatedContraption;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.BuffReturns;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * A Service Bay mounted on a contraption or train: while it moves, it keeps the contraption lubricated
 * ({@link LubricatedContraption}), cooled and on cutting fluid ({@link BuffedContraption}) for its Drills and Saws.
 * Same rules as the Drip Oiler's mounted behaviour: every {@link Lubrications#CHECK_INTERVAL} ticks, a channel running
 * out within {@link MachineBuffs#TOP_UP_BELOW} ticks gets {@link MachineBuffs#GRANT_TICKS} more for one machine's cost;
 * oil and cutting fluid give half back as Spent Oil, coolant its return fluid ({@link BuffReturns}). Item slots are not used while mounted. The tanks live in the
 * carried block entity data (the keys {@link ServiceBayBlockEntity} writes), so they survive disassembly.
 */
public class ServiceBayMovementBehaviour implements MovementBehaviour {

    private final CompressionTier tier;

    public ServiceBayMovementBehaviour(boolean compressed) {
        this(compressed ? CompressionTier.COMPRESSED : CompressionTier.NONE);
    }

    public ServiceBayMovementBehaviour(CompressionTier tier) {
        this.tier = tier;
    }

    @Override
    public void tick(MovementContext context) {
        Level level = context.world;
        if (level == null || level.isClientSide || context.blockEntityData == null
            || (level.getGameTime() + context.localPos.hashCode()) % Lubrications.CHECK_INTERVAL != 0
            || context.motion == null || context.motion.lengthSqr() == 0)
            return;
        HolderLookup.Provider registries = level.registryAccess();
        CompoundTag data = context.blockEntityData;
        int capacity = ServiceBayBlockEntity.tankCapacity(tier);
        FluidTank spent = new FluidTank(ServiceBayBlockEntity.spentCapacity(tier)).readFromNBT(registries, data.getCompound("Spent"));
        float carry = data.getFloat("SpentCarry");
        FluidTank returned = new FluidTank(ServiceBayBlockEntity.spentCapacity(tier)).readFromNBT(registries, data.getCompound("Return"));
        float returnCarry = data.getFloat("ReturnCarry");
        long now = level.getGameTime();
        boolean changed = false;

        FluidTank lube = new FluidTank(capacity, Lubricant::isLubricant).readFromNBT(registries, data.getCompound("Lube"));
        Lubricant lubricant = Lubricant.forFluid(lube.getFluid());
        if (lubricant != null && context.contraption instanceof LubricatedContraption lubricated) {
            Lubricant current = LubricatedContraption.active(context.contraption, level);
            boolean wants = current == null || current.speed() < lubricant.speed()
                || current.speed() == lubricant.speed() && lubricated.createevenmorerecipes$getLubricatedUntil() - now < Lubrications.TOP_UP_BELOW;
            int cost = Mth.ceil((float) Lubrications.GRANT_TICKS / lubricant.ticksPerMb());
            float produced = carry + cost * Lubrications.SPENT_OIL_FRACTION;
            if (wants && lube.getFluidAmount() >= cost && (int) produced <= spent.getSpace()) {
                lube.drain(cost, IFluidHandler.FluidAction.EXECUTE);
                carry = spend(spent, produced);
                long base = current != null && current.speed() == lubricant.speed()
                    ? Math.max(now, lubricated.createevenmorerecipes$getLubricatedUntil()) : now;
                lubricated.createevenmorerecipes$setLubrication(lubricant, base + Lubrications.GRANT_TICKS);
                data.put("Lube", lube.writeToNBT(registries, new CompoundTag()));
                changed = true;
            }
        }
        if (context.contraption instanceof BuffedContraption buffed) {
            for (String key : new String[] {"Cool", "Cut"}) {
                boolean cutting = key.equals("Cut");
                FluidTank tank = new FluidTank(capacity).readFromNBT(registries, data.getCompound(key));
                BuffGrade grade = tank.isEmpty() ? null : BuffGrades.forFluid(tank.getFluid().getFluid());
                BuffChannel channel = cutting ? BuffChannel.CUTTING : BuffChannel.COOLING;
                if (grade == null || grade.channel() != channel)
                    continue;
                BuffGrade current = BuffedContraption.active(context.contraption, level, channel);
                long until = buffed.createevenmorerecipes$buffUntil(channel);
                boolean same = current != null && Math.abs(current.rank() - grade.rank()) <= 1e-4f;
                if (current != null && (current.rank() > grade.rank() + 1e-4f || same && until - now >= MachineBuffs.TOP_UP_BELOW))
                    continue;
                int cost = Mth.ceil((float) MachineBuffs.GRANT_TICKS / grade.ticksPerMb());
                FluidTank out = cutting ? spent : returned;
                float outCarry = cutting ? carry : returnCarry;
                if (tank.getFluidAmount() < cost || !BuffReturns.room(out, outCarry, grade, cost))
                    continue;
                tank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
                outCarry = BuffReturns.give(out, outCarry, grade, cost);
                if (cutting)
                    carry = outCarry;
                else
                    returnCarry = outCarry;
                buffed.createevenmorerecipes$setBuff(channel, grade, (same ? Math.max(now, until) : now) + MachineBuffs.GRANT_TICKS);
                data.put(key, tank.writeToNBT(registries, new CompoundTag()));
                changed = true;
            }
        }
        if (changed) {
            data.put("Spent", spent.writeToNBT(registries, new CompoundTag()));
            data.putFloat("SpentCarry", carry);
            data.put("Return", returned.writeToNBT(registries, new CompoundTag()));
            data.putFloat("ReturnCarry", returnCarry);
        }
    }

    /** Puts the whole part of {@code produced} into {@code spent}; returns the fraction left over. */
    private static float spend(FluidTank spent, float produced) {
        int whole = (int) produced;
        if (whole > 0)
            spent.fill(new FluidStack(LubricationFluids.SPENT_OIL.source().get(), whole), IFluidHandler.FluidAction.EXECUTE);
        return produced - whole;
    }
}
