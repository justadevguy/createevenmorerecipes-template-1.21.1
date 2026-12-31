package com.more_recipes.even_more_recipes.industry5;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Industry V chat 2: the Line Shaft, the Drop Pulley and the Warning Beacons. */
public final class Industry5 {

    public static final BlockKit<LineShaftBlock, KineticBlockEntity> LINE_SHAFT =
        BlockKit.block("line_shaft", LineShaftBlock::new, properties())
            .entity(Industry5::shaftEntity)
            .tab();

    public static final BlockKit<DropPulleyBlock, DropPulleyBlockEntity> DROP_PULLEY =
        BlockKit.block("drop_pulley", DropPulleyBlock::new, properties())
            .entity(DropPulleyBlockEntity::new)
            .tab();

    private static final List<DeferredItem<BlockItem>> BEACONS = new ArrayList<>();

    static {
        beacon("amber_warning_beacon", MapColor.COLOR_ORANGE);
        beacon("red_warning_beacon", MapColor.COLOR_RED);
    }

    private Industry5() {}

    private static KineticBlockEntity shaftEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        return new KineticBlockEntity(type, pos, state);
    }

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3f, 6f).sound(SoundType.METAL)
            .noOcclusion().requiresCorrectToolForDrops();
    }

    private static void beacon(String id, MapColor colour) {
        DeferredBlock<WarningBeaconBlock> block = CreateEvenMoreRecipes.BLOCKS.register(id,
            () -> new WarningBeaconBlock(BlockBehaviour.Properties.of().mapColor(colour).strength(1.5f, 6f)
                .sound(SoundType.METAL).noOcclusion()
                .lightLevel(state -> state.getValue(WarningBeaconBlock.LIT) ? 14 : 0)));
        BEACONS.add(CreateEvenMoreRecipes.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties())));
    }

    /** Loading the class registers everything above. */
    public static void init() {
        Rotors.init();
    }

    public static void tabItems(List<ItemStack> items) {
        BEACONS.forEach(item -> items.add(item.toStack()));
        Rotors.tabItems(items);
    }
}
