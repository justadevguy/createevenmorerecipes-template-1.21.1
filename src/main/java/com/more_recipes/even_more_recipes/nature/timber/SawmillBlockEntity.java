package com.more_recipes.even_more_recipes.nature.timber;

import com.more_recipes.even_more_recipes.nature.bed.BedRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Sawmill: a shaft turns a circular saw over a log bed. One input slot (funnels, belts and arms insert logs), nine
 * output slots. Recipes: {@code sawmilling} ({@link BedRecipe}): a log makes 6 planks and Sawdust. Everything else is the
 * Workshop machine base. Organic (Verdant crystal, Byproduct Recovery apply to chanced results; none of the recipes have any).
 */
public class SawmillBlockEntity extends WorkshopMachineBlockEntity<BedRecipe> {

    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 9);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public SawmillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected boolean organic() {
        return true;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Sawmills.SAWMILLING;
    }

    /** Sawdust flies off the blade while it cuts. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(compressed ? 2 : 4) != 0)
            return;
        double x = worldPosition.getX() + 0.2 + random.nextDouble() * 0.6;
        double z = worldPosition.getZ() + 0.2 + random.nextDouble() * 0.6;
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_PLANKS.defaultBlockState()), x,
            worldPosition.getY() + 0.75, z, 0, 0.05, 0);
    }
}
