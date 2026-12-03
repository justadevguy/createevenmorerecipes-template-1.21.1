package com.more_recipes.even_more_recipes.compressed_kinetics.deployer;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.mixin.DeployerBlockEntityAccessor;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Create's deployer, {@value #SPEED_MULTIPLIER}x faster. On a belt or depot it applies its held item to the whole
 * stack at once ({@link BulkDeploying}), as far as the held item lasts.
 */
public class CompressedDeployerBlockEntity extends DeployerBlockEntity implements CompressedMachine {

    public static final int SPEED_MULTIPLIER = 2;

    public CompressedDeployerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Create registers the item handler for its own block entity type only. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<? extends DeployerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, context) -> {
            DeployerBlockEntityAccessor accessor = (DeployerBlockEntityAccessor) be;
            if (accessor.createevenmorerecipes$getInvHandler() == null)
                accessor.createevenmorerecipes$initHandler();
            return accessor.createevenmorerecipes$getInvHandler();
        });
    }

    @Override
    public boolean isCompressed() {
        return true;
    }

    @Override
    protected int getTimerSpeed() {
        return super.getTimerSpeed() * SPEED_MULTIPLIER;
    }

    /** Create's version returns zero unless the block is its own deployer, which stops the hand from reaching. */
    @Override
    protected Vec3 getMovementVector() {
        return Vec3.atLowerCornerOf(getBlockState().getValue(DirectionalKineticBlock.FACING).getNormal());
    }
}
