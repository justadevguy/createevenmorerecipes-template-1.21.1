package com.more_recipes.even_more_recipes.millworks.water;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Hydraulic Ram: needs flowing (not source) water touching any side but the outlet; every {@value #INTERVAL} ticks it
 * pumps {@value #AMOUNT} mB of water into the handler on its outlet, {@value #AMOUNT_BOOSTED} mB when two or more sides
 * touch flowing water. No power.
 */
public class HydraulicRamBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 20;
    public static final int AMOUNT = 25;
    public static final int AMOUNT_BOOSTED = 50;

    private final int offset;

    public HydraulicRamBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        offset = Math.floorMod(pos.hashCode(), INTERVAL);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Direction facing() {
        return getBlockState().getValue(HydraulicRamBlock.FACING);
    }

    /** Sides (not the outlet) that touch flowing water. */
    public int flowingSides() {
        Direction outlet = facing();
        int count = 0;
        for (Direction direction : Direction.values()) {
            if (direction == outlet)
                continue;
            FluidState fluid = level.getFluidState(worldPosition.relative(direction));
            if (fluid.is(FluidTags.WATER) && !fluid.isSource())
                count++;
        }
        return count;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % INTERVAL != offset)
            return;
        int sides = flowingSides();
        if (sides == 0)
            return;
        Direction outlet = facing();
        IFluidHandler out = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(outlet), outlet.getOpposite());
        if (out != null)
            out.fill(new FluidStack(Fluids.WATER, sides >= 2 ? AMOUNT_BOOSTED : AMOUNT), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.hydraulic_ram.";
        int sides = flowingSides();
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(sides == 0
            ? Component.translatable(key + "dry").withStyle(ChatFormatting.GOLD)
            : Component.translatable(key + "rate", sides >= 2 ? AMOUNT_BOOSTED : AMOUNT).withStyle(ChatFormatting.AQUA)));
        return true;
    }
}
