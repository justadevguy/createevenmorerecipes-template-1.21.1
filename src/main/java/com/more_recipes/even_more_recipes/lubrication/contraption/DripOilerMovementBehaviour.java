package com.more_recipes.even_more_recipes.lubrication.contraption;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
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
 * A Drip Oiler (or Compressed one) mounted on a contraption: while the contraption moves, it keeps the contraption
 * lubricated ({@link LubricatedContraption}), so its Drills and Saws break blocks faster. Same rules as a placed oiler:
 * every {@link Lubrications#CHECK_INTERVAL} ticks, when the lubrication runs out within
 * {@link Lubrications#TOP_UP_BELOW} ticks, it spends {@code GRANT_TICKS / ticksPerMb} mB (one machine's worth, however
 * many actors) for {@link Lubrications#GRANT_TICKS} more ticks, and half comes back as Spent Oil; a full Spent Oil tank
 * stops it. The tanks live in the block entity data the contraption carries (keys {@code Oil}, {@code Spent},
 * {@code SpentRemainder}, as {@code DripOilerBlockEntity} writes them), so they survive disassembly.
 */
public class DripOilerMovementBehaviour implements MovementBehaviour {

    private final int oilCapacity;
    private final int spentCapacity;

    public DripOilerMovementBehaviour(int oilCapacity, int spentCapacity) {
        this.oilCapacity = oilCapacity;
        this.spentCapacity = spentCapacity;
    }

    @Override
    public void tick(MovementContext context) {
        Level level = context.world;
        if (level == null || level.isClientSide || context.blockEntityData == null
            || !(context.contraption instanceof LubricatedContraption lubricated)
            || (level.getGameTime() + context.localPos.hashCode()) % Lubrications.CHECK_INTERVAL != 0
            || context.motion == null || context.motion.lengthSqr() == 0)
            return;
        HolderLookup.Provider registries = level.registryAccess();
        CompoundTag data = context.blockEntityData;
        FluidTank oil = new FluidTank(oilCapacity, Lubricant::isLubricant).readFromNBT(registries, data.getCompound("Oil"));
        Lubricant lubricant = Lubricant.forFluid(oil.getFluid());
        if (lubricant == null)
            return;

        Lubricant current = LubricatedContraption.active(context.contraption, level);
        long now = level.getGameTime();
        if (current != null && (current.speed() > lubricant.speed() || (current.speed() == lubricant.speed()
            && lubricated.createevenmorerecipes$getLubricatedUntil() - now >= Lubrications.TOP_UP_BELOW)))
            return;
        int cost = Mth.ceil((float) Lubrications.GRANT_TICKS / lubricant.ticksPerMb());
        if (oil.getFluidAmount() < cost)
            return;

        FluidTank spent = new FluidTank(spentCapacity).readFromNBT(registries, data.getCompound("Spent"));
        float remainder = data.getFloat("SpentRemainder") + cost * Lubrications.SPENT_OIL_FRACTION;
        int whole = (int) remainder;
        if (whole > spent.getSpace())
            return;

        oil.drain(cost, IFluidHandler.FluidAction.EXECUTE);
        if (whole > 0)
            spent.fill(new FluidStack(LubricationFluids.SPENT_OIL.source().get(), whole), IFluidHandler.FluidAction.EXECUTE);
        long base = current != null && current.speed() == lubricant.speed()
            ? Math.max(now, lubricated.createevenmorerecipes$getLubricatedUntil()) : now;
        lubricated.createevenmorerecipes$setLubrication(lubricant, base + Lubrications.GRANT_TICKS);
        data.put("Oil", oil.writeToNBT(registries, new CompoundTag()));
        data.put("Spent", spent.writeToNBT(registries, new CompoundTag()));
        data.putFloat("SpentRemainder", remainder - whole);
    }
}
