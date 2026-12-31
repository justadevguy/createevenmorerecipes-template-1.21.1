package com.more_recipes.even_more_recipes.indlog.bulk;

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
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Filtered one-to-many fluid routing with no tank of its own: fluid arriving at the input face (FACING) goes straight
 * into the fluid handler touching the output face whose filter matches. A fluid some face claims never leaks to
 * another one (if that face is full the router refuses); a fluid nobody claims goes to the unfiltered faces, the first
 * one that takes it. Filters are set by clicking a face with anything that holds a fluid (bucket, canister) and
 * cleared by an empty sneaking hand.
 */
public class FluidRouterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private final FluidStack[] filters = new FluidStack[6];
    private final IFluidHandler input = new Input();
    private boolean routing;

    public FluidRouterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        java.util.Arrays.fill(filters, FluidStack.EMPTY);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Direction facing() {
        return getBlockState().getValue(DirectionalBlock.FACING);
    }

    /** The input handler on the input face (and for a null side), nothing on the output faces. */
    @Nullable
    public IFluidHandler handler(@Nullable Direction side) {
        return side == null || side == facing() ? input : null;
    }

    public FluidStack filter(Direction face) {
        return filters[face.ordinal()];
    }

    public void setFilter(Direction face, FluidStack fluid) {
        filters[face.ordinal()] = fluid.isEmpty() ? FluidStack.EMPTY : fluid.copyWithAmount(1);
        setChanged();
        sendData();
    }

    private int push(Direction face, FluidStack resource, IFluidHandler.FluidAction action) {
        if (level == null)
            return 0;
        IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(face), face.getOpposite());
        return target == null ? 0 : target.fill(resource, action);
    }

    private int route(FluidStack resource, IFluidHandler.FluidAction action) {
        if (resource.isEmpty() || routing)
            return 0;
        routing = true;
        try {
            Direction facing = facing();
            boolean claimed = false;
            for (Direction d : Direction.values()) {
                if (d == facing || filters[d.ordinal()].isEmpty() || !FluidStack.isSameFluidSameComponents(filters[d.ordinal()], resource))
                    continue;
                claimed = true;
                int accepted = push(d, resource, action);
                if (accepted > 0)
                    return accepted;
            }
            if (claimed)
                return 0;
            for (Direction d : Direction.values()) {
                if (d == facing || !filters[d.ordinal()].isEmpty())
                    continue;
                int accepted = push(d, resource, action);
                if (accepted > 0)
                    return accepted;
            }
            return 0;
        } finally {
            routing = false;
        }
    }

    private class Input implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return 10_000;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return route(resource, action);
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

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        CompoundTag list = new CompoundTag();
        for (Direction d : Direction.values())
            if (!filters[d.ordinal()].isEmpty())
                list.put(d.getName(), filters[d.ordinal()].save(registries));
        tag.put("Filters", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        CompoundTag list = tag.getCompound("Filters");
        for (Direction d : Direction.values())
            filters[d.ordinal()] = list.contains(d.getName())
                ? FluidStack.parseOptional(registries, list.getCompound(d.getName())) : FluidStack.EMPTY;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Direction facing = facing();
        for (Direction d : Direction.values()) {
            if (d == facing)
                continue;
            FluidStack filter = filters[d.ordinal()];
            String name = d.getName();
            tooltip.add(Component.literal("    " + Character.toUpperCase(name.charAt(0)) + name.substring(1) + ": ")
                .withStyle(ChatFormatting.GRAY)
                .append(filter.isEmpty() ? Component.translatable("createevenmorerecipes.fluid_router.unfiltered").withStyle(ChatFormatting.DARK_GRAY)
                    : filter.getHoverName().copy().withStyle(ChatFormatting.AQUA)));
        }
        return true;
    }
}
