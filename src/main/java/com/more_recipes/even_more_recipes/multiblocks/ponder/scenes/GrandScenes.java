package com.more_recipes.even_more_recipes.multiblocks.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks;
import com.more_recipes.even_more_recipes.multiblocks.HatchRole;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockDef;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockHatchBlock;
import com.more_recipes.even_more_recipes.multiblocks.HatchTier;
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

/**
 * Grand Multiblock scenes (five): {@code multiblocks/shell} (controller, shell, hatches, forming), {@code
 * multiblocks/tiers} (the six tiers and the hatch upgrades), {@code multiblocks/hatches} (the special hatches),
 * {@code multiblocks/addons} (Flue Stack, Lagging Panels, Catalyst Basket, Economizer) and {@code multiblocks/links}
 * (Link Bus). The numbers quoted come from {@code GrandTier}, {@code HatchTier}, {@code MultiblockControllerBlockEntity}
 * (parallel: 4 hatches, +8% cycle each; muffler after 100 ticks; add-on cap x1.6; Lagging Panel +2% up to 10; Catalyst
 * +25%, one item per 8 cycles; Link Bus range 48 blocks, 8 items and 1000 mB per tier multiplier per second) and must
 * be updated with them.
 */
public final class GrandScenes {

    private GrandScenes() {}

    private static final ResourceLocation INFRASTRUCTURE = id("infrastructure");

    private static ResourceLocation ours(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        List<ResourceLocation> all = new ArrayList<>();
        for (MultiblockDef def : MultiblockDef.values())
            all.add(ours(def.controllerId()));
        for (String wall : GrandMultiblocks.WALL_IDS)
            all.add(ours(wall));
        List<ResourceLocation> hatches = new ArrayList<>();
        for (HatchRole role : HatchRole.values())
            hatches.add(ours(role.id));
        hatches.add(ours("gm_kinetic_input_port"));
        List<ResourceLocation> upgrades = List.of(ours("steel_hatch_upgrade"), ours("titanium_hatch_upgrade"),
            ours("carbon_steel_hatch_upgrade"), ours("blazesteel_hatch_upgrade"));

        List<ResourceLocation> shell = new ArrayList<>(all);
        shell.addAll(hatches);
        helper.forComponents(shell).addStoryBoard("multiblocks_shell", GrandScenes::shell, INFRASTRUCTURE);

        List<ResourceLocation> tiers = new ArrayList<>(upgrades);
        for (HatchRole role : HatchRole.values())
            if (!role.special())
                tiers.add(ours(role.id));
        tiers.add(ours("gm_kinetic_input_port"));
        helper.forComponents(tiers).addStoryBoard("multiblocks_shell", GrandScenes::tiers, INFRASTRUCTURE);

        List<ResourceLocation> special = new ArrayList<>();
        for (HatchRole role : HatchRole.values())
            if (role.special() && role != HatchRole.LINK_BUS && role != HatchRole.ECONOMIZER && role != HatchRole.CATALYST)
                special.add(ours(role.id));
        helper.forComponents(special).addStoryBoard("multiblocks_hatches", GrandScenes::hatches, INFRASTRUCTURE);

        helper.forComponents(List.of(ours("lagging_panel"), ours("gm_catalyst_basket"), ours("gm_economizer_hatch")))
            .addStoryBoard("multiblocks_addons", GrandScenes::addons, INFRASTRUCTURE);

        helper.forComponents(List.of(ours("gm_link_bus"), ours("gm_link_tool")))
            .addStoryBoard("multiblocks_links", GrandScenes::links, INFRASTRUCTURE);
    }

    private static void hatchIn(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos pos, Direction from) {
        scene.world().showSection(util.select().position(pos), from);
    }

    // ---- Shell and forming ---------------------------------------------------------------------------------------

