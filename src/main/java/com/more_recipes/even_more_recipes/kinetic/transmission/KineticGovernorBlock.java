package com.more_recipes.even_more_recipes.kinetic.transmission;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Kinetic Governor: an inline block that slows its downstream side in steps (1, 3/4, 1/2, 1/4) to keep the network's
 * stress usage near a target. {@code THROTTLED} lights its lamp while it runs below full speed.
 */
public class KineticGovernorBlock extends TransmissionBlock {

    public static final BooleanProperty THROTTLED = BooleanProperty.create("throttled");

    public KineticGovernorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(THROTTLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(THROTTLED);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockEntityType<? extends TransmissionBlockEntity> getBlockEntityType() {
        return KineticTier.KINETIC_GOVERNOR_BE.get();
    }
}
