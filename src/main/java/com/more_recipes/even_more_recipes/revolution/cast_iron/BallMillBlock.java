package com.more_recipes.even_more_recipes.revolution.cast_iron;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Cast Iron-tier Ball Mill: rotating drum loaded with Cast Iron or Steel Grinding Balls for high-throughput grinding.
 */
public class BallMillBlock extends ManualMachineBlock<BallMillBlockEntity> {

    public BallMillBlock(Properties properties) {
        super(properties, BallMillBlockEntity.class, () -> CastIronMachines.BALL_MILL.type().get());
    }
}
