package com.more_recipes.even_more_recipes.fabrication.stamping;

import com.more_recipes.even_more_recipes.maintenance.CuttingMachine;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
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
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Stamping Press: stamps the item stack on the plain belt or Depot two blocks below it (a Trip Anvil is a Depot,
 * so it works too), like a Mechanical Press, with a {@code stamping} recipe ({@link StampingRecipe}).
 * <p>
 * <b>Cycle</b>: a strike is one press-like stroke of {@value #CYCLE} ticks at {@code lerp(|RPM| / 512, 1, 60)} ticks
 * per tick (the press's rate, and the Trip Hammer's). The head lands at mid-stroke, when the belt or depot asks this
 * block's {@link BeltProcessingBehaviour} about the held item; items with work stay locked under the press until the
 * work is done, items without it (and finished results) move on.
 * <p>
 * <b>Die</b>: one Stamping Die ({@link StampingPresses#PLATE_DIE} ...) fitted by right-click. A recipe names its die;
 * each finished run wears it by 1 and a die that reaches {@value StampingPresses#DIE_USES} uses breaks. <b>Supply
 * slot</b> (a recipe's secondary item: sticks, redstone, a chest...): insert-only from every side but the bottom and
 * by hand. <b>Filter</b> on top: which recipe to use (tested against its first result); empty means the first
 * matching recipe by id.
 * <p>
 * <b>Lanes</b> (hooks for the Parallel and Routed presses, as the Trip Hammer's): the work state is per lane, the
 * stroke, die and supply are shared. Overridable: {@link #laneCount()}, {@link #laneOffset(int)},
 * {@link #laneOf(TransportedItemStackHandlerBehaviour)}, {@link #findWork(int, ItemStack)}.
 */
public class StampingPressBlockEntity extends KineticBlockEntity implements LubricatedMachine, CuttingMachine {

    /** Ticks of one stroke at 1 tick per tick (the Mechanical Press's). */
    public static final int CYCLE = 240;
    /** How far the head drops at mid-stroke, in blocks (the press's belt/depot offset). */
    public static final float HEAD_DROP = 19 / 16f;
    public static final int SUPPLY_LIMIT = 64;

    private final ItemStackHandler supply;
    private final IItemHandler supplyHandler;

    private FilteringBehaviour filtering;

    /** The fitted die (empty when none). */
    private ItemStack die = ItemStack.EMPTY;
    public boolean running;
    public int runningTicks;
    public int prevRunningTicks;
    /** Per-lane work (one lane for a plain press, three for the Parallel ones). Created lazily: see {@link #lanes()}. */
    private Lane[] lanes;

    // Recipe lookup caches (server).
    private @Nullable RecipeHolder<StampingRecipe> cachedRecipe;
    private ItemStack noRecipeFor = ItemStack.EMPTY;
    private ItemStack noRecipeSupply = ItemStack.EMPTY;
    private ItemStack noRecipeDie = ItemStack.EMPTY;
    private long noRecipeUntil;

    /** The work state of one lane: the item being stamped and its strikes so far. */
    protected static final class Lane {
        /** The item being worked (not saved: after a reload the first item asking takes its place). */
        @Nullable TransportedItemStack target;
        int strikesDone;
        int workStrikes;
        boolean working;

        void clear() {
            target = null;
            strikesDone = 0;
            working = false;
        }
    }

    public StampingPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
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
        supplyHandler = new SupplyHandler();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<? extends StampingPressBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type,
            (be, side) -> side == Direction.DOWN ? null : be.supplyHandler());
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

    // ---- Die -----------------------------------------------------------------------------------------------------

    /** The fitted die (do not modify; use {@link #setDie}). */
    public ItemStack die() {
        return die;
    }

    public boolean hasDie() {
        return !die.isEmpty();
    }

    /** Fits {@code stack} (or nothing); resets the work in progress. */
    public void setDie(ItemStack stack) {
        die = stack;
        cachedRecipe = null;
        noRecipeFor = ItemStack.EMPTY;
        for (Lane lane : lanes())
            lane.clear();
        notifyUpdate();
    }

    /** Wears the die by {@code amount}; a die that reaches its last use breaks. Server only. */
    protected void wearDie(int amount) {
        if (die.isEmpty())
            return;
        if (level != null)
            amount = MachineBuffs.wearDamage(this, amount, level.random); // Maintenance Cutting Fluid
        if (amount <= 0)
            return;
        int damage = die.getDamageValue() + amount;
        if (damage < die.getMaxDamage()) {
            die.setDamageValue(damage);
            notifyUpdate();
            return;
        }
        if (level instanceof ServerLevel server) {
            Vec3 at = Vec3.atCenterOf(worldPosition);
            server.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, .8f, .9f + server.random.nextFloat() * .2f);
            server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, die.copyWithCount(1)), at.x, at.y, at.z, 12, .25, .25, .25, .1);
            FanAdvancements.awardNear(server, at, "fabrication/worn_die");
        }
        setDie(ItemStack.EMPTY);
    }

    // ---- Lanes (the Parallel presses override these) --------------------------------------------------------------

    /** How many belts this press works: 1, or 3 for a Parallel Stamping Press. */
    public int laneCount() {
        return 1;
    }

    /** Lane {@code lane}'s offset from this block (the plain press has one lane, here). */
    public BlockPos laneOffset(int lane) {
        return BlockPos.ZERO;
    }

    /** Which lane the belt segment or depot of {@code handler} is under, or -1 if none. */
    protected int laneOf(TransportedItemStackHandlerBehaviour handler) {
        return 0;
    }

    /** The belt or depot position of lane {@code lane}: two blocks under it. */
    public BlockPos beltPos(int lane) {
        return worldPosition.offset(laneOffset(lane)).below(2);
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

    /** Whether something that can hold an item for a press (belt segment, Depot) is under lane {@code lane}. */
    public boolean hasBeltBelow(int lane) {
        return level != null && BlockEntityBehaviour.get(level, beltPos(lane), TransportedItemStackHandlerBehaviour.TYPE) != null;
    }

    // ---- Display Source accessors ---------------------------------------------------------------------------------

    /** Whether lane {@code lane} has an item under the head with work to do. */
    public boolean laneWorking(int lane) {
        return lanes()[lane].working;
    }

    /** Strikes lane {@code lane} has done on its item. */
    public int laneStrikesDone(int lane) {
        return lanes()[lane].strikesDone;
    }

    /** Strikes lane {@code lane}'s recipe needs (at least 1). */
    public int laneWorkStrikes(int lane) {
        return Math.max(1, lanes()[lane].workStrikes);
    }

    /** The recipe filter on top (empty when none). */
    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    // ---- Supply ---------------------------------------------------------------------------------------------------

    public ItemStack supply() {
        return supply.getStackInSlot(0);
    }

    /** Takes up to {@code count} items from the supply slot. */
    public ItemStack takeSupply(int count) {
        return supply.extractItem(0, count, false);
    }

    /** The raw supply inventory (the block's hand interaction). */
    public ItemStackHandler supplyInventory() {
        return supply;
    }

    /** The item capability: the supply slot, insert only. */
    public IItemHandler supplyHandler() {
        return supplyHandler;
    }

    // ---- Work -----------------------------------------------------------------------------------------------------

    /** What a lane does to the item on its belt: a stamping recipe, or (Routed presses) one stroke on a package. */
    protected interface StampingWork {
        /** Strikes the run needs (1 or more). */
        int strikes();

        /** Items taken from the belt stack per run. */
        int inputCount();

        /**
         * Does the work once its last strike landed (takes the supply, wears the die) and returns the results that
         * replace {@code taken}, or null if it can't (the supply was emptied under us). Server only.
         */
        @Nullable List<ItemStack> apply(ItemStack taken);
    }

    /** One run of a stamping recipe. */
    private final class RecipeWork implements StampingWork {
        private final StampingRecipe recipe;

        RecipeWork(StampingRecipe recipe) {
            this.recipe = recipe;
        }

        @Override
        public int strikes() {
            return recipe.strikes();
        }

        @Override
        public int inputCount() {
            return recipe.inputCount();
        }

        @Override
        public @Nullable List<ItemStack> apply(ItemStack taken) {
            if (recipe.supply() != null && takeSupply(recipe.supplyCount()).getCount() < recipe.supplyCount())
                return null;
            List<ItemStack> results = stamp(recipe);
            wearDie(1);
            return results;
        }
    }

    /** The work for the stack on lane {@code lane}'s belt (the Routed presses add packages), or null. */
    protected @Nullable StampingWork findWork(int lane, ItemStack onBelt) {
        RecipeHolder<StampingRecipe> holder = findRecipe(onBelt);
        return holder == null ? null : new RecipeWork(holder.value());
    }

    /** The stamping recipe for this belt stack, the fitted die and the supply (filtered, else first by id). Cached. */
    public @Nullable RecipeHolder<StampingRecipe> findRecipe(ItemStack stack) {
        if (level == null || die.isEmpty() || stack.isEmpty())
            return null;
        ItemStack supplyStack = supply();
        if (!noRecipeFor.isEmpty() && level.getGameTime() < noRecipeUntil && noRecipeFor.getCount() == stack.getCount()
            && ItemStack.isSameItemSameComponents(noRecipeFor, stack)
            && noRecipeSupply.getCount() == supplyStack.getCount() && ItemStack.isSameItemSameComponents(noRecipeSupply, supplyStack)
            && ItemStack.isSameItem(noRecipeDie, die))
            return null;
        if (cachedRecipe != null && usable(cachedRecipe, stack, supplyStack))
            return cachedRecipe;
        for (RecipeHolder<StampingRecipe> holder : recipes(level)) {
            if (usable(holder, stack, supplyStack)) {
                cachedRecipe = holder;
                return holder;
            }
        }
        noRecipeFor = stack.copy();
        noRecipeSupply = supplyStack.copy();
        noRecipeDie = die.copy();
        noRecipeUntil = level.getGameTime() + 20;
        return null;
    }

    private boolean usable(RecipeHolder<StampingRecipe> holder, ItemStack stack, ItemStack supplyStack) {
        StampingRecipe recipe = holder.value();
        return DieItem.sameFamily(recipe.die(), die.getItem()) && recipe.matches(stack) && recipe.supplyAllows(supplyStack) && filterAllows(recipe);
    }

    private boolean filterAllows(StampingRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        var results = recipe.getRollableResults();
        return !results.isEmpty() && filtering.test(results.get(0).getStack());
    }

    /** Every stamping recipe sorted by id (the order an unfiltered press tries them). */
    public static List<RecipeHolder<StampingRecipe>> recipes(net.minecraft.world.level.Level level) {
        RecipeManager manager = level.getRecipeManager();
        List<RecipeHolder<StampingRecipe>> list = new ArrayList<>(
            manager.<SingleRecipeInput, StampingRecipe>getAllRecipesFor(StampingPresses.STAMPING.getType()));
        list.sort(Comparator.comparing(holder -> holder.id().toString()));
        return list;
    }

    protected ProcessingResult onItemReceived(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        int lane = laneOf(handler);
        if (getSpeed() == 0 || lane < 0)
            return ProcessingResult.PASS;
        StampingWork work = findWork(lane, transported.stack);
        if (work == null)
            return ProcessingResult.PASS;
        if (!running)
            start(lane, transported, work);
        return ProcessingResult.HOLD;
    }

    protected ProcessingResult whileItemHeld(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        int index = laneOf(handler);
        if (getSpeed() == 0 || index < 0)
            return ProcessingResult.PASS;
        Lane lane = lanes()[index];
        StampingWork work = findWork(index, transported.stack);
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
            lane.working = true;
        }
        if (transported != lane.target || runningTicks != CYCLE / 2)
            return ProcessingResult.HOLD;
        strike(index, transported, handler, work);
        return ProcessingResult.HOLD;
    }

    protected void start(int index, TransportedItemStack transported, StampingWork work) {
        Lane lane = lanes()[index];
        if (transported != lane.target) {
            lane.target = transported;
            lane.strikesDone = 0;
        }
        lane.workStrikes = work.strikes();
        lane.working = true;
        running = true;
        runningTicks = 0;
        prevRunningTicks = 0;
        sendData();
    }

    protected void strike(int index, TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler,
                          StampingWork work) {
        Lane lane = lanes()[index];
        lane.strikesDone++;
        lane.workStrikes = work.strikes();
        lane.working = true;
        strikeEffects(index, transported.stack);
        if (lane.strikesDone < work.strikes()) {
            sendData();
            return;
        }
        lane.strikesDone = 0;

        int take = Math.min(transported.stack.getCount(), work.inputCount());
        List<ItemStack> results = work.apply(transported.stack.copyWithCount(take));
        if (results == null)
            return; // the supply was emptied under us: findWork says no next tick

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
            lane.clear();
        } else {
            TransportedItemStack left = transported.copy();
            left.stack.shrink(take);
            left.locked = true;
            handler.handleProcessingOnItem(transported,
                outputs.isEmpty() ? TransportedResult.convertTo(left) : TransportedResult.convertToAndLeaveHeld(outputs, left));
            lane.target = left;
        }
        onWorkDone();
        sendData();
    }

    /** One run's results: the recipe's rolled results, same items merged and split into legal stacks. */
    protected List<ItemStack> stamp(StampingRecipe recipe) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack result : recipe.rollResults(level.random)) {
            ItemStack rest = result.copy();
            for (ItemStack present : out) {
                if (rest.isEmpty())
                    break;
                if (ItemStack.isSameItemSameComponents(present, rest)) {
                    int move = Math.min(rest.getCount(), present.getMaxStackSize() - present.getCount());
                    present.grow(move);
                    rest.shrink(move);
                }
            }
            while (!rest.isEmpty()) {
                int size = Math.min(rest.getCount(), rest.getMaxStackSize());
                out.add(rest.copyWithCount(size));
                rest.shrink(size);
            }
        }
        return out;
    }

    /** Server: hook for advancements. */
    protected void onWorkDone() {}

    /** Server: the thud, sparks and bits of the stamped item, at lane {@code lane}'s belt. */
    private void strikeEffects(int lane, ItemStack struck) {
        if (!(level instanceof ServerLevel server))
            return;
        BlockPos belt = beltPos(lane);
        double x = belt.getX() + .5, y = belt.getY() + 14 / 16f, z = belt.getZ() + .5;
        server.playSound(null, belt, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, .3f, 1.5f + server.random.nextFloat() * .3f);
        server.sendParticles(ParticleTypes.CRIT, x, y, z, 5, .15, .05, .15, .25);
        if (!struck.isEmpty())
            server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, struck.copyWithCount(1)), x, y, z, 4, .1, .05, .1, .08);
    }

    // ---- Stroke ---------------------------------------------------------------------------------------------------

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
        return Math.max(1, Math.round(Mth.lerp(Mth.clamp(Math.abs(speed) / 512f, 0, 1), 1, 60)
            * Lubrications.speedFactor(this)));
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

    // ---- Persistence ----------------------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, supply);
        if (!die.isEmpty() && level != null)
            net.minecraft.world.level.block.Block.popResource(level, worldPosition, die);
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
            compound.putBoolean("Work" + suffix, lanes[i].working);
        }
        if (!die.isEmpty())
            compound.put("Die", die.save(registries));
        compound.put("Supply", supply.serializeNBT(registries));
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
            lanes[i].working = compound.getBoolean("Work" + suffix);
        }
        die = compound.contains("Die") ? ItemStack.parseOptional(registries, compound.getCompound("Die")) : ItemStack.EMPTY;
        cachedRecipe = null;
        supply.deserializeNBT(registries, compound.getCompound("Supply"));
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles --------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(line(getBlockState().getBlock().getName(), ChatFormatting.WHITE));
        String key = "createevenmorerecipes.stamping_press.";
        if (die.isEmpty())
            tooltip.add(line(Component.translatable(key + "no_die"), ChatFormatting.GOLD));
        else
            tooltip.add(line(Component.translatable(key + "die", die.getHoverName(),
                die.getMaxDamage() - die.getDamageValue(), die.getMaxDamage()),
                die.getMaxDamage() - die.getDamageValue() <= 16 ? ChatFormatting.RED : ChatFormatting.AQUA));
        if (laneCount() == 1)
            addLaneGoggleInfo(tooltip, 0, null);
        else
            for (int lane = 0; lane < laneCount(); lane++)
                addLaneGoggleInfo(tooltip, lane, Component.translatable(key + "lane", lane + 1));
        ItemStack inSupply = supply();
        tooltip.add(line(inSupply.isEmpty() ? Component.translatable(key + "supply_empty")
            : Component.translatable(key + "supply", inSupply.getCount(), inSupply.getHoverName()), ChatFormatting.GRAY));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    /** One lane's status line ({@code prefix} names the lane on a Parallel press). */
    private void addLaneGoggleInfo(List<Component> tooltip, int index, @Nullable Component prefix) {
        String key = "createevenmorerecipes.stamping_press.";
        Lane lane = lanes()[index];
        Component status;
        ChatFormatting style;
        if (!hasBeltBelow(index)) {
            status = Component.translatable(key + "no_belt");
            style = ChatFormatting.GOLD;
        } else if (die.isEmpty()) {
            status = Component.translatable(key + "idle");
            style = ChatFormatting.GRAY;
        } else if (running && lane.working) {
            int strikes = Math.max(1, lane.workStrikes);
            status = Component.translatable(key + "working", Math.min(lane.strikesDone + 1, strikes), strikes);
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

    // ---- Capabilities ---------------------------------------------------------------------------------------------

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
}
