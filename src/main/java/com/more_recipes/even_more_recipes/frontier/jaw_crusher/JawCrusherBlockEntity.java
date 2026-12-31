package com.more_recipes.even_more_recipes.frontier.jaw_crusher;

import com.more_recipes.even_more_recipes.frontier.FrontierTier;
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
 * The Jaw Crusher: crushes stone, ore, bones and glowstone between a fixed and a swinging jaw. One input slot and a
 * nine-slot output buffer (arms, funnels and belts feed and empty it); everything else is the Workshop machine base.
 */
public class JawCrusherBlockEntity extends WorkshopMachineBlockEntity<JawCrushingRecipe> {

    /** Stress per RPM; the Compressed Jaw Crusher has 8x. */
    public static final double STRESS_IMPACT = 6;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 9);
    public static final MachineLayout CALLOY_LAYOUT = new MachineLayout(1, 12, 0, 0, 0, 4, 0);
    /** 18 output slots, up to 16 runs per cycle (and, from the flag, 2x speed). */
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    private final FrontierTier tier;

    public JawCrusherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, FrontierTier tier) {
        super(type, pos, state, tier.isCompressed(), switch (tier) {
            case BASE -> LAYOUT;
            case CALLOY -> CALLOY_LAYOUT;
            case COMPRESSED -> COMPRESSED_LAYOUT;
        });
        this.tier = tier;
    }

    @Override
    protected float speedMultiplier() {
        return tier.isCalloy() ? 1.5f : super.speedMultiplier();
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return JawCrushers.JAW_CRUSHING;
    }

    /** Stone chips fly out of the throat while it crushes. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(compressed ? 3 : 6) != 0)
            return;
        double x = worldPosition.getX() + 0.3 + random.nextDouble() * 0.4;
        double z = worldPosition.getZ() + 0.3 + random.nextDouble() * 0.4;
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
            x, worldPosition.getY() + 1.0, z, (random.nextDouble() - 0.5) * 0.1, 0.1, (random.nextDouble() - 0.5) * 0.1);
    }
}
