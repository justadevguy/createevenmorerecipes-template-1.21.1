package com.more_recipes.even_more_recipes.fluids2.fertigation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.nature.farm.IrrigationPumpBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Fertigation Manifold: a 4000 mB tank of NPK Solution or Soil Conditioner that, once a second ({@value #PULSE_TICKS}
 * ticks), feeds up to {@value #MAX_CROPS} crops on moist farmland in reach (crops from its own level down {@code DEPTH}
 * blocks). NPK Solution gives each crop a {@code 10%} bone meal pulse for {@value #MB_PER_CROP} mB; Soil Conditioner soaks
 * the farmland itself (moisture to the maximum) for the same price. An Irrigation Pump directly below sets the reach
 * (its radius, and it must be wet and turning); on its own the manifold reaches {@value #FREE_RADIUS} blocks.
 */
public class FertigationManifoldBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int PULSE_TICKS = 20;
    public static final int MAX_CROPS = 25;
    public static final int MB_PER_CROP = 5;
    public static final int FREE_RADIUS = 3;
    public static final int DEPTH = 2;
    public static final float BONEMEAL_CHANCE = 0.1f;

    private final FluidTank tank = new FluidTank(CAPACITY, FertigationManifoldBlockEntity::isFeed) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };
    private final IFluidHandler fillOnly = new FillOnly();
    private boolean dirty;
    private int cooldown;
    private int lastReach;
    private int lastTargets;

    public FertigationManifoldBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fillOnly;
    }

    public static boolean isNpk(Fluid fluid) {
        return fluid.isSame(Fluids2.NPK_SOLUTION.source().get());
    }

    public static boolean isConditioner(Fluid fluid) {
        return fluid.isSame(Fluids2.SOIL_CONDITIONER.source().get());
    }

    public static boolean isFeed(FluidStack stack) {
        return !stack.isEmpty() && (isNpk(stack.getFluid()) || isConditioner(stack.getFluid()));
    }

    /** The reach in blocks: the pump's radius when one is below (0 when it is dry or too slow), else the free radius. */
    public int reach() {
        if (level == null)
            return 0;
        if (level.getBlockEntity(worldPosition.below()) instanceof IrrigationPumpBlockEntity pump)
            return pump.wet() ? pump.radius() : 0;
        return FREE_RADIUS;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        if (++cooldown < PULSE_TICKS)
            return;
        cooldown = 0;
        if (!(level instanceof ServerLevel server) || tank.isEmpty())
            return;
        pulse(server);
    }

    private void pulse(ServerLevel server) {
        int radius = reach();
        lastReach = radius;
        if (radius <= 0)
            return;
        boolean npk = isNpk(tank.getFluid().getFluid());
        List<BlockPos> targets = new ArrayList<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy >= -DEPTH; dy--)
            for (int dx = -radius; dx <= radius; dx++)
                for (int dz = -radius; dz <= radius; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!server.isLoaded(pos))
                        continue;
                    if (npk ? isFeedableCrop(server, pos) : isThirstyFarmland(server, pos))
                        targets.add(pos.immutable());
                }
        lastTargets = Math.min(targets.size(), MAX_CROPS);
        if (targets.isEmpty())
            return;
        if (targets.size() > MAX_CROPS) {
            Collections.shuffle(targets, new java.util.Random(server.random.nextLong()));
            targets = targets.subList(0, MAX_CROPS);
        }
        for (BlockPos target : targets) {
            if (tank.getFluidAmount() < MB_PER_CROP)
                break;
            BlockState state = server.getBlockState(target);
            if (npk) {
                if (server.random.nextFloat() < BONEMEAL_CHANCE && state.getBlock() instanceof BonemealableBlock block
                    && block.isValidBonemealTarget(server, target, state)) {
                    if (block.isBonemealSuccess(server, server.random, target, state))
                        block.performBonemeal(server, server.random, target, state);
                }
            } else {
                server.setBlock(target, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), 2);
            }
            tank.drain(MB_PER_CROP, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** A growing crop (not a bare block) on farmland with some moisture. */
    private static boolean isFeedableCrop(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof net.minecraft.world.level.block.CropBlock crop) || !crop.isValidBonemealTarget(level, pos, state))
            return false;
        BlockState soil = level.getBlockState(pos.below());
        return soil.getBlock() instanceof FarmBlock && soil.getValue(FarmBlock.MOISTURE) > 0;
    }

    private static boolean isThirstyFarmland(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof FarmBlock && state.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        if (clientPacket) {
            tag.putInt("Reach", lastReach);
            tag.putInt("Targets", lastTargets);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        if (clientPacket) {
            lastReach = tag.getInt("Reach");
            lastTargets = tag.getInt("Targets");
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (level != null && level.getBlockEntity(worldPosition.below()) instanceof IrrigationPumpBlockEntity pump && !pump.wet())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fertigation.pump_dry"))
                .withStyle(ChatFormatting.RED));
        else if (lastReach > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fertigation.reach",
                lastReach, lastTargets, MAX_CROPS)).withStyle(ChatFormatting.GRAY));
        containedFluidTooltip(tooltip, isPlayerSneaking, fillOnly);
        return true;
    }

    private final class FillOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return isFeed(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
