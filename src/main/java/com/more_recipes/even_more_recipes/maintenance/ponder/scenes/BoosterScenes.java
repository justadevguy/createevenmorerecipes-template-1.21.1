package com.more_recipes.even_more_recipes.maintenance.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;
import static com.more_recipes.even_more_recipes.maintenance.ponder.scenes.MaintenanceSceneKit.buff;
import static com.more_recipes.even_more_recipes.maintenance.ponder.scenes.MaintenanceSceneKit.tank;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.attachment.BuffAttachmentBlockEntity;
import com.more_recipes.even_more_recipes.maintenance.ponder.MaintenancePonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Booster Fluids scenes (in the Maintenance Ponder tag): Booster Injector, Hyper, Hydraulic Assist, Catalysis,
 * Afterburner and Booster Bay. Structures: {@code tools/ponder/booster.py} ({@code ponder/booster/*.nbt}); text: inline
 * literals numbered by {@code tools/gen_ponder_lang.py}. Numbers are hand-copied from {@code BuffGrades},
 * {@code MachineBuffs} and the block entities (guide {@code booster-fluids.md}): change them together.
 */
public final class BoosterScenes {

    private BoosterScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = MaintenancePonderTags.MAINTENANCE;
        helper.forComponents(id("booster_injector"), id("compressed_booster_injector"), id("booster_cell"))
            .addStoryBoard("booster/injector", BoosterScenes::injector, tag)
            .addStoryBoard("booster/hyper", BoosterScenes::hyper, tag)
            .addStoryBoard("booster/assist", BoosterScenes::assist, tag)
            .addStoryBoard("booster/catalysis", BoosterScenes::catalysis, tag);
        helper.forComponents(id("titanium_heat_sink"), id("cryosteel_heat_sink"), id("cryo_governor"))
            .addStoryBoard("booster/hyper", BoosterScenes::hyper, tag);
        helper.forComponents(id("afterburner"))
            .addStoryBoard("booster/afterburner", BoosterScenes::afterburner, tag);
        helper.forComponents(id("booster_bay"))
            .addStoryBoard("booster/bay", BoosterScenes::bay, tag);
    }

    private static void fill(CreateSceneBuilder scene, BlockPos attachment, Fluid fluid) {
        scene.world().modifyBlockEntity(attachment, BuffAttachmentBlockEntity.class,
            be -> be.tank().setFluid(new FluidStack(fluid, 1000)));
    }

    public static void injector(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("booster/injector", "The Booster Injector");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos millPos = util.grid().at(1, 1, 2);
        BlockPos injPos = util.grid().at(1, 1, 1);
        Selection mill = util.select().position(1, 0, 2).add(util.select().position(millPos));
        Selection feed = util.select().fromTo(0, 1, 0, 1, 1, 0);

        scene.idle(5);
        scene.world().showSection(mill, Direction.DOWN);
        scene.world().setKineticSpeed(mill, 32);
        scene.idle(10);
        scene.world().showSection(util.select().position(injPos), Direction.SOUTH);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(injPos, Direction.NORTH))
            .text("A Booster Injector sits on one face of a machine, like a Coolant Jacket, but takes any late-game booster fluid from a pipe and feeds the matching channel.");
        scene.idle(120);

        scene.world().showSection(feed, Direction.DOWN);
        scene.idle(10);
        tank(scene, util.grid().at(0, 1, 0), Fluids2.LIQUID_HELIUM.source().get(), 4000);
        fill(scene, injPos, Fluids2.LIQUID_HELIUM.source().get());
        buff(scene, millPos, BuffGrades.LIQUID_HELIUM);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(millPos))
            .text("Its tank holds 2,000 mB and tops the machine up 12 seconds at a time. Fluids that give nothing back leave nothing; others return a byproduct into the Injector's return tank, which a pipe can drain.");
        scene.idle(140);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(injPos))
            .text("A fluid the machine cannot use is refused. The Compressed Booster Injector covers all six faces with a 16,000 mB tank. The Booster Cell does the same by hand: 4,000 mB, one machine, 5 minutes per click.");
        scene.idle(130);
    }

    public static void hyper(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("booster/hyper", "Hyper Boosters and the Speed Ceiling");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos millPos = util.grid().at(1, 1, 2);
        BlockPos injPos = util.grid().at(1, 1, 1);
        Selection mill = util.select().position(1, 0, 2).add(util.select().position(millPos));

        scene.idle(5);
        scene.world().showSection(mill, Direction.DOWN);
        scene.world().setKineticSpeed(mill, 32);
        scene.world().showSection(util.select().position(2, 1, 2), Direction.WEST);
        scene.world().showSection(util.select().fromTo(0, 1, 0, 1, 1, 1), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("Normally no machine runs past x6 speed, however many Heat Sinks and Governors it has. The Hyper channel is the only thing that lifts that ceiling.");
        scene.idle(130);

        tank(scene, util.grid().at(0, 1, 0), Fluids2.LIQUID_HELIUM.source().get(), 4000);
        fill(scene, injPos, Fluids2.LIQUID_HELIUM.source().get());
        buff(scene, millPos, BuffGrades.LIQUID_HELIUM);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(millPos))
            .text("Liquid Helium gives x1.25 speed and lifts the ceiling to x7; Superfluid Coolant gives x1.5 and lifts it to x8. Helium boils off into Helium gas, Superfluid Coolant leaves Spent Coolant.");
        scene.idle(140);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 2)))
            .text("The extra ceiling only pays off with cap raisers: the Steel, Titanium (+1.25) and Cryosteel (+1.5) Heat Sinks and the Overclock or Cryo Governor (+1.5, whole network). Without them the machine stops short of it.");
        scene.idle(150);
    }

    public static void assist(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("booster/assist", "Hydraulic Assist");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pressPos = util.grid().at(2, 3, 2);
        BlockPos injPos = util.grid().at(2, 3, 1);
        Selection pillar = util.select().fromTo(2, 1, 2, 2, 3, 3);
        Selection feed = util.select().fromTo(1, 1, 0, 2, 3, 0);

        scene.idle(5);
        scene.world().showSection(pillar, Direction.DOWN);
        scene.world().setKineticSpeed(util.select().position(pressPos), 32);
        scene.world().setKineticSpeed(util.select().position(2, 3, 3), 32);
        scene.idle(15);
        scene.world().showSection(util.select().position(injPos), Direction.SOUTH);
        scene.world().showSection(feed, Direction.DOWN);
        scene.idle(10);
        tank(scene, util.grid().at(1, 3, 0), Fluids2.HYDRAULIC_FLUID.source().get(), 4000);
        fill(scene, injPos, Fluids2.HYDRAULIC_FLUID.source().get());
        buff(scene, pressPos, BuffGrades.HYDRAULIC_FLUID);
        scene.effects().indicateSuccess(pressPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(pressPos))
            .text("Hydraulic Assist speeds up machines that strike or press: Create's Mechanical Press, the Trip Hammer and the Stamping Presses. Hydraulic Fluid gives x1.5, Synthetic Hydraulic Fluid x2.");
        scene.idle(140);

        buff(scene, pressPos, BuffGrades.SYNTHETIC_HYDRAULIC_FLUID);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("Half of what is used comes back as Spent Oil. Assist multiplies with oil and the other channels, stops at the speed cap and never changes what a recipe produces.");
        scene.idle(130);
    }

    public static void catalysis(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("booster/catalysis", "Catalysis for Chemical Machines");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos machinePos = util.grid().at(2, 1, 2);
        BlockPos injPos = util.grid().at(2, 1, 1);
        Selection machine = util.select().fromTo(2, 1, 2, 2, 2, 2);

        scene.idle(5);
        scene.world().showSection(machine, Direction.DOWN);
        scene.world().setKineticSpeed(machine, 32);
        scene.idle(10);
        scene.world().showSection(util.select().position(injPos), Direction.SOUTH);
        scene.world().showSection(util.select().fromTo(1, 1, 0, 2, 1, 0), Direction.DOWN);
        scene.idle(10);
        tank(scene, util.grid().at(1, 1, 0), Fluids2.HYDROGEN_PEROXIDE.source().get(), 4000);
        fill(scene, injPos, Fluids2.HYDROGEN_PEROXIDE.source().get());
        buff(scene, machinePos, BuffGrades.HYDROGEN_PEROXIDE);
        scene.effects().indicateSuccess(machinePos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(injPos, Direction.NORTH))
            .text("The Catalysis channel speeds up chemical machines: Centrifuge, Autoclave, Reactor, Flotation Cell and the whole oil and chemical line. Hydrogen Peroxide gives x1.25, Fluorosulfuric Acid x1.5.");
        scene.idle(140);

        buff(scene, machinePos, BuffGrades.FLUOROSULFURIC_ACID);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(machinePos))
            .text("Peroxide falls back into Water and the superacid into Spent Superacid. A catalyst only saves time: the recipe's output never changes.");
        scene.idle(130);
    }

    public static void afterburner(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("booster/afterburner", "The Afterburner");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos leftPos = util.grid().at(1, 1, 2);
        BlockPos rightPos = util.grid().at(3, 1, 2);
        Selection mills = util.select().fromTo(1, 0, 2, 1, 1, 2).add(util.select().fromTo(3, 0, 2, 3, 1, 2));

        scene.idle(5);
        scene.world().showSection(util.select().position(burnerPos), Direction.DOWN);
        scene.world().showSection(mills, Direction.DOWN);
        scene.world().setKineticSpeed(mills, 32);
        scene.world().showSection(util.select().fromTo(2, 1, 0, 2, 1, 1), Direction.DOWN);
        scene.idle(10);
        tank(scene, util.grid().at(2, 1, 0), Fluids2.ROCKET_KEROSENE.source().get(), 4000);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(burnerPos))
            .text("The Afterburner holds 2,000 mB of Rocket Kerosene or Hypergolic Fuel (pipe in, no pipe out). Fill it and it waits for a redstone signal.");
        scene.idle(130);

        scene.world().showSection(util.select().position(2, 2, 2), Direction.DOWN);
        scene.idle(10);
        scene.world().toggleRedstonePower(util.select().position(2, 2, 2));
        buff(scene, leftPos, BuffGrades.ROCKET_KEROSENE);
        buff(scene, rightPos, BuffGrades.ROCKET_KEROSENE);
        scene.effects().indicateSuccess(leftPos);
        scene.effects().indicateSuccess(rightPos);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(burnerPos))
            .text("A rising redstone edge fires one burst into every machine touching it: Rocket Kerosene gives x2.5 for 20 seconds (100 mB each), Hypergolic Fuel x3 (200 mB each).");
        scene.idle(150);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(rightPos))
            .text("Machines share one Overdrive cooldown, so one still cooling down is skipped for free. Cooling buffs shorten the wait.");
        scene.idle(130);
    }

    public static void bay(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("booster/bay", "The Booster Bay");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bayPos = util.grid().at(5, 1, 3);
        BlockPos sawPos = util.grid().at(3, 1, 3);
        BlockPos drillPos = util.grid().at(2, 1, 3);
        Selection line = util.select().fromTo(1, 1, 3, 6, 1, 3);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().setKineticSpeed(line, 32);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bayPos))
            .text("A Booster Bay is a Service Bay for booster fluids. On a shaft line it spends 16 stress per RPM and serves up to 64 machines within 24 blocks.");
        scene.idle(130);

        scene.world().showSection(util.select().fromTo(5, 1, 4, 5, 1, 5), Direction.DOWN);
        scene.idle(10);
        tank(scene, util.grid().at(5, 1, 5), Fluids2.LIQUID_HELIUM.source().get(), 4000);
        buff(scene, sawPos, BuffGrades.LIQUID_HELIUM);
        buff(scene, drillPos, BuffGrades.LIQUID_HELIUM);
        scene.effects().indicateSuccess(sawPos);
        scene.effects().indicateSuccess(drillPos);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(sawPos))
            .text("It has four booster tanks of 8,000 mB (one fluid each) and four return tanks of 4,000 mB. Every two seconds it gives each machine the best grade it can use, fluids it cannot use are skipped.");
        scene.idle(150);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bayPos))
            .text("A comparator reads the fullest tank, and a Display Source shows the tank levels.");
        scene.idle(120);
    }
}
