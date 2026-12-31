package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.drilling.Gusher;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Wellhead's tanks and the well report. The Pumpjack above does the pumping ({@link #pump}); this block entity holds
 * the 8000 mB output tank, the 2000 mB Drilling Mud tank and the last report (deposit, rate, status) for goggles and the
 * Display Source.
 */
public class WellheadBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final String KEY = "createevenmorerecipes.fluids.wellhead.";
    public static final int OUTPUT_CAPACITY = 8000;
    public static final int MUD_CAPACITY = 2000;
    /** Mud per 100 mB pumped: 5 from the Wellhead's own tank, 2.5 from a running Mud Pump. */
    public static final double MUD_PER_PUMPED = 0.05;
    public static final double MUD_PER_PUMPED_PUMP = 0.025;
    public static final double MUD_BOOST = 1.5;

    /** What the last pump cycle did. */
    public enum Status { IDLE, PUMPING, SLOW, FULL, OTHER_WELL, DRY, UNFORMED }

    private final FluidTank output = new FluidTank(OUTPUT_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final FluidTank mud = new FluidTank(MUD_CAPACITY, stack -> stack.getFluid() == ExpansionFluids.DRILLING_MUD.source().get()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    /** Fluid Expansion II X5: Fracking Fluid and Proppant Slurry tanks (see {@code fluids2.fracking.Fracking}). */
    private final FluidTank frack = new FluidTank(com.more_recipes.even_more_recipes.fluids2.fracking.Fracking.TANK_CAPACITY,
        stack -> stack.getFluid() == com.more_recipes.even_more_recipes.fluids2.Fluids2.FRACKING_FLUID.source().get()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final FluidTank proppant = new FluidTank(com.more_recipes.even_more_recipes.fluids2.fracking.Fracking.TANK_CAPACITY,
        stack -> stack.getFluid() == com.more_recipes.even_more_recipes.fluids2.Fluids2.PROPPANT_SLURRY.source().get()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private double frackDebt;
    private final IFluidHandler handler = new WellHandler();
    private double mudDebt;

    // Report (synced)
    private int repCapacity;
    private long repRemaining;
    private boolean repSour;
    private float repRichness = 1f;
    private boolean repHeavy;
    private float repRate;
    private boolean repMud;
    private int repDrilled;
    private boolean repDeep;
    private boolean repGushing;
    /** Oil Slick sources the current gusher has put down. */
    private int spills;
    private Status status = Status.IDLE;
    private long lastSync;

    public WellheadBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level instanceof ServerLevel server && (server.getGameTime() + worldPosition.asLong()) % Gusher.INTERVAL == 0)
            Gusher.tick(server, this);
    }

    public int spills() {
        return spills;
    }

    public void setSpills(int count) {
        spills = count;
        setChanged();
    }

    /** Synced to clients at once when it changes. */
    public void reportGushing(boolean gushing) {
        if (repGushing == gushing)
            return;
        repGushing = gushing;
        setChanged();
        sendData();
    }

    public FluidTank output() {
        return output;
    }

    public FluidTank mudTank() {
        return mud;
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public FluidTank frackTank() {
        return frack;
    }

    public FluidTank proppantTank() {
        return proppant;
    }

    public double frackDebt() {
        return frackDebt;
    }

    public void setFrackDebt(double value) {
        frackDebt = value;
    }

    public Status status() {
        return status;
    }

    public boolean mudBoost() {
        return repMud;
    }

    public float rate() {
        return repRate;
    }

    public OilDeposit reportedDeposit() {
        return new OilDeposit(repCapacity, repRemaining, repSour, repRichness, 0, repHeavy);
    }

    /** The chunk whose deposit a Pumpjack on this Wellhead pumps (its own; the Offshore Wellhead's is under its riser). */
    public ChunkPos depositChunk() {
        return new ChunkPos(worldPosition);
    }

    /** Multiplies the pump rate (the Offshore Wellhead pumps twice as fast). */
    public double rateMultiplier() {
        return 1.0;
    }

    /** False while this Wellhead cannot pump at all (an Offshore Wellhead whose platform is not formed). */
    public boolean canPump() {
        return true;
    }

    // ---- Pumping (server, called by the Pumpjack) -------------------------------------------------------------------

    /** The Mud Pump beside this Wellhead that is running and has mud, if any. */
    @Nullable
    public MudPumpBlockEntity runningMudPump() {
        if (level == null)
            return null;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getBlockEntity(worldPosition.relative(direction)) instanceof MudPumpBlockEntity pump && pump.supplying())
                return pump;
        }
        return null;
    }

    /** True if mud is available now (a running Mud Pump or mud in the tank). */
    public boolean hasMud() {
        return !mud.isEmpty() || runningMudPump() != null;
    }

    /**
     * Charges the mud for {@code producedMb} of pumped oil: a running Mud Pump pays 2.5 mB per 100 mB, the tank 5 mB.
     * Fractions are carried between cycles.
     */
    public void useMud(double producedMb) {
        MudPumpBlockEntity pump = runningMudPump();
        mudDebt += producedMb * (pump != null ? MUD_PER_PUMPED_PUMP : MUD_PER_PUMPED);
        int whole = (int) mudDebt;
        if (whole <= 0)
            return;
        int got = pump != null ? pump.takeMud(whole) : mud.drain(whole, IFluidHandler.FluidAction.EXECUTE).getAmount();
        mudDebt -= got;
        if (got < whole)
            mudDebt = 0; // ran dry: forgive the rest
    }

    /** Puts pumped oil into the output tank; returns how much fitted. */
    public int pump(FluidStack oil) {
        return output.fill(oil, IFluidHandler.FluidAction.EXECUTE);
    }

    /** How deep the well goes and whether the Pumpjack draws from the deep reservoir (synced with the next report). */
    public void reportWell(int drilled, boolean deep) {
        repDrilled = drilled;
        repDeep = deep;
    }

    /** Records what the Pumpjack did. Syncs to clients at most once a second, and at once when the status changes. */
    public void report(OilDeposit deposit, float rate, boolean mudBoost, Status newStatus) {
        boolean changed = newStatus != status;
        status = newStatus;
        repCapacity = deposit.capacityBuckets();
        repRemaining = deposit.remainingMb();
        repSour = deposit.sour();
        repRichness = deposit.richness();
        repHeavy = deposit.heavy();
        repRate = rate;
        repMud = mudBoost;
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
        containedFluidTooltip(tooltip, isPlayerSneaking, output);
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "mud", mud.getFluidAmount(), MUD_CAPACITY)
            .withStyle(ChatFormatting.GOLD)));
        com.more_recipes.even_more_recipes.fluids2.fracking.Fracking.goggleLines(tooltip, frack, proppant);
        if (repGushing)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "gushing")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
        wellLines(tooltip, reportedDeposit(), repRate, repMud, status);
        drilledLines(tooltip);
        return true;
    }

    /** The well's depth, once it has been drilled. */
    public void drilledLines(List<Component> tooltip) {
        if (repDrilled <= 0)
            return;
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + (repDeep ? "drilled_deep" : "drilled"), repDrilled)
            .withStyle(ChatFormatting.AQUA)));
    }

    /** Shared by the Wellhead and Pumpjack goggles. */
    public static void wellLines(List<Component> tooltip, OilDeposit deposit, float rate, boolean mud, Status status) {
        if (status == Status.OTHER_WELL) {
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "other_well").withStyle(ChatFormatting.RED)));
            return;
        }
        if (status == Status.UNFORMED) {
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "unformed").withStyle(ChatFormatting.RED)));
            return;
        }
        if (status == Status.IDLE && !deposit.exists())
            return;
        if (!deposit.exists()) {
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "dry").withStyle(ChatFormatting.RED)));
            return;
        }
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + (deposit.sour() ? "deposit_sour" : "deposit_sweet"),
            deposit.capacityBuckets(), String.format(java.util.Locale.ROOT, "%.2f", deposit.richness()))
            .withStyle(deposit.sour() ? ChatFormatting.GOLD : ChatFormatting.GREEN)));
        if (deposit.heavy())
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "heavy").withStyle(ChatFormatting.DARK_PURPLE)));
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "remaining", deposit.remainingMb())
            .withStyle(ChatFormatting.GRAY)));
        if (deposit.depleted())
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "trickle").withStyle(ChatFormatting.YELLOW)));
        String rateKey = switch (status) {
            case PUMPING -> "rate";
            case SLOW -> "slow";
            case FULL -> "full";
            default -> "idle";
        };
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + rateKey,
            String.format(java.util.Locale.ROOT, "%.1f", rate)).withStyle(status == Status.PUMPING ? ChatFormatting.AQUA : ChatFormatting.RED)));
        if (mud && status == Status.PUMPING)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "mud_boost").withStyle(ChatFormatting.GOLD)));
    }

    // ---- Saving -----------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Output", output.writeToNBT(registries, new CompoundTag()));
        tag.put("Mud", mud.writeToNBT(registries, new CompoundTag()));
        tag.putDouble("MudDebt", mudDebt);
        tag.put("Frack", frack.writeToNBT(registries, new CompoundTag()));
        tag.put("Proppant", proppant.writeToNBT(registries, new CompoundTag()));
        tag.putDouble("FrackDebt", frackDebt);
        tag.putInt("RepCapacity", repCapacity);
        tag.putLong("RepRemaining", repRemaining);
        tag.putBoolean("RepSour", repSour);
        tag.putFloat("RepRichness", repRichness);
        tag.putBoolean("RepHeavy", repHeavy);
        tag.putFloat("RepRate", repRate);
        tag.putBoolean("RepMud", repMud);
        tag.putInt("RepDrilled", repDrilled);
        tag.putBoolean("RepDeep", repDeep);
        tag.putBoolean("RepGushing", repGushing);
        tag.putInt("Spills", spills);
        tag.putInt("Status", status.ordinal());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        output.readFromNBT(registries, tag.getCompound("Output"));
        mud.readFromNBT(registries, tag.getCompound("Mud"));
        mudDebt = tag.getDouble("MudDebt");
        frack.readFromNBT(registries, tag.getCompound("Frack"));
        proppant.readFromNBT(registries, tag.getCompound("Proppant"));
        frackDebt = tag.getDouble("FrackDebt");
        repCapacity = tag.getInt("RepCapacity");
        repRemaining = tag.getLong("RepRemaining");
        repSour = tag.getBoolean("RepSour");
        repRichness = tag.contains("RepRichness") ? tag.getFloat("RepRichness") : 1f;
        repHeavy = tag.getBoolean("RepHeavy");
        repRate = tag.getFloat("RepRate");
        repMud = tag.getBoolean("RepMud");
        repDrilled = tag.getInt("RepDrilled");
        repDeep = tag.getBoolean("RepDeep");
        repGushing = tag.getBoolean("RepGushing");
        spills = tag.getInt("Spills");
        status = Status.values()[Math.min(tag.getInt("Status"), Status.values().length - 1)];
    }

    /** Tank 0: the oil output, drain only. Tank 1: Drilling Mud, fill only. */
    private final class WellHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 4;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? output.getFluid() : tank == 1 ? mud.getFluid() : tank == 2 ? frack.getFluid() : proppant.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? OUTPUT_CAPACITY : tank == 1 ? MUD_CAPACITY
                : com.more_recipes.even_more_recipes.fluids2.fracking.Fracking.TANK_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 1 ? mud.isFluidValid(stack) : tank == 2 ? frack.isFluidValid(stack)
                : tank == 3 && proppant.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (frack.isFluidValid(resource))
                return frack.fill(resource, action);
            if (proppant.isFluidValid(resource))
                return proppant.fill(resource, action);
            return mud.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return output.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return output.drain(maxDrain, action);
        }
    }
}
