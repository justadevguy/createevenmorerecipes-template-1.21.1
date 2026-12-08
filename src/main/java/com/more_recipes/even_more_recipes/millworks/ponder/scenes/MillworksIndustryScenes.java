package com.more_recipes.even_more_recipes.millworks.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.millworks.gas.GasLampBlock;
import com.more_recipes.even_more_recipes.millworks.kitchen.CookingRangeBlock;
import com.more_recipes.even_more_recipes.millworks.ponder.MillworksPonderTags;
import com.more_recipes.even_more_recipes.millworks.steam.VerticalBoilerBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Millworks group P1: steam (Vertical Boiler, Steam Hammer, Steam Turbine), gas (Gas Lamp, Gasometer), fire (Brazier,
 * Coal Bunker), kitchen (Cooking Range, Pressure Cooker, Rendering Vat), mills (Edge Runner, Pug Mill, Tumbler) and
 * water (Water Tower, Bilge Pump) scenes. Structures: {@code tools/ponder/millworks_p1.py}
 * ({@code assets/createevenmorerecipes/ponder/millworks/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic (fuel burning, lamps, strokes, milling), so lit states,
 * tank contents and results are set by hand. Numbers come from {@code guide/systems/millworks.md} (M1, M2, M3, M4, M5a).
 */
public final class MillworksIndustryScenes {

    private MillworksIndustryScenes() {}

    /** Called from {@code MillworksPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = MillworksPonderTags.MILLWORKS;
        helper.forComponents(id("vertical_boiler"), id("steam_hammer"), id("compressed_steam_hammer"))
            .addStoryBoard("millworks/boiler_hammer", MillworksIndustryScenes::boilerHammer,
                AllCreatePonderTags.KINETIC_APPLIANCES, tag);
        helper.forComponents(id("steam_turbine"), id("compressed_steam_turbine"))
            .addStoryBoard("millworks/steam_turbine", MillworksIndustryScenes::steamTurbine,
                AllCreatePonderTags.KINETIC_SOURCES, tag);
        helper.forComponents(id("gas_lamp"), id("gas_street_light"), id("gasometer"))
            .addStoryBoard("millworks/gas_lamps", MillworksIndustryScenes::gasLamps, AllCreatePonderTags.FLUIDS, tag);
        helper.forComponents(id("brazier"), id("coal_bunker"))
            .addStoryBoard("millworks/brazier", MillworksIndustryScenes::brazier, tag);
        helper.forComponents(id("cooking_range"))
            .addStoryBoard("millworks/cooking_range", MillworksIndustryScenes::cookingRange, tag);
        helper.forComponents(id("pressure_cooker"), id("rendering_vat"))
            .addStoryBoard("millworks/pressure_cooker", MillworksIndustryScenes::pressureCooker,
                AllCreatePonderTags.KINETIC_APPLIANCES, tag);
        helper.forComponents(id("edge_runner_mill"))
            .addStoryBoard("millworks/edge_runner", MillworksIndustryScenes::edgeRunner,
                AllCreatePonderTags.KINETIC_APPLIANCES, tag);
        helper.forComponents(id("pug_mill"), id("tumbler"))
            .addStoryBoard("millworks/pug_tumbler", MillworksIndustryScenes::pugAndTumbler,
                AllCreatePonderTags.KINETIC_APPLIANCES, tag);
        helper.forComponents(id("water_tower"), id("compressed_water_tower"))
            .addStoryBoard("millworks/water_tower", MillworksIndustryScenes::waterTower, AllCreatePonderTags.FLUIDS, tag);
        helper.forComponents(id("bilge_pump"))
            .addStoryBoard("millworks/bilge_pump", MillworksIndustryScenes::bilgePump,
                AllCreatePonderTags.KINETIC_APPLIANCES, AllCreatePonderTags.FLUIDS, tag);
    }

    /** An item of this mod or another by id (air when it does not exist, so a typo never crashes a scene). */
    private static ItemStack stack(String id, int count) {
        ResourceLocation key = id.contains(":") ? ResourceLocation.parse(id) : id(id);
        return new ItemStack(BuiltInRegistries.ITEM.get(key), count);
    }

    private static void setWater(CreateSceneBuilder scene, BlockPos pos, int amount) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(new FluidStack(Fluids.WATER, amount)));
    }

    private static void drop(CreateSceneBuilder scene, Vec3 at, ItemStack stack, int ticks) {
        ElementLink<EntityElement> item = scene.world().createItemEntity(at, Vec3.ZERO, stack);
        scene.idle(ticks);
        scene.world().modifyEntity(item, Entity::discard);
    }

    private static void heat(CreateSceneBuilder scene, BlockPos burner, HeatLevel level) {
        scene.world().modifyBlock(burner, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, level), false);
    }

    // ---- Vertical Boiler + Steam Hammer --------------------------------------------------------------------------

    public static void boilerHammer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/boiler_hammer", "Striking with the Vertical Boiler and the Steam Hammer");
        scene.configureBasePlate(0, 0, 10);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos lowerPos = util.grid().at(1, 3, 2);
        BlockPos upperPos = util.grid().at(1, 4, 2);
        BlockPos hammerPos = util.grid().at(2, 3, 2);
        BlockPos depotPos = util.grid().at(3, 1, 2);
        BlockPos tankPos = util.grid().at(6, 2, 2);
        BlockPos hammer2Pos = util.grid().at(7, 2, 2);
        Selection boiler = util.select().fromTo(1, 1, 2, 1, 4, 2);
        Selection hammer = util.select().position(hammerPos);
        Selection depot = util.select().position(depotPos);
        Selection rig = util.select().fromTo(6, 1, 2, 6, 2, 2);
        Selection hammer2 = util.select().position(hammer2Pos);

        scene.idle(5);
        scene.world().showSection(boiler, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(lowerPos, Direction.NORTH))
            .text("The Vertical Boiler is a small two-block steam source. Feed its fire door any fuel, and fill it with up to 4000 mB of water from a pipe or a bucket.");
        scene.idle(120);
        scene.overlay().showControls(util.vector().blockSurface(lowerPos, Direction.NORTH), Pointing.RIGHT, 50)
            .rightClick().withItem(new ItemStack(Items.COAL));
        scene.idle(15);
        scene.world().modifyBlock(lowerPos, state -> state.setValue(VerticalBoilerBlock.LIT, true), false);
        scene.world().modifyBlock(upperPos, state -> state.setValue(VerticalBoilerBlock.LIT, true), false);
        scene.effects().indicateSuccess(lowerPos);
        scene.idle(45);

        scene.world().showSection(hammer, Direction.WEST);
        scene.idle(10);
        scene.world().showSection(depot, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hammerPos, Direction.NORTH))
            .text("A Steam Hammer sticks to the side of the boiler and uses its steam. The block in front of the hammer is its head, which strikes whatever lies two blocks below it.");
        scene.idle(130);

        scene.world().createItemOnBeltLike(depotPos, Direction.UP, new ItemStack(Items.IRON_INGOT, 4));
        scene.idle(25);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depotPos))
            .text("It strikes items on a Depot, a Belt or a Trip Anvil, or loose on the ground. First it hammers, as with a Trip Hammer, and then it presses, like a Mechanical Press.");
        scene.idle(60);
        scene.world().removeItemsFromBelt(depotPos);
        scene.world().createItemOnBeltLike(depotPos, Direction.UP, stack("iron_rod", 8));
        scene.effects().indicateSuccess(depotPos);
        scene.idle(25);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(depotPos))
            .text("Four iron ingots become eight Iron Rods. The more steam the boiler gives, the faster the hammer strikes. The Compressed Steam Hammer needs more steam and strikes two stacks at a time.");
        scene.idle(130);

        scene.world().hideSection(boiler.copy().add(hammer).add(depot), Direction.UP);
        scene.idle(25);
        scene.world().showSection(rig, Direction.DOWN);
        scene.idle(10);
        heat(scene, util.grid().at(6, 1, 2), HeatLevel.KINDLED);
        setWater(scene, tankPos, 6000);
        scene.world().showSection(hammer2, Direction.WEST);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hammer2Pos, Direction.NORTH))
            .text("The hammer also fits on a Create boiler: a Fluid Tank with a heated Blaze Burner under it. Here its head hits items lying on the ground below.");
        scene.idle(60);
        drop(scene, util.vector().centerOf(8, 2, 2), new ItemStack(Items.SUGAR_CANE, 4), 30);
        scene.world().createItemEntity(util.vector().centerOf(8, 1, 2), Vec3.ZERO, new ItemStack(Items.PAPER, 4));
        scene.idle(70);
        scene.markAsFinished();
    }

    // ---- Steam Turbine -------------------------------------------------------------------------------------------

    public static void steamTurbine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/steam_turbine", "Turning Steam into Rotation with the Steam Turbine");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos burnerPos = util.grid().at(4, 1, 2);
        BlockPos tankPos = util.grid().at(4, 2, 2);
        BlockPos turbinePos = util.grid().at(5, 2, 2);
        BlockPos speedometerPos = util.grid().at(8, 2, 2);
        Selection boiler = util.select().fromTo(4, 1, 2, 4, 2, 2);
        Selection turbine = util.select().position(turbinePos);
        Selection shafts = util.select().fromTo(6, 2, 2, 8, 2, 2);
        Selection engine = util.select().position(3, 2, 2);
        Selection kinetics = turbine.copy().add(shafts);

        scene.idle(5);
        scene.world().showSection(boiler, Direction.DOWN);
        setWater(scene, tankPos, 6000);
        heat(scene, burnerPos, HeatLevel.KINDLED);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("A Fluid Tank with water over a lit Blaze Burner is a Create boiler. Its steam can drive engines and turbines.");
        scene.idle(110);

        scene.world().showSection(turbine, Direction.WEST);
        scene.idle(10);
        scene.world().showSection(shafts, Direction.WEST);
        scene.idle(15);
        scene.world().setKineticSpeed(kinetics, 128);
        scene.effects().rotationSpeedIndicator(speedometerPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(turbinePos, Direction.NORTH))
            .text("The Steam Turbine sticks to the tank and turns a shaft out of its far side at a steady 128 RPM whenever the boiler has steam. The Compressed Steam Turbine turns at 256 RPM but needs a stronger boiler.");
        scene.idle(130);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(turbinePos, Direction.UP))
            .text("What it can carry grows with the steam it gets, so a hotter or bigger boiler gives more stress capacity. Wrench its casing to turn it the other way round.");
        scene.idle(120);

        scene.world().showSection(engine, Direction.EAST);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(util.grid().at(3, 2, 2), Direction.NORTH))
            .text("A turbine shares its boiler with Steam Engines and hammers. The boiler's steam is split between them, so every extra machine takes its share.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Gas Lamp + Gasometer ------------------------------------------------------------------------------------

    public static void gasLamps(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/gas_lamps", "Lighting Streets with Gas Lamps and the Gasometer");
        scene.configureBasePlate(0, 0, 10);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos lamp1 = util.grid().at(2, 1, 2);
        BlockPos lamp2 = util.grid().at(4, 1, 2);
        BlockPos lamp3 = util.grid().at(6, 1, 2);
        BlockPos streetPos = util.grid().at(8, 1, 3);
        BlockPos powerPos = util.grid().at(4, 1, 1);
        Selection gasometer = util.select().fromTo(0, 1, 3, 0, 3, 3);
        Selection pipes = util.select().fromTo(1, 1, 3, 7, 1, 3);
        Selection lamps = util.select().fromTo(2, 1, 2, 6, 1, 2);
        Selection street = util.select().fromTo(8, 1, 3, 8, 3, 3);

        scene.idle(5);
        scene.world().showSection(gasometer, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(0, 2, 3), Direction.NORTH))
            .text("The Gasometer stores lamp gas: Coke Oven Gas, Fuel Gas or Biogas. Stack up to eight of them and they join into one tall bell holding 16000 mB per block.");
        scene.idle(130);

        scene.world().showSection(pipes, Direction.EAST);
        scene.idle(15);
        scene.world().showSection(lamps, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(lamp1, Direction.UP))
            .text("Pipe the gas along the street. Every Gas Lamp on the line fills its own small 250 mB tank, and the gasometer keeps the whole line topped up.");
        scene.idle(120);
        for (BlockPos lamp : new BlockPos[] {lamp1, lamp2, lamp3})
            scene.world().modifyBlock(lamp, state -> state.setValue(GasLampBlock.LIT, true), false);
        scene.world().showSection(street, Direction.DOWN);
        scene.idle(5);
        scene.world().modifyBlock(streetPos, state -> state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, true), false);
        scene.idle(15);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(lamp2))
            .text("A lit lamp burns about 1 mB of gas every 2 seconds. The tall Gas Street Light burns it twice as fast, and lights a wider area from its top.");
        scene.idle(120);

        scene.world().setBlock(powerPos, Blocks.REDSTONE_BLOCK.defaultBlockState(), false);
        scene.effects().indicateRedstone(powerPos);
        scene.world().modifyBlock(lamp2, state -> state.setValue(GasLampBlock.LIT, false), false);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(lamp2, Direction.NORTH))
            .text("A redstone signal puts a lamp out, so a lever or a clock can switch a whole street. An unlit lamp burns no gas.");
        scene.idle(120);

        scene.world().modifyBlock(lamp3, state -> state.setValue(GasLampBlock.WATERLOGGED, true)
            .setValue(GasLampBlock.LIT, false).setValue(GasLampBlock.LEAKING, true), false);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(lamp3, Direction.UP))
            .text("Keep lamps out of water. A waterlogged lamp cannot burn, and it leaks its gas out as bubbles. The Smoke Detector notices a leaking lamp.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Brazier + Coal Bunker -----------------------------------------------------------------------------------

    public static void brazier(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/brazier", "Heating Basins with the Brazier and the Coal Bunker");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos brazierPos = util.grid().at(2, 1, 3);
        BlockPos basinPos = util.grid().at(2, 2, 3);
        BlockPos brazier2Pos = util.grid().at(6, 1, 3);
        BlockPos bunkerPos = util.grid().at(6, 2, 3);
        Selection brazierSel = util.select().position(brazierPos);
        Selection basin = util.select().position(basinPos);
        Selection rig2 = util.select().fromTo(6, 1, 3, 6, 2, 3);

        scene.idle(5);
        scene.world().showSection(brazierSel, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(brazierPos))
            .text("The Brazier is a cheap fire bowl made of Cast Iron. Right-click it with any fuel to light it, or with an empty hand to take the fuel back.");
        scene.idle(110);
        scene.overlay().showControls(util.vector().topOf(brazierPos), Pointing.DOWN, 50)
            .rightClick().withItem(new ItemStack(Items.COAL));
        scene.idle(15);
        heat(scene, brazierPos, HeatLevel.KINDLED);
        scene.idle(30);

        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(15);
        scene.world().createItemOnBeltLike(basinPos, Direction.UP, new ItemStack(Items.IRON_ORE, 2));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(basinPos, Direction.NORTH))
            .text("A burning Brazier under a Basin counts as a heat source, like a lit Blaze Burner at its lowest level. Heated mixing and compacting recipes run on it.");
        scene.idle(130);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(brazierPos))
            .text("Coke and Blocks of Coke burn twice as long as other fuels. Anything that stands in the flames is set on fire, so keep it away from walkways.");
        scene.idle(110);

        scene.world().hideSection(brazierSel.copy().add(basin), Direction.UP);
        scene.idle(25);
        scene.world().showSection(rig2, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(bunkerPos, Direction.NORTH))
            .text("A Coal Bunker above a Brazier feeds it. It holds 27 stacks of fuel and pushes one item down every second, so the fire never runs dry.");
        scene.idle(60);
        scene.overlay().showControls(util.vector().topOf(bunkerPos), Pointing.DOWN, 50)
            .rightClick().withItem(new ItemStack(Items.COAL, 64));
        scene.idle(15);
        heat(scene, brazier2Pos, HeatLevel.KINDLED);
        scene.idle(60);
        scene.overlay().showText(100)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(bunkerPos, Direction.EAST))
            .text("Hoppers, funnels and chutes can fill it from above or the sides, and a Comparator reads how full it is.");
        scene.idle(110);
        scene.markAsFinished();
    }

    // ---- Cooking Range -------------------------------------------------------------------------------------------

    public static void cookingRange(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/cooking_range", "Cooking in Bulk on the Cooking Range");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos burnerPos = util.grid().at(2, 1, 3);
        BlockPos rangePos = util.grid().at(2, 2, 3);
        BlockPos range2Pos = util.grid().at(6, 2, 3);
        Selection burner = util.select().position(burnerPos);
        Selection range = util.select().position(rangePos);
        Selection boilerRig = util.select().fromTo(5, 1, 3, 5, 3, 3);
        Selection range2 = util.select().position(range2Pos);

        scene.idle(5);
        scene.world().showSection(range, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rangePos))
            .text("The Cooking Range cooks up to six foods at once, using any Smoker recipe. Right-click with food to load a slot, with fuel for its own fire, or with a Cast Iron Skillet.");
        scene.idle(130);
        scene.overlay().showControls(util.vector().topOf(rangePos), Pointing.DOWN, 50)
            .rightClick().withItem(new ItemStack(Items.PORKCHOP, 6));
        scene.idle(15);
        scene.world().modifyBlock(rangePos, state -> state.setValue(CookingRangeBlock.LIT, true), false);
        scene.idle(30);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(rangePos, Direction.NORTH))
            .text("With no other heat it burns fuel from its own slot, one item at a time and only while something is cooking. Every slot cooks in 100 ticks.");
        scene.idle(120);

        scene.world().showSection(burner, Direction.DOWN);
        heat(scene, burnerPos, HeatLevel.KINDLED);
        scene.idle(20);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("A heat source under the range, such as a Blaze Burner, Brazier or Lit Vertical Boiler, replaces its fuel. A Superheated source doubles the speed again.");
        scene.idle(130);
        scene.overlay().showControls(util.vector().topOf(rangePos), Pointing.DOWN, 50)
            .rightClick().withItem(stack("cast_iron_skillet", 1));
        scene.idle(15);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(rangePos))
            .text("A Cast Iron Skillet in its skillet slot doubles the speed. Food that is not finished loses progress while there is no heat.");
        scene.idle(120);

        scene.world().hideSection(range.copy().add(burner), Direction.UP);
        scene.idle(25);
        scene.world().showSection(boilerRig, Direction.DOWN);
        scene.world().modifyBlock(util.grid().at(5, 2, 3), state -> state.setValue(VerticalBoilerBlock.LIT, true), false);
        scene.world().modifyBlock(util.grid().at(5, 3, 3), state -> state.setValue(VerticalBoilerBlock.LIT, true), false);
        scene.idle(10);
        scene.world().showSection(range2, Direction.WEST);
        scene.world().modifyBlock(range2Pos, state -> state.setValue(CookingRangeBlock.LIT, true), false);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(range2Pos, Direction.NORTH))
            .text("A lit Vertical Boiler next to it heats it too.");
        scene.idle(80);
        scene.overlay().showControls(util.vector().blockSurface(range2Pos, Direction.NORTH), Pointing.RIGHT, 50)
            .rightClick();
        scene.idle(15);
        scene.overlay().showText(120)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(range2Pos))
            .text("Click it with an empty hand to take the finished food and the stored experience. Hoppers and funnels can take food from the bottom and feed the top and sides, and a Comparator reads the outputs.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Pressure Cooker + Rendering Vat -------------------------------------------------------------------------

    public static void pressureCooker(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/pressure_cooker", "Stewing and Rendering with the Pressure Cooker and the Rendering Vat");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos cookerPos = util.grid().at(2, 1, 3);
        BlockPos vatPos = util.grid().at(6, 1, 3);
        Selection cooker = util.select().fromTo(2, 1, 3, 2, 1, 3);
        Selection cookerBurner = util.select().position(2, 1, 2);
        Selection vat = util.select().position(vatPos);
        Selection vatBurner = util.select().position(6, 2, 3);
        Selection motors = util.select().position(2, 0, 3).add(util.select().position(6, 0, 3));
        Selection cookerKinetics = util.select().position(2, 0, 3).add(cooker);
        Selection vatKinetics = util.select().position(6, 0, 3).add(vat);

        scene.idle(5);
        scene.world().showSection(motors, Direction.UP);
        scene.world().showSection(cooker, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(cookerKinetics, 16);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(cookerPos, Direction.NORTH))
            .text("The Pressure Cooker is a shaft-driven pot for stews, soups and bulk cooking. Give it items and up to 2000 mB of water and it turns them into food.");
        scene.idle(130);
        scene.world().showSection(cookerBurner, Direction.SOUTH);
        heat(scene, util.grid().at(2, 1, 2), HeatLevel.KINDLED);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.NORTH))
            .text("Recipes that need heat want it against the cooker's back or above it. Without it the cooker waits and uses nothing. Laundry recipes need no heat at all.");
        scene.idle(130);

        scene.world().hideSection(cooker.copy().add(cookerBurner), Direction.UP);
        scene.idle(20);
        scene.world().showSection(vat, Direction.DOWN);
        scene.world().setKineticSpeed(vatKinetics, 16);
        scene.idle(15);
        scene.world().showSection(vatBurner, Direction.DOWN);
        heat(scene, util.grid().at(6, 2, 3), HeatLevel.KINDLED);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(vatPos, Direction.NORTH))
            .text("The Rendering Vat melts down fat and bones into Tallow, which makes candles and soap. Its heat can come from above, like a Basin, as well as from behind.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Edge Runner Mill ----------------------------------------------------------------------------------------

    public static void edgeRunner(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/edge_runner", "Grinding in Batches with the Edge Runner Mill");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.showBasePlate();

        BlockPos millPos = util.grid().at(2, 1, 2);
        Selection motor = util.select().position(2, 0, 2);
        Selection mill = util.select().position(millPos);
        Selection kinetics = motor.copy().add(mill);

        scene.idle(5);
        scene.world().showSection(motor, Direction.UP);
        scene.world().showSection(mill, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("The Edge Runner Mill is a shaft-driven mill with two heavy wheels. It does the work of a Millstone, a Crushing Wheel and a Mechanical Mixer's grinding in one block.");
        scene.idle(120);
        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.DOWN, 50)
            .rightClick().withItem(new ItemStack(Items.WHEAT, 8));
        scene.idle(20);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("It takes any milling or crushing recipe and runs up to eight at once, but it needs at least 16 RPM and takes half as long again for each batch.");
        scene.idle(120);
        scene.overlay().showControls(util.vector().blockSurface(millPos, Direction.NORTH), Pointing.RIGHT, 50)
            .withItem(new ItemStack(Items.RAW_IRON, 8));
        scene.idle(15);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(millPos, Direction.NORTH))
            .text("Results and chances are exactly the same as the single-stack machines, so it saves time and space but never gives extra.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Pug Mill + Tumbler --------------------------------------------------------------------------------------

    public static void pugAndTumbler(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/pug_tumbler", "Kneading Clay and Polishing Gems with the Pug Mill and the Tumbler");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos pugPos = util.grid().at(2, 1, 2);
        BlockPos tumblerPos = util.grid().at(5, 1, 2);
        Selection pugKinetics = util.select().fromTo(2, 0, 2, 2, 1, 2);
        Selection tumblerKinetics = util.select().fromTo(5, 0, 2, 5, 1, 2);

        scene.idle(5);
        scene.world().showSection(pugKinetics, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(pugKinetics, 16);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pugPos))
            .text("The Pug Mill is a paddle trough for wet earth. Items and up to 2000 mB of water go in, and it kneads them into Clay, Mud or Packed Mud.");
        scene.idle(130);
        scene.overlay().showControls(util.vector().topOf(pugPos), Pointing.DOWN, 50)
            .withItem(new ItemStack(Items.DIRT, 2));
        scene.idle(60);

        scene.world().showSection(tumblerKinetics, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(tumblerKinetics, 16);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tumblerPos))
            .text("The Tumbler is a drum that polishes and washes up to six items per run. It does sandpaper polishing and splashing, and a run takes 60 ticks.");
        scene.idle(130);
        scene.overlay().showControls(util.vector().topOf(tumblerPos), Pointing.DOWN, 50)
            .withItem(new ItemStack(Items.RED_WOOL, 6));
        scene.idle(15);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(tumblerPos, Direction.NORTH))
            .text("Washing uses 100 mB of water per run and only runs while the drum holds at least that much. Polishing needs no water.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Water Tower ---------------------------------------------------------------------------------------------

    public static void waterTower(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/water_tower", "Feeding Machines by Gravity with the Water Tower");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos towerPos = util.grid().at(3, 5, 2);
        BlockPos tankPos = util.grid().at(6, 1, 2);
        Selection pillars = util.select().fromTo(3, 1, 1, 3, 4, 1).add(util.select().fromTo(3, 1, 3, 3, 4, 3));
        Selection tower = util.select().position(towerPos);
        Selection pipeDown = util.select().fromTo(3, 1, 2, 3, 2, 2);
        Selection pipeAcross = util.select().fromTo(4, 1, 2, 5, 1, 2);
        Selection tank = util.select().position(tankPos);

        scene.idle(5);
        scene.world().showSection(pillars, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(tower, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(towerPos, Direction.NORTH))
            .text("The Water Tower is a tank on legs that only holds water. Stack up to eight of them for 8000 mB each, or use the Compressed Water Tower for 32000 mB each.");
        scene.idle(130);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(towerPos))
            .text("It fills in the rain: open to the sky it collects water by itself, much faster with the Compressed one. You can also fill it from a bucket or a pump.");
        scene.idle(120);

        scene.world().showSection(pipeDown, Direction.UP);
        scene.idle(5);
        scene.world().showSection(pipeAcross, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(tank, Direction.WEST);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(3, 2, 2), Direction.NORTH))
            .text("Put a pipe or a tank straight under the tower, even with air in between, and it feeds it with no pump at all. The longer the drop, the faster the flow, up to a limit.");
        scene.idle(20);
        for (int fill = 1; fill <= 4; fill++) {
            setWater(scene, tankPos, fill * 1500);
            scene.idle(20);
        }
        scene.idle(40);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(towerPos, Direction.EAST))
            .text("A Comparator reads how full it is, and a Wrench on the top or bottom splits a tall tower again.");
        scene.idle(110);
        scene.markAsFinished();
    }

    // ---- Bilge Pump ----------------------------------------------------------------------------------------------

    public static void bilgePump(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/bilge_pump", "Draining a Flooded Pit with the Bilge Pump");
        scene.configureBasePlate(0, 0, 10);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos pumpPos = util.grid().at(2, 1, 3);
        BlockPos tankPos = util.grid().at(2, 3, 3);
        Selection pit = util.select().fromTo(2, 1, 1, 9, 1, 5).substract(util.select().position(pumpPos));
        Selection pump = util.select().position(pumpPos);
        Selection drive = util.select().fromTo(0, 1, 3, 1, 1, 3);
        Selection pipe = util.select().position(2, 2, 3);
        Selection tank = util.select().position(tankPos);
        Selection kinetics = drive.copy().add(pump);

        scene.idle(5);
        scene.world().showSection(pit, Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(pump, Direction.DOWN);
        scene.world().showSection(drive, Direction.EAST);
        scene.idle(10);
        scene.world().showSection(pipe, Direction.DOWN);
        scene.world().showSection(tank, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pumpPos, Direction.NORTH))
            .text("The Bilge Pump sucks water out of a flooded area. Shaft power goes in at its back, and its open front looks into the water.");
        scene.idle(130);

        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(1, 1, 3));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(6, 1, 3), Direction.UP))
            .text("It scans a cube of 7 blocks around a point 4 blocks in front of it and removes the nearest water source first, one block at a time.");
        scene.idle(20);
        int[][] order = {{3, 3}, {3, 2}, {3, 4}, {4, 3}, {4, 2}, {4, 4}, {5, 3}, {5, 2}, {5, 4}};
        int filled = 0;
        for (int[] at : order) {
            scene.world().setBlock(util.grid().at(at[0], 1, at[1]), Blocks.AIR.defaultBlockState(), false);
            filled++;
            setWater(scene, tankPos, Math.min(8000, filled * 800));
            scene.idle(8);
        }
        scene.idle(30);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(tankPos, Direction.NORTH))
            .text("Every block of water it removes adds 1000 mB to its own 8000 mB tank, which pipes can drain from any side but the front. It stops while the tank is nearly full, and a faster shaft pumps faster.");
        scene.idle(130);
        scene.markAsFinished();
    }
}