    public static void shell(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("multiblocks/shell", "Grand Multiblocks");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos controller = util.grid().at(2, 1, 1);
        Selection ctrl = util.select().position(controller);
        Selection hatches = util.select().position(1, 2, 2).add(util.select().position(3, 2, 2))
            .add(util.select().position(1, 2, 4)).add(util.select().position(3, 2, 4))
            .add(util.select().position(2, 3, 5)).add(util.select().position(2, 2, 5));
        Selection all = util.select().fromTo(1, 1, 1, 3, 3, 5);
        Selection walls = all.copy().substract(hatches).substract(ctrl);

        scene.world().showSection(ctrl, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(controller))
            .text("A Grand Multiblock is a Controller plus a hollow shell of wall blocks. The Controller sits at the bottom centre of the front face.");
        scene.idle(100);

        scene.world().showSection(walls, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(2, 3, 3))
            .text("The shell stands behind the Controller. Every structure names its own size and its own wall block (a Timber Dry-Kiln Shed is 3 x 3 x 5 slatted timber). The inside stays empty.");
        scene.idle(120);

        scene.world().showSection(hatches, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(1, 2, 2))
            .text("Hatches replace wall blocks anywhere in the shell: Item and Fluid Input and Output hatches, a Maintenance Hatch and a Redstone Control Port. They pass items and fluids straight to the Controller.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(controller), Pointing.DOWN, 50).rightClick();
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(controller))
            .text("The Controller checks the shell when a neighbour changes, when it is hit with a Wrench or a Structure Projector. A complete shell forms the machine; the Projector marks what is missing.");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 3, 5))
            .text("A formed structure runs its recipes in bulk and shows its state in the goggles. Redstone strength 1 to 14 slows it, 15 pauses it, and a Comparator reads its progress.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Tiers ---------------------------------------------------------------------------------------------------

    public static void tiers(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("multiblocks/tiers", "Tiers and Hatch Upgrades");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 0, 4, 4, 6), Direction.DOWN);
        scene.idle(15);

        BlockPos hatch = util.grid().at(1, 2, 2);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 2, 3))
            .text("Structures come in six tiers: Frontier, Cast Iron, Steel, Titanium, Carbon Steel and Blazesteel. A higher tier raises the batch size, tank size and speed. Titanium is x4, Carbon Steel x6 and Blazesteel x8 on hatches.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(hatch), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(BuiltInRegistries.ITEM.get(ours("steel_hatch_upgrade"))));
        scene.idle(15);
        scene.world().modifyBlock(hatch, s -> s.setValue(MultiblockHatchBlock.TIER, HatchTier.STEEL), false);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(hatch))
            .text("Right-click a placed hatch with a Hatch Upgrade to raise it in place: Steel 2x, Titanium 4x, Carbon Steel 6x, Blazesteel 8x, Cryosteel 10x. The Controller uses the best hatch tier it finds, so you never rebuild the shell.");
        scene.idle(130);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 2, 1))
            .text("An upgrade only raises capacity and speed. Recipes still use the same ingredients, so the inputs, not the tier, decide how much you get.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Special hatches -----------------------------------------------------------------------------------------

    public static void hatches(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("multiblocks/hatches", "Special Hatches");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();
        scene.idle(5);
        Selection shed = util.select().fromTo(1, 1, 1, 3, 3, 5);
        Selection special = util.select().position(1, 2, 2).add(util.select().position(3, 2, 2))
            .add(util.select().position(1, 2, 4)).add(util.select().position(3, 2, 4))
            .add(util.select().position(2, 3, 5)).add(util.select().position(3, 2, 5));
        scene.world().showSection(shed.copy().substract(special), Direction.DOWN);
        scene.idle(20);

        hatchIn(scene, util, util.grid().at(1, 2, 2), Direction.DOWN);
        scene.idle(8);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(1, 2, 2))
            .text("Parallel Hatch: +2 runs per cycle for each hatch tier multiplier, at most 4 hatches. Each makes the cycle 8 percent longer and recipes are still consumed once per run.");
        scene.idle(110);

        hatchIn(scene, util, util.grid().at(3, 2, 2), Direction.DOWN);
        scene.idle(8);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 2, 2))
            .text("Muffler Hatch: when a structure has been stalled for 5 seconds it vents the gases in its output tanks, so a full gas tank never jams it. Items and liquids are never vented.");
        scene.idle(110);

        hatchIn(scene, util, util.grid().at(1, 2, 4), Direction.DOWN);
        scene.idle(8);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(1, 2, 4))
            .text("Recipe Lock Hatch: right-click it with an empty hand to pin the Controller to the recipe it last ran. Sneak and right-click to clear the lock.");
        scene.idle(110);

        hatchIn(scene, util, util.grid().at(3, 2, 4), Direction.DOWN);
        hatchIn(scene, util, util.grid().at(3, 2, 5), Direction.DOWN);
        scene.idle(8);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 2, 4))
            .text("Auto-Feeder Hatch: pulls the ingredients of the structure's recipes out of a chest, barrel or silo hatch placed next to it.");
        scene.idle(120);

        hatchIn(scene, util, util.grid().at(2, 3, 5), Direction.DOWN);
        scene.idle(8);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 3, 5))
            .text("Heat Input Hatch: takes heat from the block below the hatch, such as a Heat Pipe, instead of a burner under the Controller. A Heat Exchanger chain can end there.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Add-ons -------------------------------------------------------------------------------------------------

    public static void addons(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("multiblocks/addons", "Efficiency Add-ons");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();
        scene.idle(5);
        Selection lagging = util.select().position(1, 1, 3).add(util.select().position(3, 1, 3))
            .add(util.select().position(1, 3, 3)).add(util.select().position(3, 3, 3));
        Selection hatches = util.select().position(1, 2, 2).add(util.select().position(3, 2, 2));
        Selection stack = util.select().fromTo(2, 5, 2, 2, 7, 2);
        Selection kiln = util.select().fromTo(1, 1, 1, 3, 4, 3);

        scene.world().showSection(kiln.copy().substract(lagging).substract(hatches), Direction.DOWN);
        scene.idle(20);
        scene.world().showSection(lagging, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(1, 1, 3))
            .text("Lagging Panels fit any wall position. Each one makes the structure 2 percent faster, up to 10 panels.");
        scene.idle(110);

        scene.world().showSection(stack, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 6, 2))
            .text("A Flue Stack is a Smokestack column on top of a kiln or heated structure. Its draft makes the structure faster, 5 percent for every segment.");
        scene.idle(120);

        scene.world().showSection(util.select().position(1, 2, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(1, 2, 2))
            .text("A Catalyst Basket holds Blaze Powder or Glowstone Dust. While it has one the structure is 25 percent faster, and one item is used for every 8 finished cycles. It never adds output.");
        scene.idle(120);

        scene.world().showSection(util.select().position(3, 2, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 2, 2))
            .text("An Economizer Hatch collects the waste heat of a heated structure as a little Steam (5 mB per run), drain only. It is far below a boiler, so it is a bonus, not a power plant.");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 3, 2))
            .text("All speed add-ons together are capped: the combined bonus never passes +60 percent.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Links ---------------------------------------------------------------------------------------------------

    public static void links(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("multiblocks/links", "Link Bus");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 1, 3, 3, 3), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(7, 1, 1, 9, 3, 3), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 2, 2))
            .text("A Link Bus joins two separate structures. Use the Link Tool on one bus, then on a bus of the other structure, no more than 48 blocks away.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().centerOf(3, 2, 2), Pointing.RIGHT, 40).rightClick()
            .withItem(new ItemStack(BuiltInRegistries.ITEM.get(ours("gm_link_tool"))));
        scene.idle(45);
        scene.overlay().showControls(util.vector().centerOf(7, 2, 2), Pointing.LEFT, 40).rightClick()
            .withItem(new ItemStack(BuiltInRegistries.ITEM.get(ours("gm_link_tool"))));
        scene.idle(20);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "link",
            net.minecraft.world.phys.AABB.encapsulatingFullBlocks(new BlockPos(3, 2, 2), new BlockPos(7, 2, 2)), 100);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(5, 2, 2))
            .text("Once a second the first structure moves up to 8 items and 1000 mB per hatch-tier multiplier from its OUTPUT slots into the other one's INPUT.");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(7, 2, 2))
            .text("Nothing is created on the way, so chains never multiply anything. Right-click a bus to see its target; sneak with the Link Tool to cut the link.");
        scene.idle(120);
        scene.markAsFinished();
    }
}
