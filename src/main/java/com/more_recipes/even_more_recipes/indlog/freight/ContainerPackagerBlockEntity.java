package com.more_recipes.even_more_recipes.indlog.freight;

import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.indlog.twins.TieredLogistics;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Packs up to {@link FreightContainerItem#SLOTS} stacks into a Freight Container; unpacks any package. */
public class ContainerPackagerBlockEntity extends CargoPackagerBlockEntity {

    public ContainerPackagerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The Packager Drive's speed-up times the tier's own (1, 2, 3). */
    @Override
    public float speedMultiplier() {
        return super.speedMultiplier() * TieredLogistics.of(getBlockState()).speedFactor();
    }

    @Override
    public int boxSlots() {
        return FreightContainerItem.SLOTS;
    }

    @Override
    public ItemStack box(ItemStackHandler contents) {
        return CargoCrates.containing(IndLog.FREIGHT_CONTAINER.get(), contents);
    }
}
