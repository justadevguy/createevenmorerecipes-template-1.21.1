package com.more_recipes.even_more_recipes.redstone.still;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * One still of a Parallel / Routed row (the master and each lane share this class). A lane takes its heat level from
 * the master instead of from the block below; the master tells its lanes when its heat changes.
 * <p>
 * <b>Routed</b>: a still can be limited to draining from one side (wrench on that face; the same face again clears it).
 * Filling is always allowed from any side. The side is saved and shown in goggles.
 */
public class ParallelStillBlockEntity extends MercuryStillBlockEntity {

    private final boolean routed;
    private @Nullable Direction outputSide;

    public ParallelStillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean routed) {
        super(type, pos, state, MercuryStillBlockEntity.SPEED, MercuryStillBlockEntity.TANK_CAPACITY);
        this.routed = routed;
    }

    private boolean isLane() {
        return getBlockState().getBlock() instanceof StillLaneBlock;
    }

    @Override
    protected HeatLevel sampleHeat() {
        if (!isLane())
            return super.sampleHeat();
        BlockPos master = StillLaneBlock.masterPos(getBlockState(), worldPosition);
        return level.getBlockEntity(master) instanceof MercuryStillBlockEntity still && !(still instanceof ParallelStillBlockEntity p && p.isLane())
            ? still.heatLevel() : HeatLevel.NONE;
    }

    @Override
    protected void heatChanged() {
        if (isLane() || level == null)
            return;
        net.minecraft.core.Direction.Axis row = getBlockState().getValue(ParallelStillBlock.ROW);
        for (int side : new int[] {-1, 1})
            if (level.getBlockEntity(worldPosition.relative(row, side)) instanceof MercuryStillBlockEntity lane)
                lane.requestHeatScan();
    }

    // ---- Routed: output side -----------------------------------------------------------------------------------

    public @Nullable Direction outputSide() {
        return outputSide;
    }

    /** A wrench click on a Routed still: the clicked face becomes the drain side; the same face again clears it. */
    public static InteractionResult wrenchOutputSide(UseOnContext context, BlockPos pos) {
        Player player = context.getPlayer();
        BlockEntity be = context.getLevel().getBlockEntity(pos);
        if (player == null || !(be instanceof ParallelStillBlockEntity still) || !still.routed)
            return InteractionResult.PASS;
        if (!context.getLevel().isClientSide) {
            Direction face = context.getClickedFace();
            still.outputSide = still.outputSide == face ? null : face;
            still.setChanged();
            still.sendData();
            still.invalidateCapabilities();
            player.displayClientMessage(still.sideLine(), true);
        }
        return InteractionResult.SUCCESS;
    }

    private Component sideLine() {
        return Component.translatable("createevenmorerecipes.mercury_still.output_side",
            outputSide == null ? Component.translatable("createevenmorerecipes.mercury_still.output_side.any")
                : Component.translatable("createevenmorerecipes.mercury_still.output_side." + outputSide.getName()));
    }

    @Override
    public IFluidHandler fluidHandler(@Nullable Direction side) {
        return routed && side != null ? new SideFilter(super.fluidHandler(), side) : super.fluidHandler();
    }

    /** Fill as usual; drain only from the chosen side (or any, when none is set). */
    private class SideFilter implements IFluidHandler {
        private final IFluidHandler inner;
        private final Direction side;

        SideFilter(IFluidHandler inner, Direction side) {
            this.inner = inner;
            this.side = side;
        }

        private boolean mayDrain() {
            return outputSide == null || outputSide == side;
        }

        @Override public int getTanks() { return inner.getTanks(); }
        @Override public FluidStack getFluidInTank(int tank) { return inner.getFluidInTank(tank); }
        @Override public int getTankCapacity(int tank) { return inner.getTankCapacity(tank); }
        @Override public boolean isFluidValid(int tank, FluidStack stack) { return inner.isFluidValid(tank, stack); }
        @Override public int fill(FluidStack resource, FluidAction action) { return inner.fill(resource, action); }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return mayDrain() ? inner.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return mayDrain() ? inner.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (outputSide != null)
            compound.putInt("OutputSide", outputSide.get3DDataValue());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        outputSide = compound.contains("OutputSide") ? Direction.from3DDataValue(compound.getInt("OutputSide")) : null;
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean result = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (routed)
            tooltip.add(Component.literal("    ").append(sideLine()).withStyle(ChatFormatting.GRAY));
        return result;
    }
}
