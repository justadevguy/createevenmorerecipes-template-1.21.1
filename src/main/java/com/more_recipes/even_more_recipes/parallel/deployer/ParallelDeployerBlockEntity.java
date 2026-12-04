package com.more_recipes.even_more_recipes.parallel.deployer;

import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.deployer.CompressedDeployerBlockEntity;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Create's deployer acting on three lanes per stroke, with one held item.
 * <ul>
 * <li>Belts and depots under the side lanes reach it through the side parts, and Create's belt callbacks apply the
 * held item to each lane's item (one held item or one point of durability per lane).</li>
 * <li>Blocks and entities in front of each lane: {@code ParallelDeployerActivateMixin} repeats Create's
 * {@code DeployerHandler.activate} for the side lanes.</li>
 * </ul>
 * The Compressed Parallel Deployer is this class under its own type: it moves at the Compressed Deployer's speed, and
 * on every belt or depot lane applies the held item to the whole stack ({@code BulkDeploying}). One held item serves
 * all lanes, so the first lane can use it up.
 */
public class ParallelDeployerBlockEntity extends DeployerBlockEntity implements CompressedMachine {

    private final ParallelTier tier;

    public ParallelDeployerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }

    @Override
    public boolean isCompressed() {
        return tier.compressed();
    }

    public ParallelTier tier() {
        return tier;
    }

    /** Create registers the deployer's item handler for its own block entity type only. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<ParallelDeployerBlockEntity> type) {
        CompressedDeployerBlockEntity.registerCapabilities(event, type);
    }

    @Override
    protected int getTimerSpeed() {
        return tier.compressed() ? super.getTimerSpeed() * CompressedDeployerBlockEntity.SPEED_MULTIPLIER : super.getTimerSpeed();
    }

    /** Create's version returns zero unless the block is its own deployer, which stops the hand from reaching. */
    @Override
    protected Vec3 getMovementVector() {
        return Vec3.atLowerCornerOf(getBlockState().getValue(DirectionalKineticBlock.FACING).getNormal());
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().inflate(1);
    }
}
