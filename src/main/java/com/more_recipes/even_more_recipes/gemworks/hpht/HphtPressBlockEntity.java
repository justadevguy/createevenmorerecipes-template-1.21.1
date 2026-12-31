package com.more_recipes.even_more_recipes.gemworks.hpht;

import com.more_recipes.even_more_recipes.gemworks.GemMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The HPHT (high pressure, high temperature) Press: graphite and a solvent metal nugget are squeezed between two
 * anvils on a heater into industrial diamond grit (an abrasive, never a gem). Needs 32 RPM or more.
 * Layout: 2 input slots (graphite, nugget), 4 output slots, no tanks.
 */
public class HphtPressBlockEntity extends GemMachineBlockEntity<HphtPressingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 10;
    public static final float MIN_RPM = 32;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 4).withMinRpm(MIN_RPM);

    public HphtPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, HphtPressing.TYPE, LAYOUT, SoundEvents.ANVIL_LAND, ParticleTypes.SMOKE);
    }
}
