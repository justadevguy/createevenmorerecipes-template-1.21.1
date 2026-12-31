package com.more_recipes.even_more_recipes.postal.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;

import com.more_recipes.even_more_recipes.postal.bell.DeliveryBellBlock;
import com.more_recipes.even_more_recipes.postal.gauge.GaugeStatusBlock;
import com.more_recipes.even_more_recipes.postal.link.LinkLanternBlock;
import com.more_recipes.even_more_recipes.postal.mail.MailboxBlock;
import com.more_recipes.even_more_recipes.postal.shop.OrderLecternBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.PoweredRailBlock;

/**
 * The Postal Ponder scenes: bags and crate, mail, carts, frogports, shops and gauge tools. Numbers are copied by hand from
 * {@code guide/systems/postal.md}: change them together. Structures: {@code tools/ponder/postal.py}. Block scenes edit the block
 * state by hand (nothing here runs server logic); scene text stays inline because {@code tools/gen_ponder_lang.py} numbers it.
 */
public final class PostalScenes {

    private PostalScenes() {}

    // ---- Bags, Package Crate, Address Stamp and Book, Delivery Bell --------------------------------------------------

    public static void parcels(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("postal/parcels", "Bags, Crates and Addresses");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos crate = util.grid().at(2, 1, 3);
        BlockPos bell = util.grid().at(6, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().position(crate), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crate))
            .text("The Package Crate has 27 slots and accepts Create packages only. Hoppers, Frogports and Packagers use it like a chest, the contents stay in it when you mine it like a Shulker Box, and a comparator reads it.");
        scene.idle(170);

