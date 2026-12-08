package com.more_recipes.even_more_recipes.fluids.intake;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.DrainOnlyHandler;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Seawater Intake: pumps Seawater out of an ocean. It only works while it touches a water block and its position is
 * in an ocean, deep ocean or beach biome ({@code #minecraft:is_ocean}, {@code #minecraft:is_beach}). The rate is
 * {@value #RATE_PER_SECOND} mB/s at 64 RPM, linear with the speed (either direction), into an 8000 mB drain-only tank.
 * Goggles say why it is idle.
 */
public class SeawaterIntakeBlockEntity extends KineticBlockEntity {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final int CAPACITY = 8000;
    /** mB per second at 64 RPM. */
    public static final int RATE_PER_SECOND = 250;
    /** Ticks between two looks at the surroundings. */
    public static final int SCAN_INTERVAL = 20;

    /** Test hook: pretend the biome is an ocean (never set outside game tests). */
    static boolean bypassBiome = false;

    /** Why the Intake is (not) pumping, for goggles. */
    public enum Status { PUMPING, NO_ROTATION, WRONG_BIOME, NO_WATER, FULL }

    public final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private float pending;
    private int scan;
    private Status status = Status.NO_ROTATION;
    private boolean siteBiome = false;
    private boolean siteWater = false;

    public SeawaterIntakeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction shaftSide() {
        return getBlockState().getValue(DirectionalKineticBlock.FACING).getOpposite();
    }

    /** Drain only, from every face except the shaft's. */
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return side != null && side == shaftSide() ? null : new DrainOnlyHandler(tank);
    }

    public Status status() {
        return status;
    }

    /** True if the position is in an ocean or beach biome. */
    public static boolean inOceanBiome(Level level, BlockPos pos) {
        if (bypassBiome)
            return true;
        var biome = level.getBiome(pos);
        return biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH);
    }

    /** True if one of the six neighbours holds water. */
    public static boolean touchesWater(Level level, BlockPos pos) {
        for (Direction dir : Direction.values())
            if (level.getFluidState(pos.relative(dir)).is(FluidTags.WATER))
                return true;
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (scan-- <= 0) {
            scan = SCAN_INTERVAL;
            siteBiome = inOceanBiome(level, worldPosition);
            siteWater = touchesWater(level, worldPosition);
        }
        Status now;
        float speed = Math.abs(getSpeed());
        if (speed == 0)
            now = Status.NO_ROTATION;
        else if (!siteBiome)
            now = Status.WRONG_BIOME;
        else if (!siteWater)
            now = Status.NO_WATER;
        else if (tank.getFluidAmount() >= CAPACITY)
            now = Status.FULL;
        else
            now = Status.PUMPING;
        if (now == Status.PUMPING) {
            pending += RATE_PER_SECOND / 20f * speed / 64f;
            int whole = (int) pending;
            if (whole > 0) {
                pending -= whole;
                tank.fill(new FluidStack(ExpansionFluids.SEAWATER.source().get(), whole), IFluidHandler.FluidAction.EXECUTE);
            }
        }
        if (now != status) {
            status = now;
            notifyUpdate();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Status", status.ordinal());
        compound.putFloat("Pending", pending);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        Status[] all = Status.values();
        status = all[Math.max(0, Math.min(all.length - 1, compound.getInt("Status")))];
        pending = compound.getFloat("Pending");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        ChatFormatting colour = status == Status.PUMPING ? ChatFormatting.GREEN : ChatFormatting.RED;
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.seawater_intake.status",
            Component.translatable("createevenmorerecipes.seawater_intake.status." + status.name().toLowerCase())
                .withStyle(colour))).withStyle(ChatFormatting.GRAY));
        if (status == Status.PUMPING)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.seawater_intake.rate",
                Math.round(RATE_PER_SECOND * Math.abs(getSpeed()) / 64f))).withStyle(ChatFormatting.AQUA));
        containedFluidTooltip(tooltip, isPlayerSneaking, new DrainOnlyHandler(tank));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
