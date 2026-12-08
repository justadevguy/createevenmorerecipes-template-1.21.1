package com.more_recipes.even_more_recipes.fluids;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;

/** A bucket of a fluid that cannot be placed in the world: it only empties into tanks (fluid handler capability). */
public class SealedBucketItem extends BucketItem {
    public SealedBucketItem(Fluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public boolean emptyContents(@Nullable Player player, Level level, BlockPos pos, @Nullable BlockHitResult result,
                                 @Nullable ItemStack container) {
        return false;
    }
}
