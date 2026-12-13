package com.more_recipes.even_more_recipes.transport.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.transport.Transport;
import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.more_recipes.even_more_recipes.transport.router.RouterKind;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * Transportation and Storage scenes. Structures: {@code tools/ponder/transport.py}; text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. The numbers in the text come from {@link TransportTier} and {@link RouterKind}: the
 * Steel tier is 5x5x15 vaults of 24 stacks, depots with 24 buffer slots, chutes at x4 speed.
 */
public final class TransportScenes {

    private TransportScenes() {}

    private static final ResourceLocation INFRASTRUCTURE = id("infrastructure");

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        List<ResourceLocation> chutes = new ArrayList<>(List.of(Transport.ROUTER_ITEMS.get(RouterKind.CHUTE_SPLITTER).getId()));
        List<ResourceLocation> vaults = new ArrayList<>(List.of(Transport.LOCKED_VAULT_ITEM.getId(), Transport.VAULT_INTERFACE_ITEM.getId(),
            Transport.VAULT_SORTER_ITEM.getId(), Transport.STACK_SENSOR_ITEM.getId(), Transport.ROUTER_ITEMS.get(RouterKind.OVERFLOW).getId()));
        List<ResourceLocation> belts = new ArrayList<>(List.of(Transport.ROUTER_ITEMS.get(RouterKind.BELT_SPLITTER).getId(),
            Transport.ROUTER_ITEMS.get(RouterKind.BELT_MERGER).getId(), Transport.ROUTER_ITEMS.get(RouterKind.BUFFER).getId()));
        for (TransportTier tier : TransportTier.values()) {
            chutes.add(Transport.SMART_CHUTE_ITEMS.get(tier).getId());
            vaults.add(Transport.VAULT_ITEMS.get(tier).getId());
            belts.add(Transport.DEPOT_ITEMS.get(tier).getId());
            belts.add(Transport.BELT_CONNECTORS.get(tier).getId());
        }
        helper.forComponents(chutes).addStoryBoard("transport_chute", TransportScenes::chute, INFRASTRUCTURE);
        helper.forComponents(vaults).addStoryBoard("transport_vault", TransportScenes::vault, INFRASTRUCTURE);
        helper.forComponents(belts).addStoryBoard("transport_belt", TransportScenes::belt, INFRASTRUCTURE);
    }

    public static void chute(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("transport/chute", "Metal Chutes and the Chute Splitter");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();
        scene.idle(5);

        scene.world().showSection(util.select().fromTo(2, 3, 2, 2, 4, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 3, 2))
            .text("Bronze, Cast Iron, Steel, Titanium and Blazesteel chutes move items faster than Create's. A Steel Chute moves them at 4 times the speed.");
        scene.idle(110);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(2, 4, 2))
            .text("A Filtered Chute is a Smart Chute of the same metal: put an item in its filter slot and only that item passes. Redstone power stops it.");
        scene.idle(110);

        scene.world().showSection(util.select().position(2, 2, 2), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(1, 2, 2, 1, 2, 2), Direction.DOWN);
        scene.world().showSection(util.select().position(3, 2, 2), Direction.DOWN);
        scene.world().showSection(util.select().position(2, 1, 2), Direction.DOWN);
        scene.world().showSection(util.select().position(2, 2, 1), Direction.DOWN);
        scene.world().showSection(util.select().position(2, 2, 3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(2, 2, 2))
            .text("A Chute Splitter takes items from above and the sides and hands them in turn to whatever is below and beside it, 16 items every 4 ticks.");
        scene.idle(120);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 3, 2))
            .text("A metal chute only links to chutes of its own metal, so a fast line never spills into a slow one.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void vault(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("transport/vault", "Metal Vaults and Their Tools");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos vault = util.grid().at(2, 1, 2);
        scene.world().showSection(util.select().position(vault), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(vault))
            .text("Metal vaults grow into bigger multiblocks than Create's. A Steel Vault reaches 5x5x15 with 24 stacks per block; only vaults of the same metal join.");
        scene.idle(120);

        scene.world().showSection(util.select().position(2, 1, 1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(2, 1, 1))
            .text("A Vault Interface placed on the vault offers it to pipes and funnels through one filter slot, and gives a comparator signal for how full it is of that item.");
        scene.idle(120);

        scene.world().showSection(util.select().fromTo(3, 1, 2, 4, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(3, 1, 2))
            .text("A Vault Sorter moves 16 items every 8 ticks out of the vault into the inventory in front of it, only items that match its filter. Redstone stops it.");
        scene.idle(120);

        scene.world().showSection(util.select().fromTo(0, 1, 2, 1, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().centerOf(1, 1, 2))
            .text("An Overflow Funnel only pulls from the vault while it is at least three quarters full, so it drains what would otherwise spill over.");
        scene.idle(120);

        scene.world().showSection(util.select().position(2, 2, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 2, 2))
            .text("A Stack Counter Sensor gives a redstone signal equal to the whole stacks of its filter item inside, up to 15. A Locked Vault gives nothing out while it is powered.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void belt(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("transport/belt", "Splitting and Merging Lines");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();
        scene.idle(5);

        scene.world().showSection(util.select().fromTo(1, 1, 1, 3, 1, 3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 2))
            .text("A Belt Splitter takes items from behind and hands them in turn to the front, left and right, 16 items every 4 ticks.");
        scene.idle(120);

        scene.world().showSection(util.select().fromTo(5, 1, 4, 7, 1, 5), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(6, 1, 4))
            .text("A Belt Merger takes items from behind, left and right and puts them on what is in front of it.");
        scene.idle(120);

        scene.world().showSection(util.select().fromTo(6, 1, 2, 6, 1, 3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(6, 1, 3))
            .text("An Item Buffer Tunnel holds 9 stacks and trickles them out 8 items at a time, and gives a comparator signal. It evens out bursts.");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 1, 3))
            .text("Metal depots hold more of what processing leaves behind: a Steel Depot has 24 buffer slots, Create's has 8, and it passes items on sooner. Metal belts, funnels and tunnels carry items faster too.");
        scene.idle(120);
        scene.markAsFinished();
    }
}
