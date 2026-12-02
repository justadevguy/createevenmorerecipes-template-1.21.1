package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackager;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(FactoryPanelBlockEntity.class)
public abstract class FactoryPanelBlockEntityMixin {

    /** A factory gauge on a Compressed Packager becomes a restocker, as on Create's packager. */
    @WrapOperation(method = "lazyTick", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"), remap = false)
    private boolean createevenmorerecipes$compressedPackager(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return CompressedPackager.isPackager(entry, state, original.call(entry, state));
    }

    /**
     * Breaking a gauge block with several panels: Create pops one factory gauge per panel but one (the loot table
     * drops that one). Pop the right mix of normal and Advanced gauges instead, leaving a normal one for the loot
     * table when there is one (AdvancedGaugeLootModifier turns it into an Advanced one when every panel is).
     */
    @WrapOperation(method = "destroy", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"),
        remap = false)
    private void createevenmorerecipes$dropAdvanced(Level level, BlockPos pos, ItemStack gauges, Operation<Void> original) {
        int[] counts = AdvancedFactoryGauge.countPanels((FactoryPanelBlockEntity) (Object) this);
        boolean lootIsNormal = counts[0] > 0;
        int normal = lootIsNormal ? counts[0] - 1 : 0;
        int advanced = lootIsNormal ? counts[1] : counts[1] - 1;
        if (normal > 0)
            original.call(level, pos, gauges.copyWithCount(normal));
        if (advanced > 0)
            original.call(level, pos, new ItemStack(CreateEvenMoreRecipes.ADVANCED_FACTORY_GAUGE.get(), advanced));
    }
}
