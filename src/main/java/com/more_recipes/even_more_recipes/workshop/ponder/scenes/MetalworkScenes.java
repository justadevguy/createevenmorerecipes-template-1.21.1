package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.grinding.GrindingWheels;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerHeads;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerTiers;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripAnvilBlockEntity;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripAnvilBelt;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammerBlockEntity;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Workshop scenes, group C (metalwork): Trip Anvil, Trip Hammer, the higher hammer tiers and the Grinding Wheel.
 * Structures: {@code tools/ponder/workshop_metal.py}. Text: inline literals, numbered by {@code tools/gen_ponder_lang.py}.
 * <p>
 * How the scenes drive the hammer: the Ponder world is client-side, and a Depot (a Trip Anvil) never processes there, so
 * nothing forges by itself. A scene starts a stroke by hand ({@link #stroke}: the block entity's public stroke fields,
 * which its own client tick then runs, so the head drops and rises as in play), waits for the head to land (a stroke at
 * 64 RPM lands after 15 ticks and is over after 30) and swaps the anvil's item for the result.
 */
public class MetalworkScenes {

    // ---- Trip Anvil -------------------------------------------------------------------------------------------------

    public static void tripAnvil(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trip_anvil", "Trip Anvils");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos anvilPos = util.grid().at(2, 1, 1);
        BlockPos beltAnvilPos = util.grid().at(2, 1, 3);
        Selection anvil = util.select().position(anvilPos);
        Selection belt = util.select().fromTo(0, 1, 3, 4, 1, 3);
        Selection beltKinetics = belt.copy().add(util.select().position(0, 1, 4));

        scene.idle(10);
        scene.world().showSection(anvil, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("The Trip Anvil is a Depot with an anvil on top. It holds a stack of items for a Trip Hammer two blocks above to work. It never wears out.");
        scene.idle(100);

        ItemStack ingots = new ItemStack(Items.IRON_INGOT, 4);
        scene.overlay().showControls(util.vector().topOf(anvilPos), Pointing.DOWN, 40).rightClick()
            .withItem(ingots);
        scene.idle(10);
        put(scene, anvilPos, ingots);
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("It takes items like a Depot: by hand, or from belts, funnels, chutes and Mechanical Arms.");
        scene.idle(90);
        put(scene, anvilPos, ItemStack.EMPTY);

        scene.world().showSection(belt, Direction.DOWN);
        scene.world().showSection(util.select().position(0, 1, 4), Direction.DOWN);
        scene.world().setKineticSpeed(beltKinetics, 16);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(beltAnvilPos), Pointing.DOWN, 40).rightClick()
            .withItem(TripHammers.TRIP_ANVIL_ITEM.toStack());
        scene.idle(10);
        beltAnvil(scene, beltAnvilPos, true);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(beltAnvilPos))
            .text("Right-click a flat middle belt segment with a Trip Anvil to build it into the belt, like a shaft. Items stop on it under a Trip Hammer.");
        scene.idle(110);

        scene.overlay().chaseBoundingBoxOutline(PonderPalette.RED, util.grid().at(0, 1, 3), new AABB(util.grid().at(0, 1, 3)), 80);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.RED, util.grid().at(4, 1, 3), new AABB(util.grid().at(4, 1, 3)), 80);
        scene.overlay().showText(80)
            .colored(PonderPalette.RED)
            .placeNearTarget()
            .pointAt(util.vector().topOf(4, 1, 3))
            .text("The ends and pulley segments can't take one: the belt's shaft needs that space.");
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(beltAnvilPos), Pointing.DOWN, 40).rightClick()
            .withItem(AllItems.WRENCH.asStack());
        scene.idle(10);
        beltAnvil(scene, beltAnvilPos, false);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(beltAnvilPos))
            .text("A wrench click on the segment takes the anvil back out. Breaking the belt drops it too.");
        scene.idle(90);

        ItemStack books = new ItemStack(Items.BOOK, 16);
        scene.overlay().showControls(util.vector().blockSurface(anvilPos, Direction.WEST), Pointing.LEFT, 40).rightClick()
            .withItem(books);
        scene.idle(10);
        scene.world().modifyBlockEntity(anvilPos, TripAnvilBlockEntity.class, be -> be.books().setStackInSlot(0, books.copy()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(anvilPos, Direction.WEST))
            .text("A side click with Books fills its Books slot, up to 16 Books. A hammer with a Grinding Wheel uses them. Sneak with an empty hand to take them back.");
        scene.idle(120);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(anvilPos, Direction.WEST))
            .text("Funnels, chutes and hoppers fill the slot too. A belt anvil has no Books slot: its hammer reads Books from its own supply slot.");
        scene.idle(100);
        scene.markAsFinished();
    }

    // ---- Trip Hammer ------------------------------------------------------------------------------------------------

    public static void tripHammer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trip_hammer", "Forging with the Trip Hammer");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos hammerPos = util.grid().at(2, 3, 2);
        BlockPos anvilPos = util.grid().at(2, 1, 2);
        Selection anvil = util.select().position(anvilPos);
        Selection hammer = util.select().position(hammerPos);
        Selection kinetics = util.select().position(2, 3, 3).add(hammer);
        Selection support = util.select().fromTo(2, 1, 3, 2, 3, 3);
        Selection oilParts = util.select().fromTo(4, 1, 2, 4, 3, 2).add(util.select().position(3, 3, 2));
        // The anvil starts as a plain Depot: the hammer ignores it until the scene swaps in the Trip Anvil.
        scene.world().setBlock(anvilPos, AllBlocks.DEPOT.getDefaultState(), false);

        scene.idle(10);
        scene.world().showSection(anvil, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(support, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(hammer, Direction.DOWN);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hammerPos))
            .text("The Trip Hammer is a cam-driven hammer for forging on a production line. It needs 8 stress units per RPM.");
        scene.idle(100);

        ItemStack ingot = new ItemStack(Items.IRON_INGOT, 4);
        put(scene, anvilPos, ingot);
        scene.idle(15);
        scene.overlay().showText(90)
            .colored(PonderPalette.RED)
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("It only works items lying on a Trip Anvil two blocks below, standalone or built into a belt. Plain Depots, belts and vanilla anvils are ignored.");
        scene.idle(100);

        scene.world().setBlock(anvilPos, TripHammers.TRIP_ANVIL.get().defaultBlockState(), true);
        scene.idle(10);
        put(scene, anvilPos, ingot);
        scene.idle(20);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("Forging: a hammering recipe works the whole item stack, one run per strike. An Iron Ingot takes 2 strikes and becomes 2 Iron Rods.");
        scene.idle(10);
        stroke(scene, hammerPos);
        scene.idle(30);
        stroke(scene, hammerPos);
        scene.idle(15);
        put(scene, anvilPos, TripHammers.IRON_ROD.toStack(8));
        scene.effects().indicateSuccess(anvilPos);
        scene.idle(100);

        scene.world().setFilterData(hammer, TripHammerBlockEntity.class, new ItemStack(Items.IRON_BARS));
        put(scene, anvilPos, ingot);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hammerPos))
            .text("The filter on top picks the recipe. Left empty, ingots forge rods. Set to Iron Bars, the same ingot forges 4 bars in a single strike.");
        scene.idle(20);
        stroke(scene, hammerPos);
        scene.idle(15);
        put(scene, anvilPos, new ItemStack(Items.IRON_BARS, 16));
        scene.effects().indicateSuccess(anvilPos);
        scene.idle(100);
        scene.world().setFilterData(hammer, TripHammerBlockEntity.class, ItemStack.EMPTY);
        put(scene, anvilPos, ItemStack.EMPTY);

        scene.overlay().showControls(util.vector().blockSurface(hammerPos, Direction.WEST), Pointing.LEFT, 40).rightClick()
            .withItem(new ItemStack(Items.IRON_INGOT, 4));
        scene.idle(10);
        scene.world().modifyBlockEntity(hammerPos, TripHammerBlockEntity.class,
            be -> be.supplyInventory().setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 4)));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hammerPos, Direction.WEST))
            .text("Its supply slot holds repair material, a second copy to merge, or Slag. A click on a side face swaps the held item with it; funnels, chutes and arms fill it too.");
        scene.idle(120);

        put(scene, anvilPos, damaged(Items.IRON_PICKAXE, 200));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("Repair: a damaged tool on the anvil and its material in the supply. Each strike uses one ingot and restores a quarter of the tool's durability.");
        scene.idle(20);
        stroke(scene, hammerPos);
        scene.idle(15);
        put(scene, anvilPos, damaged(Items.IRON_PICKAXE, 138));
        supply(scene, hammerPos, new ItemStack(Items.IRON_INGOT, 3));
        scene.idle(30);
        stroke(scene, hammerPos);
        scene.idle(15);
        put(scene, anvilPos, damaged(Items.IRON_PICKAXE, 76));
        supply(scene, hammerPos, new ItemStack(Items.IRON_INGOT, 2));
        scene.idle(60);

        put(scene, anvilPos, glint(damaged(Items.IRON_PICKAXE, 200)));
        supply(scene, hammerPos, glint(damaged(Items.IRON_PICKAXE, 150)));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("Merge: a second damaged copy in the supply fuses with the tool. Both durabilities are added, plus 5%% of the maximum, and the enchantments are combined.");
        scene.idle(20);
        stroke(scene, hammerPos);
        scene.idle(15);
        put(scene, anvilPos, glint(damaged(Items.IRON_PICKAXE, 88)));
        supply(scene, hammerPos, ItemStack.EMPTY);
        scene.idle(100);

        put(scene, anvilPos, glint(new ItemStack(Items.IRON_SWORD)));
        supply(scene, hammerPos, OreProcessing.SLAG.toStack(4));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("Slag in the supply resets an item's prior-work penalty in one strike. None of this ever costs experience.");
        scene.idle(20);
        stroke(scene, hammerPos);
        scene.idle(15);
        supply(scene, hammerPos, OreProcessing.SLAG.toStack(3));
        scene.effects().indicateSuccess(anvilPos);
        scene.idle(90);
        put(scene, anvilPos, ItemStack.EMPTY);
        supply(scene, hammerPos, ItemStack.EMPTY);

        scene.world().showSection(oilParts, Direction.WEST);
        scene.idle(10);
        FluidStack oil = new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000);
        WorkshopSceneKit.tank(scene, util.grid().at(4, 3, 2), oil);
        scene.world().modifyBlockEntity(hammerPos, TripHammerBlockEntity.class,
            be -> be.oilTank().fill(new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 400), FluidAction.EXECUTE));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().centerOf(3, 3, 2))
            .text("Oil in its 1,000 mB tank lubricates the hammer, at 1 mB per strike: Plant Oil makes strikes 1.5x faster, Gear Oil 2x, Synthetic Lubricant 2.5x. Pipes and pumps fill it from any side but the bottom. A Drip Oiler, Oil Can or grease on the hammer works too, and the better of the two counts.");
        scene.idle(10);
        put(scene, anvilPos, ingot);
        scene.idle(10);
        stroke(scene, hammerPos);
        scene.idle(20);
        stroke(scene, hammerPos);
        scene.idle(15);
        put(scene, anvilPos, TripHammers.IRON_ROD.toStack(8));
        scene.idle(70);
        scene.markAsFinished();
    }

    // ---- Higher tiers -----------------------------------------------------------------------------------------------

    public static void tripHammerTiers(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trip_hammer_tiers", "Compressed, Parallel and Routed Trip Hammers");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        // Compressed hammer (one lane, x = 1).
        BlockPos compressedPos = util.grid().at(1, 3, 3);
        BlockPos compressedAnvil = util.grid().at(1, 1, 3);
        Selection compressedSupport = util.select().fromTo(1, 1, 4, 1, 3, 4);
        Selection compressedHammer = util.select().position(compressedPos);
        Selection compressedKinetics = util.select().position(1, 3, 4).add(compressedHammer);
        Selection compressedAll = compressedSupport.copy().add(compressedHammer).add(util.select().position(compressedAnvil));

        // Parallel row (x = 3..5, master x = 4).
        BlockPos masterPos = util.grid().at(4, 3, 3);
        BlockPos laneLeft = util.grid().at(3, 1, 3);
        BlockPos laneMiddle = util.grid().at(4, 1, 3);
        BlockPos laneRight = util.grid().at(5, 1, 3);
        Selection anvils = util.select().fromTo(3, 1, 3, 5, 1, 3);
        Selection rowSupport = util.select().fromTo(4, 1, 4, 4, 3, 4);
        Selection row = util.select().fromTo(3, 3, 3, 5, 3, 3);
        Selection rowKinetics = util.select().position(4, 3, 4).add(util.select().position(masterPos));
        Selection leftPart = util.select().position(3, 3, 3);

        scene.idle(10);
        scene.world().showSection(util.select().position(compressedAnvil), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(compressedSupport, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(compressedHammer, Direction.DOWN);
        scene.world().setKineticSpeed(compressedKinetics, 64);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(compressedPos))
            .text("The Compressed Trip Hammer works twice as fast and needs 8x the stress: 64 stress units per RPM.");
        scene.idle(120);

        put(scene, compressedAnvil, new ItemStack(Items.IRON_INGOT, 32));
        scene.idle(15);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(compressedAnvil))
            .text("A finished forging recipe works the whole stack at once: 32 Iron Ingots become 64 Iron Rods in the same 2 strikes.");
        scene.idle(10);
        stroke(scene, compressedPos);
        scene.idle(18);
        stroke(scene, compressedPos);
        scene.idle(10);
        put(scene, compressedAnvil, TripHammers.IRON_ROD.toStack(64));
        scene.effects().indicateSuccess(compressedAnvil);
        scene.idle(70);
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().topOf(compressedPos))
            .text("Repairs, merges, resets and grinding still take one item per strike.");
        scene.idle(90);

        scene.world().hideSection(compressedAll, Direction.UP);
        scene.idle(25);
        scene.world().showSection(anvils, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(rowSupport, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(row, Direction.DOWN);
        scene.world().setKineticSpeed(rowKinetics, 64);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(masterPos))
            .text("The Parallel Trip Hammer is three hammers in a row across its shaft, each over its own Trip Anvil. It needs 24 stress units per RPM.");
        scene.idle(120);

        put(scene, laneLeft, new ItemStack(Items.IRON_INGOT, 2));
        put(scene, laneMiddle, new ItemStack(Items.IRON_INGOT, 3));
        put(scene, laneRight, new ItemStack(Items.IRON_INGOT, 4));
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(laneMiddle))
            .text("One shared stroke strikes every lane that has work, and each lane keeps its own strike count.");
        scene.idle(10);
        stroke(scene, masterPos);
        scene.idle(30);
        stroke(scene, masterPos);
        scene.idle(15);
        put(scene, laneLeft, TripHammers.IRON_ROD.toStack(4));
        put(scene, laneMiddle, TripHammers.IRON_ROD.toStack(6));
        put(scene, laneRight, TripHammers.IRON_ROD.toStack(8));
        scene.effects().indicateSuccess(laneLeft);
        scene.effects().indicateSuccess(laneMiddle);
        scene.effects().indicateSuccess(laneRight);
        scene.idle(70);

        scene.overlay().showControls(util.vector().topOf(masterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.IRON_INGOT));
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(masterPos))
            .text("The supply slot, oil tank and head are shared. The side faces belong to the lane parts, so click the top face to swap the supply.");
        scene.idle(120);

        scene.world().setBlock(masterPos, tier(HammerTiers.ROUTED_TRIP_HAMMER.get().defaultBlockState()), true);
        scene.world().setKineticSpeed(rowKinetics, 64);
        put(scene, laneLeft, ItemStack.EMPTY);
        put(scene, laneMiddle, ItemStack.EMPTY);
        put(scene, laneRight, ItemStack.EMPTY);
        scene.idle(15);
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(3, 3, 3), Direction.WEST), Pointing.LEFT, 50).rightClick()
            .withItem(AllItems.WRENCH.asStack());
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(3, 3, 3), Direction.WEST))
            .text("The Routed Trip Hammer gives each lane a route. A wrench click on a side part sets that lane's route; the master sets the middle lane's. It needs 36 stress units per RPM.");
        scene.idle(130);

        ItemStack ingotsBox = PackageItem.containing(List.of(new ItemStack(Items.IRON_INGOT, 8)));
        PackageItem.addAddress(ingotsBox, "forge");
        put(scene, laneLeft, ingotsBox);
        scene.idle(15);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(laneLeft))
            .text("A package on a lane's anvil that the route accepts is opened, hammered and packed again. Lanes with no route treat packages like any other item.");
        scene.idle(10);
        stroke(scene, masterPos);
        scene.idle(30);
        stroke(scene, masterPos);
        scene.idle(15);
        ItemStack rodsBox = PackageItem.containing(List.of(TripHammers.IRON_ROD.toStack(16)));
        PackageItem.addAddress(rodsBox, "forge");
        put(scene, laneLeft, rodsBox);
        scene.effects().indicateSuccess(laneLeft);
        scene.idle(90);
        put(scene, laneLeft, ItemStack.EMPTY);

        scene.world().setBlock(masterPos, tier(HammerTiers.COMPRESSED_PARALLEL_TRIP_HAMMER.get().defaultBlockState()), true);
        scene.world().setKineticSpeed(rowKinetics, 64);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(masterPos))
            .text("The Compressed Parallel Trip Hammer is Routed plus Compressed: 2x speed, whole stacks on every lane, and every stack of a package at once. It needs 192 stress units per RPM.");
        scene.idle(10);
        put(scene, laneLeft, new ItemStack(Items.IRON_INGOT, 32));
        put(scene, laneMiddle, new ItemStack(Items.IRON_INGOT, 32));
        put(scene, laneRight, new ItemStack(Items.IRON_INGOT, 32));
        scene.idle(15);
        stroke(scene, masterPos);
        scene.idle(18);
        stroke(scene, masterPos);
        scene.idle(10);
        put(scene, laneLeft, TripHammers.IRON_ROD.toStack(64));
        put(scene, laneMiddle, TripHammers.IRON_ROD.toStack(64));
        put(scene, laneRight, TripHammers.IRON_ROD.toStack(64));
        scene.effects().indicateSuccess(laneLeft);
        scene.effects().indicateSuccess(laneMiddle);
        scene.effects().indicateSuccess(laneRight);
        scene.idle(110);
        scene.markAsFinished();
    }

    // ---- Grinding Wheel ---------------------------------------------------------------------------------------------

    public static void grindingWheel(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("grinding_wheel", "Grinding Enchantments with the Grinding Wheel");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos hammerPos = util.grid().at(2, 3, 2);
        BlockPos anvilPos = util.grid().at(2, 1, 2);
        Vec3 anvilTop = util.vector().topOf(anvilPos);
        Selection hammer = util.select().position(hammerPos);
        Selection kinetics = util.select().position(2, 3, 3).add(hammer);

        scene.idle(10);
        scene.world().showSection(util.select().position(anvilPos), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(2, 1, 3, 2, 2, 3), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(2, 3, 3), Direction.DOWN);
        scene.world().showSection(hammer, Direction.DOWN);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.idle(15);

        scene.overlay().showControls(util.vector().blockSurface(hammerPos, Direction.WEST), Pointing.LEFT, 40).rightClick()
            .withItem(GrindingWheels.GRINDING_WHEEL.toStack());
        scene.idle(10);
        scene.world().modifyBlockEntity(hammerPos, TripHammerBlockEntity.class, be -> be.setHead(GrindingWheels.HEAD));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hammerPos, Direction.WEST))
            .text("Right-click a Trip Hammer of any tier with a Grinding Wheel to fit it. The hammer then only grinds: no forging, repair, merging or resets.");
        scene.idle(120);

        put(scene, anvilPos, glint(new ItemStack(Items.DIAMOND_SWORD)));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("With no Books, one strike removes every enchantment from the item on the anvil and pays them out as Experience Nuggets, worth 3 XP each.");
        scene.idle(20);
        stroke(scene, hammerPos);
        scene.idle(15);
        put(scene, anvilPos, new ItemStack(Items.DIAMOND_SWORD));
        scene.world().createItemEntity(anvilTop.add(0, .3, 0), new Vec3(.06, .15, .04), AllItems.EXP_NUGGET.asStack(12));
        scene.idle(100);

        ItemStack books = new ItemStack(Items.BOOK, 8);
        scene.overlay().showControls(util.vector().blockSurface(anvilPos, Direction.WEST), Pointing.LEFT, 40).rightClick()
            .withItem(books);
        scene.idle(10);
        scene.world().modifyBlockEntity(anvilPos, TripAnvilBlockEntity.class, be -> be.books().setStackInSlot(0, books.copy()));
        put(scene, anvilPos, glint(new ItemStack(Items.DIAMOND_SWORD)));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(anvilPos, Direction.WEST))
            .text("With Books in the anvil's Books slot, or plain Books in the hammer's supply slot, each strike moves the highest-level enchantment onto a new Enchanted Book instead.");
        scene.idle(30);
        stroke(scene, hammerPos);
        scene.idle(15);
        scene.world().modifyBlockEntity(anvilPos, TripAnvilBlockEntity.class, be -> be.books().setStackInSlot(0, new ItemStack(Items.BOOK, 7)));
        scene.world().createItemEntity(anvilTop.add(0, .3, 0), new Vec3(.05, .15, .05), enchantedBook());
        scene.idle(40);
        stroke(scene, hammerPos);
        scene.idle(15);
        put(scene, anvilPos, new ItemStack(Items.DIAMOND_SWORD));
        scene.world().modifyBlockEntity(anvilPos, TripAnvilBlockEntity.class, be -> be.books().setStackInSlot(0, new ItemStack(Items.BOOK, 6)));
        scene.world().createItemEntity(anvilTop.add(0, .3, 0), new Vec3(-.05, .15, .05), enchantedBook());
        scene.idle(70);

        put(scene, anvilPos, glint(new ItemStack(Items.GOLDEN_HELMET)));
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(anvilPos))
            .text("Curses are never ground off. They stay on the item, as in a grindstone.");
        scene.idle(100);

        put(scene, anvilPos, enchantedBook());
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("An Enchanted Book with a single enchantment is left alone, so the books the wheel makes are never ground again. Books with two or more are.");
        scene.idle(110);
        put(scene, anvilPos, ItemStack.EMPTY);

        scene.overlay().showControls(util.vector().blockSurface(hammerPos, Direction.WEST), Pointing.LEFT, 40).rightClick()
            .withItem(AllItems.WRENCH.asStack());
        scene.idle(10);
        scene.world().modifyBlockEntity(hammerPos, TripHammerBlockEntity.class, be -> be.setHead(HammerHeads.HAMMER));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hammerPos, Direction.WEST))
            .text("A wrench click takes the Grinding Wheel off and gives it back. Breaking the hammer drops it too.");
        scene.idle(110);
        scene.markAsFinished();
    }

    // ---- Helpers (no scene text in here) ------------------------------------------------------------------------------

    /** Starts one stroke: the head drops, lands after 15 ticks at 64 RPM and is back up after 30. */
    private static void stroke(CreateSceneBuilder scene, BlockPos hammer) {
        scene.world().modifyBlockEntity(hammer, TripHammerBlockEntity.class, be -> {
            be.running = true;
            be.runningTicks = 0;
            be.prevRunningTicks = 0;
        });
    }

    /** Replaces what lies on a Trip Anvil (or Depot); an empty stack just clears it. */
    private static void put(CreateSceneBuilder scene, BlockPos anvil, ItemStack stack) {
        scene.world().removeItemsFromBelt(anvil);
        if (!stack.isEmpty())
            scene.world().createItemOnBeltLike(anvil, Direction.UP, stack);
    }

    /** Sets a Trip Hammer's supply slot. */
    private static void supply(CreateSceneBuilder scene, BlockPos hammer, ItemStack stack) {
        scene.world().modifyBlockEntity(hammer, TripHammerBlockEntity.class,
            be -> be.supplyInventory().setStackInSlot(0, stack.copy()));
    }

    /** Builds a Trip Anvil into a belt segment, or takes it out. */
    private static void beltAnvil(CreateSceneBuilder scene, BlockPos pos, boolean anvil) {
        scene.world().modifyBlockEntity(pos, BeltBlockEntity.class,
            be -> ((TripAnvilBelt) be).createevenmorerecipes$setTripAnvil(anvil));
    }

    private static ItemStack damaged(Item item, int damage) {
        ItemStack stack = new ItemStack(item);
        stack.setDamageValue(damage);
        return stack;
    }

    /** An enchantment glint without a real enchantment (the scene only draws the stack). */
    private static ItemStack glint(ItemStack stack) {
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return stack;
    }

    private static ItemStack enchantedBook() {
        return glint(new ItemStack(Items.ENCHANTED_BOOK));
    }

    /** The placed state of a Trip Hammer tier block: facing north, like the structure's. */
    private static BlockState tier(BlockState state) {
        return state.setValue(HorizontalKineticBlock.HORIZONTAL_FACING, Direction.NORTH);
    }
}
