package com.more_recipes.even_more_recipes.revolution.bronze;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import com.more_recipes.even_more_recipes.revolution.ManualMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Rotary Indexing Table BE: 4 station slots rotated 90 degrees per cycle so adjacent machines can work each station.
 */
public class IndexingTableBlockEntity extends KineticBlockEntity implements ManualMachine {

    public static final double STRESS_IMPACT = 4.0;

    private final ItemStackHandler stations = new ItemStackHandler(4) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };

    private int timer;

    public IndexingTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler getItemHandler(Direction side) {
        return stations;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        float speed = Math.abs(getSpeed());
        if (speed < 1f || isOverStressed()) {
            return;
        }
        timer++;
        int stepTicks = Math.max(5, (int) (40f / Math.max(1f, speed / 16f)));
        if (timer >= stepTicks) {
            timer = 0;
            rotateStations();
        }
    }

    private void rotateStations() {
        ItemStack s3 = stations.getStackInSlot(3).copy();
        for (int i = 3; i > 0; i--) {
            stations.setStackInSlot(i, stations.getStackInSlot(i - 1).copy());
        }
        stations.setStackInSlot(0, s3);
    }

    public void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack rem = ItemHandlerHelper.insertItem(stations, stack.copyWithCount(1), false);
        if (rem.isEmpty() && !player.isCreative()) {
            stack.shrink(1);
        }
    }

    public void extractToPlayer(Player player) {
        for (int i = 0; i < stations.getSlots(); i++) {
            ItemStack extracted = stations.extractItem(i, 1, false);
            if (!extracted.isEmpty()) {
                player.getInventory().placeItemBackInInventory(extracted);
                return;
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Stations", stations.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Stations")) {
            stations.deserializeNBT(registries, tag.getCompound("Stations"));
        }
    }
}
