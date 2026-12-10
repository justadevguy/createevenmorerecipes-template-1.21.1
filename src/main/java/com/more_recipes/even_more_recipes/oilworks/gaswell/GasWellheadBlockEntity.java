package com.more_recipes.even_more_recipes.oilworks.gaswell;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposit;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposits;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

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
 * The Gas Wellhead: every {@value #INTERVAL} ticks it draws {@value #BASE_RATE} mB/s x the deposit's richness out of the gas
 * pocket under its chunk into an 8000 mB drain-only tank (Natural Gas, or Sour Gas from a sour deposit); an empty pocket gives
 * 5% ({@link OilDeposits#GAS_TRICKLE}). One active Gas Wellhead per chunk ({@link GasWellClaims}).
 */
public class GasWellheadBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final String KEY = "createevenmorerecipes.oilworks.gaswell.";
    public static final int CAPACITY = 8000;
    public static final int INTERVAL = 10;
    public static final double BASE_RATE = 100;

    /** What the last cycle did. */
    public enum Status { IDLE, PUMPING, FULL, OTHER_WELL, NO_GAS }

    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final IFluidHandler handler = new DrainOnly();
    private double pending;
    private double carry;

    // Report (synced)
    private Status status = Status.IDLE;
    private long repGas;
    private boolean repSour;
    private float repRichness = 1f;
    private float repRate;
    private long lastSync;

    public GasWellheadBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public FluidTank tank() {
        return tank;
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public Status status() {
        return status;
    }

    public float rate() {
        return repRate;
    }

    public long reportedGas() {
        return repGas;
    }

    public boolean reportedSour() {
        return repSour;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || (server.getGameTime() + worldPosition.asLong()) % INTERVAL != 0)
            return;
        LevelChunk chunk = server.getChunkAt(worldPosition);
        OilDeposit deposit = OilDeposits.get(server, chunk);
        if (!deposit.hasGasPocket()) {
            report(deposit, 0, Status.NO_GAS);
            return;
        }
        if (!GasWellClaims.claim(server, worldPosition)) {
            report(deposit, 0, Status.OTHER_WELL);
            return;
        }
        FluidStack gas = new FluidStack((deposit.sour() ? ExpansionFluids.SOUR_GAS : ExpansionFluids.NATURAL_GAS).source().get(), 1);
        boolean compatible = tank.isEmpty() || tank.getFluid().getFluid() == gas.getFluid();
        if (!compatible || tank.getSpace() <= 0) {
            report(deposit, 0, Status.FULL);
            return;
        }
        double perSecond = BASE_RATE * deposit.richness();
        pending += perSecond * INTERVAL / 20.0;
        int whole = (int) pending;
        pending -= whole;
        carry += whole > 0 ? OilDeposits.drainGas(server, chunk, whole) : 0;
        int moved = (int) carry;
        if (moved > 0) {
            int fitted = tank.fill(gas.copyWithAmount(moved), IFluidHandler.FluidAction.EXECUTE);
            carry -= fitted;
            if (fitted < moved)
                carry = 0;
        }
        OilDeposit after = OilDeposits.get(server, chunk);
        report(after, (float) (after.gasMb() > 0 ? perSecond : perSecond * OilDeposits.GAS_TRICKLE), Status.PUMPING);
    }

    private void report(OilDeposit deposit, float rate, Status newStatus) {
        boolean changed = newStatus != status;
        status = newStatus;
        repGas = deposit.gasMb();
        repSour = deposit.sour();
        repRichness = deposit.richness();
        repRate = rate;
        if (level == null)
            return;
        long now = level.getGameTime();
        if (changed || now - lastSync >= 20 || now < lastSync) {
            lastSync = now;
            setChanged();
            sendData();
        }
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        switch (status) {
            case NO_GAS -> tooltip.add(line("no_gas", ChatFormatting.RED));
            case OTHER_WELL -> tooltip.add(line("other_well", ChatFormatting.RED));
            case IDLE -> {}
            default -> {
                if (repGas < 0) {
                    tooltip.add(line("empty", ChatFormatting.YELLOW));
                } else {
                    tooltip.add(Component.literal("    ").append(Component.translatable(KEY + (repSour ? "pocket_sour" : "pocket_sweet"),
                        repGas / 1000, String.format(Locale.ROOT, "%.2f", repRichness))
                        .withStyle(repSour ? ChatFormatting.GOLD : ChatFormatting.GREEN)));
                }
                tooltip.add(Component.literal("    ").append(Component.translatable(KEY + (status == Status.FULL ? "full" : "rate"),
                    String.format(Locale.ROOT, "%.1f", repRate)).withStyle(status == Status.FULL ? ChatFormatting.RED : ChatFormatting.AQUA)));
            }
        }
        return true;
    }

    private static Component line(String key, ChatFormatting colour) {
        return Component.literal("    ").append(Component.translatable(KEY + key).withStyle(colour));
    }

    // ---- Saving -----------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putDouble("Carry", carry);
        tag.putDouble("Pending", pending);
        tag.putInt("Status", status.ordinal());
        tag.putLong("RepGas", repGas);
        tag.putBoolean("RepSour", repSour);
        tag.putFloat("RepRichness", repRichness);
        tag.putFloat("RepRate", repRate);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        carry = tag.getDouble("Carry");
        pending = tag.getDouble("Pending");
        status = Status.values()[Math.min(tag.getInt("Status"), Status.values().length - 1)];
        repGas = tag.getLong("RepGas");
        repSour = tag.getBoolean("RepSour");
        repRichness = tag.contains("RepRichness") ? tag.getFloat("RepRichness") : 1f;
        repRate = tag.getFloat("RepRate");
    }

    /** The tank can be drained (pipes, cylinders) but nothing goes in. */
    private final class DrainOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return tank.drain(maxDrain, action);
        }
    }
}
