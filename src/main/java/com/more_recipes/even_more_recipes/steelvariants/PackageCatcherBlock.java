package com.more_recipes.even_more_recipes.steelvariants;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import com.simibubi.create.content.logistics.box.PackageEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A low cushion: packages that touch it are stored, and falling onto it does not hurt. */
public class PackageCatcherBlock extends DeviceBlock<PackageCatcherBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    public PackageCatcherBlock(Properties properties, Supplier<BlockEntityType<? extends PackageCatcherBlockEntity>> type) {
        super(properties, PackageCatcherBlockEntity.class, type);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        // cushioned: no fall damage
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof PackageEntity pkg && pkg.isAlive())
            withBlockEntityDo(level, pos, be -> be.catchPackage(pkg));
    }
}
