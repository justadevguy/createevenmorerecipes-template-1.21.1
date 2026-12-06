package com.more_recipes.even_more_recipes.infrastructure.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.infrastructure.signals.EmergencyStopBlock;
import com.more_recipes.even_more_recipes.infrastructure.signals.FactorySirenBlock;
import com.more_recipes.even_more_recipes.infrastructure.signals.SmokeDetectorBlock;
import com.more_recipes.even_more_recipes.infrastructure.utility.SteamVentBlock;
import com.more_recipes.even_more_recipes.infrastructure.water.FireHydrantBlock;
import com.more_recipes.even_more_recipes.infrastructure.water.SprinklerBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * The Infrastructure update's safety and utility scenes (group P2): Sprinkler / Steel Sprinkler, Smoke Detector +
 * Fire Hydrant + Factory Siren, Steam Vent, Incinerator and the E-Stop. Structures:
 * {@code tools/ponder/infrastructure_safety.py} ({@code assets/createevenmorerecipes/ponder/infrastructure/<name>.nbt});
 * text: inline literals numbered by {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so the scenes set
 * every state by hand (active, powered, alarm, heat, fires, crop age). The numbers in the text are copied from
 * {@code guide/systems/infrastructure.md} (I3 to I5).
 */
public final class SafetyScenes {

    private SafetyScenes() {}

    private static final ResourceLocation INFRASTRUCTURE = id("infrastructure");

    /** Called from {@code InfrastructurePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("sprinkler"), id("steel_sprinkler"))
            .addStoryBoard("infrastructure/sprinkler", SafetyScenes::sprinkler, INFRASTRUCTURE);
        helper.forComponents(id("smoke_detector"), id("fire_hydrant"), id("factory_siren"))
            .addStoryBoard("infrastructure/fire_safety", SafetyScenes::fireSafety, INFRASTRUCTURE);
        helper.forComponents(id("steam_vent"))
            .addStoryBoard("infrastructure/steam_vent", SafetyScenes::steamVent, INFRASTRUCTURE);
        helper.forComponents(id("incinerator"))
            .addStoryBoard("infrastructure/incinerator", SafetyScenes::incinerator, INFRASTRUCTURE);
        helper.forComponents(id("emergency_stop"))
            .addStoryBoard("infrastructure/emergency_stop", SafetyScenes::emergencyStop, INFRASTRUCTURE);
    }

    // ---- Helpers -------------------------------------------------------------------------------------------------

    private static void water(CreateSceneBuilder scene, BlockPos tank, int amount) {
        scene.world().modifyBlockEntity(tank, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(new FluidStack(Fluids.WATER, 0)));
        scene.world().modifyBlockEntity(tank, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(new FluidStack(Fluids.WATER, amount), FluidAction.EXECUTE));
    }

    private static BlockState block(String name) {
        return BuiltInRegistries.BLOCK.get(id(name)).defaultBlockState();
    }

    private static void cropAge(CreateSceneBuilder scene, Selection field, int age) {
        scene.world().modifyBlocks(field,
            s -> s.hasProperty(BlockStateProperties.AGE_7) ? s.setValue(BlockStateProperties.AGE_7, age) : s, false);
    }

    private static void moisture(CreateSceneBuilder scene, Selection field, int value) {
        scene.world().modifyBlocks(field,
            s -> s.hasProperty(FarmBlock.MOISTURE) ? s.setValue(FarmBlock.MOISTURE, value) : s, false);
    }

    private static void sprinklerActive(CreateSceneBuilder scene, BlockPos pos, boolean active) {
        scene.world().modifyBlock(pos, s -> s.setValue(SprinklerBlock.ACTIVE, active), false);
    }

    // ---- Sprinkler -----------------------------------------------------------------------------------------------

    public static void sprinkler(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/sprinkler", "Watering Crops with the Sprinkler");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos sprinklerPos = util.grid().at(4, 4, 4);
        BlockPos tankPos = util.grid().at(1, 4, 4);
        Selection field = util.select().fromTo(2, 1, 2, 6, 2, 6);
        Selection beam = util.select().fromTo(1, 5, 4, 4, 5, 4);
        Selection sprinkler = util.select().position(sprinklerPos);
        Selection pipeRig = util.select().fromTo(1, 4, 4, 3, 4, 4).add(util.select().fromTo(1, 1, 4, 1, 3, 4));
        BlockPos fireA = util.grid().at(6, 2, 3);
        BlockPos fireB = util.grid().at(3, 2, 6);
        BlockPos fireC = util.grid().at(2, 2, 2);
        Selection fires = util.select().position(fireA).add(util.select().position(fireB))
            .add(util.select().position(fireC));

        scene.idle(5);
        scene.world().showSection(field, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 2, 3)))
            .text("Crops on dry farmland grow slowly and the farmland dries out. A Sprinkler fixes that from above, with no water source next to the field.");
        scene.idle(100);

        scene.world().showSection(beam, Direction.DOWN);
        scene.idle(4);
        scene.world().showSection(sprinkler, Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(pipeRig, Direction.EAST);
        scene.idle(10);
        water(scene, tankPos, 1000);
        scene.world().propagatePipeChange(util.grid().at(3, 4, 4));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(sprinklerPos, Direction.NORTH))
            .text("The Sprinkler sits on the floor or the ceiling and takes water, or a potion, from a pipe or tank on any side. Its own tank holds 1000 mB.");
        scene.idle(120);

        sprinklerActive(scene, sprinklerPos, true);
        moisture(scene, field, 7);
        scene.overlay().showOutline(PonderPalette.GREEN, "reach", util.select().fromTo(2, 1, 2, 6, 3, 6), 70);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(sprinklerPos, Direction.NORTH))
            .text("Every 2 seconds it sprays a radius of 3 blocks: farmland in reach is fully moist at once. It uses 1 mB of water per tick.");
        scene.idle(130);

        cropAge(scene, field, 3);
        scene.idle(25);
        cropAge(scene, field, 7);
        scene.effects().indicateSuccess(util.grid().at(4, 2, 5));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 2, 5)))
            .text("Each spray also gives one random crop in reach a growth tick, so a watered field ripens faster.");
        scene.idle(120);

        scene.world().replaceBlocks(fires, Blocks.FIRE.defaultBlockState(), true);
        scene.idle(25);
        scene.world().replaceBlocks(fires, Blocks.AIR.defaultBlockState(), true);
        scene.effects().indicateSuccess(fireA);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(fireA))
            .text("Fire blocks in reach are put out, and burning mobs stop burning. A potion in the tank gives its effect to every creature in reach instead.");
        scene.idle(120);

        // The Steel Sprinkler
        sprinklerActive(scene, sprinklerPos, false);
        scene.world().replaceBlocks(sprinkler,
            block("steel_sprinkler").setValue(com.more_recipes.even_more_recipes.infrastructure.water.SprinklerBlock.FACING, Direction.DOWN), true);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(sprinklerPos, Direction.NORTH))
            .text("The Steel Sprinkler reaches 5 blocks, sprays every second, holds 2000 mB and uses twice the water.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().blockSurface(sprinklerPos, Direction.NORTH), Pointing.DOWN, 50).scroll();
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(sprinklerPos, Direction.NORTH))
            .text("A mode on its side is scrolled with the mouse wheel. Always sprays whenever it has water. Redstone sprays only while it is powered.");
        scene.idle(140);

        scene.world().replaceBlocks(util.select().position(fireB), Blocks.FIRE.defaultBlockState(), true);
        scene.idle(20);
        sprinklerActive(scene, sprinklerPos, true);
        scene.world().replaceBlocks(util.select().position(fireB), Blocks.AIR.defaultBlockState(), true);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(sprinklerPos, Direction.NORTH))
            .text("Fire mode stays idle until it sees a fire in reach, then it sprays for 10 seconds, even without redstone: a fire sprinkler that costs no water otherwise.");
        scene.idle(140);
    }

    // ---- Smoke Detector, Fire Hydrant, Factory Siren ---------------------------------------------------------------

    public static void fireSafety(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/fire_safety", "Raising the Alarm and Fighting Fires");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos detectorPos = util.grid().at(2, 3, 1);
        BlockPos sirenPos = util.grid().at(3, 3, 1);
        BlockPos hydrantPos = util.grid().at(2, 1, 5);
        BlockPos firePos = util.grid().at(5, 1, 5);
        BlockPos dustA = util.grid().at(2, 3, 2);
        BlockPos dustB = util.grid().at(2, 2, 3);
        BlockPos dustC = util.grid().at(2, 1, 4);
        Selection fire = util.select().position(firePos);
        Selection ceiling = util.select().fromTo(2, 4, 1, 4, 4, 1).add(util.select().fromTo(4, 1, 1, 4, 3, 1));
        Selection detector = util.select().position(detectorPos);
        Selection siren = util.select().position(sirenPos);
        Selection wiring = util.select().fromTo(2, 1, 2, 2, 3, 2).add(util.select().fromTo(2, 1, 3, 2, 2, 3))
            .add(util.select().position(dustC));
        Selection hydrant = util.select().position(hydrantPos);
        Selection pipes = util.select().fromTo(1, 1, 5, 1, 2, 5);

        scene.idle(5);
        scene.world().showSection(ceiling, Direction.DOWN);
        scene.idle(4);
        scene.world().showSection(detector, Direction.DOWN);
        scene.idle(4);
        scene.world().showSection(fire, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(detectorPos, Direction.NORTH))
            .text("A Smoke Detector hangs on a ceiling or any wall. Every second it scans 4 blocks around it, and 2 up and down, for fire, lit campfires and burning creatures.");
        scene.idle(120);

        scene.world().modifyBlock(firePos, s -> s.setValue(BlockStateProperties.LIT, true), false);
        scene.idle(15);
        scene.world().modifyBlock(detectorPos, s -> s.setValue(SmokeDetectorBlock.ALARM, 2), false);
        scene.effects().indicateRedstone(detectorPos);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(detectorPos, Direction.NORTH))
            .text("It sees the fire and gives off a full redstone signal on every side. The signal stays for 2 seconds after the fire is gone.");
        scene.idle(110);

        scene.world().showSection(siren, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlock(sirenPos, s -> s.setValue(FactorySirenBlock.POWERED, true), false);
        scene.effects().indicateRedstone(sirenPos);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(sirenPos, Direction.NORTH))
            .text("A Factory Siren next to it sounds a horn while powered. Scroll its side to set how far it carries, 16 to 128 blocks.");
        scene.idle(120);

        scene.world().modifyBlock(detectorPos, s -> s.setValue(SmokeDetectorBlock.ALARM, 0), false);
        scene.world().modifyBlock(sirenPos, s -> s.setValue(FactorySirenBlock.POWERED, false), false);
        scene.world().modifyBlock(firePos, s -> s.setValue(BlockStateProperties.LIT, false), false);
        scene.world().showSection(pipes, Direction.EAST);
        scene.idle(4);
        scene.world().showSection(hydrant, Direction.DOWN);
        scene.idle(4);
        scene.world().showSection(wiring, Direction.DOWN);
        scene.idle(10);
        water(scene, util.grid().at(1, 2, 5), 2000);
        scene.world().propagatePipeChange(util.grid().at(1, 1, 5));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hydrantPos, Direction.NORTH))
            .text("A Fire Hydrant holds 2000 mB of water, filled from any pipe on its back or sides. Redstone wire from the detector powers it. It faces the way it sprays.");
        scene.idle(130);

        scene.world().modifyBlock(firePos, s -> s.setValue(BlockStateProperties.LIT, true), false);
        scene.idle(15);
        scene.world().modifyBlock(detectorPos, s -> s.setValue(SmokeDetectorBlock.ALARM, 2), false);
        scene.world().modifyBlock(sirenPos, s -> s.setValue(FactorySirenBlock.POWERED, true), false);
        scene.world().modifyBlock(dustA, s -> s.setValue(RedStoneWireBlock.POWER, 15), false);
        scene.world().modifyBlock(dustB, s -> s.setValue(RedStoneWireBlock.POWER, 14), false);
        scene.world().modifyBlock(dustC, s -> s.setValue(RedStoneWireBlock.POWER, 13), false);
        scene.world().modifyBlock(hydrantPos,
            s -> s.setValue(FireHydrantBlock.POWERED, true).setValue(FireHydrantBlock.ACTIVE, true), false);
        scene.overlay().showOutline(PonderPalette.BLUE, "spray", util.select().fromTo(3, 1, 4, 8, 1, 6), 80);
        scene.idle(30);
        scene.world().modifyBlock(firePos, s -> s.setValue(BlockStateProperties.LIT, false), false);
        scene.effects().indicateSuccess(firePos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(hydrantPos, Direction.NORTH))
            .text("Powered, it sprays a cone 8 blocks long, using 5 mB per tick. Fire in the cone goes out and burning creatures are put out and pushed back.");
        scene.idle(140);

        scene.world().modifyBlock(detectorPos, s -> s.setValue(SmokeDetectorBlock.ALARM, 0), false);
        scene.world().modifyBlock(sirenPos, s -> s.setValue(FactorySirenBlock.POWERED, false), false);
        scene.world().modifyBlock(dustA, s -> s.setValue(RedStoneWireBlock.POWER, 0), false);
        scene.world().modifyBlock(dustB, s -> s.setValue(RedStoneWireBlock.POWER, 0), false);
        scene.world().modifyBlock(dustC, s -> s.setValue(RedStoneWireBlock.POWER, 0), false);
        scene.world().modifyBlock(hydrantPos,
            s -> s.setValue(FireHydrantBlock.POWERED, false).setValue(FireHydrantBlock.ACTIVE, false), false);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hydrantPos, Direction.NORTH))
            .text("The fire is out, the detector goes quiet and the hydrant stops by itself. A Wrench turns the hydrant to aim it.");
        scene.idle(110);
    }

    // ---- Steam Vent ----------------------------------------------------------------------------------------------

    public static void steamVent(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/steam_vent", "Lifting Entities with the Steam Vent");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(3, 1, 3);
        BlockPos ventPos = util.grid().at(3, 2, 3);
        BlockPos tankPos = util.grid().at(1, 2, 3);
        BlockPos leverPos = util.grid().at(4, 2, 3);
        Selection burner = util.select().position(burnerPos);
        Selection vent = util.select().position(ventPos);
        Selection feed = util.select().fromTo(1, 1, 3, 2, 2, 3);
        Selection leverRig = util.select().fromTo(4, 1, 3, 4, 2, 3);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(vent, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(feed, Direction.EAST);
        scene.idle(10);
        water(scene, tankPos, 1000);
        scene.world().propagatePipeChange(util.grid().at(2, 2, 3));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(ventPos, Direction.NORTH))
            .text("A Steam Vent turns water into a rising column of steam when a lit Blaze Burner is under it. It takes water from any side but the top, and keeps 1000 mB.");
        scene.idle(130);

        scene.world().modifyBlock(ventPos, s -> s.setValue(SteamVentBlock.ACTIVE, true), false);
        scene.overlay().showOutline(PonderPalette.GREEN, "heated", util.select().fromTo(3, 3, 3, 3, 8, 3), 100);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 8, 3)))
            .text("On a Heated burner the steam rises 6 blocks. It carries players and creatures up at a gentle speed and cancels their fall damage. It uses 2 mB of water per tick.");
        scene.idle(130);

        scene.world().modifyBlock(burnerPos, s -> s.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        scene.idle(10);
        scene.overlay().showOutline(PonderPalette.FAST, "superheated", util.select().fromTo(3, 3, 3, 3, 14, 3), 100);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(util.grid().at(3, 14, 3)))
            .text("On a Superheated burner the column is 12 blocks tall. The lift is strongest at the bottom and fades towards the top, so it holds you up near the end.");
        scene.idle(130);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 6, 3)))
            .text("Sneaking inside the column sinks you instead: a way down. Creative flying players are not touched.");
        scene.idle(110);

        scene.world().showSection(leverRig, Direction.WEST);
        scene.idle(15);
        scene.overlay().showControls(util.vector().blockSurface(leverPos, Direction.UP), Pointing.DOWN, 30).rightClick();
        scene.world().modifyBlock(leverPos, s -> s.setValue(BlockStateProperties.POWERED, true), false);
        scene.world().modifyBlock(ventPos, s -> s.setValue(SteamVentBlock.ACTIVE, false), false);
        scene.effects().indicateRedstone(leverPos);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(ventPos, Direction.NORTH))
            .text("A redstone signal switches the vent off. It also stops by itself when it has no water, or no heat below it.");
        scene.idle(110);
    }

    // ---- Incinerator ---------------------------------------------------------------------------------------------

    public static void incinerator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/incinerator", "Destroying Waste with the Incinerator");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos incineratorPos = util.grid().at(3, 1, 3);
        BlockPos basinPos = util.grid().at(3, 2, 3);
        BlockPos mixerPos = util.grid().at(3, 4, 3);
        Selection incinerator = util.select().position(incineratorPos);
        Selection hopperRig = util.select().fromTo(2, 1, 3, 2, 2, 3);
        Selection fluidRig = util.select().fromTo(4, 1, 3, 5, 1, 3);
        Selection basin = util.select().position(basinPos);
        Selection mixerRig = util.select().fromTo(3, 4, 3, 4, 4, 3);

        scene.idle(5);
        scene.world().showSection(incinerator, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().blockSurface(incineratorPos, Direction.NORTH), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.ROTTEN_FLESH, 16));
        scene.idle(30);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(incineratorPos, Direction.NORTH))
            .text("The Incinerator destroys every item put into it, a full stack every tick. Use it by hand or feed it from a hopper, funnel, belt or Mechanical Arm.");
        scene.idle(130);

        scene.world().showSection(hopperRig, Direction.EAST);
        scene.idle(10);
        scene.world().showSection(fluidRig, Direction.WEST);
        scene.idle(10);
        water(scene, util.grid().at(5, 1, 3), 1000);
        scene.world().propagatePipeChange(util.grid().at(4, 1, 3));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(4, 1, 3), Direction.NORTH))
            .text("It also drains fluids: up to 50 mB per tick of anything piped into it. Spilled overflow, unwanted byproducts and leftover waste simply vanish.");
        scene.idle(130);

        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(incineratorPos, Direction.NORTH), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.COAL, 16));
        scene.idle(15);
        scene.world().modifyBlock(incineratorPos, s -> s.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(incineratorPos, Direction.NORTH))
            .text("Burnable items and fuel fluids are not wasted: their burn time is stored, up to 20000 ticks, and the Incinerator lights up. Lava counts as 20 ticks per mB.");
        scene.idle(140);

        scene.world().showSection(mixerRig, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(mixerRig, 32);
        scene.world().createItemOnBeltLike(basinPos, Direction.UP, new ItemStack(Items.IRON_INGOT));
        scene.world().createItemOnBeltLike(basinPos, Direction.UP, new ItemStack(Items.COPPER_INGOT));
        scene.world().modifyBlockEntity(mixerPos, MechanicalMixerBlockEntity.class, MechanicalMixerBlockEntity::startProcessingBasin);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(basinPos, Direction.NORTH))
            .text("While it burns it heats a Basin or boiler above it like a Kindled Blaze Burner: Heated recipes run. Burning waste makes the heat free.");
        scene.idle(140);
    }

    // ---- E-Stop --------------------------------------------------------------------------------------------------

    public static void emergencyStop(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/emergency_stop", "Halting Machines with the E-Stop");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos stopPos = util.grid().at(3, 2, 6);
        BlockPos gaugePos = util.grid().at(3, 1, 4);
        Selection line = util.select().fromTo(0, 1, 4, 5, 1, 4);
        Selection wall = util.select().fromTo(3, 1, 7, 3, 3, 7);
        Selection stop = util.select().position(stopPos);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(line, 64);
        scene.effects().rotationSpeedIndicator(gaugePos);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(0, 1, 4), Direction.NORTH))
            .text("A motor and a water wheel drive a network. Machines like these need a way to stop in a hurry.");
        scene.idle(110);

        scene.world().showSection(wall, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(stop, Direction.SOUTH);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stopPos, Direction.NORTH))
            .text("The E-Stop is a big red button for any wall, floor or ceiling. Press it and it latches down, and it gives off a full redstone signal.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().blockSurface(stopPos, Direction.NORTH), Pointing.DOWN, 40).rightClick();
        scene.idle(10);
        scene.world().modifyBlock(stopPos, s -> s.setValue(EmergencyStopBlock.STOPPED, true), false);
        scene.world().setKineticSpeed(line, 0);
        scene.overlay().showOutline(PonderPalette.RED, "range", util.select().fromTo(0, 1, 0, 8, 3, 8), 120);
        scene.effects().indicateRedstone(stopPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(gaugePos, Direction.NORTH))
            .text("Every motor, water wheel, engine and other generator within 16 blocks stops generating while it is latched. The whole network falls silent.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().blockSurface(stopPos, Direction.NORTH), Pointing.DOWN, 40).rightClick();
        scene.idle(10);
        scene.world().modifyBlock(stopPos, s -> s.setValue(EmergencyStopBlock.STOPPED, false), false);
        scene.world().setKineticSpeed(line, 64);
        scene.effects().rotationSpeedIndicator(gaugePos);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(stopPos, Direction.NORTH))
            .text("Press it again and everything starts up. Breaking the E-Stop releases it too. The latch survives a restart of the world.");
        scene.idle(120);
    }
}
