package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.addTank;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.block;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.mb;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.puff;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.stack;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.crude.MudPumpBlockEntity;
import com.more_recipes.even_more_recipes.fluids.crude.SeismicSurveyorBlock;
import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity;
import com.more_recipes.even_more_recipes.fluids.ponder.FluidPonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Oil deposits: the Seismic Surveyor, the Wellhead with the Pumpjack and Steel Pumpjack, and the Mud Pump. Structure:
 * {@code tools/ponder/fluids_a.py} ({@code ponder/fluids/oil_deposits.nbt}). Numbers come from {@code OilDeposits},
 * {@code PumpjackBlockEntity}, {@code WellheadBlockEntity}, {@code MudPumpBlockEntity} and the guide ("Oil deposits").
 * Ponder has no chunks or chat: the survey report is described in text, the pumping is a tank filled by hand.
 */
public final class FluidOilScenes {

    private FluidOilScenes() {}

    private static final ResourceLocation FLUIDS = FluidPonderTags.FLUIDS;

    /** Called from {@code FluidPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("seismic_surveyor"), id("seismic_charge"), id("wellhead"), id("pumpjack"),
                id("steel_pumpjack"), id("mud_pump"))
            .addStoryBoard("fluids/oil_deposits", FluidOilScenes::oilDeposits, FLUIDS);
    }

    public static void oilDeposits(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/oil_deposits", "Finding and Pumping Oil Deposits");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos surveyorPos = util.grid().at(1, 1, 6);
        BlockPos wellPos = util.grid().at(5, 1, 3);
        BlockPos jackPos = util.grid().at(5, 2, 3);
        BlockPos topPos = util.grid().at(5, 3, 3);
        BlockPos mudPos = util.grid().at(4, 1, 3);
        BlockPos oilTank = util.grid().at(7, 1, 3);
        Selection surveyor = util.select().position(surveyorPos);
        Selection well = util.select().position(wellPos).add(util.select().fromTo(5, 1, 4, 5, 1, 5));
        Selection jackRig = util.select().fromTo(5, 2, 3, 5, 3, 3).add(util.select().fromTo(5, 2, 4, 5, 2, 5));
        Selection pipeOut = util.select().fromTo(6, 1, 3, 7, 1, 3);
        Selection mudRig = util.select().fromTo(4, 1, 3, 4, 1, 5);
        Selection jackKinetics = util.select().fromTo(5, 2, 3, 5, 2, 5);
        Selection mudKinetics = util.select().fromTo(4, 1, 3, 4, 1, 5);

        scene.idle(5);
        scene.world().showSection(surveyor, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(surveyorPos))
            .text("Oil lies in deposits under the ground, one chunk in six, and one in three in oil-rich biomes such as oceans, beaches, badlands, deserts and swamps. A Seismic Surveyor finds them. Feed it Seismic Charges (Gunpowder, Iron Nugget and Clay, four per craft), up to 16 at a time.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(surveyorPos), Pointing.DOWN, 40).rightClick().withItem(stack("seismic_charge", 1));
        scene.idle(15);
        scene.world().modifyBlock(surveyorPos, state -> state.setValue(SeismicSurveyorBlock.POWERED, true), false);
        puff(scene, util.vector().topOf(surveyorPos), ParticleTypes.POOF, .9f, 60);
        scene.idle(60);
        scene.world().modifyBlock(surveyorPos, state -> state.setValue(SeismicSurveyorBlock.POWERED, false), false);
        scene.effects().indicateSuccess(surveyorPos);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(surveyorPos))
            .text("A click with a charge, or a redstone pulse, starts a scan. It thumps for five seconds, then prints a map of the 5 by 5 chunks around it to nearby players: nothing, small, medium, large or huge, in gold with a star if the oil is sour and green if sweet. Goggles show it again.");
        scene.idle(160);

        scene.world().showSection(well, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(jackRig, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(pipeOut, Direction.WEST);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wellPos))
            .text("Over a deposit, put a Wellhead and set a Pumpjack on top of it. The Wellhead keeps 8,000 mB of oil for pipes and buckets to take, and shows the deposit and rate to goggles.");
        scene.idle(140);

        scene.world().setKineticSpeed(jackKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(5, 2, 4));
        for (int i = 0; i < 12; i++) {
            scene.world().modifyBlockEntity(wellPos, WellheadBlockEntity.class,
                be -> be.output().fill(mb(ExpansionFluids.CRUDE_OIL, 250), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE));
            if (i % 3 == 2)
                addTank(scene, oilTank, mb(ExpansionFluids.CRUDE_OIL, 750));
            scene.idle(8);
        }
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(topPos))
            .text("The Pumpjack needs at least 16 RPM. At 64 RPM a Cast Iron one pumps 125 mB a second, times the deposit's richness (0.5 to 1.5). A sweet deposit gives Crude Oil, a sour one Sour Crude. It uses 8 su per RPM.");
        scene.idle(160);

        scene.world().setBlock(jackPos, block("steel_pumpjack").setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), true);
        scene.world().setBlock(topPos, block("steel_pumpjack_top").setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), true);
        scene.world().setKineticSpeed(jackKinetics, 64);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(topPos))
            .text("The Steel Pumpjack, made from a Pumpjack, pumps twice as fast: 250 mB a second at 64 RPM, for 16 su per RPM.");
        scene.idle(130);

        scene.world().showSection(mudRig, Direction.EAST);
        scene.idle(10);
        scene.world().modifyBlockEntity(mudPos, MudPumpBlockEntity.class,
            be -> be.tank().fill(mb(ExpansionFluids.DRILLING_MUD, 4000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE));
        scene.world().setKineticSpeed(mudKinetics, 32);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(mudPos))
            .text("Drilling Mud is optional but pumps 1.5 times as fast. Pipe it into the Wellhead's own 2,000 mB mud tank (5 mB spent per 100 mB of oil), or set a spinning Mud Pump with its 4,000 mB tank beside the Wellhead, which spends only 2.5.");
        scene.idle(160);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(wellPos))
            .text("A deposit is finite, 50 to 500 buckets. When it runs dry a well only trickles, a tenth of the rate, but never stops. Only one Wellhead works each chunk: a second one reports that another well drains it.");
        scene.idle(160);
        scene.markAsFinished();
    }
}
