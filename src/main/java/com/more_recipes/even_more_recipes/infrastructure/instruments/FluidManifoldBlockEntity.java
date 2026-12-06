package com.more_recipes.even_more_recipes.infrastructure.instruments;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Five 1000 mB sub-tanks, one per output face (every face but FACING). Fluid inserted through the input face goes into the
 * emptiest sub-tank (an even split); every output face exposes only its own sub-tank, extract only, and every
 * {@link #PUSH_INTERVAL} ticks each sub-tank also pushes up to {@link #PUSH_AMOUNT} mB into a fluid handler touching its face.
 * One fluid type at a time.
 */
public class FluidManifoldBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int OUTPUTS = 5;
    public static final int CAPACITY = 1000;
    public static final int PUSH_INTERVAL = 5;
    public static final int PUSH_AMOUNT = 100;
    static final String KEY = "createevenmorerecipes.fluid_manifold.";

    private final FluidTank[] tanks = new FluidTank[OUTPUTS];
    private final IFluidHandler inputHandler = new InputHandler();
    private final IFluidHandler[] outputHandlers = new IFluidHandler[6];
    private boolean dirty;

    public FluidManifoldBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (int i = 0; i < OUTPUTS; i++) {
            tanks[i] = new FluidTank(CAPACITY) {
                @Override
                protected void onContentsChanged() {
                    dirty = true;
                    setChanged();
                }
            };
        }
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Direction facing() {
        return getBlockState().getValue(DirectionalBlock.FACING);
    }

    /** The five output faces in sub-tank order: every direction but the input, in {@link Direction#values()} order. */
    public Direction[] outputs() {
        Direction facing = facing();
        Direction[] result = new Direction[OUTPUTS];
        int n = 0;
        for (Direction d : Direction.values())
            if (d != facing)
                result[n++] = d;
        return result;
    }

    private int indexOf(Direction side) {
        int n = 0;
        for (Direction d : Direction.values()) {
            if (d == facing())
                continue;
            if (d == side)
                return n;
            n++;
        }
        return -1;
    }

    public FluidStack tankFluid(int index) {
        return tanks[index].getFluid();
    }

    /** The capability for a side: the input handler on the input face (and for null), a sub-tank's on an output face. */
    @Nullable
    public IFluidHandler handler(@Nullable Direction side) {
        if (side == null || side == facing())
            return inputHandler;
        if (outputHandlers[side.ordinal()] == null)
            outputHandlers[side.ordinal()] = new OutputHandler(side);
        return outputHandlers[side.ordinal()];
    }

    private FluidStack storedFluid() {
        for (FluidTank tank : tanks)
            if (!tank.isEmpty())
                return tank.getFluid();
        return FluidStack.EMPTY;
    }

    /** Even split: repeatedly tops up the emptiest sub-tanks to the level of the next emptiest. */
    private int distribute(FluidStack resource, boolean execute) {
        FluidStack stored = storedFluid();
        if (resource.isEmpty() || !stored.isEmpty() && !FluidStack.isSameFluidSameComponents(stored, resource))
            return 0;
        int[] amounts = new int[OUTPUTS];
        for (int i = 0; i < OUTPUTS; i++)
            amounts[i] = tanks[i].getFluidAmount();
        int remaining = resource.getAmount();
        int total = 0;
        while (remaining > 0) {
            int min = CAPACITY;
            for (int a : amounts)
                min = Math.min(min, a);
            if (min >= CAPACITY)
                break;
            int count = 0, next = CAPACITY;
            for (int a : amounts) {
                if (a == min)
                    count++;
                else
                    next = Math.min(next, a);
            }
            int step = Math.min(next - min, remaining / count);
            if (step == 0) {
                for (int i = 0; i < OUTPUTS && remaining > 0; i++)
                    if (amounts[i] == min) {
                        amounts[i]++;
                        remaining--;
                        total++;
                    }
                continue;
            }
            for (int i = 0; i < OUTPUTS; i++)
                if (amounts[i] == min)
                    amounts[i] += step;
            remaining -= step * count;
            total += step * count;
        }
        if (execute && total > 0)
            for (int i = 0; i < OUTPUTS; i++) {
                int add = amounts[i] - tanks[i].getFluidAmount();
                if (add > 0)
                    tanks[i].fill(resource.copyWithAmount(add), IFluidHandler.FluidAction.EXECUTE);
            }
        return total;
    }

    private class InputHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            FluidStack stored = storedFluid();
            int sum = 0;
            for (FluidTank t : tanks)
                sum += t.getFluidAmount();
            return stored.isEmpty() ? FluidStack.EMPTY : stored.copyWithAmount(sum);
        }

        @Override
        public int getTankCapacity(int tank) {
            return CAPACITY * OUTPUTS;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            FluidStack stored = storedFluid();
            return stored.isEmpty() || FluidStack.isSameFluidSameComponents(stored, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return distribute(resource, action.execute());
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

    private class OutputHandler implements IFluidHandler {
        private final Direction side;

        OutputHandler(Direction side) {
            this.side = side;
        }

        private FluidTank tank() {
            int index = indexOf(side);
            return tanks[Math.max(index, 0)];
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank().getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return tank().drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return tank().drain(maxDrain, action);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % PUSH_INTERVAL != 0)
            return;
        Direction[] outputs = outputs();
        for (int i = 0; i < OUTPUTS; i++) {
            FluidTank tank = tanks[i];
            if (tank.isEmpty())
                continue;
            Direction d = outputs[i];
            IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(d), d.getOpposite());
            if (target == null)
                continue;
            FluidStack offer = tank.getFluid().copyWithAmount(Math.min(PUSH_AMOUNT, tank.getFluidAmount()));
            int accepted = target.fill(offer, IFluidHandler.FluidAction.EXECUTE);
            if (accepted > 0)
                tank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
        }
        if (dirty) {
            dirty = false;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        for (int i = 0; i < OUTPUTS; i++)
            tag.put("Tank" + i, tanks[i].writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        for (int i = 0; i < OUTPUTS; i++)
            tanks[i].readFromNBT(registries, tag.getCompound("Tank" + i));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.fluid_manifold")));
        FluidStack stored = storedFluid();
        tooltip.add(indent(Component.translatable(KEY + "fluid").withStyle(ChatFormatting.GRAY)).append(" ")
            .append(stored.isEmpty() ? Component.translatable("createevenmorerecipes.instruments.empty").withStyle(ChatFormatting.DARK_GRAY)
                : stored.getHoverName().copy().withStyle(ChatFormatting.AQUA)));
        Direction[] outputs = outputs();
        for (int i = 0; i < OUTPUTS; i++) {
            String name = outputs[i].getName();
            tooltip.add(indent(Component.literal(Character.toUpperCase(name.charAt(0)) + name.substring(1) + ":").withStyle(ChatFormatting.GRAY))
                .append(" ").append(Component.literal(tanks[i].getFluidAmount() + " / " + CAPACITY + " mB").withStyle(ChatFormatting.GOLD)));
        }
        return true;
    }

    private static MutableComponent indent(Component text) {
        return Component.literal("    ").append(text);
    }
}
