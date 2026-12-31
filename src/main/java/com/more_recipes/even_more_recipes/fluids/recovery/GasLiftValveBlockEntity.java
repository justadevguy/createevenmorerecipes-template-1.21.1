package com.more_recipes.even_more_recipes.fluids.recovery;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Holds Petroleum Gas for the Wellhead beside it: while it has gas, the Pumpjack and Production Choke pump
 * {@link #BOOST}x, using {@value #GAS_PER_PUMPED} mB of gas per mB of oil, and a choked well flows down to a lower
 * pressure ({@link #FLOW_SHARE}).
 */
public class GasLiftValveBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final double BOOST = 1.35;
    public static final double GAS_PER_PUMPED = 0.1;
    /** The bar per metre a gas-lifted reservoir needs to flow ({@code DeepReservoir.FLOW_SHARE} without). */
    public static final double FLOW_SHARE = 0.5;

    private final FluidTank gas = new FluidTank(CAPACITY, stack -> stack.getFluid() == ExpansionFluids.PETROLEUM_GAS.source().get()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            dirty = true;
        }
    };
    private double debt;
    private boolean dirty;

    public GasLiftValveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide && dirty && level.getGameTime() % 10 == 0) {
            dirty = false;
            sendData();
        }
    }

    public IFluidHandler fluidHandler() {
        return gas;
    }

    public FluidTank tank() {
        return gas;
    }

    /** A valve with gas beside the Wellhead at {@code wellPos}, or null. */
    public static @Nullable GasLiftValveBlockEntity beside(Level level, BlockPos wellPos) {
        for (Direction direction : Direction.Plane.HORIZONTAL)
            if (level.getBlockEntity(wellPos.relative(direction)) instanceof GasLiftValveBlockEntity valve && !valve.gas.isEmpty())
                return valve;
        return null;
    }

    /** Pays the gas for {@code producedMb} of oil; fractions are carried between cycles. */
    public void use(double producedMb) {
        debt += producedMb * GAS_PER_PUMPED;
        int whole = (int) debt;
        if (whole > 0) {
            int got = gas.drain(whole, IFluidHandler.FluidAction.EXECUTE).getAmount();
            debt = got < whole ? 0 : debt - got;
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            RecoveryWorks.KEY + "gas_lift_valve." + (gas.isEmpty() ? "empty" : "lifting"))
            .withStyle(gas.isEmpty() ? ChatFormatting.RED : ChatFormatting.GREEN)));
        containedFluidTooltip(tooltip, isPlayerSneaking, gas);
        return true;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Gas", gas.writeToNBT(registries, new CompoundTag()));
        tag.putDouble("Debt", debt);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        gas.readFromNBT(registries, tag.getCompound("Gas"));
        debt = tag.getDouble("Debt");
    }
}
