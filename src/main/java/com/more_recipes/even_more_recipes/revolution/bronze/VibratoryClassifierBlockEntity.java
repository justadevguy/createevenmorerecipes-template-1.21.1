package com.more_recipes.even_more_recipes.revolution.bronze;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Vibratory Classifier BE: classifies incoming items into 3 output lanes (0=Ores/Raw, 1=Dusts/Grits, 2=Other).
 */
public class VibratoryClassifierBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 4.0;

    private final ItemStackHandler input = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final ItemStackHandler outputs = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final IItemHandler combined = new CombinedInvWrapper(input, outputs) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < 4 ? input.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= 4 ? outputs.extractItem(slot - 4, amount, simulate) : ItemStack.EMPTY;
        }
    };

    private int cooldown;

    public VibratoryClassifierBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler getItemHandler(Direction side) {
        return combined;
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
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        int interval = Math.max(2, (int) (20f / Math.max(1f, speed / 16f)));
        cooldown = interval;

        for (int i = 0; i < input.getSlots(); i++) {
            ItemStack in = input.getStackInSlot(i);
            if (in.isEmpty()) {
                continue;
            }
            int lane = classifyLane(in);
            ItemStack toMove = in.copyWithCount(Math.min(16, in.getCount()));
            ItemStack existing = outputs.getStackInSlot(lane);
            if (existing.isEmpty() || (ItemStack.isSameItemSameComponents(existing, toMove)
                && existing.getCount() < existing.getMaxStackSize())) {
                int space = existing.isEmpty() ? toMove.getMaxStackSize() : existing.getMaxStackSize() - existing.getCount();
                int moved = Math.min(space, toMove.getCount());
                if (moved > 0) {
                    ItemStack rem = ItemHandlerHelper.insertItem(outputs, in.copyWithCount(moved), false);
                    int actuallyMoved = moved - rem.getCount();
                    if (actuallyMoved > 0) {
                        input.extractItem(i, actuallyMoved, false);
                        return;
                    }
                }
            }
        }
    }

    private int classifyLane(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (path.contains("ore") || path.contains("crushed") || path.contains("raw_")) {
            return 0;
        }
        if (path.contains("dust") || path.contains("grit") || path.contains("powder") || path.contains("concentrate")) {
            return 1;
        }
        return 2;
    }

    public void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack rem = ItemHandlerHelper.insertItem(input, stack.copy(), false);
        if (!player.isCreative()) {
            player.setItemInHand(hand, rem);
        }
    }

    public void extractToPlayer(Player player) {
        for (int i = 0; i < outputs.getSlots(); i++) {
            ItemStack extracted = outputs.extractItem(i, 64, false);
            if (!extracted.isEmpty()) {
                player.getInventory().placeItemBackInInventory(extracted);
                return;
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Outputs", outputs.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Input")) {
            input.deserializeNBT(registries, tag.getCompound("Input"));
        }
        if (tag.contains("Outputs")) {
            outputs.deserializeNBT(registries, tag.getCompound("Outputs"));
        }
    }
}
