package com.more_recipes.even_more_recipes.compressed_frogport;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllBlocks;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Helpers shared by the frogport mixins (the mixin package can't hold helper classes). They cover every
 * {@link CompressedFrogportBlock}: the Compressed Frogport and its subclasses (the Cargo Frogport).
 */
public final class CompressedFrogport {

    /** Reach in blocks of the Compressed Frogport. Create's frogport uses the {@code packagePortRange} server config (default 5). */
    public static final int RANGE = 16;

    /** Create's "is this a frogport item" check, also accepting ours. */
    public static boolean isFrogportItem(Object entry, ItemStack stack, boolean original) {
        return original || entry == AllBlocks.PACKAGE_FROGPORT && block(stack) != null;
    }

    /** Our frogport block placed by this item, or null. */
    @Nullable
    public static CompressedFrogportBlock block(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof CompressedFrogportBlock block ? block : null;
    }

    /** Create's configured reach (boxed, as Create's config getter returns it), raised to this block's reach. */
    public static Object range(Object configValue, @Nullable CompressedFrogportBlock block) {
        return block == null ? configValue : Math.max(block.reach(), (Integer) configValue);
    }

    /** Our frogport block behind this block entity, or null. */
    @Nullable
    public static CompressedFrogportBlock block(@Nullable BlockEntity be) {
        return be != null && be.getBlockState().getBlock() instanceof CompressedFrogportBlock block ? block : null;
    }

    private CompressedFrogport() {}
}
