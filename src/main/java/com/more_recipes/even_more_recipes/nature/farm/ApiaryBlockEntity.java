package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import com.more_recipes.even_more_recipes.nature.NatureMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Apiary: feeds the bees of every Beehive and Bee Nest in reach with Sugar from its nine-slot store. Each Sugar lifts
 * the honey level of one hive that has bees inside and is not yet full by one (one hive per job); one job in eight also
 * leaves a Royal Jelly in the same buffer. Sugar goes in (funnels, chutes, arms), Royal Jelly comes out; the Honey
 * Extractor and a Deployer still harvest the honey.
 */
public class ApiaryBlockEntity extends CropAreaBlockEntity {

    @Override
    public boolean isAnimalMachine() {
        return true;
    }

    public static final int JELLY_ONE_IN = 8;

    private final IItemHandler outside = new IItemHandler() {
        @Override
        public int getSlots() {
            return inventory.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack.is(Items.SUGAR) ? inventory.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return inventory.getStackInSlot(slot).is(Items.SUGAR) ? ItemStack.EMPTY : inventory.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Items.SUGAR);
        }
    };

    public ApiaryBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return true; // the machine stores jelly itself; the outside handler only lets Sugar in
    }

    @Override
    public IItemHandler handler() {
        return outside;
    }

    private int sugarSlot() {
        for (int i = 0; i < inventory.getSlots(); i++)
            if (inventory.getStackInSlot(i).is(Items.SUGAR))
                return i;
        return -1;
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int done = 0;
        for (int dy = 2; dy >= -DEPTH && done < actions; dy--)
            for (int dx = -radius; dx <= radius && done < actions; dx++)
                for (int dz = -radius; dz <= radius && done < actions; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!server.isLoaded(pos))
                        continue;
                    BlockState state = server.getBlockState(pos);
                    if (!state.is(BlockTags.BEEHIVES) || state.getValue(BeehiveBlock.HONEY_LEVEL) >= BeehiveBlock.MAX_HONEY_LEVELS
                        || !(server.getBlockEntity(pos) instanceof BeehiveBlockEntity hive) || hive.isEmpty())
                        continue;
                    int slot = sugarSlot();
                    if (slot < 0)
                        return;
                    inventory.extractItem(slot, 1, false);
                    server.setBlock(pos, state.setValue(BeehiveBlock.HONEY_LEVEL, state.getValue(BeehiveBlock.HONEY_LEVEL) + 1), 3);
                    if (server.random.nextInt(JELLY_ONE_IN) == 0)
                        ItemHandlerHelper.insertItemStacked(inventory, NatureMaterials.ROYAL_JELLY.toStack(), false);
                    done++;
                }
        if (done > 0)
            server.playSound(null, worldPosition, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS, 0.6f, 1.0f);
    }
}
