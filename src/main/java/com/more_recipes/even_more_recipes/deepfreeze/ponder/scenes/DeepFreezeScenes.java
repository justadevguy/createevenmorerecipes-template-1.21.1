package com.more_recipes.even_more_recipes.deepfreeze.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.Arrays;
import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.deepfreeze.ColdManifoldBlock;
import com.more_recipes.even_more_recipes.deepfreeze.FrostSensorBlock;
import com.more_recipes.even_more_recipes.deepfreeze.IceChestBlock;
import com.more_recipes.even_more_recipes.deepfreeze.ponder.DeepFreezePonderTags;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Deep Freeze scenes. Numbers are copied by hand from {@code guide/systems/deep-freeze.md}: change them together. Ponder runs
 * no server logic, so block states and machine contents are set by hand.
 */
public final class DeepFreezeScenes {

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private DeepFreezeScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        add(helper, "deepfreeze/ladder", DeepFreezeScenes::ladder,
            "chilled_mechanism", "frozen_mechanism", "ice_mechanism");
        add(helper, "deepfreeze/network", DeepFreezeScenes::network,
            "cold_manifold", "compressed_cold_plate", "frost_sensor", "ice_chest");
        add(helper, "deepfreeze/flash_freezer", DeepFreezeScenes::flashFreezer, "flash_freezer", "compressed_flash_freezer");
        add(helper, "deepfreeze/crystallizer", DeepFreezeScenes::crystallizer,
            "cryo_crystallizer", "compressed_cryo_crystallizer", "rime_crystal");
        add(helper, "deepfreeze/deposition", DeepFreezeScenes::deposition,
            "vacuum_deposition_chamber", "compressed_vacuum_deposition_chamber", "mirror_glass", "insulated_glass");
        add(helper, "deepfreeze/arsenal", DeepFreezeScenes::arsenal,
            "cryo_grenade", "frost_helmet", "frost_chestplate", "frost_leggings", "frost_boots");
        add(helper, "deepfreeze/foundry", DeepFreezeScenes::foundry,
            "superconductor_foundry_controller", "superconductor_casing", "superconducting_magnet");
        add(helper, "deepfreeze/hall", DeepFreezeScenes::hall, "deep_freeze_hall_controller", "deep_freeze_casing");
        add(helper, "deepfreeze/turbine", DeepFreezeScenes::turbine, "boil_off_turbine", "compressed_boil_off_turbine");
        add(helper, "deepfreeze/collector", DeepFreezeScenes::collector, "magnetic_collector");
        add(helper, "deepfreeze/decor", DeepFreezeScenes::decor,
            "frost_vent", "frosted_cobble", "permafrost", "rime_bricks", "glacial_bricks", "cryo_insulation_casing",
            "cryo_insulation_panel_block", "cryo_hatch_door", "cryo_lamp", "rime_crystal_cluster", "rime_lantern",
            "insulated_glass_pane", "mirror_glass_pane");
    }

    private static void add(PonderSceneRegistrationHelper<ResourceLocation> helper, String schematic,
                            net.createmod.ponder.api.scene.PonderStoryBoard board, String... items) {
        helper.forComponents(Arrays.stream(items).map(item -> id(item)).toList())
            .addStoryBoard(schematic, board, DeepFreezePonderTags.DEEP_FREEZE);
    }

    // ---- Helpers ---------------------------------------------------------------------------------------------------

    private static ItemStack ours(String path, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(id(path)), count);
    }

    private static FluidStack fluid(String path, int amount) {
        return new FluidStack(BuiltInRegistries.FLUID.get(id(path)), amount);
    }

    private static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                                 Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag);
            be.readClient(tag, registries);
        });
    }

    private static void state(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    private static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    private static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    private static void inputFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            if (be.inputTank != null)
                be.inputTank.setFluid(fluid.copy());
        });
    }

    private static void plate(CreateSceneBuilder scene, BlockPos pos, ColdLevel level, FluidStack fluid) {
        scene.world().modifyBlock(pos, s -> s.setValue(ColdPlateBlock.COLD, level), false);
        scene.world().modifyBlockEntity(pos, ColdPlateBlockEntity.class, be -> be.input.setFluid(fluid.copy()));
    }

    private static CreateSceneBuilder start(SceneBuilder builder, SceneBuildingUtil util, int base, float scale) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, base);
        scene.scaleSceneView(scale);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        return scene;
    }

    // ---- The cold ladder -------------------------------------------------------------------------------------------

    public static void ladder(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 7, .9f);
        scene.title("deepfreeze/ladder", "The Cold Mechanisms");
        BlockPos chilled = util.grid().at(1, 1, 2);
        BlockPos frozen = util.grid().at(3, 1, 2);
        BlockPos ice = util.grid().at(5, 1, 2);
        scene.world().showSection(util.select().layer(1), Direction.DOWN);
        scene.idle(10);

        scene.world().createItemOnBelt(chilled, Direction.UP, ours("chilled_mechanism", 1));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(chilled))
            .text("The Chilled Mechanism is built on a Thermal Mechanism by sequenced assembly: deploy Packed Ice, fill 100 mB of Coolant, deploy a Steel Bolt, press. It gates the first cold items.");
        scene.idle(150);

        scene.world().createItemOnBelt(frozen, Direction.UP, ours("frozen_mechanism", 1));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(frozen))
            .text("The Frozen Mechanism is built on a Chilled one: fill 100 mB of Chilled Brine, deploy Frost Quartz and Rime Dust, press. It gates Frozen-level machines and gear.");
        scene.idle(150);

        scene.world().createItemOnBelt(ice, Direction.UP, ours("ice_mechanism", 1));
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(ice))
            .text("The Ice Mechanism is built on a Frozen one: fill 100 mB of Liquid Nitrogen, deploy Blue Ice, Rime Dust and a Hardened Steel Plate, press. Only the Cryo Mechanism ranks above it.");
        scene.idle(170);
        scene.markAsFinished();
    }

    // ---- The cold network ------------------------------------------------------------------------------------------

    public static void network(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 7, .8f);
        scene.title("deepfreeze/network", "Carrying Cold");
        BlockPos source = util.grid().at(0, 1, 2);
        BlockPos sensor = util.grid().at(2, 1, 1);
        BlockPos chest = util.grid().at(1, 1, 4);
        BlockPos compressed = util.grid().at(4, 1, 4);
        Selection freezer = util.select().fromTo(4, 1, 2, 4, 3, 2);

        scene.world().showSection(util.select().position(source), Direction.DOWN);
        plate(scene, source, ColdLevel.CHILLED, fluid("coolant", 2000));
        scene.idle(10);
        for (int x = 1; x <= 3; x++) {
            int hops = x;
            BlockPos pos = util.grid().at(x, 1, 2);
            scene.world().showSection(util.select().position(pos), Direction.DOWN);
            scene.idle(5);
            scene.world().modifyBlock(pos, s -> s.setValue(ColdManifoldBlock.COLD, ColdLevel.CHILLED)
                .setValue(ColdManifoldBlock.HOPS, hops), false);
        }
        scene.world().showSection(freezer, Direction.DOWN);
        scene.world().setKineticSpeed(freezer, 32);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 2)))
            .text("Cold Manifolds carry a source's cold level to machines up to 8 blocks of line away. A machine beside the line sees it as a Cold Plate, and its demand drains the source.");
        scene.idle(160);

        scene.world().showSection(util.select().position(sensor), Direction.SOUTH);
        scene.idle(5);
        scene.world().modifyBlock(sensor, s -> s.setValue(FrostSensorBlock.SENSED, ColdLevel.CHILLED), false);
        scene.effects().indicateRedstone(sensor);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(sensor))
            .text("A Frost Sensor gives redstone and comparator strength by the best cold on its six sides: none 0, chilled 3, frozen 7, cryogenic 11, absolute 15.");
        scene.idle(150);

        scene.world().showSection(util.select().position(chest), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(chest), Pointing.DOWN, 50).rightClick()
            .withItem(new ItemStack(Items.BLUE_ICE));
        scene.world().modifyBlock(chest, s -> s.setValue(IceChestBlock.COLD, ColdLevel.CHILLED), false);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chest))
            .text("An Ice Chest is a cold source fed by items: Ice lasts 1200 ticks, Packed Ice 4800 and Blue Ice 12000 (all Chilled), Dry Ice 3600 (Frozen). It only burns them while a machine asks for cold.");
        scene.idle(180);

        scene.world().showSection(util.select().position(compressed), Direction.DOWN);
        plate(scene, compressed, ColdLevel.FROZEN, fluid("chilled_brine", 8000));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(compressed))
            .text("The Compressed Cold Plate is a Cold Plate with 16000 mB tanks instead of 4000. It takes the same fluids and drains at the same rate.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Cryo Works II ---------------------------------------------------------------------------------------------

    /** Shows the plate and the machine with its drive; returns the machine position. */
    private static BlockPos rig(CreateSceneBuilder scene, SceneBuildingUtil util, ColdLevel level, String coolant) {
        BlockPos platePos = util.grid().at(1, 1, 2);
        Selection machine = util.select().fromTo(2, 1, 2, 2, 3, 2);
        scene.world().showSection(machine, Direction.DOWN);
        scene.world().setKineticSpeed(machine, 16);
        scene.idle(10);
        scene.world().showSection(util.select().position(platePos), Direction.EAST);
        plate(scene, platePos, level, fluid(coolant, 2000));
        scene.idle(10);
        return util.grid().at(2, 1, 2);
    }

    public static void flashFreezer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 5, .9f);
        scene.title("deepfreeze/flash_freezer", "Flash Freezing Food");
        BlockPos machine = rig(scene, util, ColdLevel.CHILLED, "coolant");
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(machine))
            .text("The Flash Freezer is turned by a shaft from above and needs a Chilled Cold Plate, or colder, beside it. It takes 12 su per RPM, and a filter picks the product.");
        scene.idle(130);

        input(scene, machine, 0, new ItemStack(Items.BEEF, 4));
        state(scene, machine, State.RUNNING);
        output(scene, machine, 0, ours("frozen_meat_cut", 1));
        scene.overlay().showControls(util.vector().topOf(machine), Pointing.DOWN, 60).withItem(ours("frozen_meat_cut", 1));
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(machine))
            .text("Raw food becomes Frozen Food, one for one: berries, fish, meat, vegetables and dough. A Snowball with Sugar, or a Honey Bottle, makes a Frozen Treat. Frozen Dough bakes back into Bread.");
        scene.idle(170);
        scene.markAsFinished();
    }

    public static void crystallizer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 5, .9f);
        scene.title("deepfreeze/crystallizer", "Growing Rime Crystals");
        BlockPos machine = rig(scene, util, ColdLevel.FROZEN, "chilled_brine");
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(machine))
            .text("The Cryo Crystallizer needs a Frozen Cold Plate beside it and takes 10 su per RPM. It is turned from above.");
        scene.idle(120);

        input(scene, machine, 0, ours("rime_dust", 2));
        inputFluid(scene, machine, fluid("chilled_brine", 1000));
        state(scene, machine, State.RUNNING);
        output(scene, machine, 0, ours("rime_crystal", 1));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(machine))
            .text("2 Rime Dust with 100 mB of Chilled Brine grow a Rime Crystal in 400 ticks, or with 50 mB of Liquid Nitrogen in 240 ticks.");
        scene.idle(150);
        scene.markAsFinished();
    }

    public static void deposition(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 5, .9f);
        scene.title("deepfreeze/deposition", "Vacuum Deposition");
        BlockPos machine = rig(scene, util, ColdLevel.ABSOLUTE, "liquid_helium");
        Selection pump = util.select().fromTo(3, 0, 2, 3, 1, 2);
        input(scene, machine, 0, new ItemStack(Items.GLASS, 2));
        input(scene, machine, 1, new ItemStack(Items.IRON_NUGGET, 1));
        state(scene, machine, State.NEEDS_HEAT);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(machine))
            .text("The Vacuum Deposition Chamber needs Absolute cold, from a Cold Plate with Liquid Helium, and a running Vacuum Pump. It takes 22 su per RPM.");
        scene.idle(140);

        scene.world().showSection(pump, Direction.WEST);
        scene.world().setKineticSpeed(pump, 32);
        scene.idle(10);
        state(scene, machine, State.RUNNING);
        output(scene, machine, 0, ours("mirror_glass", 2));
        scene.effects().indicateSuccess(machine);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(machine))
            .text("2 Glass and an Iron Nugget become 2 Mirror Glass in 300 ticks. 2 Glass and a Rime Crystal become 2 Insulated Glass in 400 ticks. The nugget is used up.");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Arsenal ---------------------------------------------------------------------------------------------------

    public static void arsenal(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 5, .9f);
        scene.title("deepfreeze/arsenal", "Cryo Grenades and Frost Armor");
        BlockPos station = util.grid().at(2, 2, 2);
        Selection drive = util.select().fromTo(2, 0, 2, 2, 2, 2);
        Selection feed = util.select().fromTo(3, 1, 2, 4, 2, 2);
        scene.world().showSection(util.select().fromTo(2, 1, 2, 2, 2, 2), Direction.DOWN);
        scene.world().showSection(feed, Direction.WEST);
        scene.world().setKineticSpeed(drive, 32);
        scene.idle(15);
        input(scene, station, 0, ours("grenade_shell", 2));
        input(scene, station, 1, ours("timer_fuze", 1));
        input(scene, station, 2, ours("chilled_mechanism", 1));
        inputFluid(scene, station, fluid("liquid_nitrogen", 1000));
        state(scene, station, State.RUNNING);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(station))
            .text("The Ordnance Filling Station makes 3 Cryo Grenades from 2 Grenade Shells, a Timer Fuze, a Chilled Mechanism and 250 mB of Liquid Nitrogen.");
        scene.idle(150);

        output(scene, station, 0, ours("cryo_grenade", 3));
        scene.overlay().showControls(util.vector().topOf(station), Pointing.DOWN, 60).withItem(ours("cryo_grenade", 3));
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(station))
            .text("Its burst has a radius of 5: it freezes, slows and damages living things, puts out fire and turns nearby water to Frosted Ice. A full set of Frost Armor makes the wearer immune.");
        scene.idle(170);
        scene.markAsFinished();
    }

    // ---- Grand structures ------------------------------------------------------------------------------------------

    private static void structure(CreateSceneBuilder scene, SceneBuildingUtil util, int height, int depth, String coolant,
                                  ColdLevel level) {
        BlockPos controller = util.grid().at(3, 1, 1);
        BlockPos platePos = util.grid().at(3, 1, 0);
        scene.world().showSection(util.select().position(controller), Direction.DOWN);
        scene.world().showSection(util.select().position(platePos), Direction.DOWN);
        plate(scene, platePos, level, fluid(coolant, 4000));
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(1, 1, 1, 5, height, depth)
            .substract(util.select().position(controller)), Direction.DOWN);
        scene.idle(15);
        Selection drive = util.select().fromTo(3, height + 1, 3, 3, height + 2, 3);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 32);
        scene.world().setKineticSpeed(util.select().position(3, height, 3), 32);
        scene.idle(10);
    }

    public static void foundry(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 7, .6f);
        scene.title("deepfreeze/foundry", "The Superconductor Foundry");
        structure(scene, util, 5, 5, "liquid_helium", ColdLevel.ABSOLUTE);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 3, 1))
            .text("The Superconductor Foundry is a 5 x 5 x 5 Cryosteel-tier shell with at least 44 Superconductor Casing. Its Controller needs a Cryo Mechanism. 2 Cryosteel Plates and 2 Cryo Insulation Panels make 4 casings.");
        scene.idle(170);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(util.grid().at(3, 1, 0)))
            .text("It takes 128 su and Absolute cold, from a Cold Plate with Liquid Helium, which it only draws on while working.");
        scene.idle(150);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(3, 5, 3)))
            .text("It winds Superconducting Coils and builds Superconducting Magnets in batches of up to 20. Every run spends the same inputs as making them one at a time.");
        scene.idle(170);
        scene.markAsFinished();
    }

    public static void hall(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 7, .6f);
        scene.title("deepfreeze/hall", "The Deep Freeze Hall");
        structure(scene, util, 4, 7, "liquid_nitrogen", ColdLevel.CRYOGENIC);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 3, 1))
            .text("The Deep Freeze Hall is a 5 x 4 x 7 Titanium-tier shell with at least 50 Deep Freeze Casing. 2 Titanium Plates and 2 Insulated Glass make 4 casings, and its Controller needs an Ice Mechanism.");
        scene.idle(160);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(3, 1, 0)))
            .text("It takes 56 su and Cryogenic cold, from Liquid Nitrogen or Helium, and runs the Flash Freezer's recipes with the same ratios, up to 8 at a time.");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Power and collection --------------------------------------------------------------------------------------

    public static void turbine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 5, .9f);
        scene.title("deepfreeze/turbine", "The Boil-Off Turbine");
        BlockPos turbine = util.grid().at(2, 1, 2);
        Selection intake = util.select().fromTo(0, 1, 2, 1, 1, 2);
        Selection shaft = util.select().fromTo(3, 1, 2, 4, 1, 2);
        Selection exhaust = util.select().fromTo(2, 1, 3, 2, 1, 4);
        scene.world().showSection(util.select().position(turbine), Direction.DOWN);
        scene.world().showSection(intake, Direction.EAST);
        scene.world().showSection(shaft, Direction.WEST);
        scene.idle(10);
        scene.world().modifyBlock(turbine, s -> s.setValue(TankGeneratorBlock.LIT, true), false);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 4, 1, 2), 32);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(turbine))
            .text("The Boil-Off Turbine boils 10 mB of Liquid Nitrogen into 10 mB of Nitrogen every second and turns its back shaft at 32 RPM with 256 su. A redstone signal stops it.");
        scene.idle(160);

        scene.world().showSection(exhaust, Direction.NORTH);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 4)))
            .text("Pipe the Nitrogen away: once the 4000 mB output tank is full the shaft stops. No recipe turns the gas back into Liquid Nitrogen.");
        scene.idle(150);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(turbine))
            .text("The Compressed version uses 80 mB a second for 2048 su. Either returns less power than making the Liquid Nitrogen costs.");
        scene.idle(150);
        scene.markAsFinished();
    }

    public static void collector(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 7, .8f);
        scene.title("deepfreeze/collector", "The Magnetic Collector");
        BlockPos collector = util.grid().at(3, 1, 3);
        scene.world().showSection(util.select().position(collector), Direction.DOWN);
        scene.world().showSection(util.select().position(2, 1, 3), Direction.EAST);
        scene.idle(10);
        var item = scene.world().createItemEntity(util.vector().centerOf(6, 2, 3), util.vector().of(0, 0, 0),
            new ItemStack(Items.DIAMOND, 3));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(collector))
            .text("Every second the Magnetic Collector pulls up to 32 dropped item stacks within 8 blocks 2 blocks closer. It needs a clear line to each one, and no power or cold.");
        scene.idle(150);

        scene.world().modifyEntity(item, e -> e.setPos(util.vector().centerOf(4, 1, 3)));
        scene.idle(20);
        scene.world().modifyEntity(item, e -> e.discard());
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 3)))
            .text("Items that get close go into an inventory touching the Collector, on any side. A redstone signal pauses it.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Decor -----------------------------------------------------------------------------------------------------

    public static void decor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, util, 9, .7f);
        scene.title("deepfreeze/decor", "Frost Vents and Frozen Decor");
        scene.world().showSection(util.select().fromTo(1, 1, 1, 6, 1, 1), Direction.DOWN);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 1)))
            .text("8 Cobblestone around a Rime Dust make 8 Frosted Cobble. It leads on to Permafrost, Rime Bricks and Glacial Bricks, each with slabs, stairs and walls.");
        scene.idle(160);

        scene.world().showSection(util.select().fromTo(1, 1, 3, 6, 2, 3), Direction.DOWN);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 3)))
            .text("Cryo Insulation Panels make Panel Blocks, Casing, a Hatch Door and a Lamp. These are decoration only and do not form structures.");
        scene.idle(140);

        scene.world().showSection(util.select().fromTo(1, 1, 5, 5, 1, 5), Direction.DOWN);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(1, 1, 5)))
            .text("Rime Crystals make a glowing Cluster and Lantern, and Insulated and Mirror Glass can be cut into panes.");
        scene.idle(130);

        scene.world().showSection(util.select().position(7, 1, 5), Direction.DOWN);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(7, 1, 5)))
            .text("A Frost Vent puffs cold fog and snowflakes. It is for looks only: it gives no cold.");
        scene.idle(120);
        scene.markAsFinished();
    }
}
