package com.more_recipes.even_more_recipes.transport.chute;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.chute.SmartChuteBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Filtered Chute: Create's Smart Chute (filter slot, redstone stops it) at a metal tier's speed. */
public class TierSmartChuteBlock extends SmartChuteBlock {

    public final TransportTier tier;
    private final Supplier<? extends BlockEntityType<? extends ChuteBlockEntity>> type;

    public TierSmartChuteBlock(Properties properties, TransportTier tier, Supplier<? extends BlockEntityType<? extends ChuteBlockEntity>> type) {
        super(properties);
        this.tier = tier;
        this.type = type;
    }

    @Override
    public BlockEntityType<? extends ChuteBlockEntity> getBlockEntityType() {
        return type.get();
    }

    // Create's ChuteShapes only knows its own smart chute block; ours has no facing property.
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.block();
    }
}
