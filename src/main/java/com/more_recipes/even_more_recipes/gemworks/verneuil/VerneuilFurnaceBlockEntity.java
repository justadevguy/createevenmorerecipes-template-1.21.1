package com.more_recipes.even_more_recipes.gemworks.verneuil;

import com.more_recipes.even_more_recipes.gemworks.GemMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Verneuil (flame fusion) Furnace: alumina powder and a dopant fall through an oxy-hydrogen flame and melt onto a
 * seed, growing a ruby or sapphire boule. Needs an Ultra-heated burner (an Extreme Blaze Burner or an Oxy-Hydrogen
 * Burner) directly below. Layout: 2 input slots (alumina, dopant), 2 output slots, no tanks; 16 RPM or more.
 */
public class VerneuilFurnaceBlockEntity extends GemMachineBlockEntity<FlameFusionRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;
    public static final float MIN_RPM = 16;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 2).withMinRpm(MIN_RPM);

    public VerneuilFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, FlameFusion.TYPE, LAYOUT, SoundEvents.AMETHYST_CLUSTER_BREAK, ParticleTypes.FLAME);
    }
}
