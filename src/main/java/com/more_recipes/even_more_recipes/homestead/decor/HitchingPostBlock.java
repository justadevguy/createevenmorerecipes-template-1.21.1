package com.more_recipes.even_more_recipes.homestead.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Right-click to tether nearby horses/donkeys/mules within 4 blocks without needing a Lead.
 */
public class HitchingPostBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);

    public HitchingPostBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            var horses = level.getEntitiesOfClass(AbstractHorse.class, new AABB(pos).inflate(4.0));
            int count = 0;
            for (AbstractHorse h : horses) {
                h.getNavigation().stop();
                h.restrictTo(pos, 3);
                count++;
            }
            player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.hitching.tethered", count), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
