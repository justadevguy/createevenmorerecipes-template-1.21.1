package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/**
 * Trolley trains. A train is one {@link Trolleys#TRACTOR_TROLLEY} whose wagons (other trolleys) are stored in its
 * {@link Trolleys#TRAIN} component, so the tube engine moves it as one flight: nothing in it can be left behind or split
 * by a broken rail. Only the Coupler adds wagons, only the Coupler and the Decoupling Yard take them off.
 */
public final class Trains {

    private Trains() {}

    public static boolean isTractor(ItemStack stack) {
        return stack.is(Trolleys.TRACTOR_TROLLEY.get());
    }

    /** Wagons behind the trolley (0 for anything that is not a coupled Tractor Trolley). */
    public static int count(ItemStack stack) {
        ItemContainerContents wagons = stack.get(Trolleys.TRAIN.get());
        return wagons == null ? 0 : (int) wagons.nonEmptyStream().count();
    }

    /** Copies of the wagons, front first. */
    public static List<ItemStack> wagons(ItemStack tractor) {
        ItemContainerContents wagons = tractor.get(Trolleys.TRAIN.get());
        List<ItemStack> list = new ArrayList<>();
        if (wagons != null)
            wagons.nonEmptyStream().forEach(wagon -> list.add(wagon.copy()));
        return list;
    }

    public static void setWagons(ItemStack tractor, List<ItemStack> wagons) {
        if (wagons.isEmpty())
            tractor.remove(Trolleys.TRAIN.get());
        else
            tractor.set(Trolleys.TRAIN.get(), ItemContainerContents.fromItems(wagons));
    }

    /** Whether {@code trolley} may be coupled behind {@code tractor}. */
    public static boolean canCouple(ItemStack tractor, ItemStack trolley) {
        return isTractor(tractor) && trolley.getItem() instanceof TrolleyItem && !isTractor(trolley)
            && count(tractor) < Trolleys.MAX_WAGONS;
    }

    public static void couple(ItemStack tractor, ItemStack trolley) {
        List<ItemStack> wagons = wagons(tractor);
        wagons.add(trolley.copyWithCount(1));
        setWagons(tractor, wagons);
    }

    /** Takes the rear wagon off and returns it (empty when there is none). */
    public static ItemStack uncouple(ItemStack tractor) {
        List<ItemStack> wagons = wagons(tractor);
        if (wagons.isEmpty())
            return ItemStack.EMPTY;
        ItemStack last = wagons.remove(wagons.size() - 1);
        setWagons(tractor, wagons);
        return last;
    }

    /** Items carried by the tractor and all its wagons (a Tanker Trolley wagon is not counted). */
    public static int cargoItems(ItemStack train) {
        int items = TrolleyItem.count(train);
        for (ItemStack wagon : wagons(train))
            if (!TankerTrolleyItem.is(wagon))
                items += TrolleyItem.count(wagon);
        return items;
    }

    /** Comparator strength for a number of wagons: 1 for a lone tractor up to 15 for a full train. */
    public static int signal(int wagons) {
        return Math.max(1, wagons * 15 / Trolleys.MAX_WAGONS);
    }

    /** Counts {@code blocks} of travel on every wagon (the tractor is counted by the caller). */
    static void travel(ItemStack train, int blocks, Level level) {
        if (count(train) == 0)
            return;
        List<ItemStack> wagons = wagons(train);
        for (ItemStack wagon : wagons)
            TrolleyCondition.travel(wagon, blocks, TrolleyCondition.wearOn(level));
        setWagons(train, wagons);
    }
}
