package com.more_recipes.even_more_recipes.booster;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.BuffReturns;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.more_recipes.even_more_recipes.maintenance.service.ServiceBayBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Booster Bay: the Service Bay's twin for booster fluids. Four booster tanks ({@value #TANK_CAPACITY} mB each, any
 * {@link BuffGrades#isBooster booster fluid}, one fluid per tank) and four return tanks ({@value #RETURN_CAPACITY} mB, one
 * per booster tank so the Helium gas of one tank never blocks the Spent Oil of another). Every {@value #PASS_TICKS} ticks
 * (staggered) while turning it walks its kinetic network ({@link ServiceBayBlockEntity#walkNetwork}) and tops up every
 * machine within {@value #RANGE} blocks (at most {@value #MAX_MACHINES}) by the attachments' rule
 * ({@link MachineBuffs#topUpCost}): each tank's grade goes to the machines that take its channel, best grade first, and
 * what the grade gives back ({@link BuffReturns}) goes into the tank's own return tank, which stops that tank when full.
 * Saved under {@code Boost0..3}, {@code Back0..3}, {@code Carry0..3}.
 */
public class BoosterBayBlockEntity extends KineticBlockEntity {

    public static final int TANKS = 4;
    public static final int TANK_CAPACITY = 8_000;
    public static final int RETURN_CAPACITY = 4_000;
    public static final int PASS_TICKS = 40;
    public static final int RANGE = 24;
    public static final int MAX_MACHINES = 64;

    // Assigned after super(): Create's constructor runs before this class's fields exist.
    private final FluidTank[] boost = new FluidTank[TANKS];
    private int lastSignal;
    private final FluidTank[] back = new FluidTank[TANKS];
    private final float[] carry = new float[TANKS];
    private final IFluidHandler fluidHandler;
    private int serviced;
    private boolean dirty;

    public BoosterBayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (int i = 0; i < TANKS; i++) {
            boost[i] = tank(TANK_CAPACITY, stack -> BuffGrades.isBooster(BuffGrades.forFluid(stack.getFluid())));
            back[i] = tank(RETURN_CAPACITY, stack -> BuffReturns.isReturnFluid(stack.getFluid()));
        }
        fluidHandler = new Tanks();
    }

    private FluidTank tank(int capacity, java.util.function.Predicate<FluidStack> valid) {
        return new FluidTank(capacity, valid) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    public FluidTank boostTank(int i) {
        return boost[i];
    }

    public FluidTank returnTank(int i) {
        return back[i];
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    /** Comparator: the fullest booster tank, 0 when all are empty, else 1 to 15. */
    public int comparatorSignal() {
        int best = 0;
        for (FluidTank t : boost)
            if (!t.isEmpty())
                best = Math.max(best, Math.min(15, 1 + t.getFluidAmount() * 14 / t.getCapacity()));
        return best;
    }

    public int serviced() {
        return serviced;
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (Math.floorMod(now + worldPosition.hashCode(), PASS_TICKS) == 0)
            servicePass();
        if (dirty && now % 10 == 0) {
            dirty = false;
            int signal = comparatorSignal();
            if (signal != lastSignal) {
                lastSignal = signal;
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
            sendData();
        }
    }

    /** One pass over the network: returns how many machines got something. */
    public int servicePass() {
        Integer[] order = order();
        int count = order.length == 0 ? 0 : ServiceBayBlockEntity.walkNetwork(this, RANGE, MAX_MACHINES, machine -> {
            boolean any = false;
            for (int i : order)
                any |= grant(machine, i);
            return any;
        });
        if (serviced != count) {
            serviced = count;
            dirty = true;
            setChanged();
        }
        return count;
    }

    /** The non-empty tanks, best grade first (a worse grade of the same channel then finds the better one active). */
    private Integer[] order() {
        Integer[] order = java.util.stream.IntStream.range(0, TANKS)
            .filter(i -> !boost[i].isEmpty() && BuffGrades.forFluid(boost[i].getFluid().getFluid()) != null)
            .boxed().toArray(Integer[]::new);
        Arrays.sort(order, Comparator.comparingDouble(i -> -BuffGrades.forFluid(boost[i].getFluid().getFluid()).rank()));
        return order;
    }

    private boolean grant(net.minecraft.world.level.block.entity.BlockEntity machine, int i) {
        FluidTank tank = boost[i];
        BuffGrade grade = BuffGrades.forFluid(tank.getFluid().getFluid());
        if (grade == null)
            return false;
        int cost = MachineBuffs.topUpCost(machine, grade);
        if (cost <= 0 || tank.getFluidAmount() < cost || !BuffReturns.room(back[i], carry[i], grade, cost))
            return false;
        if (!MachineBuffs.apply(machine, grade, MachineBuffs.GRANT_TICKS))
            return false;
        tank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
        carry[i] = BuffReturns.give(back[i], carry[i], grade, cost);
        if (level.getNearestPlayer(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, 12,
            false) instanceof ServerPlayer player) {
            BoosterAdvancements.granted(player, grade);
            BoosterAdvancements.BAY.get().trigger(player);
        }
        return true;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    // ---- Saving ---------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        for (int i = 0; i < TANKS; i++) {
            compound.put("Boost" + i, boost[i].writeToNBT(registries, new CompoundTag()));
            compound.put("Back" + i, back[i].writeToNBT(registries, new CompoundTag()));
            compound.putFloat("Carry" + i, carry[i]);
        }
        compound.putInt("Serviced", serviced);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        for (int i = 0; i < TANKS; i++) {
            boost[i].readFromNBT(registries, compound.getCompound("Boost" + i));
            back[i].readFromNBT(registries, compound.getCompound("Back" + i));
            carry[i] = compound.getFloat("Carry" + i);
        }
        serviced = compound.getInt("Serviced");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles --------------------------------------------------------------------------------------------------

    private static final String KEY = "createevenmorerecipes.booster.booster_bay.";

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "serviced", serviced, RANGE))
            .withStyle(serviced > 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        for (int i = 0; i < TANKS; i++)
            if (!boost[i].isEmpty() && back[i].getSpace() == 0)
                tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "return_full", i + 1))
                    .withStyle(ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /**
     * Tanks 0-3 take booster fluids (fill only: a fluid goes into the tank that already holds it, else the first empty
     * one); tanks 4-7 are the return tanks (drain only, in order).
     */
    private class Tanks implements IFluidHandler {
        private FluidTank tank(int t) {
            return t < TANKS ? boost[t] : back[t - TANKS];
        }

        @Override
        public int getTanks() {
            return TANKS * 2;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank(t).getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return tank(t).getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return t < TANKS && tank(t).isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !boost[0].isFluidValid(resource))
                return 0;
            for (int t = 0; t < TANKS; t++)
                if (FluidStack.isSameFluidSameComponents(boost[t].getFluid(), resource))
                    return boost[t].fill(resource, action);
            for (int t = 0; t < TANKS; t++)
                if (boost[t].isEmpty())
                    return boost[t].fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            for (FluidTank tank : back) {
                FluidStack drained = tank.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : back)
                if (!tank.isEmpty())
                    return tank.drain(maxDrain, action);
            return FluidStack.EMPTY;
        }
    }
}
