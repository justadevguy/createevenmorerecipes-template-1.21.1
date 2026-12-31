package com.more_recipes.even_more_recipes.water;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import com.more_recipes.even_more_recipes.util.device.KineticDeviceBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Fluid Expansion V chat 4: the Intensifier Pump and the Hydraulic Jack. */
public final class WaterPressure5 {
    public static final ResourceLocation PRESSURE_WATER =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "high_pressure_water");
    public static final DeferredBlock<JackRamBlock> JACK_RAM = CreateEvenMoreRecipes.BLOCKS.registerBlock("jack_ram", JackRamBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2).sound(SoundType.METAL).noOcclusion()
            .pushReaction(PushReaction.BLOCK));
    public static final BlockKit<KineticDeviceBlock<IntensifierPumpBlockEntity>, IntensifierPumpBlockEntity> INTENSIFIER_PUMP = pump();
    public static final BlockKit<DeviceBlock<HydraulicJackBlockEntity>, HydraulicJackBlockEntity> HYDRAULIC_JACK = jack();

    private static BlockKit<KineticDeviceBlock<IntensifierPumpBlockEntity>, IntensifierPumpBlockEntity> pump() {
        List<Supplier<BlockEntityType<IntensifierPumpBlockEntity>>> self = new ArrayList<>();
        BlockKit<KineticDeviceBlock<IntensifierPumpBlockEntity>, IntensifierPumpBlockEntity> kit = BlockKit
            .block("intensifier_pump", p -> new KineticDeviceBlock<>(p, IntensifierPumpBlockEntity.class, () -> self.get(0).get()),
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion())
            .<IntensifierPumpBlockEntity>entity(IntensifierPumpBlockEntity::new)
            .stress(16)
            .twins()
            .device()
            .tab();
        self.add(kit::type);
        return kit;
    }

    private static BlockKit<DeviceBlock<HydraulicJackBlockEntity>, HydraulicJackBlockEntity> jack() {
        List<Supplier<BlockEntityType<HydraulicJackBlockEntity>>> self = new ArrayList<>();
        BlockKit<DeviceBlock<HydraulicJackBlockEntity>, HydraulicJackBlockEntity> kit = BlockKit
            .block("hydraulic_jack", p -> new DeviceBlock<>(p, HydraulicJackBlockEntity.class, () -> self.get(0).get()),
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion())
            .<HydraulicJackBlockEntity>entity(HydraulicJackBlockEntity::new)
            .device()
            .tab();
        self.add(kit::type);
        return kit;
    }

    public static void init() {}

    private WaterPressure5() {}
}
