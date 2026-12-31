package com.more_recipes.even_more_recipes.logistics2.tube;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A package tube part: carries packages only (Cargo Crates too, unless a subclass says otherwise). */
public class PackagePartBlockEntity extends PneumaticNodeBlockEntity {

    public PackagePartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    protected boolean carries(ItemStack stack) {
        return PackageItem.isPackage(stack);
    }
}
