package com.more_recipes.even_more_recipes.compressed_spout;

import static com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult.HOLD;
import static com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult.PASS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.util.ItemStackLists;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.fluids.spout.FillingBySpout;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Create's spout with a 10x tank that fills a whole stack per cycle: when a fill finishes it fills as many items of
 * the held stack as the tank allows (Create fills one). The rest stays under the spout for the next cycle.
 * Filling blocks below (cauldrons, farmland, ...) and sequenced assembly are inherited unchanged.
 */
public class CompressedSpoutBlockEntity extends SpoutBlockEntity implements CompressedMachine {

    public static final int CAPACITY = 10_000;

    // Set from addBehaviours, which runs inside the super constructor: no field initialiser, or it would be reset.
    private SmartFluidTankBehaviour fluidTank;

    public CompressedSpoutBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static <T extends CompressedSpoutBlockEntity> void registerCapabilities(RegisterCapabilitiesEvent event,
                                                                                   BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type,
            (be, side) -> side != Direction.DOWN ? ((CompressedSpoutBlockEntity) be).fluidTank.getCapability() : null);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        for (BlockEntityBehaviour behaviour : behaviours)
            if (behaviour instanceof SmartFluidTankBehaviour tank)
                fluidTank = tank;
        fluidTank.getPrimaryHandler().setCapacity(capacity());
    }

    /** Tank size in mB. Called from addBehaviours (inside the super constructor): it must not read any field. */
    protected int capacity() {
        return CAPACITY;
    }

    @Override
    public boolean isCompressed() {
        return true;
    }

    @Override
    public CompressionTier compressionTier() {
        return CompressionTier.COMPRESSED;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        compressionTier().addGoggleLine(tooltip);
        return true;
    }

    @Override
    protected ProcessingResult whenItemHeld(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        if (processingTicks != -1 && processingTicks != 5)
            return HOLD;
        if (!FillingBySpout.canItemBeFilled(level, transported.stack))
            return PASS;
        SmartFluidTank tank = fluidTank.getPrimaryHandler();
        if (tank.isEmpty())
            return HOLD;
        FluidStack fluid = tank.getFluid();
        int required = FillingBySpout.getRequiredAmountForItem(level, transported.stack, fluid.copy());
        if (required == -1)
            return PASS;
        if (required > fluid.getAmount())
            return HOLD;

        if (processingTicks == -1) {
            processingTicks = FILLING_TIME;
            notifyUpdate();
            AllSoundEvents.SPOUTING.playOnServer(level, worldPosition, 0.75f, 0.9f + 0.2f * (float) Math.random());
            return HOLD;
        }

        // Process finished: fill item after item (Create's per-item logic keeps recipes and random outputs right)
        // until the stack is done or the fluid runs short. fillItem shrinks both the stack and the fluid.
        List<ItemStack> outputs = new ArrayList<>();
        int filled = 0;
        while (!transported.stack.isEmpty() && !fluid.isEmpty()) {
            int needed = FillingBySpout.getRequiredAmountForItem(level, transported.stack, fluid.copy());
            if (needed == -1 || needed > fluid.getAmount())
                break;
            ItemStackLists.addMerged(outputs, FillingBySpout.fillItem(level, needed, transported.stack, fluid));
            filled++;
        }

        if (filled > 0) {
            transported.clearFanProcessingData();
            List<TransportedItemStack> outList = new ArrayList<>();
            for (ItemStack out : outputs) {
                TransportedItemStack result = transported.copy();
                result.stack = out;
                outList.add(result);
            }
            TransportedItemStack held = transported.stack.isEmpty() ? null : transported.copy();
            handler.handleProcessingOnItem(transported, TransportedResult.convertToAndLeaveHeld(outList, held));
            award(AllAdvancements.SPOUT);
        }

        tank.setFluid(fluid);
        sendSplash = true;
        notifyUpdate();
        return HOLD;
    }

}
