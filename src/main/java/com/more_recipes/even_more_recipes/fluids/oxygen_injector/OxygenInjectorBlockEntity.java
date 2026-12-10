package com.more_recipes.even_more_recipes.fluids.oxygen_injector;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Feeds Oxygen ({@value #OXYGEN_TEMP_BOOST}°C, +50% speed, {@value #OXYGEN_MB} mB per {@value #OXYGEN_TICKS} ticks)
 * or Liquid Oxygen ({@value #LOX_TEMP_BOOST}°C, +65% speed, {@value #LOX_MB} mB per {@value #LOX_TICKS} ticks) into the
 * {@link OxygenBoostTarget} in front of it whenever that target actively needs boost.
 */
public class OxygenInjectorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int OXYGEN_TEMP_BOOST = 150;
    public static final float OXYGEN_SPEED_BONUS = 0.50f;
    public static final int OXYGEN_MB = 2;
    public static final int OXYGEN_TICKS = 10;

    public static final int LOX_TEMP_BOOST = 200;
    public static final float LOX_SPEED_BONUS = 0.65f;
    public static final int LOX_MB = 1;
    public static final int LOX_TICKS = 20;

    private final FluidTank tank;
    private final IFluidHandler fillOnly;
    private @Nullable BlockEntity cachedTarget;
    private boolean targetDirty = true;
    private int burnTicks;
    private boolean loxBurn;
    private boolean powered;
    private boolean dirty;

    public OxygenInjectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
        tank = new FluidTank(CAPACITY, OxygenInjectorBlockEntity::isOxygen) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        fillOnly = new FillOnlyTank();
    }

    public static boolean isOxygen(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        var f = stack.getFluid();
        return f == ExpansionFluids.OXYGEN.source().get() || f == ExpansionFluids.OXYGEN.flowing().get()
            || f == ExpansionFluids.LIQUID_OXYGEN.source().get() || f == ExpansionFluids.LIQUID_OXYGEN.flowing().get();
    }

    private static boolean isLiquidOxygen(FluidStack stack) {
        var f = stack.getFluid();
        return f == ExpansionFluids.LIQUID_OXYGEN.source().get() || f == ExpansionFluids.LIQUID_OXYGEN.flowing().get();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == getBlockState().getValue(OxygenInjectorBlock.FACING) ? null : fillOnly;
    }

    public void onNeighbourChanged() {
        targetDirty = true;
        if (level != null && !level.isClientSide)
            powered = level.hasNeighborSignal(worldPosition);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        targetDirty = true;
        if (level != null && !level.isClientSide)
            powered = level.hasNeighborSignal(worldPosition);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (targetDirty || (cachedTarget != null && cachedTarget.isRemoved())) {
            targetDirty = false;
            Direction facing = getBlockState().getValue(OxygenInjectorBlock.FACING);
            BlockEntity be = level.getBlockEntity(worldPosition.relative(facing));
            cachedTarget = be instanceof OxygenBoostTarget ? be : null;
        }

        boolean active = false;
        if (!powered && cachedTarget instanceof OxygenBoostTarget target && target.needsOxygen()) {
            if (burnTicks <= 0 && !tank.isEmpty()) {
                boolean lox = isLiquidOxygen(tank.getFluid());
                int need = lox ? LOX_MB : OXYGEN_MB;
                FluidStack drained = tank.drain(need, IFluidHandler.FluidAction.EXECUTE);
                if (!drained.isEmpty()) {
                    loxBurn = lox;
                    burnTicks = lox ? LOX_TICKS : OXYGEN_TICKS;
                }
            }
            if (burnTicks > 0) {
                burnTicks--;
                active = true;
                target.onOxygenBoost(loxBurn ? LOX_TEMP_BOOST : OXYGEN_TEMP_BOOST,
                    loxBurn ? LOX_SPEED_BONUS : OXYGEN_SPEED_BONUS);
            }
        }

        BlockState state = getBlockState();
        if (state.getValue(OxygenInjectorBlock.LIT) != active)
            level.setBlock(worldPosition, state.setValue(OxygenInjectorBlock.LIT, active), Block.UPDATE_ALL);

        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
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
        tag.putInt("BurnTicks", burnTicks);
        tag.putBoolean("LoxBurn", loxBurn);
        tag.putBoolean("Powered", powered);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        burnTicks = tag.getInt("BurnTicks");
        loxBurn = tag.getBoolean("LoxBurn");
        powered = tag.getBoolean("Powered");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.fluids.oxygen_injector.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (powered)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "powered").withStyle(ChatFormatting.RED)));
        else if (getBlockState().getValue(OxygenInjectorBlock.LIT))
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "injecting").withStyle(ChatFormatting.AQUA)));
        else if (cachedTarget == null)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "no_target").withStyle(ChatFormatting.GRAY)));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "idle").withStyle(ChatFormatting.GRAY)));
        containedFluidTooltip(tooltip, isPlayerSneaking, fillOnly);
        return true;
    }

    private final class FillOnlyTank implements IFluidHandler {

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
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return isOxygen(stack);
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
