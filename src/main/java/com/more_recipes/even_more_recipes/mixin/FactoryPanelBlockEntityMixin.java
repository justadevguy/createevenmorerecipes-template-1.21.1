package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.more_recipes.even_more_recipes.advanced_gauge.GaugeTier;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackager;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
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
     * drops that one). Pop the right mix of tiers instead, leaving the lowest tier present for the loot table
     * (TieredGaugeLootModifier turns the loot table's gauge into that tier's item).
     */
    @WrapOperation(method = "destroy", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"),
        remap = false)
    private void createevenmorerecipes$dropTiers(Level level, BlockPos pos, ItemStack gauges, Operation<Void> original) {
        int[] counts = AdvancedFactoryGauge.countPanels((FactoryPanelBlockEntity) (Object) this);
        GaugeTier loot = AdvancedFactoryGauge.lootTier(counts);
        for (GaugeTier tier : GaugeTier.values()) {
            int count = counts[tier.ordinal()] - (tier == loot ? 1 : 0);
            if (count <= 0)
                continue;
            Item item = tier.item();
            original.call(level, pos, item == null ? gauges.copyWithCount(count) : new ItemStack(item, count));
        }
    }
}
