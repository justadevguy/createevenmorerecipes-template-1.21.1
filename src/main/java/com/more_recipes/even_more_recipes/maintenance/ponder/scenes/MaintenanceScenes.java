package com.more_recipes.even_more_recipes.maintenance.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;
import static com.more_recipes.even_more_recipes.maintenance.ponder.scenes.MaintenanceSceneKit.buff;
import static com.more_recipes.even_more_recipes.maintenance.ponder.scenes.MaintenanceSceneKit.deployerHolds;
import static com.more_recipes.even_more_recipes.maintenance.ponder.scenes.MaintenanceSceneKit.lubricate;
import static com.more_recipes.even_more_recipes.maintenance.ponder.scenes.MaintenanceSceneKit.tank;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.MaintenanceFluids;
import com.more_recipes.even_more_recipes.maintenance.MaintenanceItems;
import com.more_recipes.even_more_recipes.maintenance.attachment.BuffAttachmentBlockEntity;
import com.more_recipes.even_more_recipes.maintenance.ponder.MaintenancePonderTags;
import com.more_recipes.even_more_recipes.maintenance.service.ServiceBayBlockEntity;
import com.more_recipes.even_more_recipes.maintenance.service.ServiceGaugeBlock;
import com.more_recipes.even_more_recipes.maintenance.tools.MaintenanceTools;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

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
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Maintenance update's scenes: buff items (with the Kit and Tablet), the Coolant Jacket / Cutting Fluid Nozzle,
 * Fuel Economy, the Overdrive Coil, the speed cap (Heat Sinks, Overclock Governor) and the Service Bay with a Service
 * Gauge. Structures: {@code tools/ponder/maintenance.py} ({@code ponder/maintenance/*.nbt}); text: inline literals
 * numbered by {@code tools/gen_ponder_lang.py}.
 * <p>
 * Ponder has no server logic, so the scenes write buffs, tank levels and block states by hand
 * ({@link MaintenanceSceneKit}). Numbers in the text are hand-copied from {@code BuffGrades}, {@code MachineBuffs} and
 * the block entities: change them together.
 */
public final class MaintenanceScenes {

    private MaintenanceScenes() {}

    /** Called from {@code MaintenancePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = MaintenancePonderTags.MAINTENANCE;
        helper.forComponents(id("ice_pack"), id("packed_ice_pack"), id("blue_ice_pack"), id("felt_pad"),
                id("cork_mount"), id("spring_mount"), id("rubber_isolator"), id("sorting_reagent"), id("refining_reagent"),
                id("zeolite_reagent"), id("prismatic_reagent"), id("maintenance_kit"), id("maintenance_tablet"))
            .addStoryBoard("maintenance/buff_items", MaintenanceScenes::buffItems, tag);
        helper.forComponents(id("coolant_jacket"), id("compressed_coolant_jacket"), id("cutting_fluid_nozzle"),
                id("compressed_cutting_fluid_nozzle"), id("oxygen_lance"), id("compressed_oxygen_lance"))
            .addStoryBoard("maintenance/attachments", MaintenanceScenes::attachments, tag);
        helper.forComponents(id("fuel_stabilizer"), id("combustion_catalyst"), id("blazing_additive"))
            .addStoryBoard("maintenance/fuel_economy", MaintenanceScenes::fuelEconomy, tag);
        helper.forComponents(id("overdrive_coil"), id("overdrive_charge"), id("supercharged_overdrive_charge"))
            .addStoryBoard("maintenance/overdrive_coil", MaintenanceScenes::overdriveCoil, tag);
        helper.forComponents(id("bronze_heat_sink"), id("cast_iron_heat_sink"), id("steel_heat_sink"),
                id("overclock_governor"))
            .addStoryBoard("maintenance/speed_cap", MaintenanceScenes::speedCap, tag);
        helper.forComponents(id("service_bay"), id("compressed_service_bay"), id("service_gauge"))
            .addStoryBoard("maintenance/service_bay", MaintenanceScenes::serviceBay, tag);
    }

    public static void buffItems(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("maintenance/buff_items", "Buffing Machines with Maintenance Items");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos millPos = util.grid().at(2, 1, 2);
        BlockPos deployerPos = util.grid().at(3, 1, 2);
        Selection mill = util.select().position(2, 0, 2).add(util.select().position(millPos));
        Selection deployer = util.select().fromTo(3, 1, 2, 3, 1, 3);

        scene.idle(5);
        scene.world().showSection(mill, Direction.DOWN);
        scene.world().setKineticSpeed(mill, 32);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("Maintenance items give a machine a buff for a while. Each belongs to a channel: Cooling, Damping, Fuel Economy, Overdrive or Byproduct Recovery.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.DOWN, 50).rightClick()
            .withItem(new ItemStack(MaintenanceItems.ICE_PACK.get()));
        scene.idle(10);
        buff(scene, millPos, BuffGrades.ICE_PACK);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(millPos))
            .text("Right-click a machine to apply one. Cooling speeds it up: an Ice Pack gives x1.1 for 5 minutes, a Packed Ice Pack x1.2 for 10 and a Blue Ice Pack x1.3 for 20.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.DOWN, 50).rightClick()
            .withItem(new ItemStack(MaintenanceItems.FELT_PAD.get()));
        scene.idle(10);
        buff(scene, millPos, BuffGrades.FELT_PAD);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("Channels multiply with each other and with oil. Damping lowers stress (Felt Pad x0.9, Cork Mount x0.8, Spring Mount x0.7, Rubber Isolator x0.6); on a generator it raises capacity instead.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.DOWN, 50).rightClick()
            .withItem(new ItemStack(MaintenanceItems.SORTING_REAGENT.get()));
        scene.idle(10);
        buff(scene, millPos, BuffGrades.SORTING_REAGENT);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("Byproduct Recovery raises the chance of chanced outputs: Sorting Reagent x1.1, Refining x1.25, Zeolite x1.35, Prismatic x1.5. It never touches a recipe that makes metal.");
        scene.idle(130);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(millPos))
            .text("In one channel the better grade replaces the worse, the same grade adds time, and a worse one is refused while the better one lasts.");
        scene.idle(120);

        scene.world().showSection(deployer, Direction.WEST);
        scene.world().setKineticSpeed(deployer, 16);
        scene.idle(10);
        deployerHolds(scene, util, deployerPos, MaintenanceItems.BLUE_ICE_PACK.get());
        scene.idle(10);
        scene.world().moveDeployer(deployerPos, 1, 25);
        scene.idle(25);
        buff(scene, millPos, BuffGrades.BLUE_ICE_PACK);
        scene.effects().indicateSuccess(millPos);
        scene.world().moveDeployer(deployerPos, -1, 25);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(deployerPos))
            .text("A Deployer in Use mode applies them too, and only uses an item when the machine takes it.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.DOWN, 60).rightClick()
            .withItem(new ItemStack(MaintenanceTools.MAINTENANCE_KIT.get()));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("The Maintenance Kit carries 9 stacks (use it in the air to open it). Clicking a machine applies the best item it holds for every channel that machine takes.");
        scene.idle(130);

        buff(scene, millPos, BuffGrades.OVERDRIVE_CHARGE);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(millPos))
            .text("A machine with 4 or more channels active (oil counts) is Fully Serviced: another x1.1 speed. All speed buffs together stop at the speed cap, x4.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.DOWN, 60).rightClick()
            .withItem(new ItemStack(MaintenanceTools.MAINTENANCE_TABLET.get()));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("The Maintenance Tablet scans up to 64 machines of a kinetic network within 32 blocks, shows every channel's time left and outlines the ones running low.");
        scene.idle(130);
        scene.markAsFinished();
    }

    public static void attachments(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("maintenance/attachments", "Coolant Jackets and Cutting Fluid Nozzles");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos millPos = util.grid().at(1, 1, 2);
        BlockPos jacketPos = util.grid().at(1, 1, 1);
        BlockPos sawPos = util.grid().at(3, 1, 2);
        BlockPos nozzlePos = util.grid().at(4, 1, 2);
        Selection mill = util.select().position(1, 0, 2).add(util.select().position(millPos));
        Selection saw = util.select().fromTo(3, 1, 2, 3, 1, 3);
        Selection jacketFeed = util.select().fromTo(0, 1, 0, 1, 1, 0);
        Selection nozzleFeed = util.select().fromTo(4, 1, 0, 4, 1, 1);

        scene.idle(5);
        scene.world().showSection(mill, Direction.DOWN);
        scene.world().setKineticSpeed(mill, 32);
        scene.idle(10);
        scene.world().showSection(util.select().position(jacketPos), Direction.SOUTH);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(jacketPos, Direction.NORTH))
            .text("A Coolant Jacket sits on one face of a machine and keeps it cooled from a 1,000 mB tank, like a Drip Oiler does with oil.");
        scene.idle(110);

        scene.world().showSection(jacketFeed, Direction.DOWN);
        scene.idle(10);
        tank(scene, util.grid().at(0, 1, 0), IndustryFluids.COOLANT.source().get(), 4000);
        scene.world().modifyBlockEntity(jacketPos, BuffAttachmentBlockEntity.class,
            be -> be.tank().setFluid(new FluidStack(IndustryFluids.COOLANT.source().get(), 1000)));
        buff(scene, millPos, BuffGrades.COOLANT);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(millPos))
            .text("It tops the machine up 12 seconds at a time. Water gives x1.1 (24 mB a top-up), Coolant x1.3 (12 mB), Chilled Brine x1.4 (10 mB), and Cryo Coolant (8 mB) or Liquid Nitrogen (4 mB) x1.5 with the speed cap raised by 0.5.");
        scene.idle(140);

        scene.world().showSection(saw, Direction.DOWN);
        scene.world().setKineticSpeed(saw, 32);
        scene.idle(10);
        scene.world().showSection(util.select().position(nozzlePos), Direction.WEST);
        scene.idle(5);
        scene.world().showSection(nozzleFeed, Direction.DOWN);
        scene.idle(10);
        tank(scene, util.grid().at(4, 1, 0), MaintenanceFluids.SOLUBLE_OIL.source().get(), 4000);
        scene.world().modifyBlockEntity(nozzlePos, BuffAttachmentBlockEntity.class,
            be -> be.tank().setFluid(new FluidStack(MaintenanceFluids.SOLUBLE_OIL.source().get(), 1000)));
        buff(scene, sawPos, BuffGrades.SOLUBLE_OIL);
        scene.effects().indicateSuccess(sawPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(nozzlePos, Direction.EAST))
            .text("A Cutting Fluid Nozzle feeds cutting fluid. Tools wear slower: Soluble Oil x0.75, Sulfurized Cutting Oil x0.5, Synthetic Cutting Fluid x0.25.");
        scene.idle(140);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(sawPos))
            .text("Cutting machines (Saws, Drills, Gear Hobbers, Stamping Presses, Extruders, Debarkers, Lathes) also run x1.15 faster with it.");
        scene.idle(130);

        scene.world().modifyBlockEntity(nozzlePos, BuffAttachmentBlockEntity.class, be -> {
            if (be.spentTank() != null)
                be.spentTank().setFluid(new FluidStack(LubricationFluids.SPENT_OIL.source().get(), 600));
        });
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(nozzlePos, Direction.UP))
            .text("Used fluid comes back into a 2,000 mB return tank: half the cutting fluid as Spent Oil, Coolant as Spent Coolant, Chilled Brine as Brine, Liquid Nitrogen as 4x Nitrogen. Pump it out, or the attachment stops.");
        scene.idle(130);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(jacketPos))
            .text("The Compressed versions are full blocks that serve all six neighbours from 8,000 mB tanks. A comparator reads how full any of them is.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(jacketPos))
            .text("An Oxygen Lance does the same for heaters (Blaze Burners, Coke Fireboxes, Hot Blast Stoves...): Oxygen makes their fuel last x1.5 (24 mB a top-up), Liquid Oxygen x2 (8 mB).");
        scene.idle(140);
        scene.markAsFinished();
    }

    public static void fuelEconomy(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("maintenance/fuel_economy", "Making Heaters Burn Longer");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(2, 1, 2, 2, 2, 2), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(burnerPos, Direction.WEST))
            .text("Fuel additives make a heater's fuel last longer. They never change how hot it burns.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().blockSurface(burnerPos, Direction.WEST), Pointing.RIGHT, 50)
            .rightClick().withItem(new ItemStack(MaintenanceItems.FUEL_STABILIZER.get()));
        scene.idle(10);
        buff(scene, burnerPos, BuffGrades.FUEL_STABILIZER);
        scene.effects().indicateSuccess(burnerPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.WEST))
            .text("Fuel Stabilizer: x1.25 burn time for 10 minutes. Combustion Catalyst: x1.5 for 20. Blazing Additive: x2 for 40. With an Ember Lining the total stops at x4.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(2, 2, 2)))
            .text("Blaze Burners, the Extreme Blaze Burner and this mod's heaters (Coke Firebox, Hot Blast Stove, Vertical Boiler, Combustion Engine and more) all take them.");
        scene.idle(140);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(burnerPos, Direction.WEST))
            .text("A Mechanical Arm can feed additives into a Blaze Burner, and funnels into a Coke Firebox: the heater applies them instead of burning them.");
        scene.idle(130);
        scene.markAsFinished();
    }

    public static void overdriveCoil(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("maintenance/overdrive_coil", "Bursts of Speed with the Overdrive Coil");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos coilPos = util.grid().at(2, 1, 2);
        BlockPos westMill = util.grid().at(1, 1, 2);
        BlockPos eastMill = util.grid().at(3, 1, 2);
        Selection mills = util.select().position(1, 1, 2).add(util.select().position(3, 1, 2))
            .add(util.select().position(1, 0, 2)).add(util.select().position(3, 0, 2));
        Selection lever = util.select().position(2, 2, 2);

        scene.idle(5);
        scene.world().showSection(mills, Direction.DOWN);
        scene.world().setKineticSpeed(mills, 32);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(westMill))
            .text("An Overdrive Charge doubles a machine's speed for 30 seconds (a Supercharged one for 60), then it cools down for 2 minutes before it takes another.");
        scene.idle(120);

        scene.world().showSection(util.select().position(coilPos), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(coilPos), Pointing.DOWN, 50).rightClick()
            .withItem(new ItemStack(MaintenanceItems.OVERDRIVE_CHARGE.get(), 8));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(coilPos))
            .text("The Overdrive Coil holds 9 stacks of charges. Load it by hand or from funnels and hoppers; an empty hand takes them back.");
        scene.idle(120);

        scene.world().showSection(lever, Direction.DOWN);
        scene.idle(15);
        scene.world().toggleRedstonePower(lever.add(util.select().position(coilPos)));
        scene.effects().indicateRedstone(util.grid().at(2, 2, 2));
        buff(scene, westMill, BuffGrades.OVERDRIVE_CHARGE);
        buff(scene, eastMill, BuffGrades.OVERDRIVE_CHARGE);
        buff(scene, westMill, BuffChannel.COOLDOWN, BuffGrades.COOLDOWN);
        buff(scene, eastMill, BuffChannel.COOLDOWN, BuffGrades.COOLDOWN);
        scene.effects().indicateSuccess(westMill);
        scene.effects().indicateSuccess(eastMill);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(coilPos))
            .text("Each time it is powered, it gives every machine on its six sides the longest charge that machine takes. Machines bursting or cooling down get nothing.");
        scene.idle(140);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(eastMill))
            .text("A machine with an active Cooling buff cools down in half the time. A comparator on the coil reads how many charges are left.");
        scene.idle(130);
        scene.markAsFinished();
    }

    public static void speedCap(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("maintenance/speed_cap", "Raising the Speed Cap");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos governorPos = util.grid().at(4, 1, 3);
        BlockPos sawPos = util.grid().at(3, 1, 3);
        BlockPos drillPos = util.grid().at(2, 1, 3);
        Selection line = util.select().fromTo(3, 1, 3, 6, 1, 3).substract(util.select().position(governorPos));
        Selection kinetic = util.select().fromTo(2, 1, 3, 6, 1, 3);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().showSection(util.select().fromTo(1, 1, 3, 2, 1, 3), Direction.DOWN);
        scene.world().showSection(util.select().position(governorPos), Direction.DOWN);
        scene.world().setKineticSpeed(kinetic, -32);
        scene.idle(10);
        lubricate(scene, sawPos, Lubricant.SYNTHETIC_LUBRICANT);
        buff(scene, sawPos, BuffGrades.CRYO_COOLANT);
        buff(scene, sawPos, BuffGrades.SYNTHETIC_CUTTING_FLUID);
        lubricate(scene, drillPos, Lubricant.SYNTHETIC_LUBRICANT);
        buff(scene, drillPos, BuffGrades.BLUE_ICE_PACK);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(sawPos))
            .text("Oil, Cooling, Cutting Fluid, Overdrive and Fully Serviced multiply together, but a machine never goes past its speed cap: x4 to start with.");
        scene.idle(130);

        scene.world().showSection(util.select().position(3, 1, 2), Direction.SOUTH);
        scene.idle(5);
        scene.world().showSection(util.select().position(2, 1, 2), Direction.SOUTH);
        scene.idle(5);
        scene.world().showSection(util.select().position(2, 1, 4), Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(2, 1, 2))
            .text("A Heat Sink touching a machine raises its cap: Bronze +0.25, Cast Iron +0.5, Steel +1. Only the best sink touching it counts.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(governorPos))
            .text("The Overclock Governor raises the cap by 1 for every machine on its kinetic network within 32 blocks. It costs 32 SU per RPM and stops while overstressed.");
        scene.idle(140);
        buff(scene, sawPos, BuffGrades.GOVERNOR);
        buff(scene, drillPos, BuffGrades.GOVERNOR);
        scene.effects().indicateSuccess(sawPos);
        scene.effects().indicateSuccess(drillPos);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(drillPos))
            .text("Cryo Coolant adds 0.5 and a Prismatic Tuning Crystal 0.5 more. Everything together stops at x6. Goggles show when a machine is capped.");
        scene.idle(140);
        scene.markAsFinished();
    }

    public static void serviceBay(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("maintenance/service_bay", "Servicing a Whole Network");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bayPos = util.grid().at(5, 1, 3);
        BlockPos sawPos = util.grid().at(3, 1, 3);
        BlockPos drillPos = util.grid().at(2, 1, 3);
        BlockPos gaugePos = util.grid().at(2, 1, 2);
        Selection kinetic = util.select().fromTo(2, 1, 3, 6, 1, 3);
        Selection feed = util.select().fromTo(5, 1, 4, 5, 1, 5);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 3, 6, 1, 3), Direction.DOWN);
        scene.world().setKineticSpeed(kinetic, -32);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bayPos))
            .text("The Service Bay sits on a shaft. Every 2 seconds it services up to 64 machines of its kinetic network within 16 blocks. It costs 8 SU per RPM.");
        scene.idle(130);

        scene.world().showSection(feed, Direction.NORTH);
        scene.idle(10);
        tank(scene, util.grid().at(5, 1, 5), IndustryFluids.COOLANT.source().get(), 8000);
        scene.world().modifyBlockEntity(bayPos, ServiceBayBlockEntity.class, be -> {
            be.lubeTank().setFluid(new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 8000));
            be.coolTank().setFluid(new FluidStack(IndustryFluids.COOLANT.source().get(), 8000));
            be.cutTank().setFluid(new FluidStack(MaintenanceFluids.SOLUBLE_OIL.source().get(), 8000));
        });
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(bayPos, Direction.SOUTH))
            .text("Pipe in oil, coolant and cutting fluid: each goes to its own 8,000 mB tank. Spent Oil collects in a 16,000 mB tank to pump out.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(bayPos), Pointing.DOWN, 50).rightClick()
            .withItem(new ItemStack(MaintenanceItems.FELT_PAD.get(), 16));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bayPos))
            .text("Its 9 slots take packs, pads, mounts, additives, reagents and greases (not Overdrive Charges). A machine gets the best one once its buff nearly runs out.");
        scene.idle(130);

        for (BlockPos machine : new BlockPos[] {sawPos, drillPos}) {
            lubricate(scene, machine, Lubricant.PLANT_OIL);
            buff(scene, machine, BuffGrades.COOLANT);
            buff(scene, machine, BuffGrades.SOLUBLE_OIL);
            buff(scene, machine, BuffGrades.FELT_PAD);
            scene.effects().indicateSuccess(machine);
        }
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(sawPos))
            .text("The Compressed Service Bay reaches 128 machines within 32 blocks, with 4x the tanks and 27 slots. Both also work mounted on contraptions.");
        scene.idle(120);

        scene.world().showSection(util.select().position(gaugePos), Direction.SOUTH);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(gaugePos, Direction.NORTH))
            .text("A Service Gauge on a machine watches the channel of the item in its filter. A comparator reads the time left.");
        scene.idle(140);

        buff(scene, drillPos, BuffChannel.DAMPING, null);
        scene.world().modifyBlock(gaugePos, state -> state.setValue(ServiceGaugeBlock.POWERED, true), false);
        scene.effects().indicateRedstone(gaugePos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(gaugePos, Direction.NORTH))
            .text("Below its threshold (25%% by default) it gives a redstone signal. Tuned to a Stock Link, it also orders its filter item to the address of a Frogport next to it.");
        scene.idle(140);
        scene.markAsFinished();
    }
}
