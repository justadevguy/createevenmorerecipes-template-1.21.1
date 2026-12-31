package com.more_recipes.even_more_recipes.gemworks.lapidary;

import com.more_recipes.even_more_recipes.gemworks.GemMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Lapidary Bench: a gem and Industrial Diamond Grit are turned against a grinding wheel into a Cabochon, a
 * Brilliant or a Flawless Brilliant (always 1:1). Brass tier, no heater needed (every recipe's heat is none, so the
 * heat reading of the shared base never blocks it). Layout: 2 input slots (stone, grit), 2 output slots, no tanks.
 */
public class LapidaryBenchBlockEntity extends GemMachineBlockEntity<FacetingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 6;
    public static final float MIN_RPM = 16;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 2).withMinRpm(MIN_RPM);

    public LapidaryBenchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, Faceting.TYPE, LAYOUT, SoundEvents.GRINDSTONE_USE, ParticleTypes.CRIT);
    }
}
