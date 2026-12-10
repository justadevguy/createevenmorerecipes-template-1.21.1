package com.more_recipes.even_more_recipes.drivetrain.stage1;

import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Kinetic block entity for Wooden Shafts and Wooden Cogwheels. Enforces the 64 RPM cap on server ticks
 * (never during Create's propagation walk) by popping the block into drops with wood splinter particles.
 */
public class WoodenKineticBlockEntity extends BracketedKineticBlockEntity {

    public static final float MAX_RPM = 64f;

    public WoodenKineticBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (Math.abs(getSpeed()) > MAX_RPM) {
            BlockState state = getBlockState();
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    12, 0.25, 0.25, 0.25, 0.08);
            }
            level.playSound(null, worldPosition, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.0f, 0.9f);
            level.destroyBlock(worldPosition, true);
        }
    }
}
