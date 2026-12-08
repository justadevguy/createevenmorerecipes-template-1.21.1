package com.more_recipes.even_more_recipes.smart_pump.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.smart_pump.RedstoneMode;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpBlockEntity;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpGeometry;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpMode;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumps;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.SidedFilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Smart Mechanical Pump scenes: {@code smart_pump/filtering} and {@code smart_pump/modes}. Structures:
 * {@code tools/ponder/smart_pump.py} ({@code smart_pump_filtering.nbt}, {@code smart_pump_modes.nbt}); text: inline
 * literals numbered by {@code tools/gen_ponder_lang.py} (so every {@code .text} stays in the scene method).
 * <p>
 * The pump's logic runs on the server only and the Ponder world is client-side, so everything visible is set by hand:
 * the live rate and the STOPPED / running state through {@code modifyBlockEntityNBT} on the synced keys {@code Rate},
 * {@code Pumping}, {@code MeterRemaining}, {@code Stock} and {@code Freq}; the filters, the mode and the settings
 * through the block entity's own behaviours and {@code applySettings}; tank contents, the lamp, the button and the
 * lever as blockstates. The pump drive is a Creative Motor and a cogwheel under the pump, spun with
 * {@code setKineticSpeed}.
 */
public final class SmartPumpScenes {

    private SmartPumpScenes() {}

    private static final ResourceLocation INFRASTRUCTURE = id("infrastructure");
    private static final Direction FACING = Direction.EAST;
    private static final UUID NETWORK = new UUID(0x5714L, 0x70C4L);

