package com.more_recipes.even_more_recipes.nature.farm;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Nature stage 2 (Farming): the shaft-driven area machines, each in a base and a Compressed version (separate blocks and
 * block entity types): Crop Harvester, Crop Planter, Tree Planter, Cane Cutter, Fertilizer Spreader, Irrigation Pump. They
 * share {@link CropAreaBlock} and {@link CropAreaBlockEntity}. Guide: {@code guide/systems/nature.md}.
 */
public final class CropMachines {

    /** Builds a block entity of one of the area machines. */
    @FunctionalInterface
    private interface Factory<BE extends CropAreaBlockEntity> {
        BE create(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed);
    }

    /** Both tiers of one machine. */
    public record Pair<BE extends CropAreaBlockEntity>(Machine<CropAreaBlock<BE>, BE> base, Machine<CropAreaBlock<BE>, BE> compressed) {}

    private static final List<Pair<?>> ALL = new ArrayList<>();

    public static final Pair<CropHarvesterBlockEntity> HARVESTER = pair("crop_harvester", CropHarvesterBlockEntity.class,
        CropHarvesterBlockEntity::new, MapColor.COLOR_YELLOW);
    public static final Pair<CropPlanterBlockEntity> PLANTER = pair("crop_planter", CropPlanterBlockEntity.class,
        CropPlanterBlockEntity::new, MapColor.COLOR_GREEN);
    public static final Pair<TreePlanterBlockEntity> TREE_PLANTER = pair("tree_planter", TreePlanterBlockEntity.class,
        TreePlanterBlockEntity::new, MapColor.PLANT);
    public static final Pair<CaneCutterBlockEntity> CANE_CUTTER = pair("cane_cutter", CaneCutterBlockEntity.class,
        CaneCutterBlockEntity::new, MapColor.COLOR_LIGHT_GREEN);
    public static final Pair<FertilizerSpreaderBlockEntity> SPREADER = pair("fertilizer_spreader",
        FertilizerSpreaderBlockEntity.class, FertilizerSpreaderBlockEntity::new, MapColor.COLOR_BROWN);
    public static final Pair<AnimalBreederBlockEntity> BREEDER = pair("animal_breeder", AnimalBreederBlockEntity.class,
        AnimalBreederBlockEntity::new, MapColor.COLOR_ORANGE);
    public static final Pair<MilkerBlockEntity> MILKER = pair("milker", MilkerBlockEntity.class, MilkerBlockEntity::new, MapColor.SNOW);
    public static final Pair<ShearerBlockEntity> SHEARER = pair("shearer", ShearerBlockEntity.class, ShearerBlockEntity::new,
        MapColor.COLOR_LIGHT_GRAY);
    public static final Pair<EggCollectorBlockEntity> EGG_COLLECTOR = pair("egg_collector", EggCollectorBlockEntity.class,
        EggCollectorBlockEntity::new, MapColor.SAND);
    public static final Pair<ApiaryBlockEntity> APIARY = pair("apiary", ApiaryBlockEntity.class, ApiaryBlockEntity::new, MapColor.GOLD);
    public static final Pair<IrrigationPumpBlockEntity> PUMP = pair("irrigation_pump", IrrigationPumpBlockEntity.class,
        IrrigationPumpBlockEntity::new, MapColor.COLOR_LIGHT_BLUE);

    private CropMachines() {}

    private static <BE extends CropAreaBlockEntity> Pair<BE> pair(String id, Class<BE> beClass, Factory<BE> factory, MapColor colour) {
        Pair<BE>[] self = new Pair[1];
        Machine<CropAreaBlock<BE>, BE> base = WorkshopMachines.register(id,
            props -> new CropAreaBlock<>(props, beClass, () -> self[0].base().type().get()),
            (type, pos, state) -> factory.create(type, pos, state, false), WorkshopMachines.properties(colour));
        Machine<CropAreaBlock<BE>, BE> compressed = WorkshopMachines.register("compressed_" + id,
            props -> new CropAreaBlock<>(props, beClass, () -> self[0].compressed().type().get()),
            (type, pos, state) -> factory.create(type, pos, state, true), WorkshopMachines.properties(colour));
        self[0] = new Pair<>(base, compressed);
        ALL.add(self[0]);
        return self[0];
    }

    /** Called from {@code Nature.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM, 32 when Compressed. */
    public static void commonSetup() {
        for (Pair<?> pair : ALL) {
            WorkshopMachines.stress(pair.base().block(), CropAreaBlockEntity.STRESS_IMPACT, false);
            WorkshopMachines.stress(pair.compressed().block(), CropAreaBlockEntity.STRESS_IMPACT, true);
        }
    }

    /** Item handlers: Harvester and Cutter let items out, the Planters and Spreader take items in; never from below. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Pair<?> pair : ALL)
            for (Machine machine : List.of(pair.base(), pair.compressed()))
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, (BlockEntityType<CropAreaBlockEntity>) machine.type().get(),
                    (be, side) -> side == Direction.DOWN ? null : be.handler());
        for (Pair<?> pair : ALL)
            for (Machine machine : List.of(pair.base(), pair.compressed()))
                event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, (BlockEntityType<CropAreaBlockEntity>) machine.type().get(),
                    (be, side) -> side == Direction.DOWN ? null : be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Pair<?> pair : ALL) {
            items.add(pair.base().stack());
            items.add(pair.compressed().stack());
        }
        return items;
    }

    /** Every machine id, base then Compressed, in tab order (for generators and checks). */
    public static List<String> ids() {
        List<String> ids = new ArrayList<>();
        for (Pair<?> pair : ALL) {
            ids.add(pair.base().block().getId().getPath());
            ids.add(pair.compressed().block().getId().getPath());
        }
        return ids;
    }
}
