package com.more_recipes.even_more_recipes.fluids.recovery;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposit;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposits;
import com.more_recipes.even_more_recipes.fluids.drilling.DeepReservoir;
import com.more_recipes.even_more_recipes.fluids.drilling.DeepReservoirs;
import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Every {@value #INTERVAL} ticks: pushes {@value #RATE} mB/s (at 64 RPM) of Injection Water, Carbon Dioxide or Steam into
 * a drilled chunk. A drained deposit gets up to {@link OilRecovery#SHARE} of its capacity back, once. On a heavy deposit
 * that still has oil, Steam instead warms it so the Pumpjack pumps it at {@link #STEAM_HEAVY}.
 */
public class InjectionWellBlockEntity extends KineticBlockEntity {

    public static final int INTERVAL = 10;
    public static final float MIN_RPM = 32f;
    public static final double RATE = 200;
    public static final double STRESS = 8;
    public static final int CAPACITY = 4000;
    /** Oil put back per mB injected. */
    public static final double WATER_YIELD = 0.5;
    public static final double WATER_HEAVY_YIELD = 0.25;
    public static final double CO2_YIELD = 1.0;
    public static final double STEAM_YIELD = 1.0;
    /** The Pumpjack's heavy factor while the chunk is steamed (0.7 cold). */
    public static final double STEAM_HEAVY = 1.2;

    public enum Status { IDLE, SLOW, NOT_DRILLED, NO_FLUID, WRONG_FLUID, NOT_DRAINED, SPENT, INJECTING, FLOODING }

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid() == RecoveryWorks.INJECTION_WATER.source().get()
        || stack.getFluid() == ExpansionFluids.CARBON_DIOXIDE.source().get()
        || stack.getFluid() == Fluids3.STEAM.source().get()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private Status status = Status.IDLE;
    /** Synced for goggles: oil put back and the most that can be, mB. */
    private long restored;
    private long budget;

    public InjectionWellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IFluidHandler fluidHandler() {
        return tank;
    }

    public FluidTank tank() {
        return tank;
    }

    public Status status() {
        return status;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || (server.getGameTime() + worldPosition.asLong()) % INTERVAL != 0)
            return;
        Status before = status;
        long restoredBefore = restored;
        status = inject(server);
        if (status != before || restored != restoredBefore) {
            setChanged();
            sendData();
        }
    }

    private Status inject(ServerLevel server) {
        float rpm = Math.abs(getSpeed());
        if (rpm < MIN_RPM)
            return rpm == 0 ? Status.IDLE : Status.SLOW;
        LevelChunk chunk = server.getChunkAt(worldPosition);
        DeepReservoir deep = DeepReservoirs.get(server, chunk);
        if (deep.drilled() < DeepReservoirs.shallowDepth(server.getSeed(), chunk.getPos()))
            return Status.NOT_DRILLED;
        if (tank.isEmpty())
            return Status.NO_FLUID;
        FluidStack fluid = tank.getFluid();
        boolean steam = fluid.getFluid() == Fluids3.STEAM.source().get();
        boolean co2 = fluid.getFluid() == ExpansionFluids.CARBON_DIOXIDE.source().get();
        OilDeposit shallow = OilDeposits.get(server, chunk);
        OilRecovery record = OilRecovery.get(chunk);
        int amount = Math.min(tank.getFluidAmount(), (int) Math.ceil(RATE * INTERVAL / 20.0 * rpm / 64.0));
        long now = server.getGameTime();

        boolean shallowOpen = shallow.exists() && (shallow.remainingMb() <= 0 || record.shallowRestored() > 0)
            && record.shallowRestored() < OilRecovery.budget(shallow.capacityBuckets());
        boolean deepOpen = deep.accessible() && (deep.remainingMb() <= 0 || record.deepRestored() > 0)
            && record.deepRestored() < OilRecovery.budget(deep.capacityBuckets());
        if (steam && !shallow.heavy())
            return Status.WRONG_FLUID;
        if (steam)
            deepOpen = false; // a deep reservoir is never heavy

        if (!shallowOpen && !deepOpen) {
            if (steam && shallow.remainingMb() > 0) {
                tank.drain(amount, IFluidHandler.FluidAction.EXECUTE);
                OilRecovery.set(chunk, new OilRecovery(record.shallowRestored(), record.deepRestored(), now + OilRecovery.STEAM_TICKS));
                return Status.FLOODING;
            }
            boolean used = shallow.exists() && record.shallowRestored() >= OilRecovery.budget(shallow.capacityBuckets())
                || deep.exists() && record.deepRestored() >= OilRecovery.budget(deep.capacityBuckets());
            return used ? Status.SPENT : Status.NOT_DRAINED;
        }

        double yield = steam ? STEAM_YIELD : co2 ? CO2_YIELD
            : shallowOpen && shallow.heavy() ? WATER_HEAVY_YIELD : WATER_YIELD;
        restored = shallowOpen ? record.shallowRestored() : record.deepRestored();
        budget = OilRecovery.budget(shallowOpen ? shallow.capacityBuckets() : deep.capacityBuckets());
        long left = shallowOpen ? shallow.capacityBuckets() * 1000L - shallow.remainingMb()
            : deep.capacityBuckets() * 1000L - deep.remainingMb();
        long room = Math.min(budget - restored, left);
        if (room <= 0)
            return Status.NOT_DRAINED; // full: wait for the Pumpjack
        amount = (int) Math.min(amount, Math.ceil(room / yield));
        long added = Math.min(room, (long) Math.ceil(amount * yield));
        tank.drain(amount, IFluidHandler.FluidAction.EXECUTE);
        restored += added;
        if (shallowOpen) {
            OilDeposits.set(server, chunk, shallow.withRemaining(shallow.remainingMb() + added));
            record = new OilRecovery(restored, record.deepRestored(), record.steamUntil());
        } else {
            DeepReservoirs.set(chunk, deep.withRemaining(deep.remainingMb() + added));
            record = new OilRecovery(record.shallowRestored(), restored, record.steamUntil());
        }
        if (steam)
            record = new OilRecovery(record.shallowRestored(), record.deepRestored(), now + OilRecovery.STEAM_TICKS);
        OilRecovery.set(chunk, record);
        return Status.INJECTING;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            RecoveryWorks.KEY + "injection_well." + status.name().toLowerCase(Locale.ROOT))
            .withStyle(status == Status.INJECTING || status == Status.FLOODING ? ChatFormatting.GREEN : ChatFormatting.RED)));
        if (budget > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(RecoveryWorks.KEY + "injection_well.restored",
                restored / 1000, budget / 1000).withStyle(ChatFormatting.AQUA)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        return true;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("WellStatus", status.ordinal());
        tag.putLong("Restored", restored);
        tag.putLong("Budget", budget);
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        status = Status.values()[Math.min(tag.getInt("WellStatus"), Status.values().length - 1)];
        restored = tag.getLong("Restored");
        budget = tag.getLong("Budget");
        super.read(tag, registries, clientPacket);
    }
}
