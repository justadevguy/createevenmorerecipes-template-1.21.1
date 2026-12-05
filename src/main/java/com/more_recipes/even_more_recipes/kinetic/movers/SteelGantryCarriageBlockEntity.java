package com.more_recipes.even_more_recipes.kinetic.movers;

import java.util.List;

import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's gantry carriage block entity under our own type (for the steel pinion's renderer and visual). The speed-up
 * happens on the moving contraption: {@code GantryContraptionEntitySteelMixin} doubles the shaft's pinion speed for a
 * contraption whose anchor is a Steel Gantry Carriage, and takes each tick's move in two collision-checked halves.
 */
public class SteelGantryCarriageBlockEntity extends GantryCarriageBlockEntity {

    public SteelGantryCarriageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.steel_movers.double_travel_speed")
            .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        return true;
    }
}
