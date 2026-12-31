package com.more_recipes.even_more_recipes.tacz.armory.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;
import static com.more_recipes.even_more_recipes.tacz.armory.ponder.scenes.ArmorySceneKit.input;
import static com.more_recipes.even_more_recipes.tacz.armory.ponder.scenes.ArmorySceneKit.machineState;
import static com.more_recipes.even_more_recipes.tacz.armory.ponder.scenes.ArmorySceneKit.ours;
import static com.more_recipes.even_more_recipes.tacz.armory.ponder.scenes.ArmorySceneKit.output;
import static com.more_recipes.even_more_recipes.tacz.armory.ponder.scenes.ArmorySceneKit.setInputFluid;
import static com.more_recipes.even_more_recipes.tacz.armory.ponder.scenes.ArmorySceneKit.tank;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tacz.armory.Armory;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryKind;
import com.more_recipes.even_more_recipes.tacz.armory.WeaponRackBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Armory update's scenes: Rifling Bench (and the wearing tools), Forge-Fold Anvil, Ordnance Filling Station, Weapon
 * Rack and Armory Workbench. Structures: {@code tools/ponder/armory.py}; text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so machine contents and state are set by hand
 * ({@link ArmorySceneKit}).
 */
public final class ArmoryScenes {

    private static final ResourceLocation ARMORY = id("armory");

    private ArmoryScenes() {}

