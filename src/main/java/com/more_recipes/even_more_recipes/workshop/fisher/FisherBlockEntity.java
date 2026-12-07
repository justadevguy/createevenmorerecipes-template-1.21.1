package com.more_recipes.even_more_recipes.workshop.fisher;

import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherLoot.Bait;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherLoot.Category;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherLoot.Odds;
import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Mechanical Fisher (and, with {@code compressed}, the Compressed one). It sits above a pool and fishes into it:
 * <ul>
 * <li><b>Area</b>: a 3x3 (Compressed 5x5) of water SOURCE blocks centred on the block directly below it. Over the same
 * area of lava SOURCE blocks it fishes lava instead, if its tank holds {@link #LAVA_COST} mB of Molten Blaze per
 * catch; any other area (or lava without Molten Blaze) and it does nothing.</li>
 * <li><b>Timing</b>: progress per tick is |RPM| / {@value #CATCH_RPM_TICKS} x the bait's speed, capped at 1 / {@value #MIN_INTERVAL}
 * (so one catch every 9600 / |RPM| ticks, at least 80), doubled when compressed.</li>
 * <li><b>Loot</b> ({@link FisherLoot}): water: vanilla's fish / junk / treasure sub-tables, weights from the bait;
 * lava: {@code createevenmorerecipes:gameplay/nether_fishing}. Compressed rolls {@value #COMPRESSED_ROLLS} times per
 * catch for the same bait, blaze and time. Bait only matters over water.</li>
 * <li><b>Stall rule</b>: a catch needs at least as many EMPTY output slots as it has rolls (every roll makes one
 * stack); otherwise the Fisher waits at full progress without using bait or Molten Blaze.</li>
 * </ul>
 */
public class FisherBlockEntity extends KineticBlockEntity implements CompressedMachine, LubricatedMachine {

    /** Stress impact in SU per RPM (x8 when compressed). */
    public static final double STRESS_IMPACT = 4;
    /** Progress per tick is |RPM| over this: a catch every 9600 / |RPM| ticks. */
    public static final float CATCH_RPM_TICKS = 9600;
    /** The shortest catch interval in ticks (halved when compressed). */
    public static final int MIN_INTERVAL = 80;
    public static final int COMPRESSED_ROLLS = 3;
    /** Molten Blaze used per lava catch, in mB. */
    public static final int LAVA_COST = 25;
    public static final int TANK_CAPACITY = 1000;
    public static final int OUTPUT_SLOTS = 9;
    public static final int COMPRESSED_OUTPUT_SLOTS = 18;

    /** What the Fisher is fishing in, as seen from the area below it. */
    public enum Medium { WATER, LAVA, NONE }

    /** The scan of the area below: how many source blocks of each fluid, out of {@code total}. */
    public record Area(int side, int water, int lava) {
        public int total() {
            return side * side;
        }

        public Medium medium() {
            if (water == total())
                return Medium.WATER;
            return lava == total() ? Medium.LAVA : Medium.NONE;
        }

        /** Blocks that are not source blocks of the fluid the area mostly is (for the goggles). */
        public int missing() {
            return total() - Math.max(water, lava);
        }
    }

    /** What the goggles show. */
    public enum Status { NO_POWER, BAD_AREA, NEEDS_BLAZE, FULL, FISHING }

    // Assigned after super(): Create's constructor runs addBehaviours before any field here exists.
    private final boolean compressed;
    public final ItemStackHandler baitInv;
    public final ItemStackHandler outputInv;
    public final FluidTank tank;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;

    private float progress;
    private boolean stalled;
    private boolean dirty;
    private Area area;
    private long lastSync;
    /** Rolls caught since placed, and the first stack of the latest roll (for Display Links). */
    private long catches;
    private ItemStack lastCatch = ItemStack.EMPTY;

    public FisherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        baitInv = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(compressed ? COMPRESSED_OUTPUT_SLOTS : OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        tank = new FluidTank(TANK_CAPACITY, FisherBlockEntity::isMoltenBlaze) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        itemHandler = new FisherItems();
        fluidHandler = new FillOnly();
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    public static boolean isMoltenBlaze(FluidStack stack) {
        return !stack.isEmpty() && stack.getFluid().isSame(Blazesteel.MOLTEN_BLAZE.source().get());
    }

    /** Distance from the Fisher to the middle of its area is the block below; this is the area's half width. */
    public int radius() {
        return compressed ? 2 : 1;
    }

    public Direction shaftSide() {
        return getBlockState().getValue(DirectionalKineticBlock.FACING).getOpposite();
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    /** The fluid capability: fill-only Molten Blaze, from every side except the shaft. */
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return side != null && side == shaftSide() ? null : fluidHandler;
    }

    // ---- Area, speed ---------------------------------------------------------------------------------------------

    /** Scans the source blocks of water and lava in the square of the given radius below the block at {@code pos}. */
    public static Area scan(Level level, BlockPos pos, int radius) {
        int water = 0, lava = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++)
            for (int dz = -radius; dz <= radius; dz++) {
                cursor.set(pos.getX() + dx, pos.getY() - 1, pos.getZ() + dz);
                var fluid = level.getFluidState(cursor);
                if (fluid.isSource()) {
                    if (fluid.is(Fluids.WATER))
                        water++;
                    else if (fluid.is(Fluids.LAVA))
                        lava++;
                }
            }
        return new Area(radius * 2 + 1, water, lava);
    }

    /** The area as of now (the server caches it for a few ticks; the client, e.g. the goggles, always looks). */
    public Area currentArea() {
        if (level == null)
            return new Area(radius() * 2 + 1, 0, 0);
        if (level.isClientSide || area == null)
            return scan(level, worldPosition, radius());
        return area;
    }

    /** The bait in the slot, if it is a bait. */
    public @Nullable Bait bait() {
        return FisherLoot.baitFor(baitInv.getStackInSlot(0));
    }

    /** Progress per tick for the given medium, in catches. */
    public float progressPerTick(Medium medium) {
        float rate = Math.abs(getSpeed()) / CATCH_RPM_TICKS;
        if (medium == Medium.WATER) {
            Bait bait = bait();
            if (bait != null)
                rate *= bait.speed;
        }
        rate = Math.min(rate * Lubrications.speedFactor(this), 1f / MIN_INTERVAL);
        return compressed ? rate * CompressedMachine.SPEED_MULTIPLIER : rate;
    }

    public Status status(Area area) {
        if (getSpeed() == 0)
            return Status.NO_POWER;
        Medium medium = area.medium();
        if (medium == Medium.NONE)
            return Status.BAD_AREA;
        if (medium == Medium.LAVA && tank.getFluidAmount() < LAVA_COST)
            return Status.NEEDS_BLAZE;
        return stalled ? Status.FULL : Status.FISHING;
    }

    public int progressPercent() {
        return Math.min(100, (int) (progress * 100));
    }

    /** Rolls caught since this Fisher was placed. */
    public long catches() {
        return catches;
    }

    /** The first stack of the latest roll (empty before the first catch). */
    public ItemStack lastCatch() {
        return lastCatch;
    }

    // ---- Server tick ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        long time = server.getGameTime();
        if (dirty && time - lastSync >= 10) {
            dirty = false;
            lastSync = time;
            sendData();
        }
        if (area == null || time % 10 == 0)
            area = scan(server, worldPosition, radius());
        if (getSpeed() == 0)
            return;
        Medium medium = area.medium();
        if (medium == Medium.NONE || (medium == Medium.LAVA && tank.getFluidAmount() < LAVA_COST))
            return;

        if (progress < 1) {
            progress = Math.min(1, progress + progressPerTick(medium));
            if (time % 20 == 0)
                dirty = true;
        }
        if (progress >= 1)
            catchSomething(server, medium);
    }

    /** Makes one catch (several rolls when compressed), unless the output has no room. */
    private void catchSomething(ServerLevel server, Medium medium) {
        int rolls = compressed ? COMPRESSED_ROLLS : 1;
        int free = 0;
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            if (outputInv.getStackInSlot(slot).isEmpty())
                free++;
        if (free < rolls) {
            if (!stalled) {
                stalled = true;
                dirty = true;
            }
            return;
        }
        if (stalled) {
            stalled = false;
            dirty = true;
        }

        Vec3 centre = Vec3.atCenterOf(worldPosition.below());
        Vec3 surface = new Vec3(centre.x, worldPosition.getY() - 1 + 8 / 9f, centre.z);
        boolean treasure = false;
        if (medium == Medium.LAVA) {
            tank.drain(LAVA_COST, IFluidHandler.FluidAction.EXECUTE);
            for (int i = 0; i < rolls; i++)
                store(server, FisherLoot.rollNether(server, centre));
        } else {
            Bait bait = bait();
            Odds odds = FisherLoot.oddsFor(bait);
            for (int i = 0; i < rolls; i++) {
                Category category = odds.roll(server.random);
                treasure |= category == Category.TREASURE;
                store(server, FisherLoot.roll(server, centre, category));
            }
            if (bait != null)
                baitInv.extractItem(0, 1, false);
        }
        progress = 0;
        dirty = true;

        boolean lava = medium == Medium.LAVA;
        ParticleOptions splash = lava ? ParticleTypes.FLAME : ParticleTypes.SPLASH;
        server.sendParticles(splash, surface.x, surface.y + .1, surface.z, lava ? 8 : 14, .25, .1, .25, lava ? .02 : .1);
        server.sendParticles(lava ? ParticleTypes.LAVA : ParticleTypes.FISHING, surface.x, surface.y + .05, surface.z,
            lava ? 3 : 6, .3, 0, .3, 0);
        SoundEvent sound = lava ? SoundEvents.LAVA_POP : SoundEvents.FISHING_BOBBER_SPLASH;
        server.playSound(null, worldPosition, sound, SoundSource.BLOCKS, .5f, 1f);

        Vec3 here = worldPosition.getCenter();
        FanAdvancements.awardNear(server, here, lava ? "workshop/lava_fishing" : "workshop/fisher");
        if (treasure)
            FanAdvancements.awardNear(server, here, "workshop/fisher_treasure");
    }

    /** Puts the stacks of a roll into the output; anything that does not fit (a data pack's table) pops out above. */
    private void store(ServerLevel server, List<ItemStack> stacks) {
        catches++;
        if (!stacks.isEmpty())
            lastCatch = stacks.get(0).copy();
        for (ItemStack stack : stacks) {
            ItemStack rest = stack;
            for (int slot = 0; slot < outputInv.getSlots() && !rest.isEmpty(); slot++)
                rest = outputInv.insertItem(slot, rest, false);
            if (!rest.isEmpty())
                Block.popResource(server, worldPosition.above(), rest);
        }
    }

    // ---- Saving ----------------------------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, baitInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putBoolean("Stalled", stalled);
        compound.putLong("Catches", catches);
        if (!lastCatch.isEmpty())
            compound.put("LastCatch", lastCatch.save(registries));
        compound.put("Bait", baitInv.serializeNBT(registries));
        compound.put("Outputs", outputInv.serializeNBT(registries));
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        stalled = compound.getBoolean("Stalled");
        catches = compound.getLong("Catches");
        lastCatch = compound.contains("LastCatch") ? ItemStack.parseOptional(registries, compound.getCompound("LastCatch"))
            : ItemStack.EMPTY;
        baitInv.deserializeNBT(registries, compound.getCompound("Bait"));
        readInventory(outputInv, compound.getCompound("Outputs"), registries);
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        super.read(compound, registries, clientPacket);
    }

    /** Loads an inventory saved with any slot count. */
    private static void readInventory(ItemStackHandler inventory, CompoundTag tag, HolderLookup.Provider registries) {
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, tag);
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            inventory.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
    }

    // ---- Goggles ---------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Area area = currentArea();
        Status status = status(area);
        int side = area.side();
        switch (status) {
            case NO_POWER -> line(tooltip, Component.translatable("createevenmorerecipes.fisher.status.no_power")
                .withStyle(ChatFormatting.GOLD));
            case BAD_AREA -> {
                line(tooltip, Component.translatable("createevenmorerecipes.fisher.status.bad_area", side, side)
                    .withStyle(ChatFormatting.RED));
                line(tooltip, Component.translatable("createevenmorerecipes.fisher.status.bad_area_count", area.missing(),
                    area.total()).withStyle(ChatFormatting.GRAY));
            }
            case NEEDS_BLAZE -> line(tooltip, Component.translatable("createevenmorerecipes.fisher.status.needs_blaze",
                LAVA_COST).withStyle(ChatFormatting.RED));
            case FULL -> line(tooltip, Component.translatable("createevenmorerecipes.fisher.status.full",
                compressed ? COMPRESSED_ROLLS : 1).withStyle(ChatFormatting.RED));
            case FISHING -> line(tooltip, Component.translatable("createevenmorerecipes.fisher.status.fishing",
                progressPercent()).withStyle(ChatFormatting.GREEN));
        }
        Medium medium = area.medium();
        if (medium != Medium.NONE) {
            float rate = progressPerTick(medium);
            if (getSpeed() != 0 && rate > 0)
                line(tooltip, Component.translatable("createevenmorerecipes.fisher.interval",
                    String.format(Locale.ROOT, "%.1f", 1 / rate / 20f)).withStyle(ChatFormatting.GRAY));
            if (medium == Medium.LAVA) {
                line(tooltip, Component.translatable("createevenmorerecipes.fisher.lava", LAVA_COST)
                    .withStyle(ChatFormatting.GOLD));
            } else {
                Bait bait = bait();
                Odds odds = FisherLoot.oddsFor(bait);
                Component name = bait == null
                    ? Component.translatable("createevenmorerecipes.fisher.no_bait")
                    : baitInv.getStackInSlot(0).getHoverName();
                line(tooltip, Component.translatable("createevenmorerecipes.fisher.bait", name).withStyle(ChatFormatting.GRAY));
                line(tooltip, Component.translatable("createevenmorerecipes.fisher.odds", odds.percent(Category.FISH),
                    odds.percent(Category.JUNK), odds.percent(Category.TREASURE)).withStyle(ChatFormatting.DARK_AQUA));
            }
        }
        if (compressed)
            line(tooltip, Component.translatable("createevenmorerecipes.fisher.rolls", COMPRESSED_ROLLS)
                .withStyle(ChatFormatting.DARK_GRAY));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static void line(List<Component> tooltip, Component text) {
        tooltip.add(Component.literal("    ").append(text));
    }

    // ---- Capabilities ----------------------------------------------------------------------------------------------

    /** Slot 0 takes bait (and gives back anything that stopped being bait), the rest is the extract-only catch. */
    private final class FisherItems implements IItemHandler {

        @Override
        public int getSlots() {
            return 1 + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? baitInv.getStackInSlot(0) : outputInv.getStackInSlot(slot - 1);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != 0 || FisherLoot.baitFor(stack) == null)
                return stack;
            return baitInv.insertItem(0, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 0)
                return outputInv.extractItem(slot - 1, amount, simulate);
            ItemStack inSlot = baitInv.getStackInSlot(0);
            if (inSlot.isEmpty() || FisherLoot.baitFor(inSlot) != null)
                return ItemStack.EMPTY;
            return baitInv.extractItem(0, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == 0 ? baitInv.getSlotLimit(0) : outputInv.getSlotLimit(slot - 1);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && FisherLoot.baitFor(stack) != null;
        }
    }

    /** A tank that pipes can fill with Molten Blaze and nothing can drain. */
    private final class FillOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return TANK_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
