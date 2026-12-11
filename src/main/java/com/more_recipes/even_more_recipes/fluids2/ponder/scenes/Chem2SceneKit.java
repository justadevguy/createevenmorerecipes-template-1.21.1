package com.more_recipes.even_more_recipes.fluids2.ponder.scenes;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.HydraulicLineBlock;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.press.HydrostaticPressBlockEntity;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Helpers of the Fluid Expansion II chemistry and hydraulics scenes ({@code ChemistryScenes}). Keep scene text out of
 * here: {@code tools/gen_ponder_lang.py} numbers each scene's {@code .text(...)} calls in source order, so every text
 * call has to sit in the scene method itself.
 * <p>
 * Ponder runs no server logic (the scene world is client-side), so a scene sets what a machine would hold and show by
 * hand: contents through {@code modifyBlockEntity}, client-only keys through {@link #clientData} (the block entity's own
 * sync packet, edited and read back), looks that come from the blockstate through {@code modifyBlock}.
 */
final class Chem2SceneKit {

    private Chem2SceneKit() {}

    // ---- Registry lookups (a typo fails the scene loudly instead of showing an empty stack) --------------------------

    private static ResourceLocation rl(String id) {
        return id.contains(":") ? ResourceLocation.parse(id) : KineticPonder.id(id);
    }

    /** A fluid by id: {@code "nitric_acid"} is this mod's, {@code "minecraft:water"} keeps its namespace. */
    static FluidStack fluid(String id, int amount) {
        if (amount <= 0)
            return FluidStack.EMPTY;
        Fluid fluid = BuiltInRegistries.FLUID.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no fluid " + id));
        return new FluidStack(fluid, amount);
    }

    static ItemStack item(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no item " + id)), count);
    }

    // ---- Block entity data -------------------------------------------------------------------------------------------

    /** Edits a block entity's sync packet and reads it back as the client would. */
    static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         BiConsumer<CompoundTag, HolderLookup.Provider> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag, registries);
            be.readClient(tag, registries);
        });
    }

    static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         Consumer<CompoundTag> edit) {
        clientData(scene, pos, type, (tag, registries) -> edit.accept(tag));
    }

    /** Writes a tank's content under {@code key} in a sync tag. */
    static void putTank(CompoundTag tag, HolderLookup.Provider registries, String key, int capacity, FluidStack fluid) {
        FluidTank holder = new FluidTank(capacity);
        holder.setFluid(fluid.copy());
        tag.put(key, holder.writeToNBT(registries, new CompoundTag()));
    }

    /** Writes an item handler of {@code slots} slots under {@code key} in a sync tag. */
    static void putItems(CompoundTag tag, HolderLookup.Provider registries, String key, int slots, ItemStack... stacks) {
        ItemStackHandler holder = new ItemStackHandler(slots);
        for (int i = 0; i < stacks.length; i++)
            holder.setStackInSlot(i, stacks[i].copy());
        tag.put(key, holder.serializeNBT(registries));
    }

    /** Fills a Create Fluid Tank (the fluid shows in the window). */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    // ---- Kettles (Nitrator, Soul Still, Pharmacy Reactor) ------------------------------------------------------------

    /** What a Kettle's goggles and animation read: working or not, and "Too warm" when the Nitrator has no cold. */
    static void kettleRun(CompoundTag tag, boolean running, boolean tooWarm) {
        tag.putBoolean("Active", running || tooWarm);
        tag.putBoolean("Running", running);
        tag.putBoolean("Stalled", false);
        tag.putBoolean("NeedsHeat", false);
        tag.putBoolean("TooWarm", tooWarm);
        tag.putFloat("Progress", 0);
    }

    /** Sets a Kettle's input tank {@code index} (4,000 mB tanks). */
    static void kettleInput(CompoundTag tag, HolderLookup.Provider registries, int index, FluidStack fluid) {
        putTank(tag, registries, "Input" + index, 4000, fluid);
    }

    // ---- Cold ---------------------------------------------------------------------------------------------------------

    /** Sets a Cold Plate's level (the look) and what its input tank holds. */
    static void plate(CreateSceneBuilder scene, BlockPos pos, ColdLevel level, FluidStack fluid) {
        scene.world().modifyBlock(pos, state -> state.setValue(ColdPlateBlock.COLD, level), false);
        scene.world().modifyBlockEntity(pos, ColdPlateBlockEntity.class, be -> be.input.setFluid(fluid.copy()));
    }

    /** A column base's saved state: level count and running (clears its input tank, so fill that afterwards). */
    static void towerState(CreateSceneBuilder scene, Selection base, int levels, boolean running) {
        scene.world().modifyBlockEntityNBT(base, DistillationColumnBlockEntity.class, nbt -> {
            nbt.putInt("Levels", levels);
            nbt.putFloat("LevelBonus", 0);
            nbt.putBoolean("Running", running);
        });
    }

    // ---- Depot --------------------------------------------------------------------------------------------------------

    static void depotItem(CreateSceneBuilder scene, Selection depot, ItemStack stack) {
        scene.world().modifyBlockEntityNBT(depot, DepotBlockEntity.class,
            nbt -> nbt.put("HeldItem", new TransportedItemStack(stack).serializeNBT(scene.world().getHolderLookupProvider())));
    }

    static void clearDepot(CreateSceneBuilder scene, Selection depot) {
        scene.world().modifyBlockEntityNBT(depot, DepotBlockEntity.class, nbt -> nbt.remove("HeldItem"));
    }

    // ---- Hydraulics ---------------------------------------------------------------------------------------------------

    /** Sets one side of a Hydraulic Line (the lines get no neighbour update in Ponder). */
    static void lineSide(CreateSceneBuilder scene, BlockPos pos, Direction side, HydraulicLineBlock.Connection connection) {
        scene.world().modifyBlock(pos, state -> state.setValue(HydraulicLineBlock.prop(side), connection), false);
    }

    /** A Hydrostatic Press's synced speed (what its head animates at) and whether it is linked to a line. */
    static void pressSpeed(CreateSceneBuilder scene, BlockPos pos, int speed, boolean linked) {
        clientData(scene, pos, HydrostaticPressBlockEntity.class, tag -> {
            tag.putInt("VirtualSpeed", speed);
            tag.putBoolean("Linked", linked);
        });
    }

    /** One stroke of a press head over what is below it. */
    static void pressStroke(CreateSceneBuilder scene, BlockPos pos) {
        scene.world().modifyBlockEntity(pos, HydrostaticPressBlockEntity.class,
            be -> be.getPressingBehaviour().start(PressingBehaviour.Mode.WORLD));
    }
}
