package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity.Status;
import com.more_recipes.even_more_recipes.fluids.drilling.DeepReservoir;
import com.more_recipes.even_more_recipes.fluids.drilling.DeepReservoirs;
import com.more_recipes.even_more_recipes.fluids.recovery.GasLiftValveBlockEntity;
import com.more_recipes.even_more_recipes.fluids.recovery.InjectionWellBlockEntity;
import com.more_recipes.even_more_recipes.fluids.recovery.OilRecovery;
import com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Pumpjack: every {@value #INTERVAL} ticks it pumps the deposit of its chunk into the Wellhead below. Rate at 64 RPM:
 * 125 mB/s (Cast Iron) or 250 mB/s (Steel), times the deposit's richness, linear in |RPM| and nothing under
 * {@value #MIN_RPM} RPM; 1.5x with Drilling Mud (see {@link WellheadBlockEntity#useMud}); a drained deposit gives
 * {@link OilDeposits#TRICKLE} of that. One active Wellhead per chunk ({@link WellClaims}).
 */
public class PumpjackBlockEntity extends KineticBlockEntity {

    public static final int INTERVAL = 10;
    public static final float MIN_RPM = 16f;
    public static final float REFERENCE_RPM = 64f;
    public static final double CAST_IRON_RATE = 125;
    public static final double STEEL_RATE = 250;
    /** Oil Works: Heavy Crude comes out at this share of the normal rate. */
    public static final double HEAVY_FACTOR = 0.7;
    public static final double CAST_IRON_STRESS = 8;
    public static final double STEEL_STRESS = 16;

    /** A drilled well (down to the shallow oil or further) pumps this much faster ... */
    public static final double DRILLED_RATE = 1.25;
    /** ... and gets this much oil per mB it takes out of the ground. */
    public static final double DRILLED_YIELD = 1.2;
    /** Cap on Drilling Mud x Fracking drain x drilled x gas lift together. */
    public static final double COMBINED_CAP = 3.5;

    private final boolean steel;
    /** Oil wanted at the full rate but not yet asked of the deposit (under 1 mB). */
    private double pending;
    /** Oil taken from the deposit but not yet moved into the tank (under 1 mB). */
    private double carry;

    public PumpjackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean steel) {
        super(type, pos, state);
        this.steel = steel;
    }

    public boolean steel() {
        return steel;
    }

    public double baseRate() {
        return steel ? STEEL_RATE : CAST_IRON_RATE;
    }

    /** The Wellhead below, if any. */
    public WellheadBlockEntity wellhead() {
        return level != null && level.getBlockEntity(worldPosition.below()) instanceof WellheadBlockEntity well ? well : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || (server.getGameTime() + worldPosition.asLong()) % INTERVAL != 0)
            return;
        WellheadBlockEntity well = wellhead();
        if (well == null)
            return;
        if (!well.canPump()) {
            well.report(OilDeposit.NONE, 0, false, Status.UNFORMED);
            return;
        }
        // The Wellhead says which chunk it drains (its own; an Offshore Wellhead's is under its riser).
        ChunkPos depositChunk = well.depositChunk();
        LevelChunk chunk = server.getChunk(depositChunk.x, depositChunk.z);
        // A well drilled to a deep reservoir pumps that first, then the shallow deposit.
        DeepReservoir reservoir = DeepReservoirs.get(server, chunk);
        boolean drilled = reservoir.drilled() >= DeepReservoirs.shallowDepth(server.getSeed(), depositChunk);
        OilDeposit shallow = OilDeposits.get(server, chunk);
        boolean useDeep = reservoir.accessible() && (reservoir.remainingMb() > 0 || !shallow.exists());
        OilDeposit deposit = useDeep ? reservoir.asDeposit() : shallow;
        well.reportWell(reservoir.drilled(), useDeep);
        float rpm = Math.abs(getSpeed());
        if (!deposit.exists()) {
            well.report(deposit, 0, false, rpm >= MIN_RPM ? Status.DRY : Status.IDLE);
            return;
        }
        if (rpm < MIN_RPM) {
            well.report(deposit, 0, false, rpm == 0 ? Status.IDLE : Status.SLOW);
            return;
        }
        if (!WellClaims.claim(server, well.getBlockPos(), depositChunk)) {
            well.report(deposit, 0, false, Status.OTHER_WELL);
            return;
        }
        // Oil Works: a heavy deposit gives Heavy Crude at 0.7x. A drilled well brings up the live stream to be separated.
        FluidStack oil = new FluidStack((deposit.heavy() && !deposit.sour() ? ExpansionFluids.HEAVY_CRUDE
            : deposit.sour() ? (drilled ? RecoveryWorks.SOUR_LIVE_CRUDE : ExpansionFluids.SOUR_CRUDE)
            : drilled ? RecoveryWorks.LIVE_CRUDE : ExpansionFluids.CRUDE_OIL).source().get(), 1);
        var output = well.output();
        boolean compatible = output.isEmpty() || output.getFluid().getFluid() == oil.getFluid();
        if (!compatible || output.getSpace() <= 0) {
            well.report(deposit, 0, false, Status.FULL);
            return;
        }
        boolean mud = well.hasMud();
        // Fluid Expansion II X5: Fracking Fluid in the Wellhead drains 2x and yields 1.5x (2x with Proppant Slurry).
        double frackYield = com.more_recipes.even_more_recipes.fluids2.fracking.Fracking.boost(server, well, chunk, INTERVAL);
        GasLiftValveBlockEntity lift = GasLiftValveBlockEntity.beside(server, well.getBlockPos());
        double boost = Math.min(COMBINED_CAP, (lift != null ? GasLiftValveBlockEntity.BOOST : 1.0) * (mud ? WellheadBlockEntity.MUD_BOOST : 1.0) * (drilled ? DRILLED_RATE : 1.0)
            * (frackYield > 0 ? com.more_recipes.even_more_recipes.fluids2.fracking.Fracking.DRAIN_FACTOR : 1.0));
        double perSecond = baseRate() * deposit.richness() * (rpm / REFERENCE_RPM) * boost
            * (deposit.heavy() ? (OilRecovery.get(chunk).steamed(server.getGameTime()) ? InjectionWellBlockEntity.STEAM_HEAVY
                : HEAVY_FACTOR) : 1.0) * well.rateMultiplier();
        pending += perSecond * INTERVAL / 20.0;
        int whole = (int) pending;
        pending -= whole;
        double got = whole <= 0 ? 0 : useDeep ? DeepReservoirs.drain(server, chunk, whole) : OilDeposits.drain(server, chunk, whole);
        carry += got * (frackYield > 0 ? frackYield : 1.0) * (drilled ? DRILLED_YIELD : 1.0);
        int moved = (int) carry;
        if (moved > 0) {
            int fitted = well.pump(oil.copyWithAmount(moved));
            carry -= fitted;
            if (fitted < moved)
                carry = 0; // the tank filled up: drop what did not fit
        }
        if (mud && got > 0)
            well.useMud(got);
        if (lift != null && got > 0)
            lift.use(got);
        well.report(useDeep ? DeepReservoirs.get(server, chunk).asDeposit() : OilDeposits.get(server, chunk), (float) (perSecond * OilDeposits.factor(deposit)), mud, Status.PUMPING);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        WellheadBlockEntity well = wellhead();
        if (well != null)
            WellheadBlockEntity.wellLines(tooltip, well.reportedDeposit(), well.rate(), well.mudBoost(), well.status());
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(WellheadBlockEntity.KEY + "no_wellhead")
                .withStyle(ChatFormatting.RED)));
        if (well != null)
            well.drilledLines(tooltip);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putDouble("Carry", carry);
        compound.putDouble("Pending", pending);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        carry = compound.getDouble("Carry");
        pending = compound.getDouble("Pending");
        super.read(compound, registries, clientPacket);
    }
}
