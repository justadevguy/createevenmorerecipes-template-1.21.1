package com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes;

import java.util.List;
import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.bitsbobs.SprocketDriveBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * Helpers shared by the Bits & Bobs scenes (copies of {@code HardwareSceneKit}'s: that one is package-private). Keep scene
 * text out of here: {@code tools/gen_ponder_lang.py} numbers each scene's {@code .text(...)} calls in source order, so
 * every text call has to sit in the scene method itself.
 */
public final class BitsSceneKit {

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private BitsSceneKit() {}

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
    public static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    /** Puts a stack in an input slot (replacing what was there). */
    public static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Puts a stack in an output slot (replacing what was there). */
    public static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Makes a Sprocket Chain Drive hold links to the given positions, as its sync packet would (chains show). */
    static void links(CreateSceneBuilder scene, BlockPos sprocket, List<BlockPos> targets) {
        clientData(scene, sprocket, SprocketDriveBlockEntity.class,
            tag -> tag.putLongArray("Links", targets.stream().mapToLong(BlockPos::asLong).toArray()));
    }
}
