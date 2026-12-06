package com.more_recipes.even_more_recipes.foundry.ponder.scenes;

import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.converter;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.input;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.machineState;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.output;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.setInputFluid;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.setTank;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.startPour;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.stove;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasterBlockEntity;
import com.more_recipes.even_more_recipes.foundry.FoundryFluids;
import com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverterBlockEntity;
import com.more_recipes.even_more_recipes.foundry.materials.FoundryMaterials;
import com.more_recipes.even_more_recipes.ore_processing.Alloys;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Foundry update's Bessemer Converter and Sand Caster scenes. Structures: {@code tools/ponder/foundry_bessemer_caster.py}
 * ({@code assets/createevenmorerecipes/ponder/foundry/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so the machines are scripted by hand
 * ({@link FoundrySceneKit}). Numbers come from {@code converting/steel}, {@code BessemerConverterBlockEntity} and the
 * {@code sand_casting} recipes.
 */
public final class ConverterCasterScenes {

    private ConverterCasterScenes() {}

    private static final ResourceLocation FOUNDRY = id("foundry");
    private static final ResourceLocation FABRICATION = id("fabrication");

    /** Called from {@code FoundryPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("bessemer_converter"), id("refractory_lining"))
            .addStoryBoard("foundry/bessemer", ConverterCasterScenes::bessemer, FOUNDRY);
        helper.forComponents(id("sand_caster"), id("casting_sand"), id("cast_iron_gear"))
            .addStoryBoard("foundry/sand_caster", ConverterCasterScenes::sandCaster,
                AllCreatePonderTags.KINETIC_APPLIANCES, FOUNDRY, FABRICATION);
    }

    private static ItemStack lining() {
        return FoundryMaterials.REFRACTORY_LINING.toStack();
    }

    // ---- Bessemer Converter --------------------------------------------------------------------------------------

    public static void bessemer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("foundry/bessemer", "Blowing Steel in the Bessemer Converter");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos converterPos = util.grid().at(4, 2, 4);
        BlockPos stovePos = util.grid().at(4, 1, 4);
        BlockPos tankPos = util.grid().at(4, 4, 4);
        Selection converter = util.select().position(converterPos);
        Selection stoveBlock = util.select().position(stovePos);
        Selection westRig = util.select().fromTo(2, 2, 4, 3, 2, 4);
        Selection eastRig = util.select().fromTo(5, 2, 4, 6, 2, 4);
        Selection northRig = util.select().fromTo(4, 2, 2, 4, 2, 3);
        Selection southRig = util.select().fromTo(4, 2, 5, 4, 2, 6);
        Selection allBellows = westRig.copy().add(eastRig).add(northRig).add(southRig);
        Selection stoveRig = util.select().fromTo(4, 1, 5, 4, 1, 6);
        Selection feed = util.select().fromTo(4, 3, 4, 4, 4, 4);
        FluidStack castIron = new FluidStack(FoundryFluids.MOLTEN_CAST_IRON.source().get(), 900);
        FluidStack steel = new FluidStack(Alloys.MOLTEN_STEEL.source().get(), 540);

        scene.idle(5);
        scene.world().showSection(converter, Direction.DOWN);
        scene.idle(15);
        converter(scene, converterPos, 0, 20, 20, 0, false, 0, false);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(converterPos))
            .text("The Bessemer Converter blows Molten Cast Iron into Molten Steel: 900 mB of iron and two flux give 540 mB of steel. It is the hard way to Steel.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(converterPos), Pointing.DOWN, 40).rightClick()
            .withItem(lining());
        scene.idle(15);
        converter(scene, converterPos, 8, 20, 20, 0, false, 0, false);
        scene.effects().indicateSuccess(converterPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(converterPos))
            .text("A new vessel has no lining and will not run. Right-click it with Refractory Lining: that lines it for 8 blows.");
        scene.idle(130);

        scene.world().showSection(westRig, Direction.EAST);
        scene.idle(4);
        scene.world().showSection(eastRig, Direction.WEST);
        scene.idle(4);
        scene.world().showSection(northRig, Direction.SOUTH);
        scene.idle(4);
        scene.world().showSection(southRig, Direction.NORTH);
        scene.idle(10);
        scene.world().setKineticSpeed(allBellows, 256);
        converter(scene, converterPos, 8, 900, 900, 0, false, 4.0f, false);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(3, 2, 4), Direction.NORTH))
            .text("It needs four Bellows at full speed (256 RPM), one on each side, for 4.0 air in total. With less air, or only air, it heats to 900°C and does nothing.");
        scene.idle(140);

        scene.world().showSection(stoveBlock, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(stoveRig, Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(stoveRig, 256);
        stove(scene, stovePos, true, 1200, 0, 1);
        converter(scene, converterPos, 8, 1600, 1600, 0, false, 4.0f, true);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stovePos, Direction.NORTH))
            .text("It also needs a hot blast from a Hot Blast Stove under it, burning any fuel. With the air and the blast it heats to 1600°C, and the recipe asks for 1500°C.");
        scene.idle(140);

        scene.world().showSection(feed, Direction.DOWN);
        scene.idle(10);
        tank(scene, tankPos, castIron);
        scene.world().modifyBlockEntity(converterPos, BessemerConverterBlockEntity.class, be -> be.input.setFluid(castIron.copy()));
        scene.overlay().showControls(util.vector().blockSurface(converterPos, Direction.NORTH), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.CALCITE, 2));
        scene.idle(15);
        scene.world().modifyBlockEntity(converterPos, BessemerConverterBlockEntity.class,
            be -> be.fluxInv.setStackInSlot(0, new ItemStack(Items.CALCITE, 2)));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(converterPos, Direction.NORTH))
            .text("Pipes on the top fill its 1,800 mB input tank with Molten Cast Iron, and two flux (Calcite or Limestone) go into the flux slot, by hand or a funnel.");
        scene.idle(140);

        converter(scene, converterPos, 8, 1600, 1600, 300, true, 4.0f, true);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(converterPos))
            .text("The blow takes 600 ticks, with flames at the mouth. If the air or the hot blast falls short, the progress runs back down, so keep all four Bellows and the Stove running.");
        scene.idle(140);

        converter(scene, converterPos, 7, 1600, 1600, 0, false, 4.0f, true);
        scene.world().modifyBlockEntity(converterPos, BessemerConverterBlockEntity.class, be -> {
            be.input.setFluid(FluidStack.EMPTY);
            be.fluxInv.setStackInSlot(0, ItemStack.EMPTY);
            be.output.setFluid(steel.copy());
            be.outputInv.setStackInSlot(0, OreProcessing.SLAG.toStack());
        });
        setTank(scene, tankPos, FluidStack.EMPTY);
        startPour(scene, converterPos);
        scene.idle(60);
        scene.effects().indicateSuccess(converterPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(converterPos))
            .text("Then the vessel tips and pours: 540 mB of Molten Steel into its 2,160 mB output tank and a Slag into its output slots. Pipes drain the tank, the top face too, and an empty hand takes the Slag.");
        scene.idle(140);

        converter(scene, converterPos, 0, 1600, 1600, 0, false, 4.0f, true);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(converterPos))
            .text("Every finished blow wears the lining down by 1. At 0 the vessel says Needs relining and stops, whatever is inside.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(converterPos), Pointing.DOWN, 40).rightClick()
            .withItem(lining());
        scene.idle(15);
        converter(scene, converterPos, 8, 1600, 1600, 0, false, 4.0f, true);
        scene.effects().indicateSuccess(converterPos);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(converterPos))
            .text("A fresh Refractory Lining, crafted from Firebricks, Fireclay Balls and a Cast Iron Sheet, sets it to 8 blows again.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Sand Caster ---------------------------------------------------------------------------------------------

    public static void sandCaster(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("foundry/sand_caster", "Casting Gears with the Sand Caster");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos casterPos = util.grid().at(2, 2, 2);
        BlockPos tankPos = util.grid().at(0, 2, 2);
        Selection burner = util.select().position(burnerPos);
        Selection caster = util.select().position(casterPos);
        Selection drive = util.select().fromTo(2, 3, 2, 2, 4, 2);
        Selection feed = util.select().fromTo(0, 1, 2, 1, 2, 2);
        FluidStack iron = new FluidStack(FoundryFluids.MOLTEN_CAST_IRON.source().get(), 1800);
        FluidStack steel = new FluidStack(Alloys.MOLTEN_STEEL.source().get(), 1800);

        scene.idle(5);
        scene.world().showSection(caster, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive.copy().add(caster), 32);
        machineState(scene, casterPos, State.NEEDS_HEAT);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(casterPos))
            .text("The Sand Caster is turned from above and casts parts in sand moulds. It needs at least Heated right below it, so with nothing there it just waits.");
        scene.idle(140);

        scene.world().showSection(burner, Direction.DOWN);
        machineState(scene, casterPos, State.IDLE);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(burnerPos))
            .text("A Blaze Burner is enough. A Lava Heater, a Heat Exchanger or a Coke Firebox work as well. Heated is all it asks for, and the heater only burns while the Caster is working.");
        scene.idle(120);

        scene.world().showSection(feed, Direction.EAST);
        tank(scene, tankPos, new FluidStack(FoundryFluids.MOLTEN_CAST_IRON.source().get(), 4000));
        setInputFluid(scene, casterPos, iron);
        scene.idle(20);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(1, 2, 2)))
            .text("Molten metal is piped into its 2,000 mB tank. It only takes the metals its recipes use: Molten Cast Iron from a Blast Furnace, and Molten Steel.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(casterPos), Pointing.DOWN, 30).rightClick()
            .withItem(FoundryMaterials.CASTING_SAND.toStack(4));
        scene.idle(10);
        input(scene, casterPos, SandCasterBlockEntity.SAND_SLOT, FoundryMaterials.CASTING_SAND.toStack(4));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(casterPos))
            .text("Every cast breaks one mould: it takes 1 Casting Sand, in its own slot, whatever the batch. A Mixer makes 4 Casting Sand from 4 Sand, a Clay Ball and 100 mB of water.");
        scene.idle(140);

        scene.world().setFilterData(caster, SandCasterBlockEntity.class, FoundryMaterials.CAST_IRON_GEAR.toStack());
        scene.overlay().showFilterSlotInput(util.vector().blockSurface(casterPos, Direction.NORTH), Direction.NORTH, 90);
        scene.idle(10);
        machineState(scene, casterPos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(casterPos, Direction.NORTH))
            .text("With the filter on a Cast Iron Gear, 1,800 mB of Molten Cast Iron and one Casting Sand cast 21 Cast Iron Gears. They have no crafting recipe: this is the only way to get them.");
        scene.idle(140);

        input(scene, casterPos, SandCasterBlockEntity.SAND_SLOT, FoundryMaterials.CASTING_SAND.toStack(3));
        setInputFluid(scene, casterPos, FluidStack.EMPTY);
        output(scene, casterPos, 0, FoundryMaterials.CAST_IRON_GEAR.toStack(21));
        machineState(scene, casterPos, State.IDLE);
        scene.effects().indicateSuccess(casterPos);
        scene.idle(15);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(casterPos))
            .text("The gears wait in the output buffer for an empty hand, a funnel or a Mechanical Arm. With no filter, the recipe with the lowest id runs, which is the Flange.");
        scene.idle(110);

        output(scene, casterPos, 0, ItemStack.EMPTY);
        tank(scene, tankPos, steel);
        setInputFluid(scene, casterPos, steel);
        scene.world().setFilterData(caster, SandCasterBlockEntity.class, TripHammers.STEEL_GEAR.toStack());
        scene.idle(10);
        machineState(scene, casterPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().topOf(casterPos))
            .text("Molten Steel casts Steel Gears the same way: 1,800 mB and one Casting Sand make 21.");
        scene.idle(130);
        setInputFluid(scene, casterPos, FluidStack.EMPTY);
        output(scene, casterPos, 0, TripHammers.STEEL_GEAR.toStack(21));
        machineState(scene, casterPos, State.IDLE);
        scene.effects().indicateSuccess(casterPos);
        scene.idle(30);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(casterPos))
            .text("Cast Iron Flanges, Cogwheels and Large Cogwheels (the planks are the pattern), Cauldrons and Steel Casings come out of the same machine. Every casting recipe is listed in JEI.");
        scene.idle(140);
        scene.markAsFinished();
    }
}
