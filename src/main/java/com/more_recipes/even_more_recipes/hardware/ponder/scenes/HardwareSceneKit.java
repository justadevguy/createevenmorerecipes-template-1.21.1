package com.more_recipes.even_more_recipes.hardware.ponder.scenes;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammerBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Helpers shared by the Hardware scenes (the same ideas as the Workshop's package-private {@code WorkshopSceneKit}).
 * Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers each scene's {@code .text(...)} calls in
 * source order, so every text call has to sit in the scene method itself.
 * <p>
 * Ponder runs no server logic, so a scene sets machine contents and the machine's {@code State} by hand. The state is
 * only read from the block entity's sync packet, hence {@link #machineState}.
 */
final class HardwareSceneKit {

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private HardwareSceneKit() {}

    /** Edits a block entity's sync packet and reads it back as the client would. */
    private static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                                 Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag);
            be.readClient(tag, registries);
        });
    }

    /** What the machine shows in goggles and drives its particles from. */
    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    /** Puts a stack in an input slot (replacing what was there). */
    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Puts a stack in an output slot (replacing what was there). */
    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Starts one Trip Hammer stroke by hand; the block entity's own client tick runs it (about 30 ticks at 64 RPM). */
    static void stroke(CreateSceneBuilder scene, BlockPos hammer) {
        scene.world().modifyBlockEntity(hammer, TripHammerBlockEntity.class, be -> {
            be.running = true;
            be.runningTicks = 0;
            be.prevRunningTicks = 0;
        });
    }

    /** Replaces what lies on a Trip Anvil (or Depot); an empty stack just clears it. */
    static void put(CreateSceneBuilder scene, BlockPos anvil, ItemStack stack) {
        scene.world().removeItemsFromBelt(anvil);
        if (!stack.isEmpty())
            scene.world().createItemOnBeltLike(anvil, Direction.UP, stack);
    }

    /** Sets a Trip Hammer's supply slot. */
    static void supply(CreateSceneBuilder scene, BlockPos hammer, ItemStack stack) {
        scene.world().modifyBlockEntity(hammer, TripHammerBlockEntity.class,
            be -> be.supplyInventory().setStackInSlot(0, stack.copy()));
    }

    /** A tool with {@code damage} points of wear. */
    static ItemStack damaged(Item item, int damage) {
        ItemStack stack = new ItemStack(item);
        stack.setDamageValue(damage);
        return stack;
    }
}
