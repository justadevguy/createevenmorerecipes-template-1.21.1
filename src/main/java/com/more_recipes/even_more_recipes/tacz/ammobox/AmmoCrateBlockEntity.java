package com.more_recipes.even_more_recipes.tacz.ammobox;

import com.more_recipes.even_more_recipes.storagekit.StorageBlockEntity;
import com.more_recipes.even_more_recipes.tacz.AmmoLoading;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.tacz.guns.api.item.IAmmo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class AmmoCrateBlockEntity extends StorageBlockEntity {

    public AmmoCrateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Fills a box: first the calibers it already holds, then whatever else fits. Returns the rounds moved. */
    int fill(ItemStack box) {
        return fill(box, true) + fill(box, false);
    }

    private int fill(ItemStack box, boolean heldOnly) {
        int moved = 0;
        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack ammo = getItem(slot);
            IAmmo type = IAmmo.getIAmmoOrNull(ammo);
            if (type == null || heldOnly && box.getItem() instanceof AmmoBoxItem tiered && !tiered.holds(box, type.getAmmoId(ammo)))
                continue;
            moved += AmmoLoading.load(box, ammo, false);
        }
        if (moved > 0)
            setChanged();
        return moved;
    }

    /** Once a second, each Deployer next to the crate takes up to a stack; a Deployer holding a gun keeps only a few. */
    void feedDeployers() {
        for (Direction side : Direction.values()) {
            BlockPos at = worldPosition.relative(side);
            if (!(level.getBlockEntity(at) instanceof DeployerBlockEntity))
                continue;
            IItemHandler deployer = level.getCapability(Capabilities.ItemHandler.BLOCK, at, side.getOpposite());
            if (deployer == null)
                continue;
            for (int slot = 0; slot < getContainerSize(); slot++) {
                ItemStack ammo = getItem(slot);
                if (ammo.isEmpty())
                    continue;
                ItemStack rest = ItemHandlerHelper.insertItem(deployer, ammo.copy(), false);
                if (rest.getCount() != ammo.getCount()) {
                    setItem(slot, rest);
                    setChanged();
                    break;
                }
            }
        }
    }
}
