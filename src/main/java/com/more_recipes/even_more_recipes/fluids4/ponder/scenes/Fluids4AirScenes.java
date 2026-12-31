package com.more_recipes.even_more_recipes.fluids4.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.block;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.clientData;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.putTank;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids4.air.GasBedBlockEntity;
import com.more_recipes.even_more_recipes.fluids4.ponder.Fluids4PonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * Cryogenic Air scene: the Air Prepurifier and the Noble Gas Adsorber with their Compressed and Supercompressed twins. Structure:
 * {@code tools/ponder/fluids4.py}. Numbers come from {@code GasBedBlockEntity} (splits, CAPACITY, INTERVAL) and {@code fluids3/Tiered}
 * (8x Compressed, 24x flow and 32x tanks Supercompressed) and the guide ("Chat 1 as built", "Chat 5 as built"). Ponder runs no server
 * logic, so every fill and status is set by hand (see {@code Fluids3SceneKit}); the beds have no renderer, their tanks show in the
 * Create tanks they feed.
 */
public final class Fluids4AirScenes {

    private Fluids4AirScenes() {}

    private static final ResourceLocation FLUIDS4 = Fluids4PonderTags.FLUIDS4;

    /** Called from {@code Fluids4PonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("air_prepurifier"), id("noble_gas_adsorber"), id("compressed_air_prepurifier"),
                id("compressed_noble_gas_adsorber"), id("supercompressed_air_prepurifier"), id("supercompressed_noble_gas_adsorber"))
            .addStoryBoard("fluids4/gas_beds", Fluids4AirScenes::gasBeds, FLUIDS4);
    }

    /** What a bed shows: its three tanks (mB, the two products) and status. */
    private static void bed(CreateSceneBuilder scene, BlockPos pos, int capacity, String feed, int feedAmount, String a, int amountA,
                            String b, int amountB, GasBedBlockEntity.Status status) {
        clientData(scene, pos, GasBedBlockEntity.class, (tag, reg) -> {
            putTank(tag, reg, "Feed", capacity, fluid(feed, feedAmount));
            putTank(tag, reg, "OutA", capacity, fluid(a, amountA));
            putTank(tag, reg, "OutB", capacity, fluid(b, amountB));
            tag.putInt("Status", status.ordinal());
        });
    }

    public static void gasBeds(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids4/gas_beds", "Gas beds: the Air Prepurifier and the Noble Gas Adsorber");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos prepurifier = util.grid().at(3, 1, 2);
        BlockPos adsorber = util.grid().at(3, 1, 6);
        BlockPos airFeed = util.grid().at(0, 1, 2);
        BlockPos dryAir = util.grid().at(5, 1, 2);
        BlockPos carbonDioxide = util.grid().at(3, 1, 0);
        BlockPos mixFeed = util.grid().at(0, 1, 6);
        BlockPos neon = util.grid().at(5, 1, 6);
        BlockPos helium = util.grid().at(3, 1, 8);
        Selection prepurifierRig = util.select().fromTo(0, 1, 2, 3, 1, 2);
        Selection prepurifierOut = util.select().fromTo(4, 1, 2, 5, 1, 2).add(util.select().fromTo(3, 1, 0, 3, 1, 1));
        Selection adsorberRig = util.select().fromTo(0, 1, 6, 3, 1, 6);
        Selection adsorberOut = util.select().fromTo(4, 1, 6, 5, 1, 6).add(util.select().fromTo(3, 1, 7, 3, 1, 8));

        scene.idle(5);
        scene.world().showSection(prepurifierRig, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(prepurifier, Direction.NORTH))
            .text("The Air Prepurifier is a pressure-swing bed with no moving parts: no shaft, no stress. Pipe Compressed Air into its 4,000 mB feed tank and it works on its own.");
        scene.idle(170);

        scene.world().showSection(prepurifierOut, Direction.DOWN);
        scene.idle(10);
        tank(scene, airFeed, fluid("compressed_air", 4000));
        tank(scene, dryAir, fluid("dry_air", 2000));
        tank(scene, carbonDioxide, fluid("carbon_dioxide", 120));
        bed(scene, prepurifier, 4000, "compressed_air", 3000, "dry_air", 850, "carbon_dioxide", 50, GasBedBlockEntity.Status.WORKING);
        scene.effects().indicateSuccess(prepurifier);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(prepurifier, Direction.EAST))
            .text("Every second it takes 100 mB of Compressed Air and gives 85 mB of Dry Air and 5 mB of Carbon Dioxide, into two 4,000 mB drain-only tanks. Chilled on a Frozen Cold Plate, Dry Air makes 2.5 times the Liquid Air that plain Compressed Air does.");
        scene.idle(190);

