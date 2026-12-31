package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Service Bay ({@link ServiceBayBlock}). It accepts a trolley only while it can service it now (worn enough and a kit
 * in the inventory), so a missing kit never holds one; every other trolley passes through.
 */
public class ServiceBayBlockEntity extends LoadingStationBlockEntity {

    /** Ticks one service takes. */
    public static final int SERVICE_TICKS = 40;

    public ServiceBayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean cargoConditions() {
        return false;
    }

    @Override
    protected int interval() {
        return SERVICE_TICKS;
    }

    /** Wear in blocks from which this bay services: the due mark, or half of it when set to preventive. */
    public int threshold() {
        return mode() == StationMode.LOAD ? TrolleyCondition.WEAR_DUE : TrolleyCondition.WEAR_DUE / 2;
    }

    private boolean needsService(ItemStack trolley) {
        return TrolleyCondition.wearOn(level) && TrolleyCondition.of(trolley).wornBlocks() >= threshold();
    }

    private static int kitSlot(IItemHandler inventory) {
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            if (inventory.extractItem(slot, 1, true).getItem() instanceof MaintenanceKitItem)
                return slot;
        return -1;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!(stack.getItem() instanceof TrolleyItem) || holdsTrolley() || isReserved())
            return 0;
        int route = routeCheck(stack);
        if (route < 0)
            return 0;
        IItemHandler inventory = inventory();
        if (inventory == null)
            return 0;
        return route > 0 || needsService(stack) && kitSlot(inventory) >= 0 ? 1 : 0;
    }

    @Override
    protected void work() {
        IItemHandler inventory = inventory();
        if (inventory != null && needsService(held)) {
            int slot = kitSlot(inventory);
            if (slot >= 0 && !inventory.extractItem(slot, 1, false).isEmpty()) {
                TrolleyCondition.service(held);
                moved++;
                notifyChange();
            }
        }
        dispatch();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.trolley.service.mode." + (mode() == StationMode.LOAD ? "due" : "preventive")))
            .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    ").append(Component.translatable(holdsTrolley()
            ? "createevenmorerecipes.trolley.service.working" : "createevenmorerecipes.trolley.station.waiting"))
            .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.service.done", moved))
            .withStyle(ChatFormatting.GRAY));
        return true;
    }
}
