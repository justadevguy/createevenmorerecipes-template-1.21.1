package com.more_recipes.even_more_recipes.gemworks.cvd;

import com.more_recipes.even_more_recipes.gemworks.GemMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The CVD (chemical vapour deposition) Reactor: a Diamond Seed Plate in a hot CVD Feed Gas grows into a rough lab
 * diamond, rarely a flawless one. Layout: 1 seed slot, 2 output slots, a 2000 mB fill-only tank. 16 RPM or more.
 */
public class CvdReactorBlockEntity extends GemMachineBlockEntity<CvdGrowingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 6;
    public static final int TANK_CAPACITY = 2000;
    public static final int SEED_SLOT = 0;
    public static final float MIN_RPM = 16;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 2).withInputTank(TANK_CAPACITY).withMinRpm(MIN_RPM);

    public CvdReactorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CvdGrowing.TYPE, LAYOUT, SoundEvents.AMETHYST_BLOCK_CHIME, ParticleTypes.ELECTRIC_SPARK);
    }
}