        scene.world().showSection(adsorberRig, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(adsorber, Direction.NORTH))
            .text("The Noble Gas Adsorber is the same kind of bed, a zeolite one. It splits the two mixes the Cryogenic Air Separation Plant bleeds off its Liquid Air.");
        scene.idle(170);

        scene.world().showSection(adsorberOut, Direction.DOWN);
        scene.idle(10);
        tank(scene, mixFeed, fluid("neon_helium_mix", 4000));
        tank(scene, neon, fluid("neon", 1800));
        tank(scene, helium, fluid("helium", 1200));
        bed(scene, adsorber, 4000, "neon_helium_mix", 3000, "neon", 180, "helium", 120, GasBedBlockEntity.Status.WORKING);
        scene.effects().indicateSuccess(adsorber);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(adsorber, Direction.EAST))
            .text("Every second it takes 50 mB of a mix: Neon-Helium Mix becomes 30 Neon and 20 Helium, Krypton-Xenon Mix becomes 32 Krypton and 18 Xenon.");
        scene.idle(190);

        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().blockSurface(adsorber, Direction.SOUTH))
            .text("Each output tank holds one gas. If the wrong gas sits in a tank, the bed waits (the goggles say so) until a pipe empties it; drain both tanks before you switch from one mix to the other.");
        scene.idle(180);

        scene.world().setBlock(prepurifier, block("compressed_air_prepurifier"), true);
        scene.world().setBlock(adsorber, block("compressed_noble_gas_adsorber"), true);
        scene.idle(10);
        bed(scene, prepurifier, 32000, "compressed_air", 24000, "dry_air", 6800, "carbon_dioxide", 400, GasBedBlockEntity.Status.WORKING);
        bed(scene, adsorber, 32000, "neon_helium_mix", 24000, "neon", 2400, "helium", 1600, GasBedBlockEntity.Status.WORKING);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(prepurifier, Direction.NORTH))
            .text("The Compressed twins have 8 times the tanks (32,000 mB) and do up to 8 batches a second: 800 mB of Compressed Air, or 400 mB of a mix. A bed runs fewer batches when the feed or an output tank has room for less.");
        scene.idle(180);

        scene.world().setBlock(prepurifier, block("supercompressed_air_prepurifier"), true);
        scene.world().setBlock(adsorber, block("supercompressed_noble_gas_adsorber"), true);
        scene.idle(10);
        bed(scene, prepurifier, 128000, "compressed_air", 96000, "dry_air", 27000, "carbon_dioxide", 1500, GasBedBlockEntity.Status.WORKING);
        bed(scene, adsorber, 128000, "neon_helium_mix", 96000, "neon", 9000, "helium", 6000, GasBedBlockEntity.Status.WORKING);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(prepurifier, Direction.NORTH))
            .text("The Supercompressed twins, upgraded with Blazesteel, hold 128,000 mB and do up to 24 batches a second: 2,400 mB of Compressed Air, or 1,200 mB of a mix. The splits are never changed, only the size.");
        scene.idle(180);
        scene.markAsFinished();
    }
}
