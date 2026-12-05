package com.more_recipes.even_more_recipes.kinetic.movers;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/**
 * Create's Mechanical Piston in steel: it moves its contraption twice as fast for the same RPM and takes twice as many
 * extension poles. It reuses Create's poles and head; the piston block never leaves the world while extended, so
 * disassembly finds it again by position (Create's {@code isPiston} / {@code isStickyPiston} are widened by
 * {@code MechanicalPistonBlockSteelMixin}).
 */
public class SteelMechanicalPistonBlock extends MechanicalPistonBlock {

    public SteelMechanicalPistonBlock(Properties properties, boolean sticky) {
        super(properties, sticky);
    }

    public boolean isSticky() {
        return isSticky;
    }

    @Override
    public BlockEntityType<? extends MechanicalPistonBlockEntity> getBlockEntityType() {
        return SteelMovers.STEEL_MECHANICAL_PISTON_BE.get();
    }

    /** Slime on the face of a retracted steel piston makes it a Sticky Steel piston (Create's would make Create's). */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(Tags.Items.SLIMEBALLS) || !player.mayBuild() || player.isShiftKeyDown() || isSticky
            || state.getValue(STATE) != PistonState.RETRACTED)
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        Direction direction = state.getValue(FACING);
        if (hitResult.getDirection() != direction)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide) {
            Vec3 vec = hitResult.getLocation();
            level.addParticle(ParticleTypes.ITEM_SLIME, vec.x, vec.y, vec.z, 0, 0, 0);
            return ItemInteractionResult.SUCCESS;
        }
        AllSoundEvents.SLIME_ADDED.playOnServer(level, pos, .5f, 1);
        if (!player.isCreative())
            stack.shrink(1);
        level.setBlockAndUpdate(pos, SteelMovers.STICKY_STEEL_MECHANICAL_PISTON.get().defaultBlockState()
            .setValue(FACING, direction)
            .setValue(AXIS_ALONG_FIRST_COORDINATE, state.getValue(AXIS_ALONG_FIRST_COORDINATE)));
        return ItemInteractionResult.SUCCESS;
    }
}
