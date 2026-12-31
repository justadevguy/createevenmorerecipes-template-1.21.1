package com.more_recipes.even_more_recipes.fluids3.chem;

import com.more_recipes.even_more_recipes.fluids.reactor.ReactorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fluid Expansion III: the Titanium Chemical Reactor. A Chemical Reactor that also runs the recipes marked
 * {@code "titanium": true} (fluorine, superacids, R-22 / TFE) and works {@value #SPEED_BONUS}x as fast. Its tanks are lined, so
 * superacids don't hurt it (machine tanks never corrode; see FluidDecay).
 */
public class TitaniumReactorBlockEntity extends ReactorBlockEntity {

    public static final float SPEED_BONUS = 1.5f;

    public TitaniumReactorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    @Override
    protected boolean titanium() {
        return true;
    }

    @Override
    protected float speedBonus() {
        return SPEED_BONUS;
    }
}
