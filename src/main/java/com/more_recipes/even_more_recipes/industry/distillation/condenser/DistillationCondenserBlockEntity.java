package com.more_recipes.even_more_recipes.industry.distillation.condenser;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;
import com.more_recipes.even_more_recipes.industry.fuels.IndustryFuels;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * A level of a Distillation tower with a Coolant coil. Its output tank ({@value #OUTPUT_CAPACITY} mB) works like any
 * level's, and it fits a plain and a Compressed tower. Its Coolant tank ({@value #COOLANT_CAPACITY} mB, Coolant only,
 * filled from outside) gives the whole tower {@value #SPEED_BONUS} extra speed while it holds at least
 * {@value #COOLANT_PER_RUN} mB, and a run takes that much from it. The column caps the sum of all levels' bonuses at
 * {@link DistillationColumnBlockEntity#MAX_LEVEL_BONUS}, so two Condensers are the most that count.
 * <p>
 * Fluid capability: tank 0 is the output (drain only), tank 1 the Coolant (fill only).
 */
public class DistillationCondenserBlockEntity extends DistillationSegmentBlockEntity {

    /** mB of the output tank (a normal level's fraction goes in and pipes drain it). */
    public static final int OUTPUT_CAPACITY = 8000;
    /** mB of the Coolant tank. */
    public static final int COOLANT_CAPACITY = 1000;
    /** The tower's extra speed while this Condenser has Coolant (0.25 = +25%). */
    public static final float SPEED_BONUS = 0.25f;
    /** mB of Coolant one run of the tower takes (a cycle of N runs takes N times this). */
    public static final int COOLANT_PER_RUN = 5;

    private final FluidTank coolant;
    private final IFluidHandler condenserHandler = new CoolantAndOutput();
    private boolean coolantDirty;

    public DistillationCondenserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, OUTPUT_CAPACITY);
        coolant = new FluidTank(COOLANT_CAPACITY, stack -> IndustryFuels.isCoolant(stack.getFluid())) {
            @Override
            protected void onContentsChanged() {
                coolantDirty = true;
                setChanged();
            }
        };
    }

    /** Fits a plain and a Compressed tower. */
    @Override
    public boolean fitsTower(boolean compressedBase) {
        return true;
    }

    public FluidTank coolantTank() {
        return coolant;
    }

    /** The capability this block exposes (the segment's drain-only handler is not used). */
    public IFluidHandler condenserFluidHandler() {
        return condenserHandler;
    }

    /** Whether the Coolant tank holds enough for a run. */
    public boolean isCooling() {
        return coolant.getFluidAmount() >= COOLANT_PER_RUN;
    }

    @Override
    public float speedBonus() {
        return isCooling() ? SPEED_BONUS : 0;
    }

    @Override
    public void onRunCompleted(DistillationColumnBlockEntity column, int runs) {
        if (!isCooling())
            return;
        coolant.drain(COOLANT_PER_RUN * runs, IFluidHandler.FluidAction.EXECUTE);
        if (!isCooling())
            column.requestScan();
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide && coolantDirty && level.getGameTime() % 5 == 0) {
            coolantDirty = false;
            sendData();
        }
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Coolant", coolant.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        coolant.readFromNBT(registries, compound.getCompound("Coolant"));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        Component amount = coolant.isEmpty()
            ? Component.translatable("createevenmorerecipes.distillation.empty", COOLANT_CAPACITY).withStyle(ChatFormatting.DARK_GRAY)
            : Component.empty().append(coolant.getFluid().getHoverName())
                .append(" " + coolant.getFluidAmount() + " / " + COOLANT_CAPACITY + " mB").withStyle(ChatFormatting.AQUA);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.distillation.condenser.coolant", amount)
            .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(isCooling()
            ? Component.translatable("createevenmorerecipes.distillation.condenser.cooling", Math.round(SPEED_BONUS * 100))
                .withStyle(ChatFormatting.GREEN)
            : Component.translatable("createevenmorerecipes.distillation.condenser.warm").withStyle(ChatFormatting.RED)));
        return true;
    }

    /** Tank 0 is the output (pipes drain it), tank 1 the Coolant tank (pipes fill it, Coolant only). */
    private class CoolantAndOutput implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return t == 0 ? outputTank().getFluid() : coolant.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return t == 0 ? outputTank().getCapacity() : coolant.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return t == 1 && coolant.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return coolant.isFluidValid(resource) ? coolant.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return outputTank().drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return outputTank().drain(maxDrain, action);
        }
    }
}
