package com.more_recipes.even_more_recipes.logistics2.cannon;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Package Cannon / Heavy Package Cannon: a mortar on a shaft from below, loaded with packages from its sides (funnels,
 * a Tube Port, a Frogport's automation, hoppers). A wrench click shows its arcs to the Landing Nets in range instead of
 * turning it. See {@link PackageCannonBlockEntity}.
 */
public class PackageCannonBlock extends KineticBlock implements IBE<PackageCannonBlockEntity> {

    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(3, 8, 3, 13, 16, 13));

    private final CannonTier tier;

    public PackageCannonBlock(Properties properties, CannonTier tier) {
        super(properties);
        this.tier = tier;
    }

    public CannonTier tier() {
        return tier;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide && context.getPlayer() instanceof ServerPlayer player)
            withBlockEntityDo(level, context.getClickedPos(), cannon -> cannon.showArcs(player));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: how full its load is. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(PackageCannonBlockEntity::comparatorOutput).orElse(0);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<PackageCannonBlockEntity> getBlockEntityClass() {
        return PackageCannonBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PackageCannonBlockEntity> getBlockEntityType() {
        return PackageCannons.CANNONS.get(tier).type().get();
    }
}
