package com.more_recipes.even_more_recipes.indlog.freight;

import java.util.List;

import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlockEntity;
import com.more_recipes.even_more_recipes.network.port.OutputOnlyHandler;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Wraps one item type into a Pallet ({@link PalletItem#SLOTS} stacks). The packager only ever sees the inventory behind
 * it through {@link SingleTypeInventory}, which shows just the item (with its components) of the first stack it finds,
 * so each pallet holds a single type and the next one takes the next type. Send it a redstone pulse like any Packager;
 * a Packager Link or Stock Ticker order still asks for its own item, which the view only shows when it is the first.
 */
public class PalletWrapperBlockEntity extends CargoPackagerBlockEntity {

    public PalletWrapperBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int boxSlots() {
        return PalletItem.SLOTS;
    }

    @Override
    public ItemStack box(ItemStackHandler contents) {
        return CargoCrates.containing(IndLog.PALLET.get(), contents);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        int index = behaviours.indexOf(targetInventory);
        targetInventory = new SingleTypeInventory(this);
        behaviours.set(index, targetInventory);
    }

    /** Create's target inventory, narrowed to one item type at a time. */
    static class SingleTypeInventory extends InvManipulationBehaviour {

        SingleTypeInventory(CargoPackagerBlockEntity wrapper) {
            super(wrapper, InterfaceProvider.oppositeOfBlockFacing());
            withFilter(be -> be != null && !(be instanceof PortableStorageInterfaceBlockEntity));
        }

        @Override
        public IItemHandler getInventory() {
            IItemHandler inventory = super.getInventory();
            if (inventory == null)
                return null;
            ItemStack first = ItemStack.EMPTY;
            for (int slot = 0; slot < inventory.getSlots() && first.isEmpty(); slot++)
                first = inventory.extractItem(slot, 1, true);
            ItemStack type = first;
            return new OutputOnlyHandler(inventory, stack -> !type.isEmpty() && ItemStack.isSameItemSameComponents(stack, type));
        }
    }
}
