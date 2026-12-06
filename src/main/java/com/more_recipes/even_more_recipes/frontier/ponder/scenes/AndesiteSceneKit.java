package com.more_recipes.even_more_recipes.frontier.ponder.scenes;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGinBlockEntity;
import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilnBlock;
import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilnBlockEntity;
import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilns;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Helpers shared by the Andesite Ponder scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers
 * each scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method itself.
 * <p>
 * Ponder runs no server logic (the scene world is client-side), so a scene sets what a machine would hold and show by
 * hand: contents through {@code modifyBlockEntity}, client-only keys (state, kiln burn and speed) through
 * {@link #clientData} (the block entity's own sync packet, edited and read back), looks through blockstates.
 */
final class AndesiteSceneKit {

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private AndesiteSceneKit() {}

    /** One of this mod's items by registry path (for items another update owns, such as the Hardware parts). */
    static ItemStack item(String path, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(KineticPonder.id(path)), count);
    }

    /** Edits a block entity's sync packet and reads it back as the client would. */
    static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag);
            be.readClient(tag, registries);
        });
    }

    // ---- Workshop machine base (Jaw Crusher, Debarker, Tanning Vat) ------------------------------------------------

    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Sets the machine's input tank to exactly this fluid (EMPTY empties it). */
    static void setInputFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            if (be.inputTank != null)
                be.inputTank.setFluid(fluid.copy());
        });
    }

    /** Sets a Create Fluid Tank to exactly this fluid. */
    static void setTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    // ---- Funnels and depots --------------------------------------------------------------------------------------

    /** An item drops towards the inserting funnel at {@code feedPos} (west of the machine) and is taken in. */
    static void funnelIn(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos feedPos, ItemStack stack) {
        scene.world().createItemEntity(util.vector().centerOf(feedPos).add(-1.2, 0.3, 0), util.vector().of(0.1, 0.05, 0),
            stack);
        scene.idle(12);
        scene.world().modifyEntities(ItemEntity.class, ItemEntity::discard);
        scene.world().flapFunnel(feedPos, false);
        scene.idle(10);
    }

    /** The extracting funnel at {@code outPos} drops a product on the depot. */
    static void funnelOut(CreateSceneBuilder scene, BlockPos outPos, BlockPos depotPos, ItemStack stack) {
        scene.world().flapFunnel(outPos, true);
        scene.world().createItemOnBeltLike(depotPos, Direction.WEST, stack);
    }

    // ---- Pottery Kiln --------------------------------------------------------------------------------------------

    /** The blockstate of a kiln of either tier, door north, lit or not. */
    static BlockState kilnState(boolean compressed, boolean lit) {
        var block = compressed
            ? PotteryKilns.COMPRESSED_KILN.block().get()
            : PotteryKilns.KILN.block().get();
        return block.defaultBlockState().setValue(PotteryKilnBlock.FACING, Direction.NORTH).setValue(PotteryKilnBlock.LIT, lit);
    }

    /** Lights the kiln door or not. */
    static void kilnLit(CreateSceneBuilder scene, BlockPos pos, boolean lit) {
        scene.world().modifyBlock(pos, state -> state.setValue(PotteryKilnBlock.LIT, lit), false);
    }

    /**
     * What the kiln shows in goggles: state, the cycle's length in ticks, the speed in tenths (10 is 1x) and the burn
     * ticks left on the lit fuel.
     */
    static void kilnData(CreateSceneBuilder scene, BlockPos pos, PotteryKilnBlockEntity.State state, int time,
                         int speedTenths, int burn) {
        clientData(scene, pos, PotteryKilnBlockEntity.class, tag -> {
            tag.putInt("State", state.ordinal());
            tag.putInt("Time", time);
            tag.putInt("SpeedTenths", speedTenths);
            tag.putInt("BurnTime", burn);
        });
    }

    static void kilnInput(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, PotteryKilnBlockEntity.class, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    static void kilnFuel(CreateSceneBuilder scene, BlockPos pos, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, PotteryKilnBlockEntity.class, be -> be.fuelInv.setStackInSlot(0, stack.copy()));
    }

    static void kilnOutput(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, PotteryKilnBlockEntity.class, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    static void kilnFuelTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, PotteryKilnBlockEntity.class, be -> be.fuelTank.setFluid(fluid.copy()));
    }

    static void kilnOutputTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, PotteryKilnBlockEntity.class, be -> be.outputTank.setFluid(fluid.copy()));
    }

    /** Fills a Create Fluid Tank (the fluid shows in the window). */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE));
    }

    // ---- Horse Gin -----------------------------------------------------------------------------------------------

    /** The fixed UUID the scene's gin holds its animal by (the gin only needs one to be "harnessed"). */
    private static final UUID GIN_MOB = new UUID(0x686F727365L, 0x67696EL);

    /** A Horse whose saddle flag a scene can set (the real flag is only written server-side, and Ponder is client-side). */
    private static final class PonderHorse extends Horse {
        PonderHorse(Level level) {
            super(EntityType.HORSE, level);
        }

        void saddle(boolean on) {
            setFlag(4, on);
        }
    }

    /** A horse standing at {@code pos} facing {@code yaw} degrees, saddled or not; {@code id} receives its entity id. */
    static ElementLink<EntityElement> horse(CreateSceneBuilder scene, Vec3 pos, float yaw, boolean saddle, AtomicInteger id) {
        return scene.world().createEntity(world -> {
            PonderHorse horse = new PonderHorse(world);
            horse.setPos(pos.x, pos.y, pos.z);
            horse.xo = pos.x;
            horse.yo = pos.y;
            horse.zo = pos.z;
            horse.setYRot(yaw);
            horse.yRotO = yaw;
            horse.yHeadRot = yaw;
            horse.yHeadRotO = yaw;
            horse.yBodyRot = yaw;
            horse.yBodyRotO = yaw;
            horse.saddle(saddle);
            id.set(horse.getId());
            return horse;
        });
    }

    /** Puts a saddle on the horse (or takes it off) and sets the item in its armour slot (EMPTY for none). */
    static void horseGear(CreateSceneBuilder scene, ElementLink<EntityElement> horse, boolean saddle, ItemStack armor) {
        scene.world().modifyEntity(horse, entity -> {
            if (entity instanceof PonderHorse ponderHorse) {
                ponderHorse.saddle(saddle);
                ponderHorse.setItemSlot(EquipmentSlot.BODY, armor.copy());
            }
        });
    }

    /**
     * Walks the horse around the circle of {@code radius} blocks about {@code center}, one tick at a time, from angle
     * {@code startDeg} (degrees, 0 = east, turning towards decreasing angle like the gin's shaft) by {@code degPerTick}
     * per tick, for {@code ticks} ticks. Returns the angle it ends on.
     */
    static double walkCircle(CreateSceneBuilder scene, ElementLink<EntityElement> horse, Vec3 center, double radius,
                             double startDeg, double degPerTick, int ticks) {
        double deg = startDeg;
        for (int i = 0; i < ticks; i++) {
            deg -= degPerTick;
            double rad = Math.toRadians(deg);
            double x = center.x + radius * Math.cos(rad);
            double z = center.z + radius * Math.sin(rad);
            // Facing along the motion: (sin, -cos) of the position angle, and Minecraft's yaw is atan2(-dx, dz).
            float yaw = (float) Math.toDegrees(Math.atan2(-Math.sin(rad), -Math.cos(rad)));
            scene.world().modifyEntity(horse, entity -> {
                entity.setPos(x, center.y, z);
                entity.setDeltaMovement(Vec3.ZERO);
                entity.setYRot(yaw);
                entity.setYHeadRot(yaw);
                if (entity instanceof LivingEntity living)
                    living.yBodyRot = yaw;
            });
            scene.idle(1);
        }
        return deg;
    }

    /**
     * What the gin shows and renders: with {@code id} the animal is harnessed (entity id, horse, size class 3), with
     * {@code null} nobody is; {@code harness} is the saddle slot's item (EMPTY for none).
     */
    static void ginData(CreateSceneBuilder scene, BlockPos pos, AtomicInteger id, boolean walking, ItemStack harness) {
        scene.world().modifyBlockEntity(pos, HorseGinBlockEntity.class, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            tag.remove("Mob");
            tag.remove("MobId");
            tag.remove("Size");
            tag.remove("MobType");
            tag.remove("Harness");
            if (id != null) {
                tag.putUUID("Mob", GIN_MOB);
                tag.putInt("MobId", id.get());
                tag.putInt("Size", 3);
                tag.putString("MobType", "minecraft:horse");
            }
            if (!harness.isEmpty())
                tag.put("Harness", harness.save(registries));
            tag.putBoolean("Walking", walking);
            be.readClient(tag, registries);
        });
    }
}
