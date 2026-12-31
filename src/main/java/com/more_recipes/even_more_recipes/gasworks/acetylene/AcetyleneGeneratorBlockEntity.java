package com.more_recipes.even_more_recipes.gasworks.acetylene;

import com.more_recipes.even_more_recipes.gemworks.GemMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Acetylene Generator: drips water onto Calcium Carbide. 2000 mB water tank, two 2000 mB output tanks. 8 RPM. */
public class AcetyleneGeneratorBlockEntity extends GemMachineBlockEntity<AcetyleneRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final int TANK_CAPACITY = 2000;
    public static final float MIN_RPM = 8;
    public static final MachineLayout LAYOUT =
        MachineLayout.items(1, 1).withInputTank(TANK_CAPACITY).withOutputTanks(2, TANK_CAPACITY).withMinRpm(MIN_RPM);

    public AcetyleneGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, Acetylene.ACETYLENE_GENERATION, LAYOUT, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE,
            ParticleTypes.BUBBLE_POP);
    }
}
