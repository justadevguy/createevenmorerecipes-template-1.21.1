package com.more_recipes.even_more_recipes.industry.distillation.valve;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Draw-off Valve Segment's logic: an ordinary tower level (it collects its fraction in an {@value #CAPACITY} mB
 * tank, and fits plain and compressed towers alike) whose tank a {@link Mode} moves out every tick, unless the block
 * has a redstone signal:
 * <ul>
 * <li>{@link Mode#PUSH}: up to {@value #PUSH_PER_TICK} mB into the fluid handler on the front.</li>
 * <li>{@link Mode#REFLUX}: up to {@value #REFLUX_PER_TICK} mB into the column base's input tank, if it takes it.</li>
 * <li>{@link Mode#VENT}: destroys up to {@value #VENT_PER_TICK} mB, with smoke at the front (like the Flare Stack).</li>
 * </ul>
 * The front handler is looked up through a {@link BlockCapabilityCache}, the powered flag is cached and refreshed on
 * neighbour changes, and an empty tank does no work.
 */
public class DrawOffValveBlockEntity extends DistillationSegmentBlockEntity {

    /** The output tank, mB. */
    public static final int CAPACITY = 8000;
    /** Most mB a tick moved to the front in {@link Mode#PUSH}. */
    public static final int PUSH_PER_TICK = 100;
    /** Most mB a tick moved into the column base in {@link Mode#REFLUX}. */
    public static final int REFLUX_PER_TICK = 100;
    /** Most mB a tick destroyed in {@link Mode#VENT}. */
    public static final int VENT_PER_TICK = 50;
    /** Ticks the smoke keeps on after the last venting, so a trickle doesn't flicker. */
    public static final int VENT_AFTERGLOW = 20;
    /** Ticks between a safety refresh of the powered flag (neighbour changes refresh it at once). */
    private static final int POWER_REFRESH = 40;

    public enum Mode implements INamedIconOptions {
        PUSH(AllIcons.I_FILL, "push"),
        REFLUX(AllIcons.I_REFRESH, "reflux"),
        VENT(AllIcons.I_TRASH, "vent");

        private final AllIcons icon;
        private final String id;

        Mode(AllIcons icon, String id) {
            this.icon = icon;
            this.id = id;
        }

        @Override
        public AllIcons getIcon() {
            return icon;
        }

        @Override
        public String getTranslationKey() {
            return "createevenmorerecipes.distillation_valve.mode." + id;
        }

        /** The goggles line saying what the mode does. */
        String statusKey() {
            return "createevenmorerecipes.distillation_valve.status." + id;
        }

        int rate() {
            return switch (this) {
                case PUSH -> PUSH_PER_TICK;
                case REFLUX -> REFLUX_PER_TICK;
                case VENT -> VENT_PER_TICK;
            };
        }
    }

    // Set from addBehaviours, which runs inside the super constructor: no field initialiser.
    private ScrollOptionBehaviour<Mode> mode;

    private @Nullable BlockCapabilityCache<IFluidHandler, Direction> frontCache;
    private @Nullable Direction frontCacheSide;
    private boolean powered;
    private boolean venting;
    private int ventGlow;

    public DrawOffValveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACITY);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        mode = new ScrollOptionBehaviour<>(Mode.class, Component.translatable("createevenmorerecipes.distillation_valve.mode"),
            this, new FrontSlot());
        behaviours.add(mode);
    }

    /** Fits plain and compressed towers alike. */
    @Override
    public boolean fitsTower(boolean compressedBase) {
        return true;
    }

    public Mode mode() {
        return mode.get();
    }

    public boolean isPowered() {
        return powered;
    }

    public boolean isVenting() {
        return venting;
    }

    /** Re-reads the redstone signal (the block calls it when a neighbour changes). */
    public void refreshPowered() {
        if (level == null || level.isClientSide)
            return;
        boolean now = level.hasNeighborSignal(worldPosition);
        if (now != powered) {
            powered = now;
            sendData();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if ((level.getGameTime() + worldPosition.asLong()) % POWER_REFRESH == 0)
            refreshPowered();

        if (ventGlow > 0 && --ventGlow == 0)
            setVenting(false);
        if (powered || tank().isEmpty())
            return;

        switch (mode.get()) {
            case PUSH -> push();
            case REFLUX -> reflux();
            case VENT -> vent();
        }
    }

    private void push() {
        IFluidHandler target = front();
        if (target == null)
            return;
        FluidStack offer = tank().drain(PUSH_PER_TICK, IFluidHandler.FluidAction.SIMULATE);
        if (offer.isEmpty())
            return;
        int filled = target.fill(offer, IFluidHandler.FluidAction.EXECUTE);
        if (filled > 0)
            tank().drain(filled, IFluidHandler.FluidAction.EXECUTE);
    }

    private void reflux() {
        DistillationColumnBlockEntity base = base();
        if (base == null)
            return;
        FluidStack offer = tank().drain(REFLUX_PER_TICK, IFluidHandler.FluidAction.SIMULATE);
        if (offer.isEmpty())
            return;
        int accepted = base.fillInput(offer, IFluidHandler.FluidAction.SIMULATE);
        if (accepted <= 0)
            return;
        FluidStack moved = tank().drain(accepted, IFluidHandler.FluidAction.EXECUTE);
        base.fillInput(moved, IFluidHandler.FluidAction.EXECUTE);
    }

    private void vent() {
        if (tank().drain(VENT_PER_TICK, IFluidHandler.FluidAction.EXECUTE).isEmpty())
            return;
        ventGlow = VENT_AFTERGLOW;
        setVenting(true);
    }

    private void setVenting(boolean now) {
        if (venting == now)
            return;
        venting = now;
        sendData();
    }

    /** The fluid handler on the front face, cached; the cache is rebuilt if the block was rotated. */
    private @Nullable IFluidHandler front() {
        if (!(level instanceof ServerLevel server) || !getBlockState().hasProperty(DrawOffValveBlock.FACING))
            return null;
        Direction side = getBlockState().getValue(DrawOffValveBlock.FACING);
        if (frontCache == null || frontCacheSide != side) {
            frontCache = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, server, worldPosition.relative(side),
                side.getOpposite());
            frontCacheSide = side;
        }
        return frontCache.getCapability();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        frontCache = null;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putBoolean("Powered", powered);
        compound.putBoolean("Venting", venting);
        compound.putInt("VentGlow", ventGlow);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        powered = compound.getBoolean("Powered");
        venting = compound.getBoolean("Venting");
        ventGlow = compound.getInt("VentGlow");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        Mode current = mode();
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.distillation_valve")));
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.distillation_valve.goggles.mode").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable(current.getTranslationKey()).withStyle(ChatFormatting.GOLD))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(Component.translatable(powered ? "createevenmorerecipes.distillation_valve.goggles.paused" : current.statusKey(),
                current.rate()).withStyle(powered ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY))
            .forGoggles(tooltip, 1);
        FluidStack fluid = tank().getFluid();
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.distillation_valve.goggles.tank").withStyle(ChatFormatting.GRAY))
            .space()
            .add(fluid.isEmpty() ? Component.translatable("createevenmorerecipes.distillation_valve.goggles.empty").withStyle(ChatFormatting.DARK_GRAY)
                : fluid.getHoverName().copy().withStyle(ChatFormatting.GOLD))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(CreateLang.number(fluid.getAmount()).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.GOLD))
            .text(ChatFormatting.GRAY, " / ")
            .add(CreateLang.number(CAPACITY).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.DARK_GRAY))
            .forGoggles(tooltip, 1);
        return true;
    }

    /** The mode's value box, on the front face, just outside the valve wheel. */
    private static class FrontSlot extends ValueBoxTransform.Sided {

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 8, 16);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return state.hasProperty(DrawOffValveBlock.FACING) && state.getValue(DrawOffValveBlock.FACING) == direction;
        }
    }
}
