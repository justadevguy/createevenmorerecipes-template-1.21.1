package com.more_recipes.even_more_recipes.kinetic.lubricator;

import java.util.List;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Lubricator: a 4000 mB tank of Gear Oil on a shaft. While its network turns it uses {@value #OIL_PER_USE} mB every
 * {@value #INTERVAL} ticks and keeps the network lubricated for {@value #HOLD_TICKS} ticks from then
 * ({@link LubricatedNetwork}): every member's positive stress counts for 75%. It tells the network to recount its
 * stress when lubrication starts and once it has run out. Several Lubricators on one network don't stack.
 */
public class LubricatorBlockEntity extends KineticBlockEntity {

    public static final int TANK_CAPACITY = 4000;
    public static final int INTERVAL = 10;
    public static final int OIL_PER_USE = 1;
    public static final int HOLD_TICKS = 20;

    // Assigned after super(): Create's constructor runs before this class's fields exist.
    private final FluidTank tank;
    private final IFluidHandler fluidHandler;

    private boolean active;
    /** The game time after which to check whether the network's lubrication has run out (0: none pending). */
    private long expiryCheck;
    private boolean dirty;

    public LubricatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(TANK_CAPACITY, LubricatorBlockEntity::isGearOil) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        fluidHandler = new FillOnlyTank();
    }

    public static boolean isGearOil(FluidStack stack) {
        return stack.getFluid() == KineticTier.GEAR_OIL.source().get();
    }

    public FluidTank tank() {
        return tank;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (now % INTERVAL == 0) {
            boolean turning = hasNetwork() && getTheoreticalSpeed() != 0;
            if (turning && tank.getFluidAmount() >= OIL_PER_USE) {
                tank.drain(OIL_PER_USE, IFluidHandler.FluidAction.EXECUTE);
                KineticNetwork network = getOrCreateNetwork();
                LubricatedNetwork lubricated = LubricatedNetwork.of(network);
                boolean was = lubricated.createevenmorerecipes$isLubricated(now);
                lubricated.createevenmorerecipes$setLubricatedUntil(now + HOLD_TICKS);
                if (!was)
                    network.updateStress();
                expiryCheck = 0;
                setActive(true);
            } else if (active) {
                setActive(false);
                if (hasNetwork())
                    expiryCheck = LubricatedNetwork.of(getOrCreateNetwork()).createevenmorerecipes$getLubricatedUntil() + 1;
            }
        }
        if (expiryCheck != 0 && now >= expiryCheck) {
            expiryCheck = 0;
            if (hasNetwork() && !LubricatedNetwork.of(getOrCreateNetwork()).createevenmorerecipes$isLubricated(now))
                getOrCreateNetwork().updateStress();
        }
        if (dirty && now % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    private void setActive(boolean active) {
        if (this.active == active)
            return;
        this.active = active;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof LubricatorBlock && state.getValue(LubricatorBlock.OILED) != active)
            level.setBlock(worldPosition, state.setValue(LubricatorBlock.OILED, active), Block.UPDATE_ALL);
        dirty = true;
        setChanged();
    }

    @Override
    public void remove() {
        // Taken away while lubricating: the network goes back to full stress now (another Lubricator re-applies it).
        if (level != null && !level.isClientSide && active && hasNetwork()) {
            KineticNetwork network = getOrCreateNetwork();
            LubricatedNetwork.of(network).createevenmorerecipes$setLubricatedUntil(Long.MIN_VALUE);
            network.updateStress();
        }
        super.remove();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putBoolean("Active", active);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        active = compound.getBoolean("Active");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(active
            ? "createevenmorerecipes.lubricator.active" : "createevenmorerecipes.lubricator.inactive"))
            .withStyle(active ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        if (active)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.lubricator.effect"))
                .withStyle(ChatFormatting.AQUA));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /** Gear Oil goes in; nothing comes out. */
    private class FillOnlyTank implements IFluidHandler {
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
            return tank.isFluidValid(stack);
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
