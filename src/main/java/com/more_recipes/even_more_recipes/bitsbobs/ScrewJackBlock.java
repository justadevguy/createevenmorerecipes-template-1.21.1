package com.more_recipes.even_more_recipes.bitsbobs;

import com.more_recipes.even_more_recipes.kinetic.movers.SteelMechanicalPistonBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.Tags;

/**
 * The Screw Jack: a Steel Mechanical Piston that moves {@value ScrewJackBlockEntity#SPEED_FACTOR}x as fast for
 * {@value ScrewJackBlockEntity#STRESS_FACTOR}x the stress and reaches {@value BitsDrives#JACK_REACH}x as many extension
 * poles as Create's piston (a long, slow, cheap lift). It extends the Steel piston block so every piston check Create
 * makes (assembly, poles, breaking) already accepts it through {@code MechanicalPistonBlockSteelMixin}; there is no sticky version.
 */
public class ScrewJackBlock extends SteelMechanicalPistonBlock {

    public ScrewJackBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public BlockEntityType<? extends MechanicalPistonBlockEntity> getBlockEntityType() {
        return BitsDrives.SCREW_JACK_BE.get();
    }

    /** Slime does not make a Sticky Screw Jack (the Steel piston's slime upgrade would build a Steel piston). */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Tags.Items.SLIMEBALLS))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
}
