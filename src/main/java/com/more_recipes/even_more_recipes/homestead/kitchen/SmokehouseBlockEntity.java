package com.more_recipes.even_more_recipes.homestead.kitchen;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SmokehouseBlockEntity extends WorkshopMachineBlockEntity<HomesteadSmokingRecipe> {

    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 4);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public SmokehouseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return HomesteadKitchen.HOMESTEAD_SMOKING;
    }

    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null) return;
        RandomSource random = level.random;
        if (random.nextInt(4) != 0) return;
        level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
            worldPosition.getX() + 0.5,
            worldPosition.getY() + 1.05,
            worldPosition.getZ() + 0.5,
            0, 0.04, 0);
    }
}
