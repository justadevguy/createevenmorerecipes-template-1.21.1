package com.more_recipes.even_more_recipes.travel.rope;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The bigger Drive Station: twice the carriers on a line twice as long, at twice the stress. */
public class CompressedRopewayDriveBlock extends RopewayDriveBlock {

    public static final int MAX_CARS = 32;
    public static final int MAX_SPANS = 64;

    public CompressedRopewayDriveBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends RopewayDriveBlockEntity> getBlockEntityType() {
        return Ropeways.COMPRESSED_DRIVE_BE.get();
    }
}
