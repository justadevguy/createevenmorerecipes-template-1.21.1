package com.more_recipes.even_more_recipes.devicekit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import com.more_recipes.even_more_recipes.util.device.KineticDevice;
import com.more_recipes.even_more_recipes.util.device.KineticDeviceBlock;
import com.more_recipes.even_more_recipes.util.device.SmartDevice;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.BlockEntityFactory;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

/** One-off devices of tools/tables/devices_table.py: registration and the shared shaft renderer. */
public final class DeviceKit {

    private static final List<BlockKit<?, ?>> TURNING = new ArrayList<>();

    private DeviceKit() {}

    /** A device with a shaft. {@code shaft}: draw the plain shaft (false when the device has a renderer of its own). */
    public static <BE extends KineticDevice> BlockKit<KineticDeviceBlock<BE>, BE> kinetic(String id, Class<BE> type,
            BlockEntityFactory<BE> factory, MapColor colour, double stress, boolean tiers, boolean shaft) {
        List<Supplier<BlockEntityType<BE>>> self = new ArrayList<>(1);
        BlockKit<KineticDeviceBlock<BE>, BE> kit = BlockKit
            .block(id, p -> new KineticDeviceBlock<>(p, type, () -> self.get(0).get()), properties(colour))
            .<BE>entity(factory)
            .stress(stress);
        if (tiers)
            kit.twins();
        kit.device().tab();
        self.add(kit::type);
        if (shaft)
            TURNING.add(kit);
        return kit;
    }

    /** A device without a shaft. */
    public static <BE extends SmartDevice> BlockKit<DeviceBlock<BE>, BE> still(String id, Class<BE> type,
            BlockEntityFactory<BE> factory, MapColor colour, boolean tiers) {
        List<Supplier<BlockEntityType<BE>>> self = new ArrayList<>(1);
        BlockKit<DeviceBlock<BE>, BE> kit = BlockKit
            .block(id, p -> new DeviceBlock<>(p, type, () -> self.get(0).get()), properties(colour))
            .<BE>entity(factory);
        if (tiers)
            kit.twins();
        kit.device().tab();
        self.add(kit::type);
        return kit;
    }

    /** A device that only converts or lifts fluid, with no Java of its own. */
    public static BlockKit<KineticDeviceBlock<FluidDeviceBlockEntity>, FluidDeviceBlockEntity> fluid(String id, FluidDeviceSpec spec,
            MapColor colour, boolean tiers) {
        return kinetic(id, FluidDeviceBlockEntity.class, (type, pos, state) -> new FluidDeviceBlockEntity(type, pos, state, spec),
            colour, spec.stress, tiers, true);
    }

    private static net.minecraft.world.level.block.state.BlockBehaviour.Properties properties(MapColor colour) {
        return WorkshopMachines.properties(colour).requiresCorrectToolForDrops();
    }

    public static List<BlockKit<?, ?>> turning() {
        return TURNING;
    }

    public static void init() {
        GeneratedDevices.init();
    }
}
