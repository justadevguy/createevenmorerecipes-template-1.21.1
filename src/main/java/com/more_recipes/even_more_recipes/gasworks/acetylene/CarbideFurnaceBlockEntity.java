package com.more_recipes.even_more_recipes.gasworks.acetylene;

import com.more_recipes.even_more_recipes.gemworks.GemMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Carbide Furnace: limestone and coke become Calcium Carbide over a Superheated burner. 32 RPM or more. */
public class CarbideFurnaceBlockEntity extends GemMachineBlockEntity<CarbideSmeltingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;
    public static final float MIN_RPM = 32;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 2).withMinRpm(MIN_RPM);

    public CarbideFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, Acetylene.CARBIDE_SMELTING, LAYOUT, SoundEvents.FIRE_EXTINGUISH, ParticleTypes.FLAME);
    }
}
