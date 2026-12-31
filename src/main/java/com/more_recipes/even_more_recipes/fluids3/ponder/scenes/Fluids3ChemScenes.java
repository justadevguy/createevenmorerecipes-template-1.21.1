package com.more_recipes.even_more_recipes.fluids3.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.clientData;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.particles;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.plate;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.putTank;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.reactor.ReactorBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.chem.OzoneGeneratorBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.ponder.Fluids3PonderTags;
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
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Exotic Chemistry scenes: the Titanium Chemical Reactor, the Ozone Generator and the PTFE tier (superacid against pipes).
 * Structures: {@code tools/ponder/fluids3.py}. Numbers come from {@code TitaniumReactorBlockEntity},
 * {@code OzoneGeneratorBlockEntity}, {@code FluidTier} (corrosion resistance) and the guide ("Chat 2 as built"). Ponder runs
 * no server logic, so every fill, run and status is set by hand (see {@link Fluids3SceneKit}).
 */
public final class Fluids3ChemScenes {

    private Fluids3ChemScenes() {}

    private static final ResourceLocation FLUIDS3 = Fluids3PonderTags.FLUIDS3;

    /** Called from {@code Fluids3PonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("titanium_chemical_reactor"), id("compressed_titanium_chemical_reactor"))
            .addStoryBoard("fluids3/titanium_reactor", Fluids3ChemScenes::titaniumReactor, FLUIDS3);
        helper.forComponents(id("ozone_generator"), id("compressed_ozone_generator"))
            .addStoryBoard("fluids3/ozone_generator", Fluids3ChemScenes::ozoneGenerator, FLUIDS3);
        helper.forComponents(id("ptfe_fluid_pipe"), id("ptfe_fluid_tank"), id("compressed_ptfe_fluid_pipe"),
                id("compressed_ptfe_fluid_tank"), id("ptfe_tape"))
            .addStoryBoard("fluids3/ptfe", Fluids3ChemScenes::ptfe, FLUIDS3);
    }

    private static void burnerHeat(CreateSceneBuilder scene, BlockPos pos, HeatLevel heat) {
        scene.world().modifyBlock(pos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), false);
    }

    // ---- Titanium Chemical Reactor ------------------------------------------------------------------------------

    public static void titaniumReactor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids3/titanium_reactor", "The Titanium Chemical Reactor");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos burnerPos = util.grid().at(4, 1, 3);
        BlockPos reactorPos = util.grid().at(4, 2, 3);
        BlockPos westTank = util.grid().at(1, 2, 3);
        BlockPos northTank = util.grid().at(4, 2, 1);
        BlockPos eastTank = util.grid().at(7, 2, 3);
        Selection burner = util.select().position(burnerPos);
        Selection reactor = util.select().position(reactorPos);
        Selection motor = util.select().position(4, 3, 3);
        Selection kinetics = util.select().position(4, 3, 3).add(util.select().position(reactorPos));
        Selection westRig = util.select().fromTo(1, 1, 3, 3, 2, 3);
        Selection northRig = util.select().fromTo(4, 2, 1, 4, 2, 2).add(util.select().position(4, 1, 1));
        Selection eastRig = util.select().fromTo(5, 2, 3, 7, 2, 3).add(util.select().position(7, 1, 3));

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(reactor, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(motor, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(reactorPos, Direction.NORTH))
            .text("The Titanium Chemical Reactor is a Chemical Reactor with titanium parts. It runs every ordinary recipe 1.5 times as fast, from a shaft in its top face at 16 su per RPM, and its lined tanks are never harmed by superacids.");
        scene.idle(170);

        scene.world().showSection(westRig, Direction.EAST);
        scene.world().showSection(northRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, westTank, fluid("chloroform", 4000));
        tank(scene, northTank, fluid("hydrofluoric_acid", 4000));
        ItemStack catalyst = item("zeolite_catalyst", 1);
        scene.world().modifyBlockEntity(reactorPos, ReactorBlockEntity.class, be -> {
            be.inputs[0].setFluid(fluid("chloroform", 250));
            be.inputs[1].setFluid(fluid("hydrofluoric_acid", 500));
            be.catalystInv.setStackInSlot(0, catalyst.copy());
        });
        clientData(scene, reactorPos, ReactorBlockEntity.class, (tag, reg) -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("NeedsCatalyst", false);
            tag.putInt("NeedsHeat", 1);
            tag.putInt("RecipeTime", 200);
        });
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(reactorPos, Direction.WEST))
            .text("Some recipes are marked Titanium only in JEI, and the plain Reactor skips them. Chlorodifluoromethane is one: Chloroform and Hydrofluoric Acid, a Heated burner and a Zeolite Catalyst. Without heat the Reactor waits.");
        scene.idle(180);

        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(reactorPos.above());
        clientData(scene, reactorPos, ReactorBlockEntity.class, (tag, reg) -> {
            tag.putBoolean("Running", true);
            tag.putInt("NeedsHeat", 0);
            tag.putInt("HeatLevel", HeatLevel.KINDLED.ordinal());
            tag.putFloat("Progress", 100);
        });
        scene.effects().indicateSuccess(burnerPos);
        scene.idle(30);
        scene.world().showSection(eastRig, Direction.WEST);
        scene.world().setKineticSpeed(kinetics, 0);
        scene.world().modifyBlockEntity(reactorPos, ReactorBlockEntity.class, be -> {
            be.inputs[0].setFluid(net.neoforged.neoforge.fluids.FluidStack.EMPTY);
            be.inputs[1].setFluid(net.neoforged.neoforge.fluids.FluidStack.EMPTY);
            be.outputA.setFluid(fluid("chlorodifluoromethane", 250));
            be.outputB.setFluid(fluid("hydrochloric_acid", 250));
        });
        clientData(scene, reactorPos, ReactorBlockEntity.class, (tag, reg) -> {
            tag.putBoolean("Active", false);
            tag.putBoolean("Running", false);
            tag.putFloat("Progress", 0);
        });
        tank(scene, eastTank, fluid("chlorodifluoromethane", 250));
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(eastTank, Direction.NORTH))
            .text("500 mB of Hydrofluoric Acid and 250 mB of Chloroform give 250 mB of Chlorodifluoromethane and 250 mB of Hydrochloric Acid, each into its own output tank. Pipes fill only the inputs and drain only the outputs.");
        scene.idle(170);

        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(reactorPos))
            .text("The other Titanium-only recipes make Fluorosulfuric Acid, regenerate Spent Superacid with Fluorine, turn Chlorodifluoromethane into Tetrafluoroethylene, and use superacid to crack and isomerize oils and to alkylate. Only a PTFE pipe can carry the product.");
        scene.idle(180);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(reactorPos, Direction.EAST))
            .text("The Compressed Titanium Chemical Reactor adds the Compressed Reactor's 8 times larger tanks and 16 runs per cycle, at 8 times the stress.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Ozone Generator ----------------------------------------------------------------------------------------

    public static void ozoneGenerator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids3/ozone_generator", "The Ozone Generator");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos genPos = util.grid().at(3, 1, 3);
        BlockPos platePos = util.grid().at(3, 2, 3);
        BlockPos feedTank = util.grid().at(3, 1, 1);
        BlockPos ozoneTank = util.grid().at(3, 1, 5);
        Selection kinetics = util.select().fromTo(1, 1, 3, 3, 1, 3);
        Selection feedRig = util.select().fromTo(3, 1, 1, 3, 1, 2);
        Selection outRig = util.select().fromTo(3, 1, 4, 3, 1, 5);
        Selection plate = util.select().position(platePos);

        scene.idle(5);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 1, 3));
        clientData(scene, genPos, OzoneGeneratorBlockEntity.class,
            (tag, reg) -> tag.putInt("Status", OzoneGeneratorBlockEntity.Status.SLOW.ordinal()));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(genPos))
            .text("The Ozone Generator is a corona-discharge cell. It turns on a shaft through either end, at 12 su per RPM, and needs at least 32 RPM. Slower, it only says it is too slow.");
        scene.idle(160);

        scene.world().showSection(feedRig, Direction.SOUTH);
        scene.world().showSection(outRig, Direction.NORTH);
        scene.idle(10);
        tank(scene, feedTank, fluid("oxygen", 4000));
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 1, 3));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(genPos, Direction.NORTH))
            .text("Every second it makes 5 mB times RPM over 32 of Ozone, 10 mB a second at 64 RPM. Each mB of Ozone costs 2 mB of Oxygen, or 10 mB of Compressed Air. The feed tank takes 4,000 mB, fill only, and the Ozone tank 4,000 mB, drain only.");
        for (int i = 0; i < 6; i++) {
            int feed = 2000 - 150 * (i + 1);
            int out = 200 * (i + 1);
            clientData(scene, genPos, OzoneGeneratorBlockEntity.class, (tag, reg) -> {
                putTank(tag, reg, "Feed", 4000, fluid("oxygen", feed));
                putTank(tag, reg, "Ozone", 4000, fluid("ozone", out));
                tag.putInt("Status", OzoneGeneratorBlockEntity.Status.WORKING.ordinal());
                tag.putFloat("Rate", 10f);
            });
            tank(scene, ozoneTank, fluid("ozone", out));
            scene.idle(28);
        }
        scene.idle(10);

        scene.world().showSection(plate, Direction.DOWN);
        scene.idle(10);
        plate(scene, platePos, ColdLevel.CHILLED, fluid("chilled_water", 1000));
        clientData(scene, genPos, OzoneGeneratorBlockEntity.class, (tag, reg) -> {
            tag.putInt("Cold", ColdLevel.CHILLED.ordinal());
            tag.putFloat("Rate", 15f);
        });
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(platePos))
            .text("A Cold Plate beside it raises the output as for the Atmospheric Water Generator: 1.5 times at Chilled, 2.5 at Frozen, 3 at Cryogenic. The generator asks the plate for Chilled coolant while it runs.");
        scene.idle(160);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(ozoneTank))
            .text("Ozone is toxic and mildly corrosive, so keep its pipes closed and use a resistant metal such as Steel. In a Chemical Reactor it disinfects Greywater into Potable Water and splits Ethylene into Formaldehyde.");
        scene.idle(170);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(genPos, Direction.NORTH))
            .text("The Compressed Ozone Generator has 8 times the tanks, the output and the stress.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- PTFE ---------------------------------------------------------------------------------------------------

    public static void ptfe(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids3/ptfe", "PTFE: Plumbing for Superacids");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos steelAcid = util.grid().at(0, 1, 2);
        BlockPos steelPipe = util.grid().at(2, 1, 2);
        BlockPos ptfeAcid = util.grid().at(0, 1, 6);
        BlockPos ptfePipe = util.grid().at(2, 1, 6);
        Selection rowSteel = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection rowPtfe = util.select().fromTo(0, 1, 6, 4, 1, 6);
        Vec3 steelTop = util.vector().topOf(steelPipe);

        scene.idle(5);
        scene.world().showSection(rowSteel, Direction.DOWN);
        scene.idle(10);
        tank(scene, steelAcid, fluid("fluorosulfuric_acid", 4000));
        scene.idle(10);
        particles(scene, steelTop, new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.RAW_IRON_BLOCK.defaultBlockState()),
            new Vec3(0, -0.02, 0), .6f, 40);
        scene.effects().indicateRedstone(steelPipe);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(steelTop)
            .text("Fluorosulfuric Acid and Fluorine are superacids, corrosion class C3. They eat Steel, Cast Iron, Titanium, Blazesteel and PVC as fast as a strong acid, and Copper, Iron and Bronze twice as fast. Only PTFE holds them.");
        scene.idle(180);

        scene.overlay().showControls(steelTop, Pointing.DOWN, 40).rightClick().withItem(item("ptfe_tape", 1));
        scene.idle(15);
        scene.effects().indicateSuccess(steelPipe);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(steelTop)
            .text("PTFE Tape, four from one PTFE Sheet, patches a rusting or leaking pipe just as a Pipe Patch does. Against a superacid it only buys time.");
        scene.idle(160);

        particles(scene, steelTop, new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.YELLOW_CONCRETE.defaultBlockState()),
            new Vec3(0, -0.02, 0), .9f, 30);
        scene.idle(30);
        scene.world().destroyBlock(steelPipe);
        particles(scene, steelTop, ParticleTypes.POOF, new Vec3(0, 0.03, 0), .8f, 6);
        scene.world().createItemEntity(util.vector().centerOf(steelPipe), util.vector().of(0, .1f, 0), item("corroded_pipe", 1));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(steelPipe))
            .text("Left alone, the Steel pipe leaks and bursts, and drops a Corroded Pipe.");
        scene.idle(140);

        scene.world().modifyEntities(ItemEntity.class, Entity::discard);
        scene.world().showSection(rowPtfe, Direction.DOWN);
        scene.idle(10);
        tank(scene, ptfeAcid, fluid("fluorosulfuric_acid", 4000));
        scene.idle(10);
        scene.effects().indicateSuccess(ptfePipe);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(ptfePipe))
            .text("PTFE pipes, tanks, pumps and valves shrug it off for ever. A PTFE part is a Create part with two PTFE Sheets, and a PTFE pipe is two Create pipes and a Sheet, for two. PTFE is plastic, so no steam engine.");
        scene.idle(160);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 1, 6)))
            .text("PTFE Sheets come from PTFE Resin, polymerized Tetrafluoroethylene. A Compressed PTFE pipe is 8 PTFE pipes around a Titanium plate, and Compressed PTFE parts hold superacid too.");
        scene.idle(160);
        scene.markAsFinished();
    }
}
