package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Trip Hammer: works the item lying on a Trip Anvil two blocks below (a standalone {@link TripAnvilBlock} or a
 * belt segment with an anvil built in), like a Mechanical Press over a Depot or belt. Over a plain belt, Depot or
 * vanilla anvil it does nothing.
 * <p>
 * <b>Cycle</b>: a strike is one press-like stroke of {@value #CYCLE} ticks at {@code lerp(|RPM| / 512, 1, 60)} ticks
 * per tick (the press's rate), x{@value #OIL_SPEED} while the Plant Oil tank holds oil ({@value #OIL_PER_STRIKE} mB
 * per strike) and x{@link CompressedMachine#SPEED_MULTIPLIER} when compressed. The head lands at mid-stroke, when the
 * belt or depot asks this block's {@link BeltProcessingBehaviour} about the held item; items with work stay locked
 * under the hammer until the work is done.
 * <p>
 * <b>What a strike does</b> is the {@link HammerHead}'s business ({@link #head()}, {@link HammerHeads#HAMMER} by
 * default): it finds an {@link AnvilWork} for the anvil stack, which needs {@link AnvilWork#strikes()} strikes, then
 * replaces {@code runs x inputCount()} items with its results. {@link #runsPerStrike} is 1, or the whole stack for a
 * batchable work when {@link #isCompressed()} (the hook for a Compressed Trip Hammer).
 * <p>
 * <b>Supply slot</b> (repair material, a second copy to merge, Slag): insert-only from every side but the bottom
 * (funnels, chutes, Mechanical Arms) and by hand (click a side face). <b>Filter</b> on top: which forging recipe to
 * use (by its first result); empty means the first matching recipe by id.
 */
public class TripHammerBlockEntity extends KineticBlockEntity implements CompressedMachine {

    /** Ticks of one stroke at 1 tick per tick (the Mechanical Press's). */
    public static final int CYCLE = 240;
    /** How far the head drops at mid-stroke, in blocks (the press's belt/depot offset). */
    public static final float HEAD_DROP = 19 / 16f;
    public static final int OIL_CAPACITY = 1000;
    public static final int OIL_PER_STRIKE = 1;
    public static final float OIL_SPEED = 1.5f;
    public static final int SUPPLY_LIMIT = 64;

    // Assigned after super(): Create's constructor runs addBehaviours first.
    protected final boolean compressed;
    private final ItemStackHandler supply;
    private final FluidTank oil;
    private final IItemHandler supplyHandler;
    private final IFluidHandler oilHandler;

    private FilteringBehaviour filtering;

    private HammerHead head = HammerHeads.HAMMER;
    /** Experience points a head has taken but not yet turned into whole nuggets (the Grinding Wheel's). */
    private int storedXp;
    public boolean running;
    public int runningTicks;
    public int prevRunningTicks;
    private int strikesDone;
    private int workStrikes;
    private @Nullable AnvilWork.Kind workKind;
    /** The item being worked (not saved: after a reload the first item asking takes its place). */
    private @Nullable TransportedItemStack workTarget;

    // Forging lookup caches (server).
    private @Nullable RecipeHolder<HammeringRecipe> cachedRecipe;
    private ItemStack noRecipeFor = ItemStack.EMPTY;
    private long noRecipeUntil;

    public TripHammerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        supply = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                notifyUpdate();
            }

            @Override
            public int getSlotLimit(int slot) {
                return SUPPLY_LIMIT;
            }
        };
        oil = new FluidTank(OIL_CAPACITY, TripHammerBlockEntity::isOil) {
            @Override
            protected void onContentsChanged() {
                notifyUpdate();
            }
        };
        supplyHandler = new SupplyHandler();
        oilHandler = new OilHandler();
    }

    public static boolean isOil(FluidStack stack) {
        return stack.getFluid().isSame(WorkshopFluids.PLANT_OIL.source().get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<? extends TripHammerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type,
            (be, side) -> side == Direction.DOWN ? null : be.supplyHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type,
            (be, side) -> side == Direction.DOWN ? null : be.oilHandler());
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new BeltProcessingBehaviour(this)
            .whenItemEnters(this::onItemReceived)
            .whileItemHeld(this::whileItemHeld));
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .forRecipes()
            .withCallback(filter -> {
                cachedRecipe = null;
                noRecipeFor = ItemStack.EMPTY;
            });
        behaviours.add(filtering);
    }

    // ---- Extension hooks (heads, tiers) -------------------------------------------------------------------------

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    public HammerHead head() {
        return head;
    }

    /** Swaps the head (Stage 11's Grinding Wheel); resets the work in progress. */
    public void setHead(HammerHead head) {
        this.head = head;
        strikesDone = 0;
        workTarget = null;
        notifyUpdate();
    }

    /** Leftover experience points of a Grinding Wheel (under 3 once nuggets are paid out). */
    public int storedXp() {
        return storedXp;
    }

    public void setStoredXp(int xp) {
        storedXp = xp;
        setChanged();
    }

    /** Runs of a work done by one strike: the whole stack for batchable work on a compressed hammer, else 1. */
    protected int runsPerStrike(AnvilWork work, ItemStack onAnvil) {
        if (!compressed || !work.batchable())
            return 1;
        return Math.max(1, onAnvil.getCount() / Math.max(1, work.inputCount()));
    }

    /** Stroke speed multiplier: oil and the compressed tier. */
    public float speedMultiplier() {
        float multiplier = isLubricated() ? OIL_SPEED : 1;
        return compressed ? multiplier * CompressedMachine.SPEED_MULTIPLIER : multiplier;
    }

    // ---- Supply and oil -----------------------------------------------------------------------------------------

    public ItemStack supply() {
        return supply.getStackInSlot(0);
    }

    /** Takes up to {@code count} items from the supply slot. */
    public ItemStack takeSupply(int count) {
        return supply.extractItem(0, count, false);
    }

    /** The raw supply inventory (the block's hand interaction, later stages). */
    public ItemStackHandler supplyInventory() {
        return supply;
    }

    /** The item capability: the supply slot, insert only. */
    public IItemHandler supplyHandler() {
        return supplyHandler;
    }

    /** The fluid capability: the oil tank, fill only. */
    public IFluidHandler oilHandler() {
        return oilHandler;
    }

    public FluidTank oilTank() {
        return oil;
    }

    public boolean isLubricated() {
        return oil.getFluidAmount() >= OIL_PER_STRIKE;
    }

    /** Whether a Trip Anvil (standalone or in a belt) sits two blocks below. */
    public boolean isOverAnvil() {
        if (level == null)
            return false;
        BlockPos below = worldPosition.below(2);
        if (level.getBlockState(below).is(TripHammers.TRIP_ANVIL.get()))
            return true;
        return TripAnvils.hasAnvil(BeltHelper.getSegmentBE(level, below));
    }

    // ---- Work ---------------------------------------------------------------------------------------------------

    private @Nullable AnvilWork findWork(ItemStack onAnvil) {
        return head.find(this, onAnvil);
    }

    /** The forging recipe for this anvil stack (filtered, else the first by id), or null. Cached. */
    public @Nullable AnvilWork findForging(ItemStack stack) {
        if (level == null)
            return null;
        if (!noRecipeFor.isEmpty() && level.getGameTime() < noRecipeUntil && noRecipeFor.getCount() == stack.getCount()
            && ItemStack.isSameItemSameComponents(noRecipeFor, stack))
            return null;
        if (cachedRecipe != null && cachedRecipe.value().matches(stack) && filterAllows(cachedRecipe))
            return new HammerHeads.Forge(cachedRecipe);
        for (RecipeHolder<HammeringRecipe> holder : HammerHeads.recipes(level)) {
            if (holder.value().matches(stack) && filterAllows(holder)) {
                cachedRecipe = holder;
                return new HammerHeads.Forge(holder);
            }
        }
        noRecipeFor = stack.copy();
        noRecipeUntil = level.getGameTime() + 20;
        return null;
    }

    private boolean filterAllows(RecipeHolder<HammeringRecipe> holder) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        var results = holder.value().getRollableResults();
        return !results.isEmpty() && filtering.test(results.get(0).getStack());
    }

    private ProcessingResult onItemReceived(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        if (getSpeed() == 0 || !TripAnvils.isAnvil(handler))
            return ProcessingResult.PASS;
        AnvilWork work = findWork(transported.stack);
        if (work == null)
            return ProcessingResult.PASS;
        if (!running)
            start(transported, work);
        return ProcessingResult.HOLD;
    }

    private ProcessingResult whileItemHeld(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        if (getSpeed() == 0 || !TripAnvils.isAnvil(handler))
            return ProcessingResult.PASS;
        AnvilWork work = findWork(transported.stack);
        if (work == null)
            return ProcessingResult.PASS; // results and finished items move on
        if (!running) {
            start(transported, work);
            return ProcessingResult.HOLD;
        }
        if (workTarget == null)
            workTarget = transported;
        if (transported != workTarget || runningTicks != CYCLE / 2)
            return ProcessingResult.HOLD;
        strike(transported, handler, work);
        return ProcessingResult.HOLD;
    }

    private void start(TransportedItemStack transported, AnvilWork work) {
        if (transported != workTarget) {
            workTarget = transported;
            strikesDone = 0;
        }
        workStrikes = work.strikes();
        workKind = work.kind();
        running = true;
        runningTicks = 0;
        prevRunningTicks = 0;
        sendData();
    }

    private void strike(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler, AnvilWork work) {
        strikesDone++;
        boolean oiled = isLubricated();
        if (oiled)
            oil.drain(OIL_PER_STRIKE, IFluidHandler.FluidAction.EXECUTE);
        strikeEffects(transported.stack, oiled);
        if (strikesDone < work.strikes()) {
            sendData();
            return;
        }
        strikesDone = 0;

        int runs = runsPerStrike(work, transported.stack);
        int take = Math.min(transported.stack.getCount(), runs * work.inputCount());
        List<ItemStack> results = work.apply(this, transported.stack.copyWithCount(take), runs);

        transported.clearFanProcessingData();
        List<TransportedItemStack> outputs = new ArrayList<>();
        for (ItemStack result : results) {
            if (result.isEmpty())
                continue;
            TransportedItemStack copy = transported.copy();
            copy.stack = result;
            copy.locked = true;
            outputs.add(copy);
        }
        if (transported.stack.getCount() <= take) {
            handler.handleProcessingOnItem(transported,
                outputs.isEmpty() ? TransportedResult.removeItem() : TransportedResult.convertTo(outputs));
            // A repaired or merged item stays the target: it may take more strikes.
            workTarget = outputs.isEmpty() ? null : outputs.get(0);
        } else {
            TransportedItemStack left = transported.copy();
            left.stack.shrink(take);
            left.locked = true;
            handler.handleProcessingOnItem(transported,
                outputs.isEmpty() ? TransportedResult.convertTo(left) : TransportedResult.convertToAndLeaveHeld(outputs, left));
            workTarget = left;
        }
        onWorkDone(work, oiled);
        sendData();
    }

    /** Server: advancements for players near the hammer. */
    protected void onWorkDone(AnvilWork work, boolean oiled) {
        if (!(level instanceof ServerLevel server))
            return;
        Vec3 at = Vec3.atCenterOf(worldPosition);
        String path = switch (work.kind()) {
            case FORGE -> "workshop/forging";
            case REPAIR -> "workshop/trip_hammer";
            case MERGE -> "workshop/hammer_merge";
            case RESET -> "workshop/clean_slate";
            case GRIND -> null;
        };
        if (path != null)
            FanAdvancements.awardNear(server, at, path);
        if (oiled)
            FanAdvancements.awardNear(server, at, "workshop/well_oiled");
    }

    /** Server: the clang, sparks and bits of the struck item. */
    private void strikeEffects(ItemStack struck, boolean oiled) {
        if (!(level instanceof ServerLevel server))
            return;
        BlockPos anvil = worldPosition.below(2);
        double x = anvil.getX() + .5, y = anvil.getY() + 14 / 16f, z = anvil.getZ() + .5;
        if (head.strikeEffects(server, new Vec3(x, y, z), struck, oiled))
            return;
        server.playSound(null, anvil, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, .35f,
            1.1f + server.random.nextFloat() * .3f + (oiled ? .2f : 0));
        server.sendParticles(ParticleTypes.CRIT, x, y, z, 8, .15, .05, .15, .35);
        server.sendParticles(ParticleTypes.SMALL_FLAME, x, y, z, 2, .1, .02, .1, .02);
        if (!struck.isEmpty())
            server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, struck.copyWithCount(1)), x, y, z, 5, .1, .05, .1, .08);
        if (oiled)
            server.sendParticles(ParticleTypes.SMOKE, x, y, z, 2, .1, .02, .1, .01);
    }

    // ---- Stroke -------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (!running || level == null)
            return;
        if (level.isClientSide && runningTicks == -CYCLE / 2) {
            prevRunningTicks = CYCLE / 2;
            return;
        }
        if (!level.isClientSide && runningTicks == CYCLE / 2)
            sendData(); // wakes the client's head, which waits at mid-stroke for the strike
        if (!level.isClientSide && runningTicks > CYCLE) {
            running = false;
            sendData();
            return;
        }
        prevRunningTicks = runningTicks;
        runningTicks += runningTickSpeed();
        if (prevRunningTicks < CYCLE / 2 && runningTicks >= CYCLE / 2) {
            runningTicks = CYCLE / 2;
            if (level.isClientSide && !isVirtual())
                runningTicks = -(CYCLE / 2);
        }
    }

    public int runningTickSpeed() {
        float speed = getSpeed();
        if (speed == 0)
            return 0;
        float base = Mth.lerp(Mth.clamp(Math.abs(speed) / 512f, 0, 1), 1, 60);
        return Math.max(1, Math.round(base * speedMultiplier()));
    }

    /** Head position below rest, 0..1 (times {@link #HEAD_DROP} blocks); the Mechanical Press's curve. */
    public float headOffset(float partialTicks) {
        if (!running)
            return 0;
        int ticks = Math.abs(runningTicks);
        float t = Mth.lerp(partialTicks, prevRunningTicks, ticks);
        if (ticks < (CYCLE * 2) / 3)
            return (float) Mth.clamp(Math.pow(t / CYCLE * 2, 3), 0, 1);
        return Mth.clamp((CYCLE - t) / CYCLE * 3, 0, 1);
    }

    // ---- Persistence --------------------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, supply);
        ItemStack headItem = head.headItem();
        if (!headItem.isEmpty() && level != null)
            net.minecraft.world.level.block.Block.popResource(level, worldPosition, headItem);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("Running", running);
        compound.putInt("Ticks", runningTicks);
        compound.putInt("Strikes", strikesDone);
        compound.putInt("WorkStrikes", workStrikes);
        if (workKind != null)
            compound.putString("Work", workKind.name());
        compound.putString("Head", head.id());
        compound.putInt("StoredXp", storedXp);
        compound.put("Supply", supply.serializeNBT(registries));
        compound.put("Oil", oil.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        running = compound.getBoolean("Running");
        prevRunningTicks = runningTicks = compound.getInt("Ticks");
        strikesDone = compound.getInt("Strikes");
        workStrikes = compound.getInt("WorkStrikes");
        workKind = null;
        if (compound.contains("Work"))
            try {
                workKind = AnvilWork.Kind.valueOf(compound.getString("Work"));
            } catch (IllegalArgumentException ignored) {}
        head = HammerHeads.byId(compound.getString("Head"));
        storedXp = compound.getInt("StoredXp");
        supply.deserializeNBT(registries, compound.getCompound("Supply"));
        oil.readFromNBT(registries, compound.getCompound("Oil"));
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(line(getBlockState().getBlock().getName(), ChatFormatting.WHITE));
        String key = "createevenmorerecipes.trip_hammer.";
        if (!isOverAnvil())
            tooltip.add(line(Component.translatable(key + "no_anvil"), ChatFormatting.GOLD));
        else if (running && workKind != null)
            tooltip.add(line(Component.translatable(key + "working",
                Component.translatable(key + "work." + workKind.name().toLowerCase(java.util.Locale.ROOT)), Math.min(strikesDone + 1, Math.max(1, workStrikes)),
                Math.max(1, workStrikes)), ChatFormatting.GREEN));
        else
            tooltip.add(line(Component.translatable(key + "idle"), ChatFormatting.GRAY));
        head.addGoggleInfo(this, tooltip);
        ItemStack inSupply = supply();
        tooltip.add(line(inSupply.isEmpty() ? Component.translatable(key + "supply_empty")
            : Component.translatable(key + "supply", inSupply.getCount(), inSupply.getHoverName()), ChatFormatting.GRAY));
        tooltip.add(line(isLubricated() ? Component.translatable(key + "oiled", oil.getFluidAmount())
            : Component.translatable(key + "dry"), isLubricated() ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting style) {
        return Component.literal("    ").append(text.copy().withStyle(style));
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** The supply slot: insert only (Mechanical Arms and funnels never pull it back out). */
    private class SupplyHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return supply.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return supply.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return SUPPLY_LIMIT;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }

    /** The oil tank: fill only, Plant Oil only. */
    private class OilHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return oil.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return OIL_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return isOil(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return oil.fill(resource, action);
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
