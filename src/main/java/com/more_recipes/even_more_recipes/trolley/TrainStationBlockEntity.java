package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A Train Station: takes only Tractor Trolleys and loads or unloads the tractor and every wagon, one stack per car per
 * round. It takes a train whatever its address (send trains to one station with a Route Card). Tanker Trolley wagons are
 * left alone, and stop conditions "until loaded / empty" do not apply.
 */
public class TrainStationBlockEntity extends LoadingStationBlockEntity {

    public TrainStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The cars of a train that carry items: the tractor itself first, then copies of the wagons. */
    private static List<ItemStack> cars(ItemStack train, List<ItemStack> wagons) {
        List<ItemStack> cars = new ArrayList<>();
        cars.add(train);
        for (ItemStack wagon : wagons)
            if (!TankerTrolleyItem.is(wagon))
                cars.add(wagon);
        return cars;
    }

    @Override
    protected boolean returnsWhenIdle() {
        return false;
    }

    @Override
    protected boolean cargoConditions() {
        return false;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!Trains.isTractor(stack) || !held.isEmpty() || isReserved())
            return 0;
        int route = routeCheck(stack);
        if (route < 0)
            return 0;
        IItemHandler inventory = inventory();
        if (inventory == null)
            return 0;
        if (route > 0)
            return 1;
        for (ItemStack car : cars(stack, Trains.wagons(stack))) {
            if (mode() == StationMode.LOAD) {
                for (int slot = 0; slot < inventory.getSlots(); slot++) {
                    ItemStack probe = inventory.extractItem(slot, 1, true);
                    if (!probe.isEmpty() && TrolleyItem.mayCarry(level, car, probe)
                        && TrolleyItem.insert(car, probe, true).isEmpty())
                        return 1;
                }
            } else {
                for (ItemStack cargo : TrolleyItem.cargo(car))
                    if (!cargo.isEmpty() && unloadAllowed(car, cargo)
                        && ItemHandlerHelper.insertItem(inventory, cargo.copyWithCount(1), true).isEmpty())
                        return 1;
            }
        }
        return 0;
    }

    @Override
    protected void work() {
        IItemHandler inventory = inventory();
        if (inventory == null)
            return;
        boolean load = mode() == StationMode.LOAD;
        ItemStack train = held;
        List<ItemStack> wagons = Trains.wagons(train);
        List<ItemStack> cars = cars(train, wagons);
        int stacks = 0;
        // The base station moves stacks into or out of whatever it holds, so hold one car at a time.
        for (ItemStack car : cars) {
            held = car;
            stacks += load ? loadStacks(inventory) : unloadStacks(inventory);
        }
        held = train;
        if (stacks > 0) {
            Trains.setWagons(train, wagons);
            idle = 0;
            moved += stacks;
            notifyChange();
            return;
        }
        if (!load) {
            for (ItemStack car : cars)
                for (ItemStack cargo : TrolleyItem.cargo(car))
                    if (!cargo.isEmpty() && unloadAllowed(car, cargo)) {
                        return; // the inventory is full: wait
                    }
            dispatch();
            return;
        }
        idle++;
        boolean any = false;
        boolean full = true;
        for (ItemStack car : cars) {
            any |= TrolleyItem.count(car) > 0;
            full &= TrolleyItem.isFull(car);
        }
        if (idle >= IDLE_LIMIT && (any || Routes.routed(train)) || any && full)
            dispatch();
    }
}
