package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.simibubi.create.content.logistics.packager.PackagerBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Clicking a packager with our logistics blocks places them against it, as Create does for its frogport and
 * factory gauge (otherwise the packager takes the click).
 */
@Mixin(PackagerBlock.class)
public abstract class PackagerBlockMixin {

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$placeAgainst(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                                    InteractionHand hand, BlockHitResult hitResult,
                                                    CallbackInfoReturnable<ItemInteractionResult> cir) {
        // Every frogport of ours (Compressed, Cargo, Freight, Tiered, Parcel Locker, Postal) is a CompressedFrogportBlock.
        if (CompressedFrogport.block(stack) != null
            || stack.is(CreateEvenMoreRecipes.PACKAGER_DRIVE_ITEM.get()) || AdvancedFactoryGauge.isTieredItem(stack)
            // Priority and Reserve Links, like Create's Stock Link, only while the packager has no link yet.
            || Logistics2.isRankedLinkItem(stack) && !(state.hasProperty(PackagerBlock.LINKED) && state.getValue(PackagerBlock.LINKED)))
            cir.setReturnValue(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
    }
}
