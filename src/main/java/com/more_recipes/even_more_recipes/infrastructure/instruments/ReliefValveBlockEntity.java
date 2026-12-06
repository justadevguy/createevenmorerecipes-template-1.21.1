package com.more_recipes.even_more_recipes.infrastructure.instruments;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity.StraightPipeFluidTransportBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.mojang.blaze3d.vertex.PoseStack;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.minecraft.world.ticks.TickPriority;

/**
 * Opens the valve while the fluid handler on the input side is filled to the threshold (scroll value 1 to 10, shown as
 * 10 to 100 percent; default 80). Rechecked every {@link #CHECK_INTERVAL} ticks. The pipe behaviour is Create's straight
 * pipe with the valve's rule: while closed nothing is pulled out of the segment.
 */
public class ReliefValveBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_INTERVAL = 10;
    public static final int STEP = 10;
    public static final int DEFAULT_STEPS = 8;
    static final String KEY = "createevenmorerecipes.relief_valve.";

    private ScrollValueBehaviour threshold;
    /** Input fill in percent, -1 with no handler on the input side (synced). */
    private int fillPercent = -1;

    public ReliefValveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new ReliefPipeBehaviour(this));
        behaviours.add(threshold = new ScrollValueBehaviour(Component.translatable(KEY + "threshold"), this, new BonnetSlot())
            .between(1, 10)
            .withFormatter(steps -> steps * STEP + "%"));
        threshold.setValue(DEFAULT_STEPS);
    }

    class ReliefPipeBehaviour extends StraightPipeFluidTransportBehaviour {
        ReliefPipeBehaviour(SmartBlockEntity be) {
            super(be);
        }

        @Override
        public boolean canHaveFlowToward(BlockState state, Direction direction) {
            return state.getBlock() instanceof ReliefValveBlock && state.getValue(ReliefValveBlock.FACING).getAxis() == direction.getAxis();
        }

        @Override
        public boolean canPullFluidFrom(FluidStack fluid, BlockState state, Direction direction) {
            return state.hasProperty(ReliefValveBlock.OPEN) && state.getValue(ReliefValveBlock.OPEN)
                && super.canPullFluidFrom(fluid, state, direction);
        }
    }

    /** Threshold in percent. */
    public int thresholdPercent() {
        return threshold.getValue() * STEP;
    }

    public int fillPercent() {
        return fillPercent;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % CHECK_INTERVAL != 0)
            return;
        BlockState state = getBlockState();
        Direction input = ReliefValveBlock.input(state);
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(input), input.getOpposite());
        long amount = 0, capacity = 0;
        if (handler != null)
            for (int i = 0; i < handler.getTanks(); i++) {
                amount += handler.getFluidInTank(i).getAmount();
                capacity += handler.getTankCapacity(i);
            }
        int percent = handler == null || capacity <= 0 ? -1 : (int) (amount * 100 / capacity);
        boolean open = handler != null && capacity > 0 && amount > 0 && amount * 100 >= (long) thresholdPercent() * capacity;
        if (percent != fillPercent) {
            fillPercent = percent;
            setChanged();
            sendData();
        }
        if (state.getValue(ReliefValveBlock.OPEN) != open) {
            level.setBlock(worldPosition, state.setValue(ReliefValveBlock.OPEN, open), Block.UPDATE_ALL);
            level.scheduleTick(worldPosition, state.getBlock(), 1, TickPriority.HIGH);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Fill", fillPercent);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        fillPercent = tag.contains("Fill") ? tag.getInt("Fill") : -1;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.relief_valve")));
        if (fillPercent < 0)
            tooltip.add(indent(Component.translatable(KEY + "no_input").withStyle(ChatFormatting.RED)));
        else
            tooltip.add(indent(Component.translatable(KEY + "input_fill").withStyle(ChatFormatting.GRAY)).append(" ")
                .append(Component.literal(fillPercent + "%").withStyle(ChatFormatting.AQUA)));
        tooltip.add(indent(Component.translatable(KEY + "threshold").withStyle(ChatFormatting.GRAY)).append(" ")
            .append(Component.literal(thresholdPercent() + "%").withStyle(ChatFormatting.GOLD)));
        boolean open = getBlockState().getValue(ReliefValveBlock.OPEN);
        tooltip.add(indent(Component.translatable(KEY + (open ? "open" : "closed"))
            .withStyle(open ? ChatFormatting.GREEN : ChatFormatting.RED)));
        return true;
    }

    private static MutableComponent indent(Component text) {
        return Component.literal("    ").append(text);
    }

    /** The value box sits on top of the spring housing (model top: up for horizontal valves, south for an up valve and north for a down valve, which is where the blockstate rotation puts it). */
    private static Direction bonnet(BlockState state) {
        Direction facing = state.getValue(ReliefValveBlock.FACING);
        return facing == Direction.UP ? Direction.SOUTH : facing == Direction.DOWN ? Direction.NORTH : Direction.UP;
    }

    private static class BonnetSlot extends ValueBoxTransform {

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            Vec3 location = VecHelper.voxelSpace(8, 8, 16);
            Direction side = bonnet(state);
            location = VecHelper.rotateCentered(location, AngleHelper.horizontalAngle(side), Direction.Axis.Y);
            return VecHelper.rotateCentered(location, AngleHelper.verticalAngle(side), Direction.Axis.X);
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            Direction side = bonnet(state);
            float yRot = AngleHelper.horizontalAngle(side) + 180;
            float xRot = side == Direction.UP ? 90 : side == Direction.DOWN ? 270 : 0;
            TransformStack.of(ms).rotateYDegrees(yRot).rotateXDegrees(xRot);
        }
    }
}
