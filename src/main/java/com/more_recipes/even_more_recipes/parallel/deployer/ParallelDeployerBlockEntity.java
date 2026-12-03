package com.more_recipes.even_more_recipes.parallel.deployer;

import com.more_recipes.even_more_recipes.mixin.DeployerBlockEntityAccessor;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Create's deployer acting on three lanes per stroke, with one held item.
 * <ul>
 * <li>Belts and depots under the side lanes reach it through the side parts, and Create's belt callbacks apply the
 * held item to each lane's item (one held item or one point of durability per lane).</li>
 * <li>Blocks and entities in front of each lane: {@code ParallelDeployerActivateMixin} repeats Create's
 * {@code DeployerHandler.activate} for the side lanes.</li>
 * </ul>
 */
public class ParallelDeployerBlockEntity extends DeployerBlockEntity {

    public ParallelDeployerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Create registers the deployer's item handler for its own block entity type only. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<ParallelDeployerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, context) -> {
            DeployerBlockEntityAccessor accessor = (DeployerBlockEntityAccessor) be;
            if (accessor.createevenmorerecipes$getInvHandler() == null)
                accessor.createevenmorerecipes$initHandler();
            return accessor.createevenmorerecipes$getInvHandler();
        });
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
