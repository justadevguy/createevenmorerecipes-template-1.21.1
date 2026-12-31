package com.more_recipes.even_more_recipes.water;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Fluid Expansion V chat 1: the Drinking Fountain and the Water Cooler. */
public final class Water5 {
    public static final BlockKit<DeviceBlock<FountainBlockEntity>, FountainBlockEntity> DRINKING_FOUNTAIN = fountain("drinking_fountain", false);
    public static final BlockKit<DeviceBlock<FountainBlockEntity>, FountainBlockEntity> WATER_COOLER = fountain("water_cooler", true);

    private static BlockKit<DeviceBlock<FountainBlockEntity>, FountainBlockEntity> fountain(String id, boolean cooler) {
        List<Supplier<BlockEntityType<FountainBlockEntity>>> self = new ArrayList<>();
        BlockKit<DeviceBlock<FountainBlockEntity>, FountainBlockEntity> kit = BlockKit
            .block(id, props -> (DeviceBlock<FountainBlockEntity>) new FountainBlock(props, () -> self.get(0).get()),
                BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).noOcclusion())
            .<FountainBlockEntity>entity((type, pos, state) -> new FountainBlockEntity(type, pos, state, cooler))
            .device()
            .tab();
        self.add(kit::type);
        return kit;
    }

    public static void init() {}

    private Water5() {}
}
