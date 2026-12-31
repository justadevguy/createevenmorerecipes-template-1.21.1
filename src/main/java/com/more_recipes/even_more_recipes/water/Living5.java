package com.more_recipes.even_more_recipes.water;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import com.more_recipes.even_more_recipes.util.device.KineticDeviceBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Fluid Expansion V chat 5: the Diving Air Pump, District Radiator, Snow Gun and Item Flume. */
public final class Living5 {
    public static final BlockKit<KineticDeviceBlock<AirPumpBlockEntity>, AirPumpBlockEntity> AIR_PUMP = airPump();
    public static final BlockKit<DistrictRadiatorBlock, DistrictRadiatorBlockEntity> DISTRICT_RADIATOR = radiator();
    public static final BlockKit<SnowGunBlock, SnowGunBlockEntity> SNOW_GUN = snowGun();
    public static final DeferredBlock<ItemFlumeBlock> ITEM_FLUME = CreateEvenMoreRecipes.BLOCKS.registerBlock("item_flume",
        ItemFlumeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2).sound(SoundType.COPPER)
            .noOcclusion());
    public static final DeferredItem<BlockItem> ITEM_FLUME_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ITEM_FLUME);

    private static BlockKit<KineticDeviceBlock<AirPumpBlockEntity>, AirPumpBlockEntity> airPump() {
        List<Supplier<BlockEntityType<AirPumpBlockEntity>>> self = new ArrayList<>();
        BlockKit<KineticDeviceBlock<AirPumpBlockEntity>, AirPumpBlockEntity> kit = BlockKit
            .block("diving_air_pump", p -> new KineticDeviceBlock<>(p, AirPumpBlockEntity.class, () -> self.get(0).get()),
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion())
            .<AirPumpBlockEntity>entity(AirPumpBlockEntity::new)
            .stress(8)
            .device()
            .tab();
        self.add(kit::type);
        return kit;
    }

    private static BlockKit<DistrictRadiatorBlock, DistrictRadiatorBlockEntity> radiator() {
        List<Supplier<BlockEntityType<DistrictRadiatorBlockEntity>>> self = new ArrayList<>();
        BlockKit<DistrictRadiatorBlock, DistrictRadiatorBlockEntity> kit = BlockKit
            .block("district_radiator", p -> new DistrictRadiatorBlock(p, () -> self.get(0).get()),
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion())
            .<DistrictRadiatorBlockEntity>entity(DistrictRadiatorBlockEntity::new)
            .device()
            .tab();
        self.add(kit::type);
        return kit;
    }

    private static BlockKit<SnowGunBlock, SnowGunBlockEntity> snowGun() {
        List<Supplier<BlockEntityType<SnowGunBlockEntity>>> self = new ArrayList<>();
        BlockKit<SnowGunBlock, SnowGunBlockEntity> kit = BlockKit
            .block("snow_gun", p -> new SnowGunBlock(p, () -> self.get(0).get()),
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion())
            .<SnowGunBlockEntity>entity(SnowGunBlockEntity::new)
            .device()
            .tab();
        self.add(kit::type);
        return kit;
    }

    public static void init() {}

    private Living5() {}
}
