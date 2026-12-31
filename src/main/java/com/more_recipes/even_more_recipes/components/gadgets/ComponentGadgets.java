package com.more_recipes.even_more_recipes.components.gadgets;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Small Items chat 4: the consumers of the component parts. Handheld readers (Multimeter, Infrared Thermometer, Pressure Probe,
 * Laser Rangefinder, Gyro Compass), the One-Way Valve and the Fibre Light Pipe; the Servo and Governor Kits are Machine Upgrades
 * (`hardware/upgrade/`). Assets and recipes: `tools/components/gen_gadgets.py`. See `guide/systems/components.md`.
 */
public final class ComponentGadgets {

    public static final DeferredItem<MultimeterItem> MULTIMETER =
        CreateEvenMoreRecipes.ITEMS.registerItem("multimeter", MultimeterItem::new);
    public static final DeferredItem<InfraredThermometerItem> INFRARED_THERMOMETER =
        CreateEvenMoreRecipes.ITEMS.registerItem("infrared_thermometer", InfraredThermometerItem::new);
    public static final DeferredItem<PressureProbeItem> PRESSURE_PROBE =
        CreateEvenMoreRecipes.ITEMS.registerItem("pressure_probe", PressureProbeItem::new);
    public static final DeferredItem<LaserRangefinderItem> LASER_RANGEFINDER =
        CreateEvenMoreRecipes.ITEMS.registerItem("laser_rangefinder", LaserRangefinderItem::new);
    public static final DeferredItem<GyroCompassItem> GYRO_COMPASS =
        CreateEvenMoreRecipes.ITEMS.registerItem("gyro_compass", GyroCompassItem::new);

    public static final DeferredBlock<OneWayValveBlock> ONE_WAY_VALVE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "one_way_valve", OneWayValveBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.COPPER).strength(2.0f, 6.0f).noOcclusion());
    public static final DeferredItem<BlockItem> ONE_WAY_VALVE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ONE_WAY_VALVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OneWayValveBlockEntity>> ONE_WAY_VALVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("one_way_valve",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new OneWayValveBlockEntity(ComponentGadgets.ONE_WAY_VALVE_BE.get(), pos, state),
                ONE_WAY_VALVE.get()).build(null));

    public static final DeferredBlock<FibreLightPipeBlock> FIBRE_LIGHT_PIPE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fibre_light_pipe", FibreLightPipeBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.GLASS).strength(0.3f)
            .noOcclusion().lightLevel(state -> state.getValue(FibreLightPipeBlock.LEVEL)));
    public static final DeferredItem<BlockItem> FIBRE_LIGHT_PIPE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIBRE_LIGHT_PIPE);

    private ComponentGadgets() {}

    /** Loading the class registers everything above; also hooks the right-click listener (called from {@code Components.init}). */
    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, ComponentGadgets::onRightClickBlock);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ONE_WAY_VALVE_BE.get(), (be, side) -> be.handler(side));
    }

    /** Beats every block's own use (menus included) for the readers, so they read machines too; sneak does not matter. */
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Item item = event.getItemStack().getItem();
        if (!(item instanceof GadgetItem gadget) || event.getEntity().isSpectator())
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getLevel().isClientSide)
            return;
        if (event.getEntity().getCooldowns().isOnCooldown(gadget))
            return;
        if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel level) {
            player.getCooldowns().addCooldown(gadget, GadgetItem.COOLDOWN);
            gadget.readBlock(player, level, event.getPos(), event.getFace(), level.getBlockState(event.getPos()));
        }
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(MULTIMETER.toStack());
        items.add(INFRARED_THERMOMETER.toStack());
        items.add(PRESSURE_PROBE.toStack());
        items.add(LASER_RANGEFINDER.toStack());
        items.add(GYRO_COMPASS.toStack());
        items.add(ONE_WAY_VALVE_ITEM.toStack());
        items.add(FIBRE_LIGHT_PIPE_ITEM.toStack());
        return items;
    }
}
