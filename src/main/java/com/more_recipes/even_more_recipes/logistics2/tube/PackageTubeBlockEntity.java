package com.more_recipes.even_more_recipes.logistics2.tube;

import com.more_recipes.even_more_recipes.network.crate.CargoCrates;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Package Tube of any tier: caps the speed of routes through it, and only the Cargo Tube lets crates in. */
public class PackageTubeBlockEntity extends PackagePartBlockEntity {

    public PackageTubeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TubeTier tier() {
        return getBlockState().getBlock() instanceof PackageTubeBlock tube ? tube.tier : TubeTier.BRONZE;
    }

    @Override
    protected boolean carries(ItemStack stack) {
        return super.carries(stack) && !CargoCrates.isFreight(stack) && (tier().crates || !CargoCrates.isCrate(stack));
    }

    @Override
    protected float speedCap() {
        return tier().speed;
    }
}
