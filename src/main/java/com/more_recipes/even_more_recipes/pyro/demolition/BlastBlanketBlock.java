package com.more_recipes.even_more_recipes.pyro.demolition;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * The Blast Blanket: a heavy, thin mat. Every explosion (vanilla, ours, modded) skips the blocks within
 * {@link Blasting#BLANKET_RADIUS} blocks of a blanket ({@link #onDetonate}); our own charges check it in {@link Blasting#carve}. The
 * blanket itself never breaks to a blast. It ignores explosions wider than {@link Blasting#MAX_SCAN} blocks.
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public class BlastBlanketBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);

    public BlastBlanketBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Takes the protected blocks out of the list of blocks an explosion is about to destroy. */
    @SubscribeEvent
    public static void onDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        List<BlockPos> affected = event.getAffectedBlocks();
        if (level.isClientSide || affected.isEmpty())
            return;
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE,
            maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : affected) {
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX());
            maxY = Math.max(maxY, pos.getY());
            maxZ = Math.max(maxZ, pos.getZ());
        }
        List<BlockPos> blankets = Blasting.blankets(level, new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        if (!blankets.isEmpty())
            affected.removeIf(pos -> Blasting.covered(blankets, pos));
    }
}
