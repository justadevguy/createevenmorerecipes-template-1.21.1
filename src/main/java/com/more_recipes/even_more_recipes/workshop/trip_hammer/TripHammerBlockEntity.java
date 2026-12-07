package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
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
 * per tick (the press's rate), multiplied by the best of the built-in oil tank's lubricant (Plant Oil 1.5, Gear Oil 2,
 * Synthetic Lubricant 2.5: {@link Lubricant#hammerSpeed()}, {@value #OIL_PER_STRIKE} mB per strike) and the external
 * lubrication ({@link Lubrications#hammerFactor}: Drip Oiler, Oil Can, grease, Central Lubricator), and by
 * x{@link CompressedMachine#SPEED_MULTIPLIER} when compressed. The tank is only drained when it is the better of the two. The head lands at mid-stroke, when the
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
public class TripHammerBlockEntity extends KineticBlockEntity implements CompressedMachine, LubricatedMachine {

    /** Ticks of one stroke at 1 tick per tick (the Mechanical Press's). */
    public static final int CYCLE = 240;
    /** How far the head drops at mid-stroke, in blocks (the press's belt/depot offset). */
    public static final float HEAD_DROP = 19 / 16f;
    public static final int OIL_CAPACITY = 1000;
    public static final int OIL_PER_STRIKE = 1;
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
    /** Per-lane work (one lane for a plain hammer, three for the Parallel ones). Created lazily: see {@link #lanes()}. */
    private Lane[] lanes;
    /** The lane a head is asked about / applies work on right now (its anvil: {@link #anvilPos()}). */
    private int activeLane;

    // Forging lookup caches (server).
    private @Nullable RecipeHolder<HammeringRecipe> cachedRecipe;
    private ItemStack noRecipeFor = ItemStack.EMPTY;
    private long noRecipeUntil;

    /** The work state of one lane: the item being worked and its strikes so far. */
    protected static final class Lane {
        /** The item being worked (not saved: after a reload the first item asking takes its place). */
        @Nullable TransportedItemStack target;
        int strikesDone;
        int workStrikes;
        @Nullable AnvilWork.Kind kind;

        void clear() {
            target = null;
            strikesDone = 0;
            kind = null;
        }
    }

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
        return Lubricant.isLubricant(stack);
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
        for (Lane lane : lanes())
            lane.clear();
        notifyUpdate();
    }

    // ---- Lanes (the Parallel Trip Hammers override these) ---------------------------------------------------------

    /** How many anvils this hammer works: 1, or 3 for a Parallel Trip Hammer. */
    public int laneCount() {
        return 1;
    }

    /** Lane {@code lane}'s offset from this block (the plain hammer has one lane, here). */
    public BlockPos laneOffset(int lane) {
        return BlockPos.ZERO;
    }

    /** Which lane the belt segment or depot of {@code handler} is under, or -1 if none. */
    protected int laneOf(TransportedItemStackHandlerBehaviour handler) {
        return 0;
    }

    /** The anvil position of lane {@code lane}: two blocks under it. */
    public BlockPos anvilPos(int lane) {
        return worldPosition.offset(laneOffset(lane)).below(2);
    }

    /** The anvil of the lane a head is working on right now (during {@link HammerHead#find} and {@link AnvilWork#apply}). */
    public BlockPos anvilPos() {
        return anvilPos(activeLane);
    }

    /** Created lazily: Create's constructor calls into the block entity before subclass fields exist. */
    protected Lane[] lanes() {
        if (lanes == null) {
            lanes = new Lane[laneCount()];
            for (int i = 0; i < lanes.length; i++)
                lanes[i] = new Lane();
        }
        return lanes;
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

    /** Stroke speed multiplier: oil (the better of the tank and external lubrication) and the compressed tier. */
    public float speedMultiplier() {
        float multiplier = oilFactor();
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

    /** The tank's stroke factor: its lubricant's {@link Lubricant#hammerSpeed()} while it holds a strike's worth, else 1. */
    public float tankFactor() {
        if (oil.getFluidAmount() < OIL_PER_STRIKE)
            return 1;
        Lubricant lubricant = Lubricant.forFluid(oil.getFluid());
        return lubricant == null ? 1 : lubricant.hammerSpeed();
    }

    /** The oil bonus on the stroke: the tank or the external lubrication, whichever is bigger (not both). */
    public float oilFactor() {
        return Math.max(tankFactor(), Lubrications.hammerFactor(this));
    }

    /** Whether any oil (the tank or external lubrication) speeds the stroke. */
    public boolean isLubricated() {
        return oilFactor() > 1;
    }

    /** Whether a Trip Anvil (standalone or in a belt) sits two blocks below any lane. */
    public boolean isOverAnvil() {
        for (int lane = 0; lane < laneCount(); lane++)
            if (isOverAnvil(lane))
                return true;
        return false;
    }

    /** Whether a Trip Anvil (standalone or in a belt) sits two blocks below lane {@code lane}. */
    public boolean isOverAnvil(int lane) {
        if (level == null)
            return false;
        BlockPos below = anvilPos(lane);
        if (level.getBlockState(below).is(TripHammers.TRIP_ANVIL.get()))
            return true;
        return TripAnvils.hasAnvil(BeltHelper.getSegmentBE(level, below));
    }

    // ---- Work ---------------------------------------------------------------------------------------------------

    /** The work for the stack on lane {@code lane}'s anvil (the Routed hammers add packages). */
    protected @Nullable AnvilWork findWork(int lane, ItemStack onAnvil) {
        return findHeadWork(lane, onAnvil);
    }

    /** What the head would do with this stack on lane {@code lane}'s anvil. */
    protected final @Nullable AnvilWork findHeadWork(int lane, ItemStack onAnvil) {
        activeLane = lane;
        return head.find(this, onAnvil);
    }

    /** Runs {@code work} on lane {@code lane} (so heads see that lane's anvil). */
    protected final List<ItemStack> applyWork(int lane, AnvilWork work, ItemStack taken, int runs) {
        activeLane = lane;
        return work.apply(this, taken, runs);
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

    protected ProcessingResult onItemReceived(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        int lane = laneOf(handler);
        if (getSpeed() == 0 || lane < 0 || !TripAnvils.isAnvil(handler))
            return ProcessingResult.PASS;
        AnvilWork work = findWork(lane, transported.stack);
        if (work == null)
            return ProcessingResult.PASS;
        if (!running)
            start(lane, transported, work);
        return ProcessingResult.HOLD;
    }

    protected ProcessingResult whileItemHeld(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        int index = laneOf(handler);
        if (getSpeed() == 0 || index < 0 || !TripAnvils.isAnvil(handler))
            return ProcessingResult.PASS;
        Lane lane = lanes()[index];
        AnvilWork work = findWork(index, transported.stack);
        if (work == null) {
            if (transported == lane.target)
                lane.clear(); // finished: the lane is free for the next item
            return ProcessingResult.PASS; // results and finished items move on
        }
        if (!running) {
            start(index, transported, work);
            return ProcessingResult.HOLD;
        }
        if (lane.target == null) {
            lane.target = transported;
            lane.workStrikes = work.strikes();
            lane.kind = work.kind();
        }
        if (transported != lane.target || runningTicks != CYCLE / 2)
            return ProcessingResult.HOLD;
        strike(index, transported, handler, work);
        return ProcessingResult.HOLD;
    }

    protected void start(int index, TransportedItemStack transported, AnvilWork work) {
        Lane lane = lanes()[index];
        if (transported != lane.target) {
            lane.target = transported;
            lane.strikesDone = 0;
        }
        lane.workStrikes = work.strikes();
        lane.kind = work.kind();
        running = true;
        runningTicks = 0;
        prevRunningTicks = 0;
        sendData();
    }

    protected void strike(int index, TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler,
                          AnvilWork work) {
        Lane lane = lanes()[index];
        lane.strikesDone++;
        lane.workStrikes = work.strikes();
        lane.kind = work.kind();
        float tankFactor = tankFactor();
        boolean oiled = Math.max(tankFactor, Lubrications.hammerFactor(this)) > 1;
        if (tankFactor > 1 && tankFactor >= Lubrications.hammerFactor(this))
            oil.drain(OIL_PER_STRIKE, IFluidHandler.FluidAction.EXECUTE);
        strikeEffects(index, transported.stack, oiled);
        if (lane.strikesDone < work.strikes()) {
            sendData();
            return;
        }
        lane.strikesDone = 0;

        int runs = runsPerStrike(work, transported.stack);
        int take = Math.min(transported.stack.getCount(), runs * work.inputCount());
        List<ItemStack> results = applyWork(index, work, transported.stack.copyWithCount(take), runs);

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
            lane.target = outputs.isEmpty() ? null : outputs.get(0);
        } else {
            TransportedItemStack left = transported.copy();
            left.stack.shrink(take);
            left.locked = true;
            handler.handleProcessingOnItem(transported,
                outputs.isEmpty() ? TransportedResult.convertTo(left) : TransportedResult.convertToAndLeaveHeld(outputs, left));
            lane.target = left;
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

    /** Server: the clang, sparks and bits of the struck item, at lane {@code lane}'s anvil. */
    private void strikeEffects(int lane, ItemStack struck, boolean oiled) {
        if (!(level instanceof ServerLevel server))
            return;
        BlockPos anvil = anvilPos(lane);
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
        Lane[] lanes = lanes();
        for (int i = 0; i < lanes.length; i++) {
            String suffix = i == 0 ? "" : String.valueOf(i);
            compound.putInt("Strikes" + suffix, lanes[i].strikesDone);
            compound.putInt("WorkStrikes" + suffix, lanes[i].workStrikes);
            if (lanes[i].kind != null)
                compound.putString("Work" + suffix, lanes[i].kind.name());
        }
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
        Lane[] lanes = lanes();
        for (int i = 0; i < lanes.length; i++) {
            String suffix = i == 0 ? "" : String.valueOf(i);
            lanes[i].strikesDone = compound.getInt("Strikes" + suffix);
            lanes[i].workStrikes = compound.getInt("WorkStrikes" + suffix);
            lanes[i].kind = null;
            if (compound.contains("Work" + suffix))
                try {
                    lanes[i].kind = AnvilWork.Kind.valueOf(compound.getString("Work" + suffix));
                } catch (IllegalArgumentException ignored) {}
        }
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
        if (compressed)
            tooltip.add(line(Component.translatable(key + "compressed"), ChatFormatting.GOLD));
        if (laneCount() == 1)
            addLaneGoggleInfo(tooltip, 0, null);
        else
            for (int lane = 0; lane < laneCount(); lane++)
                addLaneGoggleInfo(tooltip, lane, Component.translatable(key + "lane", lane + 1));
        head.addGoggleInfo(this, tooltip);
        ItemStack inSupply = supply();
        tooltip.add(line(inSupply.isEmpty() ? Component.translatable(key + "supply_empty")
            : Component.translatable(key + "supply", inSupply.getCount(), inSupply.getHoverName()), ChatFormatting.GRAY));
        boolean tankOiled = tankFactor() > 1;
        tooltip.add(line(tankOiled ? Component.translatable(key + "oiled", oil.getFluidAmount())
            : Component.translatable(key + "dry"), tankOiled ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    /** One lane's status line ({@code prefix} names the lane on a Parallel hammer). */
    private void addLaneGoggleInfo(List<Component> tooltip, int index, @Nullable Component prefix) {
        String key = "createevenmorerecipes.trip_hammer.";
        Lane lane = lanes()[index];
        Component status;
        ChatFormatting style;
        if (!isOverAnvil(index)) {
            status = Component.translatable(key + "no_anvil");
            style = ChatFormatting.GOLD;
        } else if (running && lane.kind != null) {
            int strikes = Math.max(1, lane.workStrikes);
            status = Component.translatable(key + "working",
                Component.translatable(key + "work." + lane.kind.name().toLowerCase(java.util.Locale.ROOT)),
                Math.min(lane.strikesDone + 1, strikes), strikes);
            style = ChatFormatting.GREEN;
        } else {
            status = Component.translatable(key + "idle");
            style = ChatFormatting.GRAY;
        }
        tooltip.add(line(prefix == null ? status : prefix.copy().append(status), style));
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

    /** The oil tank: fill only, any fluid lubricant. */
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
