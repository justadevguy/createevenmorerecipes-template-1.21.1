package com.more_recipes.even_more_recipes.fluids4.air;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.fluids4.Fluids4;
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
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * A pressure-swing gas bed with no moving parts: every {@value #INTERVAL} ticks it takes {@code in} mB of a feed gas from a
 * {@value #CAPACITY} mB fill-only tank and puts two product gases into two {@value #CAPACITY} mB drain-only tanks. The
 * {@link Kind} picks the feed gases and the splits: the Air Prepurifier turns Compressed Air into Dry Air and Carbon Dioxide, the
 * Noble Gas Adsorber splits Neon-Helium Mix into Neon and Helium and Krypton-Xenon Mix into Krypton and Xenon. A product tank
 * holds one gas at a time: a recipe whose product does not match what the tank holds waits (status BLOCKED) until pipes empty it.
 */
public class GasBedBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, CompressedMachine {

    public static final String KEY = "createevenmorerecipes.fluids4.air.";
    public static final int CAPACITY = 4000;
    public static final int INTERVAL = 20;

    /** Feed gas, mB in per step, and the two products (mB per step). */
    public record Split(Supplier<Fluid> feed, int in, Supplier<Fluid> a, int amountA, Supplier<Fluid> b, int amountB) {}

    public enum Kind {
        PREPURIFIER(List.of(new Split(() -> ExpansionFluids.COMPRESSED_AIR.source().get(), 100,
            () -> Fluids4.DRY_AIR.source().get(), 85, () -> ExpansionFluids.CARBON_DIOXIDE.source().get(), 5))),
        ADSORBER(List.of(
            new Split(() -> Fluids4.NEON_HELIUM_MIX.source().get(), 50,
                () -> Fluids2.NEON.source().get(), 30, () -> ExpansionFluids.HELIUM.source().get(), 20),
            new Split(() -> Fluids4.KRYPTON_XENON_MIX.source().get(), 50,
                () -> Fluids2.KRYPTON.source().get(), 32, () -> Fluids2.XENON.source().get(), 18)));

        public final List<Split> splits;

        Kind(List<Split> splits) {
            this.splits = splits;
        }
    }

    public enum Status { IDLE, WORKING, NO_FEED, BLOCKED, FULL }

    private final Kind kind;
    /** Runs per step (1, {@link Tiered#FACTOR} Compressed, {@link Tiered#SUPER_FLOW} Supercompressed) and the tank multiplier. */
    private final int scale = Tiered.scale(getBlockState());
    private final int tanks = Tiered.tanks(getBlockState());
    private final FluidTank feed = new FluidTank(CAPACITY * tanks, stack -> split(stack.getFluid()) != null) {
        @Override
        protected void onContentsChanged() {
            tanksDirty = true;
            setChanged();
        }
    };
    private final FluidTank outA = new FluidTank(CAPACITY * tanks) {
        @Override
        protected void onContentsChanged() {
            tanksDirty = true;
            setChanged();
        }
    };
    private final FluidTank outB = new FluidTank(CAPACITY * tanks) {
        @Override
        protected void onContentsChanged() {
            tanksDirty = true;
            setChanged();
        }
    };
    private final IFluidHandler handler = new Handler();
    private boolean tanksDirty;
    private Status status = Status.IDLE;

    public GasBedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.kind = ((GasBedBlock) state.getBlock()).kind();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return handler;
    }

    private Split split(Fluid fluid) {
        for (Split s : kind.splits)
            if (s.feed().get() == fluid)
                return s;
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        long now = server.getGameTime();
        if (tanksDirty && now % 10 == 0) {
            tanksDirty = false;
            sendData();
        }
        if ((now + worldPosition.asLong()) % INTERVAL != 0)
            return;
        Status next;
        Split s = split(feed.getFluid().getFluid());
        if (s == null || feed.getFluidAmount() < s.in()) {
            next = Status.NO_FEED;
        } else if (!accepts(outA, s.a().get()) || !accepts(outB, s.b().get())) {
            next = Status.BLOCKED;
        } else {
            // up to `scale` runs of the split in one step, fewer when the feed or a product tank has room for less
            int runs = Math.min(Math.min(scale, feed.getFluidAmount() / s.in()), Math.min(outA.getSpace() / s.amountA(), outB.getSpace() / s.amountB()));
            if (runs < 1) {
                next = Status.FULL;
            } else {
                feed.drain(s.in() * runs, IFluidHandler.FluidAction.EXECUTE);
                outA.fill(new FluidStack(s.a().get(), s.amountA() * runs), IFluidHandler.FluidAction.EXECUTE);
                outB.fill(new FluidStack(s.b().get(), s.amountB() * runs), IFluidHandler.FluidAction.EXECUTE);
                next = Status.WORKING;
            }
        }
        if (next != status) {
            status = next;
            setChanged();
            sendData();
        }
    }

    private static boolean accepts(FluidTank tank, Fluid fluid) {
        return tank.isEmpty() || tank.getFluid().getFluid() == fluid;
    }

    @Override
    public boolean isCompressed() {
        return scale > 1;
    }

    @Override
    public CompressionTier compressionTier() {
        return Tiered.tier(getBlockState());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier().addGoggleLine(tooltip);
        containedFluidTooltip(tooltip, isPlayerSneaking, handler);
        ChatFormatting colour = switch (status) {
            case WORKING -> ChatFormatting.AQUA;
            case NO_FEED -> ChatFormatting.GOLD;
            case BLOCKED, FULL -> ChatFormatting.RED;
            default -> ChatFormatting.GRAY;
        };
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "status." + status.name().toLowerCase(java.util.Locale.ROOT))
            .withStyle(colour)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Feed", feed.writeToNBT(registries, new CompoundTag()));
        tag.put("OutA", outA.writeToNBT(registries, new CompoundTag()));
        tag.put("OutB", outB.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Status", status.ordinal());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        feed.readFromNBT(registries, tag.getCompound("Feed"));
        outA.readFromNBT(registries, tag.getCompound("OutA"));
        outB.readFromNBT(registries, tag.getCompound("OutB"));
        status = Status.values()[Math.max(0, Math.min(tag.getInt("Status"), Status.values().length - 1))];
    }

    /** Tank 0 is the feed (fill only), tanks 1 and 2 the products (drain only). */
    private class Handler implements IFluidHandler {
        private FluidTank tank(int i) {
            return i == 0 ? feed : i == 1 ? outA : outB;
        }

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank(tank).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank(tank).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && feed.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return feed.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            FluidStack out = outA.drain(resource, action);
            return out.isEmpty() ? outB.drain(resource, action) : out;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            FluidStack out = outA.drain(maxDrain, action);
            return out.isEmpty() ? outB.drain(maxDrain, action) : out;
        }
    }
}
