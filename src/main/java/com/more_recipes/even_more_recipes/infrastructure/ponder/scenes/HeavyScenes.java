package com.more_recipes.even_more_recipes.infrastructure.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaceControllerBlock;
import com.more_recipes.even_more_recipes.infrastructure.heavy.BlastDoorBlock;
import com.more_recipes.even_more_recipes.infrastructure.heavy.BlastDoorBlockEntity;
import com.more_recipes.even_more_recipes.infrastructure.heavy.HeavySteel;
import com.more_recipes.even_more_recipes.infrastructure.storage.InfraStorage;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Infrastructure scenes of group P3: Smokestacks (hosts, boiler, Compressed), Blast Door, Steel Silo, Steel Drum,
 * Weighbridge. Structures: {@code tools/ponder/infrastructure_heavy.py}
 * ({@code assets/createevenmorerecipes/ponder/infrastructure/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so every machine is scripted by hand (fills, outlets,
 * signals). Numbers quoted in the text come from {@code SmokestackDraft}, {@code BlastDoorBlock},
 * {@code SteelSiloBlockEntity}, {@code SteelDrumBlockEntity} and {@code WeighbridgeBlockEntity}.
 */
public final class HeavyScenes {

    private HeavyScenes() {}

    private static final ResourceLocation INFRASTRUCTURE = id("infrastructure");

    /** Called from {@code InfrastructurePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("smokestack"), id("compressed_smokestack"))
            .addStoryBoard("infrastructure/smokestack", HeavyScenes::smokestack, INFRASTRUCTURE);
        helper.forComponents(id("smokestack"))
            .addStoryBoard("infrastructure/smokestack_boiler", HeavyScenes::smokestackBoiler, INFRASTRUCTURE);
        helper.forComponents(id("compressed_smokestack"))
            .addStoryBoard("infrastructure/compressed_smokestack", HeavyScenes::compressedSmokestack, INFRASTRUCTURE);
        helper.forComponents(id("blast_door"))
            .addStoryBoard("infrastructure/blast_door", HeavyScenes::blastDoor, INFRASTRUCTURE);
        helper.forComponents(id("steel_silo"))
            .addStoryBoard("infrastructure/steel_silo", HeavyScenes::steelSilo, INFRASTRUCTURE);
        helper.forComponents(id("steel_drum"))
            .addStoryBoard("infrastructure/steel_drum", HeavyScenes::steelDrum, INFRASTRUCTURE);
        helper.forComponents(id("weighbridge"))
            .addStoryBoard("infrastructure/weighbridge", HeavyScenes::weighbridge, INFRASTRUCTURE);
    }

    // ---- Smokestacks ---------------------------------------------------------------------------------------------

    /** Shows the blocks of a column one after the other, bottom to top. */
    private static void growColumn(CreateSceneBuilder scene, SceneBuildingUtil util, int x, int y, int z, int count, int gap) {
        for (int i = 0; i < count; i++) {
            scene.world().showSection(util.select().position(x, y + i, z), Direction.DOWN);
            scene.idle(gap);
        }
    }

    public static void smokestack(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/smokestack", "Drawing Furnaces with Smokestacks");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controllerPos = util.grid().at(1, 2, 3);
        BlockPos fireboxPos = util.grid().at(5, 1, 4);
        BlockPos crucibleTop = util.grid().at(9, 2, 4);
        Selection furnace = util.select().fromTo(0, 1, 3, 2, 4, 5);
        Selection firebox = util.select().fromTo(5, 1, 4, 5, 2, 4);
        Selection crucible = util.select().fromTo(9, 1, 4, 9, 2, 4);

        scene.idle(5);
        scene.world().showSection(furnace, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlock(controllerPos, state -> state.setValue(BlastFurnaceControllerBlock.LIT, true), false);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(1, 4, 4)))
            .text("A Smokestack is a chimney that makes a furnace draw better. Stack them straight up on top of a Blast Furnace.");
        scene.idle(100);

        growColumn(scene, util, 1, 5, 4, 8, 4);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(1, 12, 4)))
            .text("Every segment makes the furnace heat up 5%% faster and burn 5%% less fuel, up to 8 segments: 40%% faster and 40%% less. Cooling down and the smelting itself do not change.");
        scene.idle(140);

        scene.world().showSection(firebox, Direction.DOWN);
        scene.idle(10);
        growColumn(scene, util, 6, 1, 4, 4, 4);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(6, 4, 4)))
            .text("A Coke Firebox heats the machine above it, so its column goes on any of its four sides. It saves fuel only: every Coke burns longer.");
        scene.idle(130);

        scene.world().showSection(crucible, Direction.DOWN);
        scene.idle(10);
        growColumn(scene, util, 9, 3, 4, 6, 4);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(9, 8, 4)))
            .text("Machines with neither fuel nor temperature, like the Steel Crucible and the Coke Oven, simply work 5%% faster per segment. The column sits straight above the Crucible.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(crucibleTop), Pointing.RIGHT, 70)
            .withItem(AllItems.GOGGLES.asStack());
        scene.idle(7);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("Engineer's Goggles show the draft: the number of segments with the speed and fuel bonus. Only blocks of the same kind join into one column.");
        scene.idle(130);
        scene.markAsFinished();
    }

    public static void smokestackBoiler(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/smokestack_boiler", "Smokestacks on Boilers");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos tankPos = util.grid().at(3, 2, 3);
        Selection boiler = util.select().fromTo(3, 1, 3, 3, 2, 3);

        scene.idle(5);
        scene.world().showSection(boiler, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("A Fluid Tank heated by a Blaze Burner is a boiler. A Smokestack column on top of the tank raises its heat level.");
        scene.idle(110);

        growColumn(scene, util, 3, 3, 3, 4, 5);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(3, 6, 3)))
            .text("Every 4 segments of the best column add 1 to the heat level, so a boiler with 4 segments runs one level hotter.");
        scene.idle(120);

        growColumn(scene, util, 3, 7, 3, 4, 5);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(3, 10, 3)))
            .text("At 8 segments the bonus is +2, which is the most a boiler can get. Only plain Smokestacks count here. Compressed Smokestacks do not.");
        scene.idle(130);
        scene.markAsFinished();
    }

    public static void compressedSmokestack(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/compressed_smokestack", "Taller Columns with the Compressed Smokestack");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.38f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        Selection crucible = util.select().fromTo(3, 1, 3, 3, 2, 3);

        scene.idle(5);
        scene.world().showSection(crucible, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 2, 3)))
            .text("The Compressed Smokestack is made of Blazesteel. It only works on Compressed machines, and it builds columns up to 16 segments tall instead of 8.");
        scene.idle(120);

        growColumn(scene, util, 3, 3, 3, 16, 3);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(3, 18, 3)))
            .text("Every segment still gives 5%% more speed, and a fuel burner saves 3%% fuel per segment. At 16 segments that is 80%% faster and 48%% less fuel.");
        scene.idle(150);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 2, 3)))
            .text("A plain Smokestack column stops at 8 segments on any machine, and plain and Compressed Smokestacks never join into one column.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Blast Door ----------------------------------------------------------------------------------------------

    private static void doorState(CreateSceneBuilder scene, BlockPos controller, boolean open, boolean moving) {
        for (int part = 0; part < 9; part++) {
            BlockPos pos = BlastDoorBlock.partPos(controller, Direction.NORTH, part);
            scene.world().modifyBlock(pos, state -> state.setValue(BlastDoorBlock.OPEN, open)
                .setValue(BlastDoorBlock.MOVING, moving), false);
        }
    }

    /** Opens or closes the door: all nine parts slide for 20 ticks, then rest. */
    private static void slide(CreateSceneBuilder scene, BlockPos controller, boolean open) {
        doorState(scene, controller, open, true);
        scene.idle(BlastDoorBlock.ANIMATION_TICKS + 2);
        doorState(scene, controller, open, false);
    }

    public static void blastDoor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/blast_door", "Sealing Openings with the Blast Door");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controller = util.grid().at(4, 1, 3);
        BlockPos leverPos = util.grid().at(2, 2, 2);
        Selection wall = util.select().fromTo(0, 1, 3, 8, 4, 3)
            .substract(util.select().fromTo(3, 1, 3, 5, 3, 3));
        Selection door = util.select().fromTo(3, 1, 3, 5, 3, 3);
        Selection lever = util.select().position(leverPos);

        scene.idle(5);
        scene.world().showSection(wall, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().blockSurface(controller, Direction.UP), Pointing.DOWN, 40)
            .rightClick().withItem(HeavySteel.BLAST_DOOR_ITEM.toStack());
        scene.idle(15);
        scene.world().showSection(door, Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 3, 3)))
            .text("One Blast Door fills a 3x3 opening. Place it on the block where the bottom middle goes: it needs all nine spaces free, and it faces you.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(4, 2, 3), Direction.NORTH), Pointing.RIGHT, 40)
            .rightClick();
        scene.idle(10);
        slide(scene, controller, true);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(4, 2, 3), Direction.NORTH))
            .text("Right-click any part to open it. The two halves slide apart into the wall, and nothing blocks the opening while it is open.");
        scene.idle(120);
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(3, 2, 3), Direction.NORTH), Pointing.RIGHT, 40)
            .rightClick();
        scene.idle(10);
        slide(scene, controller, false);
        scene.idle(15);

        scene.world().showSection(lever, Direction.SOUTH);
        scene.idle(10);
        scene.world().toggleRedstonePower(lever);
        scene.effects().indicateRedstone(leverPos);
        slide(scene, controller, true);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(leverPos, Direction.NORTH))
            .text("A redstone signal at any of the nine parts opens it, and losing the signal closes it. Like a vanilla door, a door you opened by hand stays open if a signal comes and goes elsewhere.");
        scene.idle(130);
        scene.world().toggleRedstonePower(lever);
        slide(scene, controller, false);
        scene.idle(10);

        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(4, 2, 3), Direction.NORTH), Pointing.RIGHT, 50)
            .rightClick().whileSneaking().withItem(AllItems.WRENCH.asStack());
        scene.idle(10);
        scene.world().modifyBlockEntity(controller, BlastDoorBlockEntity.class, be -> be.setLocked(true));
        scene.effects().indicateSuccess(util.grid().at(4, 2, 3));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(4, 2, 3), Direction.NORTH))
            .text("Sneak and use a Wrench on any part to lock the door. A locked door ignores hand use and says so, but redstone still opens it. Do it again to unlock.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Steel Silo ----------------------------------------------------------------------------------------------

    private static void drop(CreateSceneBuilder scene, Vec3 at, ItemStack stack, int ticks) {
        ElementLink<EntityElement> item = scene.world().createItemEntity(at, Vec3.ZERO, stack);
        scene.idle(ticks);
        scene.world().modifyEntity(item, Entity::discard);
    }

    public static void steelSilo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/steel_silo", "Storing Items in the Steel Silo");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos chestPos = util.grid().at(4, 1, 4);
        BlockPos leverPos = util.grid().at(6, 2, 4);
        BlockPos comparatorPos = util.grid().at(2, 2, 4);
        BlockPos lampPos = util.grid().at(1, 2, 4);
        Selection stilts = util.select().fromTo(3, 1, 3, 4, 1, 4).substract(util.select().position(chestPos));
        Selection layer1 = util.select().fromTo(3, 2, 3, 4, 2, 4);
        Selection layer2 = util.select().fromTo(3, 3, 3, 4, 3, 4);
        Selection layer3 = util.select().fromTo(3, 4, 3, 4, 4, 4);
        Selection layer4 = util.select().fromTo(3, 5, 3, 4, 5, 4);
        Selection chest = util.select().position(chestPos);
        Selection chute = util.select().position(3, 6, 3);
        Selection pad = util.select().fromTo(5, 2, 4, 6, 2, 4);
        Selection comparator = util.select().fromTo(1, 2, 4, 2, 2, 4);

        scene.idle(5);
        scene.world().showSection(stilts, Direction.DOWN);
        scene.world().showSection(layer1, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(layer2, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(layer3, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(layer4, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 5, 4)))
            .text("Steel Silos join into one big container, like Item Vaults: up to 3x3 wide and 24 tall. Place more on its top or bottom face to add a whole layer at once. Each block adds 20 slots.");
        scene.idle(140);

        scene.world().showSection(chute, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 6, 3)))
            .text("Fill it from the top with a Chute, a Funnel or a belt. Any block of the silo takes items, on any face.");
        scene.idle(30);
        drop(scene, util.vector().centerOf(3, 6, 3), new ItemStack(Items.COBBLESTONE, 64), 14);
        drop(scene, util.vector().centerOf(3, 6, 3), new ItemStack(Items.IRON_NUGGET, 32), 14);
        scene.idle(60);

        scene.world().showSection(chest, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chestPos))
            .text("The silo empties itself downwards: every half second it pushes up to 16 items out of its bottom layer into any container, belt or Depot below its middle.");
        scene.idle(20);
        drop(scene, util.vector().of(4.5, 1.98, 4.5), new ItemStack(Items.COBBLESTONE, 16), 18);
        scene.world().modifyBlockEntity(chestPos, ChestBlockEntity.class,
            be -> be.setItem(0, new ItemStack(Items.COBBLESTONE, 16)));
        scene.idle(100);

        scene.world().showSection(pad, Direction.WEST);
        scene.idle(10);
        scene.world().toggleRedstonePower(util.select().position(leverPos));
        scene.effects().indicateRedstone(leverPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(leverPos, Direction.UP))
            .text("A redstone signal at any block of the bottom layer stops the outlet. The silo then keeps everything it holds.");
        scene.idle(130);
        scene.world().toggleRedstonePower(util.select().position(leverPos));
        scene.idle(10);

        scene.world().showSection(comparator, Direction.EAST);
        scene.idle(10);
        scene.world().modifyBlock(comparatorPos, state -> state.setValue(ComparatorBlock.POWERED, true), false);
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, true), false);
        scene.effects().indicateRedstone(comparatorPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(comparatorPos, Direction.NORTH))
            .text("A Comparator reads how full the whole silo is, from any of its blocks. Engineer's Goggles and a Display Link show the slots in use and the percentage.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Steel Drum ----------------------------------------------------------------------------------------------

    private static void fillDrum(CreateSceneBuilder scene, BlockPos pos, int amount) {
        scene.world().modifyBlockEntity(pos, com.more_recipes.even_more_recipes.infrastructure.storage.SteelDrumBlockEntity.class,
            be -> be.tank().setFluid(new FluidStack(Fluids.WATER, amount)));
    }

    public static void steelDrum(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/steel_drum", "Carrying Fluid in the Steel Drum");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.55f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos tankPos = util.grid().at(0, 1, 2);
        BlockPos drumPos = util.grid().at(2, 1, 2);
        BlockPos secondPos = util.grid().at(6, 1, 2);
        BlockPos thirdPos = util.grid().at(8, 4, 5);
        Selection source = util.select().fromTo(0, 1, 2, 1, 1, 2);
        Selection drum = util.select().position(drumPos);
        Selection second = util.select().position(secondPos);
        Selection rig = util.select().fromTo(8, 1, 5, 8, 2, 5);
        Selection platform = util.select().fromTo(7, 3, 5, 9, 4, 5);

        scene.world().modifyBlockEntity(tankPos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(new FluidStack(Fluids.WATER, 16000), FluidAction.EXECUTE));
        scene.idle(5);
        scene.world().showSection(source, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(drum, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("The Steel Drum is a cheap fluid store for any fluid: 8000 mB. Pipes and pumps connect to it from every side.");
        scene.idle(120);

        for (int amount = 2000; amount <= 8000; amount += 2000) {
            fillDrum(scene, drumPos, amount);
            scene.idle(12);
        }
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("A pump fills it from a pipe, and you can also fill and empty it by hand with buckets. Its contents show through the side.");
        scene.idle(110);

        scene.world().destroyBlock(drumPos);
        scene.idle(5);
        ItemStack held = new ItemStack(InfraStorage.STEEL_DRUM_ITEM.get());
        held.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 8000)));
        scene.world().createItemEntity(util.vector().centerOf(drumPos).add(0, .5, 0), Vec3.ZERO, held);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(drumPos))
            .text("Break a full drum and nothing spills: the fluid stays inside the item and shows in its tooltip and fill bar.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().blockSurface(secondPos.below(), Direction.UP), Pointing.DOWN, 40)
            .rightClick().withItem(held);
        scene.idle(15);
        fillDrum(scene, secondPos, 8000);
        scene.world().showSection(second, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(secondPos))
            .text("Place it again anywhere and it is as full as before. That makes it a way to carry fluids around.");
        scene.idle(120);

        scene.world().showSection(rig, Direction.DOWN);
        scene.idle(5);
        ElementLink<WorldSectionElement> contraption =
            scene.world().showIndependentSection(platform, Direction.DOWN);
        scene.world().configureCenterOfRotation(contraption, util.vector().centerOf(util.grid().at(8, 2, 5)));
        fillDrum(scene, thirdPos, 8000);
        scene.world().setKineticSpeed(util.select().fromTo(8, 1, 5, 8, 2, 5), 16);
        scene.idle(20);
        scene.world().rotateBearing(util.grid().at(8, 2, 5), 180, 80);
        scene.world().rotateSection(contraption, 0, 180, 0, 80);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(thirdPos))
            .text("A drum can ride a contraption. It keeps its fluid while moving, pipes on the contraption can fill it, and the fluid is written back when the contraption stops.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Weighbridge ---------------------------------------------------------------------------------------------

    private static ElementLink<EntityElement> animal(CreateSceneBuilder scene, EntityType<? extends LivingEntity> type, Vec3 pos) {
        return scene.world().createEntity(world -> mob(type, world, pos));
    }

    private static Entity mob(EntityType<? extends LivingEntity> type, Level world, Vec3 pos) {
        LivingEntity entity = type.create(world);
        entity.setPos(pos.x, pos.y, pos.z);
        entity.xo = pos.x;
        entity.yo = pos.y;
        entity.zo = pos.z;
        entity.setYRot(180);
        entity.yRotO = 180;
        entity.yHeadRot = 180;
        entity.yHeadRotO = 180;
        entity.yBodyRot = 180;
        entity.yBodyRotO = 180;
        return entity;
    }

    private static void nixies(CreateSceneBuilder scene, Selection tubes, String text) {
        scene.world().modifyBlockEntityNBT(tubes, NixieTubeBlockEntity.class, nbt -> {
            Component component = Component.literal(text);
            nbt.putString("RawCustomText", component.getString());
            nbt.putString("CustomText", Component.Serializer.toJson(component, scene.world().getHolderLookupProvider()));
        });
    }

    public static void weighbridge(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/weighbridge", "Weighing Loads with the Weighbridge");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos plate = util.grid().at(2, 1, 2);
        BlockPos comparatorPos = util.grid().at(3, 1, 2);
        BlockPos lampPos = util.grid().at(4, 1, 2);
        BlockPos linkPos = util.grid().at(2, 1, 3);
        Selection weighbridge = util.select().position(plate);
        Selection comparator = util.select().fromTo(3, 1, 2, 4, 1, 2);
        Selection link = util.select().position(linkPos);
        Selection tubes = util.select().fromTo(1, 1, 4, 3, 1, 4);

        scene.idle(5);
        scene.world().showSection(weighbridge, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(plate))
            .text("The Weighbridge is a steel plate that weighs whatever stands on it: players, animals, items and carts.");
        scene.idle(110);

        scene.world().showSection(comparator, Direction.WEST);
        scene.idle(10);
        scene.world().createItemEntity(util.vector().of(2.5, 3, 2.5), Vec3.ZERO, new ItemStack(Items.IRON_BLOCK, 64));
        scene.idle(30);
        scene.world().modifyBlock(comparatorPos, state -> state.setValue(ComparatorBlock.POWERED, true), false);
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, true), false);
        scene.effects().indicateRedstone(comparatorPos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(comparatorPos, Direction.NORTH))
            .text("A Comparator reads the total weight as a signal, up to 15. A full stack of items weighs 4: items count one per 16, rounded up.");
        scene.idle(120);

        animal(scene, EntityType.COW, util.vector().of(2.5, 1.94, 2.3));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().topOf(plate))
            .text("Mobs weigh by width: 1 for a small one, 2 for a cow, 4 for a big one like a golem. A player weighs 4, a minecart 2, a contraption 1 per 8 blocks. Spectators weigh nothing.");
        scene.idle(140);

        scene.world().showSection(link, Direction.NORTH);
        scene.world().showSection(tubes, Direction.NORTH);
        scene.idle(15);
        scene.world().flashDisplayLink(linkPos);
        nixies(scene, tubes, "   6  ");
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(linkPos))
            .text("A Display Link shows the real total, even above 15. Engineer's Goggles show it too. The plate counts what stands on it up to 2 blocks high, 4 times a second.");
        scene.idle(140);
        scene.markAsFinished();
    }
}
