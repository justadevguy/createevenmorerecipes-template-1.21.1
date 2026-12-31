package com.more_recipes.even_more_recipes.workshop.soil;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Worms (slot 0) eat compostable scraps (slot 1). Every {@link #SCRAPS} scraps make one Rich Compost (slot 2) and now and
 * then a new worm. More worms eat faster; without worms nothing happens.
 */
public class WormBinBlockEntity extends SmartBlockEntity {

    private static final int WORMS = 0, SCRAP = 1, COMPOST = 2, SCRAPS = 8, WORMS_AT_FULL_SPEED = 16;

    public final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case WORMS -> stack.is(SoilLife.WORMS);
                case SCRAP -> !stack.is(SoilLife.WORMS) && ComposterBlock.getValue(stack) > 0;
                default -> false;
            };
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == WORMS ? WORMS_AT_FULL_SPEED : 64;
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (level != null && !level.isClientSide) {
                setChanged();
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
    };
    private int eaten, work;

    /** What hoppers and funnels see: worms and scraps go in, only the compost comes out. */
    public final IItemHandler automation = new CombinedInvWrapper(inventory) {
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == COMPOST ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    };

    public WormBinBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        int worms = inventory.getStackInSlot(WORMS).getCount();
        ItemStack compost = inventory.getStackInSlot(COMPOST);
        if (worms == 0 || inventory.getStackInSlot(SCRAP).isEmpty() || compost.getCount() >= 64)
            return;
        // one scrap every 16 worm-seconds
        work += worms;
        if (work < WORMS_AT_FULL_SPEED)
            return;
        work -= WORMS_AT_FULL_SPEED;
        inventory.extractItem(SCRAP, 1, false);
        if (++eaten < SCRAPS)
            return;
        eaten = 0;
        Item rich = ComposterDrums.RICH_COMPOST.get();
        inventory.setStackInSlot(COMPOST, new ItemStack(rich, compost.getCount() + 1));
        if (level.random.nextFloat() < 0.25f && worms < WORMS_AT_FULL_SPEED)
            inventory.setStackInSlot(WORMS, inventory.getStackInSlot(WORMS).copyWithCount(worms + 1));
    }

    /** Empty hand: the compost, else the scraps, else the worms. */
    public void takeInto(Player player) {
        for (int slot : new int[] {COMPOST, SCRAP, WORMS}) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(stack);
            return;
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                inventory.getStackInSlot(slot));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("Eaten", eaten);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        eaten = tag.getInt("Eaten");
    }
}