    /** Called from {@code SmartPumpPonderScenes.register}: both scenes on all 14 pump items. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        List<ResourceLocation> pumps = new ArrayList<>();
        for (SmartPumps.Entry entry : SmartPumps.ALL)
            pumps.add(entry.item().getId());
        helper.forComponents(pumps)
            .addStoryBoard("smart_pump_filtering", SmartPumpScenes::filtering, AllCreatePonderTags.FLUIDS, INFRASTRUCTURE)
            .addStoryBoard("smart_pump_modes", SmartPumpScenes::modes, AllCreatePonderTags.FLUIDS, INFRASTRUCTURE);
    }

    // ---- helpers -------------------------------------------------------------------------------------------------

    private static FluidStack water(int amount) {
        return new FluidStack(Fluids.WATER, amount);
    }

    private static FluidStack lava(int amount) {
        return new FluidStack(Fluids.LAVA, amount);
    }

    /** Sets a Create Fluid Tank to exactly this fluid. */
    private static void setFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> be.getTankInventory().setFluid(fluid));
    }

    /** Edits the pump's synced state (shown rate, running or STOPPED, metered allowance, network stock). */
    private static void pumpState(CreateSceneBuilder scene, Selection pump, Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntityNBT(pump, SmartPumpBlockEntity.class, edit);
    }

    private static void setMode(CreateSceneBuilder scene, BlockPos pump, SmartPumpMode mode) {
        scene.world().modifyBlockEntity(pump, SmartPumpBlockEntity.class, be -> {
            ScrollValueBehaviour box = be.getBehaviour(ScrollValueBehaviour.TYPE);
            if (box != null)
                box.setValue(mode.ordinal());
        });
    }

    /** Puts a stack in the fluid filter slot (top of the pump) or the Stock Demand item slot (north side). */
    private static void setFilter(CreateSceneBuilder scene, BlockPos pump, boolean demandSlot, ItemStack stack) {
        Direction side = SmartPumpGeometry.toWorld(demandSlot ? SmartPumpGeometry.DEMAND_SIDE : SmartPumpGeometry.FILTER_SIDE, FACING);
        scene.world().modifyBlockEntity(pump, SmartPumpBlockEntity.class, be -> {
            if (be.getBehaviour(FilteringBehaviour.TYPE) instanceof SidedFilteringBehaviour filtering)
                filtering.setFilter(side, stack);
        });
    }

    /** The settings screen's values, set directly (the screen itself is never shown). */
    private static void settings(CreateSceneBuilder scene, BlockPos pump, boolean invert, RedstoneMode redstone) {
        scene.world().modifyBlockEntity(pump, SmartPumpBlockEntity.class, be ->
            be.applySettings(invert, redstone, be.getFlowLimit(), be.getMeterBatch(), be.getDemandTarget()));
    }

    /** A point on the pump (block-local voxel point of the model, rotated for the east-facing pump). */
    private static Vec3 point(BlockPos pump, Vec3 voxel) {
        Vec3 local = SmartPumpGeometry.toWorld(voxel, FACING);
        return new Vec3(pump.getX() + local.x, pump.getY() + local.y, pump.getZ() + local.z);
    }

    // ---- Filtering -----------------------------------------------------------------------------------------------

    public static void filtering(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("smart_pump/filtering", "Filtering Fluids with the Smart Mechanical Pump");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos pumpPos = util.grid().at(2, 2, 3);
        BlockPos waterTank = util.grid().at(0, 2, 2);
        BlockPos lavaTank = util.grid().at(0, 2, 4);
        BlockPos outTank = util.grid().at(6, 2, 3);
        BlockPos lampPos = util.grid().at(2, 2, 1);
        BlockPos comparatorPos = util.grid().at(2, 2, 2);
        Selection sources = util.select().fromTo(0, 1, 2, 0, 2, 2).add(util.select().fromTo(0, 1, 4, 0, 2, 4));
        Selection joinPipes = util.select().fromTo(1, 2, 2, 1, 2, 4);
        Selection pump = util.select().position(pumpPos);
        Selection drive = util.select().fromTo(1, 1, 3, 2, 1, 3);
        Selection spinning = util.select().fromTo(1, 1, 3, 2, 1, 3).add(util.select().position(pumpPos));
        Selection outLine = util.select().fromTo(3, 2, 3, 5, 2, 3).add(util.select().fromTo(6, 1, 3, 6, 2, 3));
        Selection meter = util.select().fromTo(2, 1, 1, 2, 2, 2);
        Vec3 filterSlot = point(pumpPos, SmartPumpGeometry.FILTER_POINT);
        Vec3 label = point(pumpPos, SmartPumpGeometry.LABEL_POINTS[1]);

        scene.idle(5);
        scene.world().showSection(sources, Direction.DOWN);
        setFluid(scene, waterTank, water(8000));
        setFluid(scene, lavaTank, lava(8000));
        scene.idle(8);
        scene.world().showSection(joinPipes, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(pump, Direction.DOWN);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", false);
            nbt.putInt("Rate", 0);
        });
        scene.idle(6);
        scene.world().showSection(drive, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(outLine, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(pumpPos))
            .text("The Smart Mechanical Pump is a Mechanical Pump with a built-in fluid filter. It comes for Copper pipes and for every pipe tier, and pumps like the plain pump of its tier.");
        scene.idle(130);

        // No filter: both fluids flow.
        scene.world().setKineticSpeed(spinning, 128);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", true);
            nbt.putInt("Rate", 64);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(20);
        scene.overlay().showText(130)
            .placeNearTarget()
            .pointAt(label)
            .text("With the filter slot empty it pumps whatever the pipes hold, so the water and the lava both flow. The face of the input end shows the live flow in mB per tick.");
        scene.idle(140);

        // Water filter.
        scene.overlay().showControls(filterSlot, Pointing.DOWN, 60).rightClick().withItem(new ItemStack(Items.WATER_BUCKET));
        scene.idle(12);
        setFilter(scene, pumpPos, false, new ItemStack(Items.WATER_BUCKET));
        scene.world().propagatePipeChange(pumpPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(filterSlot)
            .text("Right-click the slot on top of the output end with a Bucket, or any container holding the fluid, to set the filter. Only water passes now: the lava stays in its tank.");
        scene.idle(20);
        for (int step = 1; step <= 4; step++) {
            setFluid(scene, waterTank, water(8000 - step * 600));
            setFluid(scene, outTank, water(step * 600));
            scene.idle(18);
        }
        scene.idle(40);

        // Invert.
        scene.overlay().showControls(util.vector().topOf(pumpPos), Pointing.DOWN, 60).rightClick();
        scene.idle(12);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(pumpPos))
            .text("Right-click the pump with an empty hand to open its settings. Turn on Invert and the filter flips: everything except water may pass.");
        scene.idle(60);
        settings(scene, pumpPos, true, RedstoneMode.IGNORE);
        scene.world().propagatePipeChange(pumpPos);
        setFluid(scene, outTank, FluidStack.EMPTY);
        scene.effects().indicateSuccess(pumpPos);
        scene.idle(70);
        scene.overlay().showText(120)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(lavaTank))
            .text("Now the lava is pumped and the water stays put. Invert with an empty filter slot changes nothing: there is no fluid to leave out.");
        scene.idle(20);
        for (int step = 1; step <= 4; step++) {
            setFluid(scene, lavaTank, lava(8000 - step * 600));
            setFluid(scene, outTank, lava(step * 600));
            scene.idle(18);
        }
        scene.idle(40);

        // Comparator.
        scene.world().showSection(meter, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(spinning, 256);
        pumpState(scene, pump, nbt -> nbt.putInt("Rate", 128));
        scene.world().modifyBlock(comparatorPos, state -> state.setValue(BlockStateProperties.POWERED, true), false);
        scene.world().modifyBlock(lampPos, state -> state.setValue(BlockStateProperties.LIT, true), false);
        scene.effects().indicateRedstone(comparatorPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(comparatorPos, Direction.WEST))
            .text("A Redstone Comparator next to the pump reads its flow as a signal from 0 to 15: the share of the most the pump can move. At full speed that is 15, and a stopped pump gives 0.");
        scene.idle(140);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().centerOf(pumpPos))
            .text("A Display Link can read the pump too: its fluid filter, its flow, its mode and the amount left of a metered batch.");
        scene.idle(120);
    }

    // ---- Modes ---------------------------------------------------------------------------------------------------

    public static void modes(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("smart_pump/modes", "Pump Modes: Limited, Metered and Stock Demand");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos pumpPos = util.grid().at(2, 2, 3);
        BlockPos sourceTank = util.grid().at(0, 2, 3);
        BlockPos outTank = util.grid().at(6, 2, 3);
        BlockPos buttonPos = util.grid().at(2, 2, 1);
        BlockPos leverPos = util.grid().at(3, 2, 2);
        BlockPos linkPos = util.grid().at(5, 1, 1);
        Selection source = util.select().fromTo(0, 1, 3, 0, 2, 3).add(util.select().position(1, 2, 3));
        Selection pump = util.select().position(pumpPos);
        Selection drive = util.select().fromTo(1, 1, 3, 2, 1, 3);
        Selection spinning = util.select().fromTo(1, 1, 3, 2, 1, 3).add(util.select().position(pumpPos));
        Selection outLine = util.select().fromTo(3, 2, 3, 5, 2, 3).add(util.select().fromTo(6, 1, 3, 6, 2, 3));
        Selection rig = util.select().fromTo(2, 2, 1, 2, 2, 2);
        Selection lever = util.select().position(leverPos);
        Selection link = util.select().position(linkPos);
        Vec3 modeBox = point(pumpPos, SmartPumpGeometry.MODE_POINT);
        Vec3 demandSlot = point(pumpPos, SmartPumpGeometry.DEMAND_POINT);

        scene.idle(5);
        scene.world().showSection(source, Direction.DOWN);
        setFluid(scene, sourceTank, water(8000));
        scene.idle(6);
        scene.world().showSection(pump, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(drive, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(outLine, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(spinning, 256);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", true);
            nbt.putInt("Rate", 128);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(15);

        // Mode box, Normal, then Limited.
        scene.overlay().showControls(modeBox, Pointing.RIGHT, 60).scroll();
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(modeBox)
            .text("The scroll box on the side of the output end picks the pump's mode. Normal just pumps, like a Mechanical Pump. Scroll to change it: Limited, Metered or Stock Demand.");
        scene.idle(130);

        setMode(scene, pumpPos, SmartPumpMode.LIMITED);
        pumpState(scene, pump, nbt -> nbt.putInt("Rate", 64));
        scene.world().propagatePipeChange(pumpPos);
        scene.overlay().showControls(util.vector().topOf(pumpPos), Pointing.DOWN, 50).rightClick();
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(pumpPos))
            .text("Limited caps the flow. Open the settings with an empty hand and set the limit in mB per tick; by default it is half of what the pump can move. At 256 RPM the pump would give 128 mB per tick, so here it is cut to 64.");
        scene.idle(20);
        for (int step = 1; step <= 4; step++) {
            setFluid(scene, outTank, water(step * 500));
            scene.idle(18);
        }
        scene.idle(50);

        // Metered. The redstone rig is on the north side, so look from there.
        scene.rotateCameraY(180);
        scene.idle(25);
        setMode(scene, pumpPos, SmartPumpMode.METERED);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", false);
            nbt.putInt("Rate", 0);
            nbt.putInt("MeterRemaining", 0);
        });
        scene.world().propagatePipeChange(pumpPos);
        setFluid(scene, outTank, FluidStack.EMPTY);
        scene.world().showSection(rig, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(buttonPos, Direction.NORTH))
            .text("Metered waits for redstone. Each pulse lets one batch through, 1000 mB by default and set in the settings, and then the pump stops again.");
        scene.idle(40);
        scene.world().modifyBlock(buttonPos, state -> state.setValue(BlockStateProperties.POWERED, true), false);
        scene.effects().indicateRedstone(buttonPos);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", true);
            nbt.putInt("Rate", 50);
            nbt.putInt("MeterRemaining", 1000);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(10);
        scene.world().modifyBlock(buttonPos, state -> state.setValue(BlockStateProperties.POWERED, false), false);
        for (int step = 1; step <= 4; step++) {
            setFluid(scene, outTank, water(step * 250));
            scene.idle(5);
        }
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", false);
            nbt.putInt("Rate", 0);
            nbt.putInt("MeterRemaining", 0);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.effects().indicateSuccess(pumpPos);
        scene.idle(40);

        scene.world().modifyBlock(buttonPos, state -> state.setValue(BlockStateProperties.POWERED, true), false);
        scene.effects().indicateRedstone(buttonPos);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", true);
            nbt.putInt("Rate", 100);
            nbt.putInt("MeterRemaining", 2000);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(10);
        scene.world().modifyBlock(buttonPos, state -> state.setValue(BlockStateProperties.POWERED, false), false);
        scene.overlay().showText(120)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(buttonPos, Direction.NORTH))
            .text("Pulses add up. Pulse twice and the pump pumps two batches, one after the other; a pulse that arrives mid-batch is never lost.");
        for (int step = 1; step <= 8; step++) {
            setFluid(scene, outTank, water(1000 + step * 250));
            scene.idle(8);
        }
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", false);
            nbt.putInt("Rate", 0);
            nbt.putInt("MeterRemaining", 0);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(60);

        // Redstone rules.
        setMode(scene, pumpPos, SmartPumpMode.NORMAL);
        settings(scene, pumpPos, false, RedstoneMode.STOP_WHEN_POWERED);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", true);
            nbt.putInt("Rate", 128);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.world().showSection(lever, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(leverPos, Direction.EAST))
            .text("In Normal, Limited and Stock Demand mode the settings also pick a redstone rule. With Stop when powered, a signal halts the pump.");
        scene.idle(30);
        scene.world().modifyBlock(leverPos, state -> state.setValue(BlockStateProperties.POWERED, true), false);
        scene.effects().indicateRedstone(leverPos);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", false);
            nbt.putInt("Rate", 0);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(60);
        scene.world().modifyBlock(leverPos, state -> state.setValue(BlockStateProperties.POWERED, false), false);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", true);
            nbt.putInt("Rate", 128);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(30);

        settings(scene, pumpPos, false, RedstoneMode.RUN_WHEN_POWERED);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", false);
            nbt.putInt("Rate", 0);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(leverPos, Direction.EAST))
            .text("Run when powered is the other way round: the pump only runs while it has a signal.");
        scene.idle(40);
        scene.world().modifyBlock(leverPos, state -> state.setValue(BlockStateProperties.POWERED, true), false);
        scene.effects().indicateRedstone(leverPos);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", true);
            nbt.putInt("Rate", 128);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(80);

        // Stock Demand.
        scene.world().hideSection(rig.copy().add(lever), Direction.UP);
        settings(scene, pumpPos, false, RedstoneMode.IGNORE);
        setMode(scene, pumpPos, SmartPumpMode.STOCK_DEMAND);
        pumpState(scene, pump, nbt -> {
            nbt.putBoolean("Pumping", false);
            nbt.putInt("Rate", 0);
        });
        scene.world().propagatePipeChange(pumpPos);
        setFluid(scene, outTank, FluidStack.EMPTY);
        scene.idle(25);
        scene.world().showSection(link, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(linkPos), Pointing.DOWN, 60).rightClick()
            .withItem(new ItemStack(SmartPumps.of(null).item().get()));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(linkPos))
            .text("Stock Demand lets a logistics network run the pump. Click a Stock Link with the pump item to tune it, like a Factory Gauge, then place the pump.");
        scene.idle(140);

        setFilter(scene, pumpPos, true, new ItemStack(Items.HONEY_BOTTLE));
        scene.overlay().showControls(demandSlot, Pointing.RIGHT, 60).rightClick().withItem(new ItemStack(Items.HONEY_BOTTLE));
        scene.overlay().showText(130)
            .placeNearTarget()
            .pointAt(demandSlot)
            .text("In this mode a second slot appears on the other side of the output end: put the item to keep in stock in it. The settings hold the target amount, 64 by default.");
        scene.idle(140);

        pumpState(scene, pump, nbt -> {
            nbt.putUUID("Freq", NETWORK);
            nbt.putInt("Stock", 20);
            nbt.putBoolean("Pumping", true);
            nbt.putInt("Rate", 128);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(pumpPos))
            .text("While the network holds fewer of that item than the target, the pump runs. The network is checked about every two seconds.");
        for (int step = 1; step <= 6; step++) {
            setFluid(scene, outTank, water(step * 500));
            scene.idle(16);
        }
        scene.idle(30);
        pumpState(scene, pump, nbt -> {
            nbt.putInt("Stock", 64);
            nbt.putBoolean("Pumping", false);
            nbt.putInt("Rate", 0);
        });
        scene.world().propagatePipeChange(pumpPos);
        scene.effects().indicateSuccess(pumpPos);
        scene.overlay().showText(130)
            .placeNearTarget()
            .pointAt(util.vector().centerOf(pumpPos))
            .text("Once the stock reaches the target the pump stops, and it starts again as soon as the stock falls below it. Goggles show the pump's mode, the item and the stock it sees.");
        scene.idle(140);
    }
}