    /** Called from {@code ArmoryPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("rifling_bench"), id("compressed_rifling_bench"), id("receiver_mill"), id("compressed_receiver_mill"),
                id("steel_rifling_die"), id("tool_steel_rifling_die"), id("carbide_rifling_die"),
                id("steel_end_mill"), id("tool_steel_end_mill"), id("carbide_end_mill"),
                id("cryo_treated_rifling_die"), id("cryo_treated_end_mill"))
            .addStoryBoard("armory/rifling_bench", ArmoryScenes::riflingBench, AllCreatePonderTags.KINETIC_APPLIANCES, ARMORY);
        helper.forComponents(id("forge_fold_anvil"), id("compressed_forge_fold_anvil"))
            .addStoryBoard("armory/forge_fold_anvil", ArmoryScenes::forgeFoldAnvil, ARMORY);
        helper.forComponents(id("ordnance_filling_station"), id("compressed_ordnance_filling_station"))
            .addStoryBoard("armory/ordnance_filling", ArmoryScenes::ordnanceFilling, ARMORY);
        helper.forComponents(id("weapon_rack"))
            .addStoryBoard("armory/weapon_rack", ArmoryScenes::weaponRack, ARMORY);
        helper.forComponents(id("armory_workbench"))
            .addStoryBoard("armory/armory_workbench", ArmoryScenes::workbench, ARMORY);
    }

    // ---- Rifling Bench (and Receiver Mill) -----------------------------------------------------------------------

    public static void riflingBench(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("armory/rifling_bench", "Rifling Barrels and Milling Receivers");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos benchPos = util.grid().at(2, 2, 2);
        Selection shaft = util.select().position(2, 1, 2);
        Selection bench = util.select().position(benchPos);
        Selection drive = util.select().fromTo(2, 0, 2, 2, 2, 2);
        int toolSlot = ArmoryKind.RIFLING_BENCH.materialSlots;

        scene.idle(5);
        scene.world().showSection(shaft, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(bench, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 32);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(2, 1, 2)))
            .text("The Rifling Bench is turned by a shaft from below. It rifles steel rods and bolts into gun barrels. The Receiver Mill works the same way and mills receivers and bolt groups.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(benchPos), Pointing.DOWN, 30).rightClick()
            .withItem(Armory.TOOL_STEEL_RIFLING_DIE.toStack());
        scene.idle(10);
        input(scene, benchPos, toolSlot, Armory.TOOL_STEEL_RIFLING_DIE.toStack());
        scene.idle(25);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("It cuts nothing without a Rifling Die (the Mill needs an End Mill). Dies are not ingredients: each run wears the tool by 1. Steel lasts 512 runs, Tool Steel 1536, Carbide 4096 and Cryo-Treated 8192.");
        scene.idle(120);

        input(scene, benchPos, 0, ours("steel_rod", 2));
        input(scene, benchPos, 1, ours("steel_bolt", 1));
        machineState(scene, benchPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(benchPos))
            .text("Two Steel Rods and a Steel Bolt go in as materials and are rifled into a Short Rifled Barrel.");
        scene.idle(120);

        input(scene, benchPos, 0, ItemStack.EMPTY);
        input(scene, benchPos, 1, ItemStack.EMPTY);
        output(scene, benchPos, 0, ours("short_rifled_barrel", 1));
        machineState(scene, benchPos, State.IDLE);
        scene.effects().indicateSuccess(benchPos);
        scene.idle(20);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("Sneak with an empty hand to take the tool back out. Cutting Fluid from Maintenance makes the tool last longer, and the Armory Workbench repairs worn ones.");
        scene.idle(110);
        scene.markAsFinished();
    }

    // ---- Forge-Fold Anvil ----------------------------------------------------------------------------------------

    public static void forgeFoldAnvil(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("armory/forge_fold_anvil", "Folding Blades on the Forge-Fold Anvil");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos anvilPos = util.grid().at(2, 2, 2);
        Selection burner = util.select().position(2, 1, 2);
        Selection anvil = util.select().position(anvilPos);
        Selection shaft = util.select().position(2, 3, 2);
        Selection motor = util.select().position(2, 4, 2);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(anvil, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(util.grid().at(2, 1, 2)))
            .text("The Forge-Fold Anvil needs heat: it only works with a lit Blaze Burner or another heated block directly below it.");
        scene.idle(120);

        scene.world().showSection(shaft, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(motor, Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(2, 2, 2, 2, 4, 2), 32);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(2, 3, 2)))
            .text("Rotation comes in from the top, since the heat sits below.");
        scene.idle(110);

        input(scene, anvilPos, 0, ours("steel_plate", 4));
        machineState(scene, anvilPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(anvilPos))
            .text("Four Steel Plates are heated and folded into a Folded Steel Blade. Better steels and Damascus make the finer blades for katanas and sabers.");
        scene.idle(120);

        input(scene, anvilPos, 0, ItemStack.EMPTY);
        output(scene, anvilPos, 0, ours("folded_steel_blade", 1));
        machineState(scene, anvilPos, State.IDLE);
        scene.effects().indicateSuccess(anvilPos);
        scene.idle(30);
        scene.markAsFinished();
    }

    // ---- Ordnance Filling Station --------------------------------------------------------------------------------

    public static void ordnanceFilling(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("armory/ordnance_filling", "Filling Grenades with Ordnance");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos stationPos = util.grid().at(2, 2, 2);
        BlockPos tankPos = util.grid().at(4, 2, 2);
        Selection shaft = util.select().position(2, 1, 2);
        Selection station = util.select().position(stationPos);
        Selection drive = util.select().fromTo(2, 0, 2, 2, 2, 2);
        Selection feed = util.select().fromTo(3, 1, 2, 4, 2, 2);
        FluidStack gas = new FluidStack(BuiltInRegistries.FLUID.get(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "petroleum_gas")), 500);

        scene.idle(5);
        scene.world().showSection(shaft, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(station, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 32);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(stationPos))
            .text("The Ordnance Filling Station fills grenade shells and casings with a fluid, then fits a fuze. It is turned by a shaft from below and holds 4000 mB.");
        scene.idle(120);

        scene.world().showSection(feed, Direction.EAST);
        tank(scene, tankPos, gas);
        scene.idle(20);
        setInputFluid(scene, stationPos, gas);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("Pipe the fluid in from a tank, or click with a bucket or other fluid container.");
        scene.idle(110);

        input(scene, stationPos, 0, ours("grenade_shell", 3));
        input(scene, stationPos, 1, ours("timer_fuze", 1));
        machineState(scene, stationPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(stationPos))
            .text("Three Grenade Shells, a Timer Fuze and 500 mB of Petroleum Gas make two Cluster Grenades. Other fluids and fuzes make the incendiary, smoke, tear gas and shaped-charge grenades.");
        scene.idle(130);

        input(scene, stationPos, 0, ItemStack.EMPTY);
        input(scene, stationPos, 1, ItemStack.EMPTY);
        setInputFluid(scene, stationPos, FluidStack.EMPTY);
        output(scene, stationPos, 0, Armory.grenade(com.more_recipes.even_more_recipes.tacz.arsenal.GrenadeItem.GrenadeKind.CLUSTER).getDefaultInstance().copyWithCount(2));
        machineState(scene, stationPos, State.IDLE);
        scene.effects().indicateSuccess(stationPos);
        scene.idle(30);
        scene.markAsFinished();
    }

    // ---- Weapon Rack ---------------------------------------------------------------------------------------------

    public static void weaponRack(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("armory/weapon_rack", "Hanging Weapons on the Weapon Rack");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos rackPos = util.grid().at(2, 1, 2);
        Selection wall = util.select().fromTo(1, 1, 3, 3, 2, 3);
        Selection rack = util.select().position(rackPos);

        scene.idle(5);
        scene.world().showSection(wall, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(rack, Direction.SOUTH);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(rackPos))
            .text("The Weapon Rack hangs on any wall and faces the way you place it.");
        scene.idle(110);

        ItemStack[] weapons = { ours("damascus_katana", 1), ours("forge_war_hammer", 1), ours("folded_steel_machete", 1), ours("cluster_grenade", 1) };
        for (int i = 0; i < weapons.length; i++) {
            final ItemStack weapon = weapons[i];
            scene.overlay().showControls(util.vector().centerOf(rackPos), Pointing.DOWN, 25).rightClick().withItem(weapon);
            scene.idle(10);
            scene.world().modifyBlockEntity(rackPos, WeaponRackBlockEntity.class, be -> be.insert(weapon.copy()));
            scene.idle(15);
            if (i == 1)
                scene.overlay().showText(100)
                    .attachKeyFrame()
                    .placeNearTarget()
                    .pointAt(util.vector().centerOf(rackPos))
                    .text("Click with a gun, a melee weapon or a grenade to hang it up. The rack holds four, in two rows of two.");
        }
        scene.idle(100);

        scene.overlay().showControls(util.vector().centerOf(rackPos), Pointing.DOWN, 30).rightClick();
        scene.idle(10);
        scene.world().modifyBlockEntity(rackPos, WeaponRackBlockEntity.class, WeaponRackBlockEntity::take);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(rackPos))
            .text("An empty hand takes the last weapon back. Breaking the rack drops everything on it.");
        scene.idle(110);
        scene.markAsFinished();
    }

    // ---- Armory Workbench ----------------------------------------------------------------------------------------

    public static void workbench(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("armory/armory_workbench", "Repairing Weapons at the Armory Workbench");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos benchPos = util.grid().at(2, 1, 2);
        scene.idle(5);
        scene.world().showSection(util.select().position(benchPos), Direction.DOWN);
        scene.idle(15);

        ItemStack worn = Armory.TOOL_STEEL_END_MILL.toStack();
        worn.setDamageValue(worn.getMaxDamage() * 3 / 4);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("The Armory Workbench repairs worn Armory items: Rifling Dies, End Mills and the melee weapons.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(benchPos), Pointing.DOWN, 60).rightClick().withItem(worn);
        scene.overlay().showControls(util.vector().topOf(benchPos).add(0.8, 0, 0), Pointing.RIGHT, 60).showing(com.simibubi.create.foundation.gui.AllIcons.I_MTD_CLOSE).withItem(ours("tool_steel_bolt", 1));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("Hold the worn item in your main hand and its repair material (the metal's Bolts for tools, the usual material for blades) in your off hand, then click.");
        scene.idle(130);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(benchPos))
            .text("Each material restores a quarter of the item's durability.");
        scene.idle(110);
        scene.markAsFinished();
    }
}
