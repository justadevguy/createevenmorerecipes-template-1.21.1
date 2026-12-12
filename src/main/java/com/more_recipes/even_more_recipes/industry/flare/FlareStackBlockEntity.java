package com.more_recipes.even_more_recipes.industry.flare;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Flare Stack's tank and burn logic. The tank takes only fluids in the tag {@code createevenmorerecipes:flare_fuels}
 * and forbids extraction. Unless it gets a redstone signal it destroys {@value #BURN_PER_TICK} mB every tick, so a
 * machine that makes more of a fluid than anything uses (a Distillation Column) never stalls on a full output. The
 * flame stays lit {@value #AFTERGLOW} ticks after the last burn so a trickle doesn't flicker the light.
 */
public class FlareStackBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int BURN_PER_TICK = 50;
    public static final int AFTERGLOW = 20;

    // Set from addBehaviours, which runs inside the super constructor: no field initialiser.
    private SmartFluidTankBehaviour tank;

    private int glow;
    private boolean powered;

    public FlareStackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Tank size (the Cast Iron Flare Stack is smaller). Called from the super constructor: no fields. */
    protected int capacity() {
        return CAPACITY;
    }

    /** mB destroyed per tick while burning. */
    protected int burnPerTick() {
        return BURN_PER_TICK;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        tank = SmartFluidTankBehaviour.single(this, capacity()).forbidExtraction();
        tank.getPrimaryHandler().setValidator(fluid -> fluid.is(FlareStacks.FLARE_FUELS));
        behaviours.add(tank);
    }

    /** The tank must hold more than this many mB for the flare to burn (a Smart Flare Stack keeps a reserve). */
    protected int burnAbove() {
        return 0;
    }

    public SmartFluidTank fuel() {
        return tank.getPrimaryHandler();
    }

    public IFluidHandler fluidHandler() {
        return tank.getCapability();
    }

    public boolean isPowered() {
        return powered;
    }

    /** Comparator output: the tank fill, 0 to 15, never 0 while there is fluid. */
    public int comparatorSignal() {
        int amount = fuel().getFluidAmount();
        if (amount <= 0)
            return 0;
        return Math.max(1, Math.min(15, amount * 15 / capacity()));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean nowPowered = level.hasNeighborSignal(worldPosition);
        if (nowPowered != powered) {
            powered = nowPowered;
            notifyUpdate();
        }

        int before = comparatorSignal();
        if (!powered && fuel().getFluidAmount() > burnAbove()) {
            fuel().drain(burnPerTick(), IFluidHandler.FluidAction.EXECUTE);
            glow = AFTERGLOW;
        } else if (glow > 0) {
            glow--;
        }
        setLit(glow > 0);
        // The comparator reads the fill, which changes every tick while it burns.
        if (comparatorSignal() != before)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof FlareStackBlock) || state.getValue(FlareStackBlock.LIT) == lit)
            return;
        level.setBlock(worldPosition, state.setValue(FlareStackBlock.LIT, lit), 3);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Glow", glow);
        compound.putBoolean("Powered", powered);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        glow = compound.getInt("Glow");
        powered = compound.getBoolean("Powered");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        FluidStack fluid = fuel().getFluid();
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.flare_stack.fuel").withStyle(ChatFormatting.GRAY))
            .space()
            .add(fluid.isEmpty() ? Component.translatable("createevenmorerecipes.flare_stack.none").withStyle(ChatFormatting.DARK_GRAY)
                : fluid.getHoverName().copy().withStyle(ChatFormatting.GOLD))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(CreateLang.number(fluid.getAmount()).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.GOLD))
            .text(ChatFormatting.GRAY, " / ")
            .add(CreateLang.number(capacity()).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.DARK_GRAY))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(Component.translatable(powered ? "createevenmorerecipes.flare_stack.paused" : "createevenmorerecipes.flare_stack.burning",
                burnPerTick()).withStyle(powered ? ChatFormatting.YELLOW : ChatFormatting.GOLD))
            .forGoggles(tooltip, 1);
        return true;
    }
}
