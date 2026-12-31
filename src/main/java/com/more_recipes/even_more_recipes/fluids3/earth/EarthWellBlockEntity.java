package com.more_recipes.even_more_recipes.fluids3.earth;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthDeposit.GeoKind;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthWellBlock.Kind;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Aquifer Well and the Geothermal Well. Every {@value #INTERVAL} ticks the well draws {@value #AQUIFER_RATE} mB/s (aquifer)
 * or {@value #GEO_RATE} mB/s (geothermal) times the deposit's richness into an 8000 mB drain-only tank. The aquifer gives the
 * kind of water the chunk holds, limited by what has recharged ({@link EarthDeposits#RECHARGE_PER_SECOND} mB/s); the geothermal
 * field never runs dry but the well must sit at or below Y {@value #MAX_GEO_Y}. One active well of each kind per chunk.
 */
public class EarthWellBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, CompressedMachine {

    public static final String KEY = "createevenmorerecipes.fluids3.well.";
    public static final int CAPACITY = 8000;
    public static final int INTERVAL = 10;
    public static final double AQUIFER_RATE = 200;
    public static final double GEO_RATE = 120;
    public static final int MAX_GEO_Y = 0;
    public static final int LAPSE = 200;

    public enum Status { IDLE, PUMPING, FULL, OTHER_WELL, NO_DEPOSIT, TOO_SHALLOW }

    private record ClaimKey(ResourceKey<Level> dimension, long chunk, Kind kind) {}

    private record Claim(BlockPos pos, long lastActive) {}

    private static final Map<ClaimKey, Claim> CLAIMS = new HashMap<>();

    /** 1, or {@link Tiered#FACTOR} for the Compressed well: tank and pumping rate. */
    private final int scale = Tiered.scale(getBlockState());
    /** Tank multiplier: 1, 8 or 32 (Supercompressed). */
    private final int tanks = Tiered.tanks(getBlockState());
    private final FluidTank tank = new FluidTank(CAPACITY * tanks) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final IFluidHandler handler = new EarthTank(tank);
    private double pending;

    private Status status = Status.IDLE;
    private float repRate;
    private long repWater;
    private long repCapacity;
    private int repType = -1;
    private long lastSync;

    public EarthWellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public boolean isCompressed() {
        return scale > 1;
    }

    @Override
    public CompressionTier compressionTier() {
        return Tiered.tier(getBlockState());
    }

    public Kind kind() {
        return ((EarthWellBlock) getBlockState().getBlock()).kind();
    }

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

    public long reportedWater() {
        return repWater;
    }

    private static boolean claim(ServerLevel level, BlockPos pos, Kind kind) {
        ClaimKey key = new ClaimKey(level.dimension(), ChunkPos.asLong(pos), kind);
        long now = level.getGameTime();
        Claim current = CLAIMS.get(key);
        if (current != null && !current.pos().equals(pos) && now - current.lastActive() <= LAPSE && now >= current.lastActive()) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(current.pos().getX() >> 4, current.pos().getZ() >> 4);
            if (chunk != null && chunk.getBlockEntity(current.pos()) instanceof EarthWellBlockEntity be && !be.isRemoved())
                return false;
        }
        CLAIMS.put(key, new Claim(pos.immutable(), now));
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || (server.getGameTime() + worldPosition.asLong()) % INTERVAL != 0)
            return;
        LevelChunk chunk = server.getChunkAt(worldPosition);
        EarthDeposit deposit = EarthDeposits.get(server, chunk);
        Kind kind = kind();
        boolean aquifer = kind == Kind.AQUIFER;
        if (aquifer ? !deposit.hasAquifer() : !deposit.hasGeo()) {
            report(deposit, 0, Status.NO_DEPOSIT);
            return;
        }
        if (!aquifer && worldPosition.getY() > MAX_GEO_Y) {
            report(deposit, 0, Status.TOO_SHALLOW);
            return;
        }
        if (!claim(server, worldPosition, kind)) {
            report(deposit, 0, Status.OTHER_WELL);
            return;
        }
        String fluidId = aquifer ? deposit.aquiferType().fluidId : deposit.geoKind().fluidId;
        ExpansionFluid fluid = ExpansionFluids.byId(fluidId);
        if (fluid == null)
            return;
        FluidStack stack = new FluidStack(fluid.source().get(), 1);
        if ((!tank.isEmpty() && tank.getFluid().getFluid() != stack.getFluid()) || tank.getSpace() <= 0) {
            report(deposit, 0, Status.FULL);
            return;
        }
        double perSecond = (aquifer ? AQUIFER_RATE * deposit.richness() : GEO_RATE * deposit.geoRichness()) * scale;
        pending += perSecond * INTERVAL / 20.0;
        int want = (int) Math.min(pending, tank.getSpace());
        pending = Math.min(pending - want, 1.0);
        if (want > 0) {
            int got = aquifer ? EarthDeposits.drain(server, chunk, want) : want;
            if (got > 0)
                tank.fill(stack.copyWithAmount(got), IFluidHandler.FluidAction.EXECUTE);
        }
        report(EarthDeposits.get(server, chunk), (float) perSecond, Status.PUMPING);
    }

    private void report(EarthDeposit deposit, float rate, Status newStatus) {
        boolean changed = newStatus != status;
        status = newStatus;
        repRate = rate;
        repType = kind() == Kind.AQUIFER ? deposit.aquifer() : deposit.geo();
        repCapacity = deposit.capacityMb();
        repWater = level instanceof ServerLevel s ? EarthDeposits.waterNow(deposit, s.getGameTime()) : 0;
        if (level == null)
            return;
        long now = level.getGameTime();
        if (changed || now - lastSync >= 20 || now < lastSync) {
            lastSync = now;
            setChanged();
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        compressionTier().addGoggleLine(tooltip);
        switch (status) {
            case NO_DEPOSIT -> tooltip.add(line(kind() == Kind.AQUIFER ? "no_aquifer" : "no_field", ChatFormatting.RED));
            case TOO_SHALLOW -> tooltip.add(Component.literal("    ").append(
                Component.translatable(KEY + "too_shallow", MAX_GEO_Y).withStyle(ChatFormatting.RED)));
            case OTHER_WELL -> tooltip.add(line("other_well", ChatFormatting.RED));
            case IDLE -> {}
            default -> {
                if (kind() == Kind.AQUIFER) {
                    tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "aquifer",
                        Component.translatable(KEY + "type." + EarthDeposit.AquiferType.byOrdinal(repType).name().toLowerCase(Locale.ROOT)),
                        repWater / 1000, repCapacity / 1000).withStyle(ChatFormatting.AQUA)));
                } else {
                    tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "field." + GeoKind.byOrdinal(repType).name().toLowerCase(Locale.ROOT))
                        .withStyle(ChatFormatting.GOLD)));
                }
                tooltip.add(Component.literal("    ").append(Component.translatable(KEY + (status == Status.FULL ? "full" : "rate"),
                    String.format(Locale.ROOT, "%.1f", repRate)).withStyle(status == Status.FULL ? ChatFormatting.RED : ChatFormatting.GREEN)));
            }
        }
        return true;
    }

    private static Component line(String key, ChatFormatting colour) {
        return Component.literal("    ").append(Component.translatable(KEY + key).withStyle(colour));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putDouble("Pending", pending);
        tag.putInt("Status", status.ordinal());
        tag.putFloat("RepRate", repRate);
        tag.putLong("RepWater", repWater);
        tag.putLong("RepCapacity", repCapacity);
        tag.putInt("RepType", repType);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        pending = tag.getDouble("Pending");
        status = Status.values()[Math.min(tag.getInt("Status"), Status.values().length - 1)];
        repRate = tag.getFloat("RepRate");
        repWater = tag.getLong("RepWater");
        repCapacity = tag.getLong("RepCapacity");
        repType = tag.contains("RepType") ? tag.getInt("RepType") : -1;
    }
}
