package com.more_recipes.even_more_recipes.steelvariants;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** One input slot, one output slot and a timer; subclasses say what a brick becomes and when work goes on. */
public abstract class HeatBrickBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private static final int IN = 0;
    private static final int OUT = 1;

    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == IN && accepts(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Automation inserts into the input and only takes from the output. */
    private final IItemHandler automation = new IItemHandler() {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == IN ? items.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == OUT ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return items.isItemValid(slot, stack);
        }
    };

    protected int progress;

    protected HeatBrickBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public abstract boolean accepts(ItemStack stack);

    /** Ticks one brick takes. */
    protected abstract int duration();

    /** True if this tick counts towards the brick. */
    protected abstract boolean working(ItemStack input);

    /** The brick made from {@code input}. */
    protected abstract ItemStack result(ItemStack input);

    /** Called when the timer is full; false holds the brick until it can be finished. */
    protected boolean finish(ItemStack input) {
        return true;
    }

    public IItemHandler itemHandler() {
        return automation;
    }

    protected ItemStack input() {
        return items.getStackInSlot(IN);
    }

    private boolean isOutputFree(ItemStack result) {
        ItemStack out = items.getStackInSlot(OUT);
        return out.isEmpty() || ItemStack.isSameItemSameComponents(out, result) && out.getCount() < out.getMaxStackSize();
    }

    public ItemStack takeByHand() {
        int slot = items.getStackInSlot(OUT).isEmpty() ? IN : OUT;
        ItemStack taken = items.extractItem(slot, 64, false);
        if (slot == IN)
            progress = 0;
        return taken;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        ItemStack input = input();
        boolean work = !input.isEmpty() && isOutputFree(result(input)) && working(input);
        if (input.isEmpty())
            progress = 0;
        if (work && ++progress >= duration()) {
            ItemStack made = result(input);
            if (finish(input)) {
                items.extractItem(IN, 1, false);
                ItemStack out = items.getStackInSlot(OUT);
                items.setStackInSlot(OUT, out.isEmpty() ? made : out.copyWithCount(out.getCount() + 1));
                progress = 0;
            } else
                progress = duration() - 1;
        }
        BlockState state = getBlockState();
        if (state.getValue(HeatBrickBlock.LIT) != work)
            level.setBlock(worldPosition, state.setValue(HeatBrickBlock.LIT, work), 3);
        if (level.getGameTime() % 20 == 0)
            sendData();
    }

    @Override
    public void destroy() {
        super.destroy();
        for (int i = 0; i < items.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                items.getStackInSlot(i));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Items", items.serializeNBT(registries));
        tag.putInt("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        items.deserializeNBT(registries, tag.getCompound("Items"));
        progress = tag.getInt("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.translatable("createevenmorerecipes.heat_brick.progress", progress * 100 / duration(),
            input().getCount(), items.getStackInSlot(OUT).getCount()).withStyle(ChatFormatting.GOLD));
        return true;
    }
}
