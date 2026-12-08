package com.more_recipes.even_more_recipes.millworks.railway;

import java.util.List;

import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Every {@link #INTERVAL} ticks: a stopped carriage 1 to 3 blocks below gets (LOAD) or gives (UNLOAD) up to one stack, between
 * the inventory directly above and the carriage's mounted item storage. The comparator shows how full the carriage is.
 */
public class TrainLoadingChuteBlockEntity extends SmartBlockEntity {

    public static final int INTERVAL = 10;

    private int signal;

    public TrainLoadingChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int signal() {
        return signal;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % INTERVAL != 0)
            return;
        int newSignal = 0;
        AABB box = AABB.encapsulatingFullBlocks(worldPosition.below(3), worldPosition.below(1));
        for (CarriageContraptionEntity carriage : RailUtil.carriages(level, box)) {
            if (!RailUtil.isStopped(RailUtil.train(carriage)))
                continue;
            IItemHandler cargo;
            try {
                cargo = carriage.getContraption().getStorage().getAllItems();
            } catch (IllegalStateException e) {
                continue;
            }
            IItemHandler above = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.above(), Direction.DOWN);
            if (above != null) {
                boolean load = getBlockState().getValue(TrainLoadingChuteBlock.MODE) == TrainLoadingChuteBlock.Mode.LOAD;
                moveOneStack(load ? above : cargo, load ? cargo : above);
            }
            newSignal = Math.max(newSignal, fill(cargo));
        }
        if (newSignal != signal) {
            signal = newSignal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    /** Moves the first stack that fits (at most one stack) from {@code from} to {@code to}. */
    static void moveOneStack(IItemHandler from, IItemHandler to) {
        for (int slot = 0; slot < from.getSlots(); slot++) {
            ItemStack offer = from.extractItem(slot, 64, true);
            if (offer.isEmpty())
                continue;
            int moved = offer.getCount() - ItemHandlerHelper.insertItem(to, offer, true).getCount();
            if (moved <= 0)
                continue;
            ItemStack taken = from.extractItem(slot, moved, false);
            ItemStack rest = ItemHandlerHelper.insertItem(to, taken, false);
            if (!rest.isEmpty())
                ItemHandlerHelper.insertItem(from, rest, false);
            return;
        }
    }

    /** Comparator style fill: 0 for empty, 1 to 15 by the share of slots in use. */
    static int fill(IItemHandler inventory) {
        int slots = inventory.getSlots();
        if (slots == 0)
            return 0;
        int used = 0;
        for (int i = 0; i < slots; i++)
            if (!inventory.getStackInSlot(i).isEmpty())
                used++;
        return used == 0 ? 0 : Math.max(1, used * 15 / slots);
    }
}
