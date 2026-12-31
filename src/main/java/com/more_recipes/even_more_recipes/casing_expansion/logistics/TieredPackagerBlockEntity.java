package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tiered Packager block entity. Runs at {@link CasingTier#packagerBaseSpeed} even without a Packager Drive, and
 * multiplies further when driven by any Packager Drive (Copper, Steel, or Titanium) facing it.
 */
public class TieredPackagerBlockEntity extends CompressedPackagerBlockEntity implements IHaveGoggleInformation {

    private final CasingTier tier;
    private final boolean repackager;

    public TieredPackagerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, CasingTier tier, boolean repackager) {
        super(type, pos, state);
        this.tier = tier;
        this.repackager = repackager;
    }

    public CasingTier tier() {
        return tier;
    }

    public boolean isRepackager() {
        return repackager;
    }

    @Override
    public float speedMultiplier() {
        return Math.max(tier.packagerBaseSpeed, super.speedMultiplier() * (tier.packagerBaseSpeed / 1.5f));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.tiered_packager.title",
            tier.displayName, repackager ? "Repackager" : "Packager").withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.tiered_packager.speed",
            String.format("%.1f", speedMultiplier())).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        if (tier.carriesCrates || repackager)
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.tiered_packager.crates")
                .withStyle(ChatFormatting.GOLD)).forGoggles(tooltip);
        return true;
    }
}
