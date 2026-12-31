package com.more_recipes.even_more_recipes.fluids.power;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.GeneratedFluids;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import com.more_recipes.even_more_recipes.util.device.KineticDeviceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Oil Expansion chat 9: filling, selling and burning fuel. */
public final class FuelPower {

    /** Burn ticks per mB of Heavy Marine Diesel (Premium Gasoline gives 44). */
    public static final int MARINE_DIESEL_BURN_PER_MB = 56;

    public static final BlockKit<KineticDeviceBlock<DrumFillerBlockEntity>, DrumFillerBlockEntity> DRUM_FILLER =
        BlockKit.block("drum_filling_line", p -> new KineticDeviceBlock<>(p, DrumFillerBlockEntity.class,
                () -> FuelPower.DRUM_FILLER.type()), metal(MapColor.METAL))
            .entity(DrumFillerBlockEntity::new).stress(4).device().tab();

    public static final BlockKit<FillingStationBlock, FillingStationBlockEntity> FILLING_STATION =
        BlockKit.block("filling_station", p -> new FillingStationBlock(p, () -> FuelPower.FILLING_STATION.type()),
                metal(MapColor.COLOR_RED))
            .entity(FillingStationBlockEntity::new).device().tab();

    public static final BlockKit<DeviceBlock<EngineSumpBlockEntity>, EngineSumpBlockEntity> ENGINE_SUMP =
        BlockKit.block("engine_sump", p -> new DeviceBlock<>(p, EngineSumpBlockEntity.class,
                () -> FuelPower.ENGINE_SUMP.type()), metal(MapColor.COLOR_BROWN))
            .entity(EngineSumpBlockEntity::new).device().tab();

    private FuelPower() {}

    private static BlockBehaviour.Properties metal(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion();
    }

    public static void init() {}

    public static void commonSetup() {
        CombustionFluidFuel.register(GeneratedFluids.HEAVY_MARINE_DIESEL.source(), MARINE_DIESEL_BURN_PER_MB, false);
    }
}
