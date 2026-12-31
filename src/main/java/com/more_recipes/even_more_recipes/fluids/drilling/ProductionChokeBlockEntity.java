package com.more_recipes.even_more_recipes.fluids.drilling;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.fluids.crude.OilDeposit;
import com.more_recipes.even_more_recipes.fluids.crude.PumpjackBlockEntity;
import com.more_recipes.even_more_recipes.fluids.crude.WellClaims;
import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity;
import com.more_recipes.even_more_recipes.fluids.recovery.GasLiftValveBlockEntity;
import com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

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
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Lets the perforated deep reservoir below push oil into the Wellhead: {@value #FULL_RATE} mB/s wide open, times the
 * reservoir's richness and the opening, for as long as {@link DeepReservoir#flows()}.
 */
public class ProductionChokeBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final String KEY = "createevenmorerecipes.fluids.production_choke.";
    public static final int INTERVAL = 10;
    public static final double FULL_RATE = 200;
    public static final int STEP = 25;

    public enum Status { IDLE, FLOWING, SHUT, NOT_PERFORATED, LOW_PRESSURE, OTHER_WELL, FULL }

    private int opening = 100;
    private double pending;
    private double carry;
    private Status status = Status.IDLE;
    private int pressure;
    private int needed;

    public ProductionChokeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Status status() {
        return status;
    }

    public int opening() {
        return opening;
    }

    /** One step further open or closed, wrapping round; returns the new opening in percent. */
    public int cycle(int direction) {
        opening = Math.floorMod(opening + direction * STEP, 100 + STEP);
        setChanged();
        sendData();
        return opening;
    }

    /** Comparator: the pressure above what is needed to flow (15 at twice as much), 0 once it cannot flow. */
    public int signal() {
        if (needed <= 0 || pressure < needed)
            return 0;
        return (int) Math.min(15, 1 + 14.0 * (pressure - needed) / needed);
    }

    /** The oil output of the Wellhead below. */
    public IFluidHandler fluidHandler() {
        return level != null && level.getBlockEntity(worldPosition.below()) instanceof WellheadBlockEntity well
            ? well.fluidHandler() : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || (server.getGameTime() + worldPosition.asLong()) % INTERVAL != 0)
            return;
        Status before = status;
        int signalBefore = signal();
        int pressureBefore = pressure;
        status = flow(server);
        if (signalBefore != signal())
            server.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (status != before || pressureBefore != pressure) {
            setChanged();
            sendData();
        }
    }

    private Status flow(ServerLevel server) {
        if (!(server.getBlockEntity(worldPosition.below()) instanceof WellheadBlockEntity well) || !well.canPump())
            return Status.IDLE;
        ChunkPos chunkPos = well.depositChunk();
        LevelChunk chunk = server.getChunk(chunkPos.x, chunkPos.z);
        DeepReservoir deep = DeepReservoirs.get(server, chunk);
        pressure = deep.currentBar();
        GasLiftValveBlockEntity lift = GasLiftValveBlockEntity.beside(server, well.getBlockPos());
        needed = (int) Math.ceil(deep.depth() * (lift != null ? GasLiftValveBlockEntity.FLOW_SHARE : DeepReservoir.FLOW_SHARE));
        if (!deep.accessible())
            return Status.NOT_PERFORATED;
        OilDeposit deposit = deep.asDeposit();
        well.reportWell(deep.drilled(), true);
        Status result = deep.remainingMb() <= 0 || pressure < needed ? Status.LOW_PRESSURE
            : opening == 0 || server.hasNeighborSignal(worldPosition) ? Status.SHUT : Status.FLOWING;
        if (result == Status.FLOWING && !WellClaims.claim(server, well.getBlockPos(), chunkPos))
            result = Status.OTHER_WELL;
        var output = well.output();
        FluidStack oil = new FluidStack((deep.sour() ? RecoveryWorks.SOUR_LIVE_CRUDE : RecoveryWorks.LIVE_CRUDE).source().get(), 1);
        if (result == Status.FLOWING
            && (output.getSpace() <= 0 || !output.isEmpty() && output.getFluid().getFluid() != oil.getFluid()))
            result = Status.FULL;
        if (result != Status.FLOWING) {
            well.report(deposit, 0, false, result == Status.OTHER_WELL ? WellheadBlockEntity.Status.OTHER_WELL
                : result == Status.FULL ? WellheadBlockEntity.Status.FULL : WellheadBlockEntity.Status.IDLE);
            return result;
        }
        double perSecond = FULL_RATE * deep.richness() * opening / 100.0 * well.rateMultiplier()
            * (lift != null ? GasLiftValveBlockEntity.BOOST : 1.0);
        pending += perSecond * INTERVAL / 20.0;
        int whole = (int) pending;
        pending -= whole;
        double got = whole <= 0 ? 0 : DeepReservoirs.drain(server, chunk, whole);
        if (lift != null && got > 0)
            lift.use(got);
        carry += got * PumpjackBlockEntity.DRILLED_YIELD;
        int moved = (int) carry;
        if (moved > 0) {
            int fitted = well.pump(oil.copyWithAmount(moved));
            carry = fitted < moved ? 0 : carry - fitted;
        }
        well.report(DeepReservoirs.get(server, chunk).asDeposit(), (float) perSecond, false, WellheadBlockEntity.Status.PUMPING);
        return Status.FLOWING;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        line(tooltip, Component.translatable(KEY + "status." + status.name().toLowerCase(Locale.ROOT)),
            status == Status.FLOWING ? ChatFormatting.GREEN : ChatFormatting.RED);
        line(tooltip, Component.translatable(KEY + "opening", opening), ChatFormatting.GRAY);
        if (needed > 0)
            line(tooltip, Component.translatable(KEY + "pressure", pressure, needed), ChatFormatting.AQUA);
        return true;
    }

    private static void line(List<Component> tooltip, net.minecraft.network.chat.MutableComponent text, ChatFormatting colour) {
        tooltip.add(Component.literal("    ").append(text.withStyle(colour)));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Opening", opening);
        tag.putDouble("Pending", pending);
        tag.putDouble("Carry", carry);
        tag.putInt("Status", status.ordinal());
        tag.putInt("Pressure", pressure);
        tag.putInt("Needed", needed);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        opening = tag.contains("Opening") ? tag.getInt("Opening") : 100;
        pending = tag.getDouble("Pending");
        carry = tag.getDouble("Carry");
        status = Status.values()[Math.min(tag.getInt("Status"), Status.values().length - 1)];
        pressure = tag.getInt("Pressure");
        needed = tag.getInt("Needed");
    }
}
