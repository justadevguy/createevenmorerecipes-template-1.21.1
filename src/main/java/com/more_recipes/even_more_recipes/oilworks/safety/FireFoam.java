package com.more_recipes.even_more_recipes.oilworks.safety;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidHazards;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Fire Foam hooks of the Sprinkler and Fire Hydrant (Infrastructure): with foam in the tank the reach grows
 * ({@link #SPRINKLER_BONUS} blocks for sprinklers, x{@link #HYDRANT_FACTOR} for the hydrant's cone), and the spray also
 * smothers flammable vapour ({@link VapourField}) and removes Oil Slick blocks.
 */
public final class FireFoam {
    public static final int SPRINKLER_BONUS = 3;
    public static final double HYDRANT_FACTOR = 1.5;

    private FireFoam() {}

    public static boolean isFoam(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        ExpansionFluid ef = FluidHazards.expansion(stack.getFluid());
        return ef != null && ef.id().equals("fire_foam");
    }

    /** Clears vapour in a cube of {@code radius} around {@code centre} and every Oil Slick block in it. */
    public static void smother(ServerLevel level, BlockPos centre, int radius) {
        VapourField.get(level).clearAround(centre, radius);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -radius; x <= radius; x++)
            for (int y = -radius; y <= radius; y++)
                for (int z = -radius; z <= radius; z++) {
                    p.set(centre.getX() + x, centre.getY() + y, centre.getZ() + z);
                    BlockState s = level.getBlockState(p);
                    if (s.getFluidState().isEmpty())
                        continue;
                    ExpansionFluid ef = FluidHazards.expansion(s.getFluidState().getType());
                    if (ef != null && ef.id().equals("oil_slick"))
                        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                }
    }
}
