package com.more_recipes.even_more_recipes.indlog.freight;

import java.util.List;

import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class KitPackagerBlockEntity extends ContainerPackagerBlockEntity {

    public KitPackagerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private KitPackagerBlock kit() {
        return (KitPackagerBlock) getBlockState().getBlock();
    }

    @Override
    public int boxSlots() {
        return kit().box().slots();
    }

    @Override
    public ItemStack box(ItemStackHandler contents) {
        return CargoCrates.containing(kit().box(), contents);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        if (!kit().singleType())
            return;
        int index = behaviours.indexOf(targetInventory);
        targetInventory = new PalletWrapperBlockEntity.SingleTypeInventory(this);
        behaviours.set(index, targetInventory);
    }
}
