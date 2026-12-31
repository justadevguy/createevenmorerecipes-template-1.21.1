package com.more_recipes.even_more_recipes.components.gadgets;

import java.util.List;

import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;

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
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The buffer of a {@link OneWayValveBlock}: one tank of {@value #CAPACITY} mB. The back face (and the null side) can only
 * fill it, the front face can only drain it, every other face has no handler. Every {@value #PUSH_INTERVAL} ticks it offers up to
 * {@value #PUSH_AMOUNT} mB to the handler in front, so the flow is about {@value #FLOW} mB per second at most.
 */
public class OneWayValveBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 500;
    public static final int PUSH_INTERVAL = 5;
    public static final int PUSH_AMOUNT = 200;
    public static final int FLOW = PUSH_AMOUNT * 20 / PUSH_INTERVAL;

    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };
    private final IFluidHandler inputHandler = OneTankFluidHandler.fillOnly(tank, CAPACITY);
    private final IFluidHandler outputHandler = OneTankFluidHandler.drainOnly(tank, CAPACITY);
    private boolean dirty;

    public OneWayValveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Direction facing() {
        return getBlockState().getValue(DirectionalBlock.FACING);
    }

    /** The handler seen from {@code side}: the back (or null) fills, the front drains, the rest has none. */
    public @Nullable IFluidHandler handler(@Nullable Direction side) {
        if (side == null || side == facing().getOpposite())
            return inputHandler;
        return side == facing() ? outputHandler : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % PUSH_INTERVAL != 0)
            return;
        if (!tank.isEmpty()) {
            Direction front = facing();
            IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(front), front.getOpposite());
            if (target != null) {
                FluidStack offer = tank.getFluid().copyWithAmount(Math.min(PUSH_AMOUNT, tank.getFluidAmount()));
                int accepted = target.fill(offer, IFluidHandler.FluidAction.EXECUTE);
                if (accepted > 0)
                    tank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
            }
        }
        if (dirty) {
            dirty = false;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.one_way_valve")));
        FluidStack stored = tank.getFluid();
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.one_way_valve.holding").withStyle(ChatFormatting.GRAY))
            .append(" ").append(stored.isEmpty() ? Component.translatable("createevenmorerecipes.instruments.empty").withStyle(ChatFormatting.DARK_GRAY)
                : Component.literal(stored.getAmount() + " / " + CAPACITY + " mB ").withStyle(ChatFormatting.GOLD)
                    .append(stored.getHoverName().copy().withStyle(ChatFormatting.AQUA))));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.one_way_valve.flows",
            facing().getName()).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