        scene.overlay().showControls(util.vector().topOf(crate), Pointing.DOWN, 50).rightClick().withItem(item("package_bag", 1));
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(crate))
            .text("A Package Bag carries 8 packages in one slot, and the Bronze, Steel and Titanium Courier Bags carry 16, 27 and 36. Use a bag on a Frogport, a Locker or this crate to deliver every package it accepts, or sneak to collect packages into the bag.");
        scene.idle(210);

        scene.overlay().showControls(util.vector().topOf(crate), Pointing.DOWN, 50).rightClick().withItem(item("address_stamp", 1));
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crate))
            .text("An Address Stamp has 16 uses and writes its address on a package: its anvil name, or the address picked in an Address Book. A book keeps up to 16 addresses: right click a Frogport or Locker to add it, right click in the air to select the next, sneak and scroll to cycle.");
        scene.idle(230);

        scene.world().showSection(util.select().position(bell), Direction.DOWN);
        scene.idle(15);
        scene.world().modifyBlock(bell, state -> state.setValue(DeliveryBellBlock.POWERED, true), false);
        scene.effects().indicateRedstone(bell);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(bell))
            .text("A Delivery Bell next to a Frogport or Packager rings when a package arrives and gives a redstone signal of 15 for 8 ticks.");
        scene.idle(60);
        scene.world().modifyBlock(bell, state -> state.setValue(DeliveryBellBlock.POWERED, false), false);
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Mailbox, Mail Slot, Package Shelf ----------------------------------------------------------------------------

    public static void mail(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("postal/mail", "Mailbox, Mail Slot and Shelf");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos mailbox = util.grid().at(2, 1, 3);
        BlockPos slot = util.grid().at(5, 1, 3);
        BlockPos shelf = util.grid().at(8, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().position(mailbox), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(mailbox), Pointing.DOWN, 40).rightClick().withItem(item("address_stamp", 1));
        scene.idle(20);
        scene.world().modifyBlock(mailbox, state -> state.setValue(MailboxBlock.FLAG, true), false);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(mailbox))
            .text("The Mailbox has 9 slots for packages. Anyone can post one by right clicking with it, and the flag goes up. Only its owner or an operator can open it, and only the owner can mine it. A hopper or Frogport under it collects the mail.");
        scene.idle(220);

        scene.world().showSection(util.select().fromTo(5, 1, 2, 5, 1, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(slot), Pointing.DOWN, 40).rightClick().withItem(item("address_book", 1));
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(slot))
            .text("A Mail Slot is a thin plate set into a wall. Right click it with a package and it drops into the container behind it, such as this crate, and rings the Delivery Bells next to it.");
        scene.idle(200);

        scene.world().showSection(util.select().position(shelf), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(shelf))
            .text("The Package Shelf shows 6 packages in 3 columns and 2 rows, one per spot, and you pick the spot by where you click. Hoppers and Frogports fill and empty it, and it holds packages only.");
        scene.idle(210);
        scene.markAsFinished();
    }

    // ---- Parcel Cart, Freight Cart, Cart Dock, Cart Stop Rail ---------------------------------------------------------

    public static void carts(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("postal/carts", "Parcel Carts and Docks");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos stop = util.grid().at(4, 1, 3);
        BlockPos unload = util.grid().at(5, 1, 3);
        BlockPos load = util.grid().at(3, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(4, 1, 0, 4, 1, 6), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(stop), Pointing.DOWN, 50).rightClick().withItem(item("parcel_cart", 1));
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(stop))
            .text("A Parcel Cart has 9 slots and a Freight Cart 27, both for packages only, and both ride any rail. The Cart Stop Rail is a Powered Rail: unpowered it brakes, powered it boosts, and it chains power with other Powered Rails.");
        scene.idle(210);

        scene.world().showSection(util.select().fromTo(5, 1, 3, 6, 1, 3), Direction.WEST);
        scene.idle(15);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(unload))
            .text("A Cart Dock beside the stop rail unloads or loads the cart that stops there, one package every 4 ticks, from or to the container behind it. An empty hand toggles unload and load. Set an address with an Address Stamp, an Address Book or a named Name Tag and it moves only matching packages; sneak to clear it.");
        scene.idle(210);

        scene.world().showSection(util.select().fromTo(2, 1, 3, 3, 1, 3), Direction.EAST);
        scene.idle(15);
        scene.world().modifyBlock(stop, state -> state.setValue(PoweredRailBlock.POWERED, true), false);
        scene.effects().indicateRedstone(stop);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(load))
            .text("A dock facing the other way can load the cart instead. The cart is held until no dock has moved a package for 20 ticks, or for 30 seconds at most, and then it rolls on. A powered stop rail never holds a cart.");
        scene.idle(210);
        scene.markAsFinished();
    }

    // ---- Relay Frogport, Frog Pond, reach tiers, Whistle, decor ------------------------------------------------------

    public static void frogs(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("postal/frogs", "Relay and Long-Tongue Frogports");
        scene.configureBasePlate(0, 0, 12);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos relayA = util.grid().at(2, 1, 3);
        BlockPos relayB = util.grid().at(6, 1, 3);
        BlockPos longTongue = util.grid().at(9, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().position(relayA), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(relayB), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(relayA), Pointing.DOWN, 50).rightClick().withItem(item("frogport_whistle", 1));
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(relayA))
            .text("Two Relay Frogports can be paired with a Frogport Whistle: sneak on one, then sneak on the other, up to 64 blocks apart. A relay hands one package a time to its partner when it does not match its own address, so parcels cross a gap with no chain between them. Its own reach is 16 blocks.");
        scene.idle(230);

        scene.world().showSection(util.select().fromTo(9, 1, 3, 10, 1, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(longTongue))
            .text("Long-Tongue Frogports reach further: Bronze 32 blocks, Steel 48 and Titanium 64. A Frog Pond touching any Frogport makes its frog throw packages 1.5 times faster. The 16 dyed Painted Frogports only change the colour.");
        scene.idle(230);

        scene.overlay().showControls(util.vector().topOf(longTongue), Pointing.DOWN, 50).rightClick().withItem(item("frogport_whistle", 1));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(longTongue))
            .text("Use the Whistle on a Frogport to draw its reach as a ring of dust, or in the air to list the Frogports within 32 blocks.");
        scene.idle(180);

        scene.world().showSection(util.select().fromTo(2, 1, 5, 4, 1, 5), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(130)
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 5)))
            .text("Frog Statues in stone, moss, copper and gold, and a Wooden or Brass Frog Perch, are decoration only.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Shops: counter, vending machine, board, lectern, till, receipt, catalog -------------------------------------

    public static void shops(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("postal/shops", "Shops and Orders");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos counter = util.grid().at(2, 1, 3);
        BlockPos board = util.grid().at(2, 2, 3);
        BlockPos till = util.grid().at(4, 1, 3);
        BlockPos vending = util.grid().at(7, 1, 3);
        BlockPos lectern = util.grid().at(10, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().position(counter), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(counter), Pointing.DOWN, 50).rightClick().withItem(item("minecraft:emerald", 1));
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(counter))
            .text("A Shop Counter sells one trade: goods and a price, set by its owner in its menu. It has 9 stock slots and 9 earnings slots. A customer right clicks with the price item to buy one batch, and only the owner can open or mine it.");
        scene.idle(230);

        scene.world().showSection(util.select().position(board), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(till), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(till), Pointing.DOWN, 50).rightClick().withItem(item("minecraft:paper", 1));
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(till))
            .text("A Price Board above or in front of a shop shows its goods, price and sales left. A Till next to the shop collects the payments in its 9 slots and keeps a tally. Feed it up to 64 Paper and it prints a Receipt for every buyer.");
        scene.idle(230);

        scene.world().showSection(util.select().position(vending), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vending))
            .text("A Vending Machine works the same way and restocks itself. Tune it to a Stock Link and set an address, and when its stock falls to half of 4 stacks it orders more from the network, at most every 30 seconds.");
        scene.idle(230);

        scene.world().showSection(util.select().position(lectern), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(lectern), Pointing.DOWN, 50).rightClick().withItem(item("minecraft:written_book", 1));
        scene.idle(20);
        scene.world().modifyBlock(lectern, state -> state.setValue(OrderLecternBlock.FILLED, true), false);
        scene.overlay().showText(230)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(lectern))
            .text("An Order Lectern holds up to 8 written order slips. An empty hand or a redstone pulse sends the selected one to its network, all or nothing. A Stock Catalog used on a Stock Link, a Vending Machine or a Lectern prints the network's stock as a book, 11 lines a page and up to 50 pages.");
        scene.idle(240);
        scene.markAsFinished();
    }

    // ---- Recipe Card, Gauge Status Frame, Gauge Copier, Link Lantern, Compass, decor ---------------------------------

    public static void gauges(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("postal/gauges", "Gauge Tools and Links");
        scene.configureBasePlate(0, 0, 10);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos lantern = util.grid().at(2, 1, 3);
        BlockPos frame = util.grid().at(5, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().position(frame), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(frame), Pointing.DOWN, 50).rightClick().withItem(item("recipe_card", 1));
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(frame))
            .text("A Recipe Card holds a 3 by 3 crafting grid. Right click a Factory Gauge with it to set the gauge's item, recipe and address, and sneak on a gauge to copy its recipe into the card. A Gauge Copier copies a whole gauge, its inputs included, and pastes it on another.");
        scene.idle(230);

        scene.world().modifyBlock(frame, state -> state.setValue(GaugeStatusBlock.STATUS, GaugeStatusBlock.Status.RED), false);
        scene.idle(25);
        scene.world().modifyBlock(frame, state -> state.setValue(GaugeStatusBlock.STATUS, GaugeStatusBlock.Status.AMBER), false);
        scene.idle(25);
        scene.world().modifyBlock(frame, state -> state.setValue(GaugeStatusBlock.STATUS, GaugeStatusBlock.Status.GREEN), false);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(frame))
            .text("A Gauge Status Frame on a gauge checks it every 10 ticks: green when every panel is satisfied, amber when one is waiting on a promise or redstone, red when one is short, and dark with no panels. A comparator reads it as 0, 5, 10 or 15.");
        scene.idle(210);

        scene.world().showSection(util.select().position(lantern), Direction.DOWN);
        scene.idle(15);
        scene.world().modifyBlock(lantern, state -> state.setValue(LinkLanternBlock.LIT, true), false);
        scene.overlay().showControls(util.vector().topOf(lantern), Pointing.DOWN, 50).rightClick().withItem(item("minecraft:name_tag", 1));
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(lantern))
            .text("A Link Lantern on a Stock Link lights for 20 ticks with a chime and a redstone pulse whenever the link answers a request. A named Name Tag used on a Stock Link labels it, up to 32 characters, and a Stock Link Compass tunes to a network and points at its nearest link.");
        scene.idle(220);

        scene.world().showSection(util.select().fromTo(1, 1, 5, 8, 1, 5), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(150)
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 1, 5)))
            .text("Eight Postal Decor blocks dress a post office: a counter, pigeonholes, a sign, a sorting table, a parcel scale, a lamp post, a mail sack and a notice board.");
        scene.idle(160);
        scene.markAsFinished();
    }
}
