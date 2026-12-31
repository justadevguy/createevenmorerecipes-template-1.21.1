package com.more_recipes.even_more_recipes.compressed_kinetics.crusher;

import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Create's crushing wheel block entity under our own type, with the tier line in its goggles. */
public class CompressedCrushingWheelBlockEntity extends CrushingWheelBlockEntity implements CompressedMachine {

    public CompressedCrushingWheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean isCompressed() {
        return true;
    }

    @Override
    public CompressionTier compressionTier() {
        return CompressionTier.COMPRESSED;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        compressionTier().addGoggleLine(tooltip);
        return true;
    }
}
