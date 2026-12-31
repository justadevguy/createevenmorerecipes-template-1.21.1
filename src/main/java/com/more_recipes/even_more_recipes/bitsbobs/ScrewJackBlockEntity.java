package com.more_recipes.even_more_recipes.bitsbobs;

import java.util.List;

import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's piston block entity under its own type, moving at half speed (one fine thread per block): every movement step
 * of Create's piston is scaled by {@link #SPEED_FACTOR}, including the sync term, so it behaves as a piston that is
 * simply slow. The block takes half the stress (registered in {@link BitsDrives#commonSetup}) and twice Create's poles
 * again (see {@code SteelMovers.maxPoles}).
 */
public class ScrewJackBlockEntity extends MechanicalPistonBlockEntity {

    /** Movement speed relative to Create's Mechanical Piston (copied into lang text and the guide). */
    public static final float SPEED_FACTOR = 0.5f;
    /** Stress relative to Create's Mechanical Piston (copied into lang text and the guide). */
    public static final float STRESS_FACTOR = 0.5f;

    public ScrewJackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public float getMovementSpeed() {
        return super.getMovementSpeed() * SPEED_FACTOR;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.screw_jack.goggles")
            .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        return true;
    }
}
