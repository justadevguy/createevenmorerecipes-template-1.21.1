package com.more_recipes.even_more_recipes.multiblocks;

import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.postal.PostalGauges;
import com.more_recipes.even_more_recipes.postal.gauge.RecipeCardItem;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.fluids.DrainOnlyHandler;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.infrastructure.smokestack.SmokestackDraft;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.util.OutputOnlyItemHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The single ticking brain of any formed Grand Multiblock.
 * <ul>
 * <li>Validates its exact 3D hollow shell on neighbour change, wrench/projector right-click, or a 20-tick lazy check while unformed.</li>
 * <li>Caches hatch positions and the best {@link HatchTier} multiplier, linking all hatches/ports back to itself.</li>
 * <li>Executes cached {@link GrandMultiblockRecipe}s, scaling batch size, tank capacity, and speed by tier and hatch upgrades.</li>
 * <li>Supports Lubricant maintenance boost (+25% speed when Lubricant is in the Maintenance Hatch), redstone throttle (1-14 slows, 15 pauses), heat below, kinetic port speed, comparator output, goggles, and Display Links.</li>
 * </ul>
 */
public class MultiblockControllerBlockEntity extends SmartBlockEntity
        implements IHaveGoggleInformation, HeatDemander, ColdDemander {

    public static final int BASE_INPUT_SLOTS = 9;
    public static final int BASE_OUTPUT_SLOTS = 12;
    public static final int SILO_SLOTS = 54;
    public static final int BASE_TANK = 16000;
    public static final int MAINTENANCE_TANK = 8000;
    /** Parallel Hatches that count (extra ones do nothing). */
    public static final int MAX_PARALLEL_HATCHES = 4;
    /** Extra runs per cycle that one Parallel Hatch gives, per hatch-tier multiplier. */
    public static final int PARALLEL_RUNS_PER_TIER = 2;
    /** Each counted Parallel Hatch lengthens the cycle by this fraction, so parallel runs are never free. */
    public static final float PARALLEL_SLOWDOWN = 0.08f;
    /** Ticks a stalled structure waits before a Muffler Hatch vents its gas outputs. */
    public static final int VENT_DELAY = 100;
    /** Speed bonus of each Lagging Panel in the shell, and how many count. */
    public static final float LAGGING_PER_PANEL = 0.02f;
    public static final int MAX_LAGGING_PANELS = 10;
    /** Speed bonus while the Catalyst Basket holds a catalyst, and how many finished cycles one item lasts. */
    public static final float CATALYST_BONUS = 0.25f;
    public static final int CATALYST_CYCLES = 8;
    /** Flue Stack, Lagging Panels and Catalyst together never speed a structure up by more than this factor. */
    public static final float ADDON_SPEED_CAP = 1.6f;
    /** Economizer Hatch: Steam per executed run of a heated structure, and the base size of its tank. */
    public static final int ECONOMIZER_STEAM_PER_RUN = 5;
    public static final int WASTE_TANK = 4000;
    /** Link Bus: range in blocks and what moves each second, per hatch-tier multiplier. */
    public static final int LINK_RANGE = 48;
    public static final int LINK_ITEMS_PER_TIER = 8;
    public static final int LINK_FLUID_PER_TIER = 1000;
    /** Ash Trap: one Wood Ash per this many executed runs of a heated structure (on average), into a buffer of ASH_SLOTS slots. */
    public static final int ASH_ONE_IN = 8;
    public static final int ASH_SLOTS = 4;
    /** Auto-Feeder Hatch: items pulled per second per hatch-tier multiplier. */
    public static final int FEEDER_ITEMS_PER_TIER = 16;
    private static final ResourceLocation WOOD_ASH_ID =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "wood_ash");
    static final TagKey<Item> CATALYSTS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gm_catalysts"));
    private static final ResourceLocation STEAM_ID =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "steam");
    private static final TagKey<Fluid> GASES = TagKey.create(Registries.FLUID,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gases"));

    private static @Nullable RecipeManager cachedManager;
    private static final Map<String, List<GrandMultiblockRecipe>> RECIPE_CACHE = new ConcurrentHashMap<>();
    private static final Map<GrandMultiblockRecipe, ResourceLocation> RECIPE_IDS =
        Collections.synchronizedMap(new IdentityHashMap<>());

    public enum State {
        UNFORMED, IDLE, RUNNING, STALLED, NEEDS_HEAT, NEEDS_KINETIC, NEEDS_SUN, PAUSED, NEEDS_COLD
    }

    private final MultiblockDef def;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    public final FluidTank fluidInA;
    public final FluidTank fluidInB;
    public final FluidTank fluidOutA;
    public final FluidTank fluidOutB;
    public final FluidTank fluidOutC;
    public final FluidTank fluidOutD;
    public final FluidTank maintenanceTank;
    public final ItemStackHandler catalystInv;
    public final FluidTank wasteTank;
    public final ItemStackHandler ashInv;

    private final IFluidHandler fluidInHandler;
    private final IFluidHandler fluidOutHandler;
    private final IFluidHandler wasteHandler;
    private final IItemHandler ashHandler;

    private boolean formed;
    private boolean scanRequested = true;
    private int missingCount;
    private int hatchMultiplier = 1;
    private int redstoneThrottle;
    private float progress;
    private int recipeTime;
    private boolean running;
    private boolean stalled;
    private boolean needsHeat;
    private boolean needsKinetic;
    private boolean lubricated;
    private boolean dirty;
    private boolean recheck = true;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private int parallelCount;
    private int parallelBonus;
    private boolean muffler;
    private int stalledTicks;
    private boolean recipeLockHatch;
    private int laggingCount;
    private boolean catalystBasket;
    private boolean economizer;
    private boolean ashTrap;
    private boolean needsSun;
    private boolean sunny;
    private boolean needsCold;
    /** Best Cold Plate level beside the controller or a Heat Input Hatch, cached on lazy tick (cold structures only). */
    private ColdLevel cold = ColdLevel.NONE;
    private int feederCount;
    private final List<BlockPos> feeders = new ArrayList<>();
    private int catalystCycles;
    private SmokestackDraft.Draft flue = SmokestackDraft.Draft.NONE;
    private final List<BlockPos> linkBuses = new ArrayList<>();
    private @Nullable ResourceLocation lockedRecipe;
    private String lockedLabel = "";
    private final List<BlockPos> heatFeeds = new ArrayList<>();
    private final List<BlockPos> linkedHatches = new ArrayList<>();
    private final List<BlockPos> kineticPorts = new ArrayList<>();
    private @Nullable GrandMultiblockRecipe lastRecipe;

    /** What the structure makes (a result stack or a fluid stand-in), picked with a Recipe Card or Fluid Marker. */
    private ItemStack choice = ItemStack.EMPTY;
    /** The last recipe that ran: what a supply hatch orders for when nothing is chosen. */
    private @Nullable ResourceLocation supplyRecipe;
    private final List<BlockPos> supplies = new ArrayList<>();
    private int supplyWait;

    public MultiblockControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MultiblockDef def) {
        super(type, pos, state);
        this.def = def;
        setLazyTickRate(20);
        int inSlots = def.storageOnly ? SILO_SLOTS : BASE_INPUT_SLOTS;
        int outSlots = def.storageOnly ? SILO_SLOTS : BASE_OUTPUT_SLOTS;
        inputInv = new ItemStackHandler(inSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                dirty = true;
                setChanged();
            }
        };
        outputInv = new ItemStackHandler(outSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        int cap = BASE_TANK * def.tier.tankFactor;
        fluidInA = tank(cap, true);
        fluidInB = tank(cap, true);
        fluidOutA = tank(cap, false);
        fluidOutB = tank(cap, false);
        fluidOutC = tank(cap, false);
        fluidOutD = tank(cap, false);
        maintenanceTank = tank(MAINTENANCE_TANK, false);
        catalystInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(CATALYSTS);
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        wasteTank = tank(WASTE_TANK, false);
        wasteHandler = new DrainOnlyHandler(wasteTank);
        ashInv = new ItemStackHandler(ASH_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        ashHandler = new OutputOnlyItemHandler(ashInv);
        sunny = !def.requiresSun();

        fluidInHandler = new CombinedFluidHandler(new FluidTank[]{fluidInA, fluidInB}, true, false);
        fluidOutHandler = new CombinedFluidHandler(outputTanks(), false, true);
    }

    private FluidTank tank(int capacity, boolean isInput) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                if (isInput)
                    recheck = true;
                dirty = true;
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public MultiblockDef def() {
        return def;
    }

    public boolean isFormed() {
        return formed;
    }

    public int missingCount() {
        return missingCount;
    }

    public int hatchMultiplier() {
        return hatchMultiplier;
    }

    public boolean isLubricated() {
        return lubricated;
    }

    public IItemHandler itemInputHandler() {
        return def.storageOnly ? inputInv : inputInv;
    }

    public IItemHandler itemOutputHandler() {
        return def.storageOnly ? inputInv : outputInv;
    }

    public IFluidHandler fluidInputHandler() {
        return fluidInHandler;
    }

    public IFluidHandler fluidOutputHandler() {
        return fluidOutHandler;
    }

    public IItemHandler catalystHandler() {
        return catalystInv;
    }

    public IItemHandler ashHandler() {
        return ashHandler;
    }

    public IFluidHandler wasteHandler() {
        return wasteHandler;
    }

    public IFluidHandler maintenanceFluidHandler() {
        return maintenanceTank;
    }

    public void requestScan() {
        scanRequested = true;
    }

    public void onRedstoneChanged(int signal) {
        if (this.redstoneThrottle != signal) {
            this.redstoneThrottle = Math.max(0, Math.min(15, signal));
            dirty = true;
            setChanged();
        }
    }

    public State state() {
        if (!formed)
            return State.UNFORMED;
        if (redstoneThrottle >= 15)
            return State.PAUSED;
        if (stalled)
            return State.STALLED;
        if (needsKinetic)
            return State.NEEDS_KINETIC;
        if (needsSun)
            return State.NEEDS_SUN;
        if (needsCold)
            return State.NEEDS_COLD;
        if (needsHeat)
            return State.NEEDS_HEAT;
        return running ? State.RUNNING : State.IDLE;
    }

    public int progressPercent() {
        if (!running || recipeTime <= 0)
            return 0;
        return Math.min(100, (int) (progress * 100f / recipeTime));
    }

    public int storageFillPercent() {
        int filled = 0;
        int total = inputInv.getSlots() * 64;
        for (int i = 0; i < inputInv.getSlots(); i++) {
            ItemStack s = inputInv.getStackInSlot(i);
            if (!s.isEmpty())
                filled += s.getCount();
        }
        return total == 0 ? 0 : Math.min(100, filled * 100 / total);
    }

    public int comparatorOutput() {
        if (!formed)
            return 0;
        if (stalled)
            return 15;
        if (def.storageOnly)
            return Math.min(15, storageFillPercent() * 15 / 100);
        if (!running)
            return 0;
        return Math.min(14, Math.max(1, progressPercent() * 14 / 100));
    }

    /** The Cryo Forge asks its Cold Plates for cold only while it has a recipe it can work on, so helium boils off only then. */
    @Override
    public ColdLevel coldDemand() {
        ColdLevel need = def.coldRequirement();
        if (need == ColdLevel.NONE || !formed || stalled || redstoneThrottle >= 15 || lastRecipe == null)
            return ColdLevel.NONE;
        return need;
    }

    @Override
    public HeatCondition heatDemand() {
        if (!formed || !def.needsHeat)
            return HeatCondition.NONE;
        return lastRecipe != null ? lastRecipe.heat() : HeatCondition.HEATED;
    }

    public void dropContents() {
        if (level == null || level.isClientSide)
            return;
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
        ItemHelper.dropContents(level, worldPosition, catalystInv);
        ItemHelper.dropContents(level, worldPosition, ashInv);
    }

    public void unlinkHatches() {
        if (level == null)
            return;
        for (BlockPos p : linkedHatches) {
            if (level.isLoaded(p)) {
                BlockEntity be = level.getBlockEntity(p);
                if (be instanceof MultiblockHatchBlockEntity h && worldPosition.equals(h.controllerPos()))
                    h.setController(null);
            }
        }
        for (BlockPos p : kineticPorts) {
            if (level.isLoaded(p)) {
                BlockEntity be = level.getBlockEntity(p);
                if (be instanceof KineticPortBlockEntity k && worldPosition.equals(k.controllerPos()))
                    k.setController(null);
            }
        }
        linkedHatches.clear();
        kineticPorts.clear();
    }

    private boolean isValidShellBlock(BlockState state, Block expectedWall) {
        Block b = state.getBlock();
        return b == expectedWall
            || b == GrandMultiblocks.WALLS.get("lagging_panel").get()
            || b instanceof MultiblockHatchBlock
            || b instanceof KineticPortBlock
            || b instanceof MultiblockControllerBlock && state == getBlockState();
    }

    public List<BlockPos> missingPositions(int limit) {
        List<BlockPos> out = new ArrayList<>();
        if (level == null)
            return out;
        Direction facing = getBlockState().getValue(MultiblockControllerBlock.FACING);
        Block wall = GrandMultiblocks.WALLS.get(def.wallId).get();
        for (BlockPos p : def.shellPositions(worldPosition, facing)) {
            if (!level.isLoaded(p) || !isValidShellBlock(level.getBlockState(p), wall)) {
                out.add(p);
                if (out.size() >= limit)
                    break;
            }
        }
        return out;
    }

    public void scanNow() {
        if (level == null || level.isClientSide)
            return;
        scanRequested = false;
        Direction facing = getBlockState().getValue(MultiblockControllerBlock.FACING);
        Block wall = GrandMultiblocks.WALLS.get(def.wallId).get();

        unlinkHatches();
        int missing = 0;
        int bestTier = 1;
        int maxRedstone = 0;
        List<BlockPos> foundHatches = new ArrayList<>();
        List<BlockPos> foundKinetic = new ArrayList<>();
        List<BlockPos> foundHeat = new ArrayList<>();
        int parallels = 0;
        int parallelRuns = 0;
        boolean foundMuffler = false;
        boolean foundLock = false;
        int lagging = 0;
        boolean foundCatalyst = false;
        boolean foundEconomizer = false;
        boolean foundAsh = false;
        List<BlockPos> foundFeeders = new ArrayList<>();
        List<BlockPos> foundLinks = new ArrayList<>();
        List<BlockPos> foundSupplies = new ArrayList<>();
        Block laggingBlock = GrandMultiblocks.WALLS.get("lagging_panel").get();

        for (BlockPos p : def.shellPositions(worldPosition, facing)) {
            if (!level.isLoaded(p)) {
                missing++;
                continue;
            }
            BlockState s = level.getBlockState(p);
            Block b = s.getBlock();
            if (b == wall) {
                continue;
            }
            if (b == laggingBlock) {
                lagging++;
                continue;
            }
            if (b instanceof MultiblockHatchBlock && level.getBlockEntity(p) instanceof MultiblockHatchBlockEntity h) {
                foundHatches.add(p);
                h.setController(worldPosition);
                bestTier = Math.max(bestTier, h.tier().multiplier);
                if (h.role.redstone)
                    maxRedstone = Math.max(maxRedstone, h.redstoneSignal());
                switch (h.role) {
                    case PARALLEL -> {
                        if (parallels < MAX_PARALLEL_HATCHES) {
                            parallels++;
                            parallelRuns += PARALLEL_RUNS_PER_TIER * h.tier().multiplier;
                        }
                    }
                    case MUFFLER -> foundMuffler = true;
                    case HEAT_INPUT -> foundHeat.add(p);
                    case RECIPE_LOCK -> foundLock = true;
                    case LINK_BUS -> foundLinks.add(p);
                    case ECONOMIZER -> foundEconomizer = true;
                    case ASH_TRAP -> foundAsh = true;
                    case AUTO_FEEDER -> foundFeeders.add(p);
                    case CATALYST -> foundCatalyst = true;
                    case SUPPLY, FLUID_SUPPLY, MAINTENANCE_BIN, DISPATCH -> foundSupplies.add(p);
                    default -> { }
                }
                continue;
            }
            if (b instanceof KineticPortBlock && level.getBlockEntity(p) instanceof KineticPortBlockEntity k) {
                foundKinetic.add(p);
                k.setController(worldPosition);
                bestTier = Math.max(bestTier, k.tier().multiplier);
                continue;
            }
            missing++;
        }

        boolean wasFormed = formed;
        formed = (missing == 0);
        missingCount = missing;
        hatchMultiplier = bestTier;
        redstoneThrottle = maxRedstone;
        linkedHatches.addAll(foundHatches);
        kineticPorts.addAll(foundKinetic);
        parallelCount = parallels;
        parallelBonus = parallelRuns;
        muffler = foundMuffler;
        recipeLockHatch = foundLock;
        laggingCount = Math.min(lagging, MAX_LAGGING_PANELS);
        catalystBasket = foundCatalyst;
        economizer = foundEconomizer;
        ashTrap = foundAsh;
        feeders.clear();
        feeders.addAll(foundFeeders);
        feederCount = feeders.size();
        linkBuses.clear();
        linkBuses.addAll(foundLinks);
        supplies.clear();
        supplies.addAll(foundSupplies);
        heatFeeds.clear();
        heatFeeds.addAll(foundHeat);

        if (formed) {
            int cap = BASE_TANK * def.tier.tankFactor * hatchMultiplier;
            fluidInA.setCapacity(cap);
            fluidInB.setCapacity(cap);
            fluidOutA.setCapacity(cap);
            fluidOutB.setCapacity(cap);
            fluidOutC.setCapacity(cap);
            fluidOutD.setCapacity(cap);
            wasteTank.setCapacity(WASTE_TANK * hatchMultiplier);
        }

        if (wasFormed != formed) {
            level.setBlock(worldPosition, getBlockState()
                .setValue(MultiblockControllerBlock.FORMED, formed)
                .setValue(MultiblockControllerBlock.ACTIVE, false), 3);
        }
        recheck = true;
        dirty = true;
        setChanged();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        if (scanRequested || !formed)
            scanNow();
        if (def.needsHeat)
            heat = readHeat();
        if (def.coldRequirement() != ColdLevel.NONE) {
            ColdLevel now = readCold();
            if (now != cold) {
                cold = now;
                dirty = true;
            }
        }
        if (def.requiresSun()) {
            boolean now = sunVisible();
            if (now != sunny) {
                sunny = now;
                dirty = true;
            }
        }
        if (formed) {
            updateFlue();
            if (!feeders.isEmpty())
                pullFeeders();
            if (!linkBuses.isEmpty())
                pushLinks();
            if (!supplies.isEmpty() && ++supplyWait >= FactorySupply.INTERVAL) {
                supplyWait = 0;
                driveSupply();
            }
        }
        if (dirty) {
            dirty = false;
            sendData();
        }
    }

    /** Cryo Forge: the best Cold Plate on the 6 sides of the controller and of every Heat Input Hatch (no area scan). */
    private ColdLevel readCold() {
        ColdLevel best = ColdLevel.around(level, worldPosition);
        for (BlockPos p : heatFeeds) {
            if (!level.isLoaded(p))
                continue;
            ColdLevel c = ColdLevel.around(level, p);
            if (c.ordinal() > best.ordinal())
                best = c;
        }
        return best;
    }

    /** Solar Salt Tower: daytime (the overworld sky) and nothing above the top of the shell. */
    private boolean sunVisible() {
        return level.isDay() && level.canSeeSky(worldPosition.above(def.height));
    }

    /**
     * Auto-Feeder Hatch: once a second pull items that one of this structure's recipes uses out of the inventories
     * (chests, barrels, another structure's output hatch) touching the hatch from outside the shell. Nothing is created.
     */
    private void pullFeeders() {
        List<GrandMultiblockRecipe> recipes = recipesFor(level.getRecipeManager(), def.id);
        if (recipes.isEmpty())
            return;
        Direction facing = getBlockState().getValue(MultiblockControllerBlock.FACING);
        Set<BlockPos> shell = new HashSet<>(def.shellPositions(worldPosition, facing));
        shell.add(worldPosition);
        for (BlockPos feeder : feeders) {
            if (!level.isLoaded(feeder) || !(level.getBlockEntity(feeder) instanceof MultiblockHatchBlockEntity hatch))
                continue;
            int budget = FEEDER_ITEMS_PER_TIER * hatch.tier().multiplier;
            for (Direction d : Direction.values()) {
                BlockPos from = feeder.relative(d);
                if (budget <= 0)
                    break;
                if (shell.contains(from) || !level.isLoaded(from))
                    continue;
                IItemHandler source = level.getCapability(Capabilities.ItemHandler.BLOCK, from, d.getOpposite());
                if (source == null)
                    continue;
                for (int slot = 0; slot < source.getSlots() && budget > 0; slot++) {
                    ItemStack peek = source.extractItem(slot, budget, true);
                    if (peek.isEmpty() || recipes.stream().noneMatch(r -> r.usesItem(peek)))
                        continue;
                    int room = peek.getCount() - ItemHandlerHelper.insertItemStacked(inputInv, peek.copy(), true).getCount();
                    if (room <= 0)
                        continue;
                    ItemStack moved = source.extractItem(slot, room, false);
                    if (moved.isEmpty())
                        continue;
                    ItemStack rest = ItemHandlerHelper.insertItemStacked(inputInv, moved, false);
                    budget -= moved.getCount() - rest.getCount();
                    if (!rest.isEmpty())
                        Block.popResource(level, from, rest);
                }
            }
        }
    }

    /** Ash Trap: a little Wood Ash from a run of a heated structure, into the extract-only buffer (full: the ash is lost). */
    private void trapAsh() {
        Item ash = BuiltInRegistries.ITEM.get(WOOD_ASH_ID);
        if (ash != net.minecraft.world.item.Items.AIR)
            ItemHandlerHelper.insertItemStacked(ashInv, new ItemStack(ash), false);
    }

    /** Flue Stack: the best Smokestack column standing on the top layer of the shell (compressed ones on a Blazesteel structure). */
    private void updateFlue() {
        SmokestackDraft.Draft now = SmokestackDraft.Draft.NONE;
        if (def.flueable()) {
            int top = worldPosition.getY() + def.height - 1;
            Direction facing = getBlockState().getValue(MultiblockControllerBlock.FACING);
            List<BlockPos> starts = new ArrayList<>();
            for (BlockPos p : def.shellPositions(worldPosition, facing)) {
                if (p.getY() == top)
                    starts.add(p.above());
            }
            now = SmokestackDraft.best(level, starts, def.tier == GrandTier.BLAZESTEEL);
        }
        if (now.pack() != flue.pack()) {
            flue = now;
            dirty = true;
            setChanged();
        }
    }

    /** Link Bus: once a second move outputs into the paired structure's inputs (items and fluids, rate per hatch tier). */
    private void pushLinks() {
        for (BlockPos busPos : linkBuses) {
            if (!(level.getBlockEntity(busPos) instanceof MultiblockHatchBlockEntity bus) || bus.linkTarget() == null)
                continue;
            BlockPos targetPos = bus.linkTarget();
            if (!level.isLoaded(targetPos) || !(level.getBlockEntity(targetPos) instanceof MultiblockHatchBlockEntity targetBus)
                    || targetBus.role != HatchRole.LINK_BUS)
                continue;
            MultiblockControllerBlockEntity other = targetBus.controller();
            if (other == null || other == this || !other.isFormed()
                    || SableCompat.distanceSqr(level, busPos, targetPos) > (double) LINK_RANGE * LINK_RANGE)
                continue;
            int mult = bus.tier().multiplier;
            int itemBudget = LINK_ITEMS_PER_TIER * mult;
            for (int slot = 0; slot < outputInv.getSlots() && itemBudget > 0; slot++) {
                ItemStack out = outputInv.extractItem(slot, itemBudget, true);
                if (out.isEmpty())
                    continue;
                int accepted = out.getCount() - ItemHandlerHelper.insertItemStacked(other.inputInv, out.copy(), true).getCount();
                if (accepted <= 0)
                    continue;
                ItemStack moved = outputInv.extractItem(slot, accepted, false);
                ItemHandlerHelper.insertItemStacked(other.inputInv, moved, false);
                itemBudget -= moved.getCount();
            }
            int fluidBudget = LINK_FLUID_PER_TIER * mult;
            for (FluidTank t : outputTanks()) {
                if (t.getFluid().isEmpty() || fluidBudget <= 0)
                    continue;
                FluidStack offer = t.drain(Math.min(fluidBudget, t.getFluidAmount()), IFluidHandler.FluidAction.SIMULATE);
                int accepted = other.fluidInputHandler().fill(offer, IFluidHandler.FluidAction.SIMULATE);
                if (accepted <= 0)
                    continue;
                FluidStack moved = t.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                other.fluidInputHandler().fill(moved, IFluidHandler.FluidAction.EXECUTE);
                fluidBudget -= moved.getAmount();
            }
        }
    }

    /** Supply, Fluid Supply, Maintenance Bin and Dispatch hatches: one round of ordering and packing. */
    private void driveSupply() {
        GrandMultiblockRecipe target = def.storageOnly ? null : supplyTarget();
        int runs = Math.max(4, Math.min(def.tier.batchFactor * hatchMultiplier + parallelBonus, 64 + 16 * parallelCount));
        for (BlockPos pos : supplies) {
            if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof MultiblockHatchBlockEntity hatch))
                continue;
            hatch.agePending(FactorySupply.INTERVAL);
            switch (hatch.role) {
                case SUPPLY -> FactorySupply.orderItems(hatch, inputInv, target, runs);
                case FLUID_SUPPLY -> FactorySupply.orderFluids(hatch, new FluidTank[]{fluidInA, fluidInB}, target, runs);
                case MAINTENANCE_BIN -> FactorySupply.orderMaintenance(hatch, maintenanceTank,
                    catalystBasket ? catalystInv : null);
                case DISPATCH -> FactorySupply.pack(level, hatch, outputInv);
                default -> { }
            }
        }
    }

    /** The chosen recipe, the locked one, or the last one that ran. */
    private @Nullable GrandMultiblockRecipe supplyTarget() {
        List<GrandMultiblockRecipe> all = recipesFor(level.getRecipeManager(), def.id);
        ResourceLocation wanted = recipeLockHatch && lockedRecipe != null ? lockedRecipe : supplyRecipe;
        GrandMultiblockRecipe fallback = null;
        for (GrandMultiblockRecipe recipe : all) {
            if (!choice.isEmpty() && !FactorySupply.produces(recipe, choice))
                continue;
            if (wanted != null && wanted.equals(RECIPE_IDS.get(recipe)))
                return recipe;
            if (fallback == null && !choice.isEmpty())
                fallback = recipe;
        }
        return fallback;
    }

    /** Recipe Card or Fluid Marker: only run (and supply) recipes that make this. */
    public void choose(ItemStack held, Player player) {
        ItemStack picked = held.is(PostalGauges.RECIPE_CARD_ITEM.get()) ? RecipeCardItem.result(held)
            : FluidStock.of(FluidStock.fluid(held));
        boolean known = !picked.isEmpty() && recipesFor(level.getRecipeManager(), def.id).stream()
            .anyMatch(r -> FactorySupply.produces(r, picked));
        if (!known) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.gm.supply.choice_unknown")
                .withStyle(ChatFormatting.RED), true);
            return;
        }
        choice = picked.copyWithCount(1);
        recheck = true;
        dirty = true;
        setChanged();
        player.displayClientMessage(Component.translatable("createevenmorerecipes.gm.supply.choice_set", choiceName())
            .withStyle(ChatFormatting.GREEN), true);
    }

    public void clearChoice() {
        choice = ItemStack.EMPTY;
        recheck = true;
        dirty = true;
        setChanged();
    }

    private Component choiceName() {
        return FluidStock.is(choice) ? FluidStock.fluid(choice).getHoverName() : choice.getHoverName();
    }

    /** The status of the first supply or dispatch hatch that lacks something, else null (Factory Floor Board). */
    public @Nullable Component supplyProblem() {
        for (BlockPos pos : supplies) {
            if (level != null && level.isLoaded(pos)
                    && level.getBlockEntity(pos) instanceof MultiblockHatchBlockEntity hatch
                    && hatch.status() == FactorySupply.Status.MISSING)
                return hatch.statusLine();
        }
        return null;
    }

    /** Combined speed factor of Flue Stack, Lagging Panels and the Catalyst Basket, never above {@link #ADDON_SPEED_CAP}. */
    private float addonSpeed() {
        float factor = (def.flueable() ? flue.heat() : 1f)
            * (1f + LAGGING_PER_PANEL * laggingCount)
            * (catalystActive() ? 1f + CATALYST_BONUS : 1f);
        return Math.min(ADDON_SPEED_CAP, factor);
    }

    private boolean catalystActive() {
        return catalystBasket && !catalystInv.getStackInSlot(0).isEmpty();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (scanRequested)
            scanNow();
        if (!formed || def.storageOnly)
            return;
        if (redstoneThrottle >= 15) {
            setRunning(false);
            return;
        }

        if (def.needsKinetic) {
            float speed = bestKineticSpeed();
            needsKinetic = speed < 8f;
            if (needsKinetic) {
                setRunning(false);
                return;
            }
        } else {
            needsKinetic = false;
        }
        if (def.requiresSun()) {
            needsSun = !sunny;
            if (needsSun) {
                setRunning(false);
                return;
            }
        }

        if (recheck || lastRecipe == null) {
            recheck = false;
            lastRecipe = findMatchingRecipe();
        }
        if (lastRecipe == null) {
            running = false;
            stalled = false;
            needsHeat = false;
            needsCold = false;
            progress = 0f;
            setRunning(false);
            return;
        }

        ResourceLocation current = RECIPE_IDS.get(lastRecipe);
        if (current != null)
            supplyRecipe = current;

        heat = readHeat();
        if (!lastRecipe.heatSatisfied(heat)) {
            needsHeat = true;
            setRunning(false);
            return;
        }
        needsHeat = false;

        ColdLevel coldNeed = def.coldRequirement();
        needsCold = coldNeed != ColdLevel.NONE && !cold.satisfies(coldNeed);
        if (needsCold) {
            setRunning(false);
            return;
        }

        if (!hasOutputSpace(lastRecipe)) {
            stalled = true;
            if (muffler && ++stalledTicks >= VENT_DELAY) {
                // Muffler Hatch: vent the gases that jam the output tanks so the structure never stalls for good.
                stalledTicks = 0;
                ventGases();
            }
            setRunning(false);
            return;
        }
        stalled = false;
        stalledTicks = 0;

        // Maintenance Lubricant boost (+25% speed when Lubricant is present)
        FluidStack maint = maintenanceTank.getFluid();
        lubricated = !maint.isEmpty() && maint.getAmount() >= 10;

        recipeTime = Math.max(10, lastRecipe.time());
        float speedMult = def.tier.speedFactor
            * (1f + (hatchMultiplier - 1) * 0.25f)
            * (lubricated ? 1.25f : 1f);
        if (def.needsKinetic)
            speedMult *= Math.min(4f, Math.max(0.5f, bestKineticSpeed() / 32f));
        if (redstoneThrottle > 0)
            speedMult *= Math.max(1f / 15f, (15 - redstoneThrottle) / 15f);
        if (parallelCount > 0)
            speedMult /= 1f + PARALLEL_SLOWDOWN * parallelCount;
        speedMult *= addonSpeed();

        progress += speedMult;
        running = true;
        setRunning(true);

        if (progress >= recipeTime) {
            progress -= recipeTime;
            completeRecipe(lastRecipe);
            if (catalystActive() && ++catalystCycles >= CATALYST_CYCLES) {
                catalystCycles = 0;
                catalystInv.extractItem(0, 1, false);
            }
            if (lubricated && level.getRandom().nextInt(4) == 0)
                maintenanceTank.drain(5, IFluidHandler.FluidAction.EXECUTE);
            recheck = true;
            dirty = true;
            setChanged();
        }
    }

    private void setRunning(boolean active) {
        BlockState state = getBlockState();
        if (state.hasProperty(MultiblockControllerBlock.ACTIVE)
                && state.getValue(MultiblockControllerBlock.ACTIVE) != active) {
            level.setBlock(worldPosition, state.setValue(MultiblockControllerBlock.ACTIVE, active), 3);
        }
    }

    private float bestKineticSpeed() {
        if (level == null)
            return 0f;
        float best = 0f;
        for (BlockPos p : kineticPorts) {
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof KineticPortBlockEntity k)
                best = Math.max(best, k.absSpeed());
        }
        return best;
    }

    private @Nullable GrandMultiblockRecipe findMatchingRecipe() {
        if (level == null)
            return null;
        List<GrandMultiblockRecipe> all = recipesFor(level.getRecipeManager(), def.id);
        if (recipeLockHatch && lockedRecipe != null) {
            for (GrandMultiblockRecipe recipe : all) {
                if (lockedRecipe.equals(RECIPE_IDS.get(recipe)))
                    return recipe.matches(inputInv, fluidInA.getFluid(), fluidInB.getFluid()) ? recipe : null;
            }
            clearRecipeLock(); // the recipe is gone (data pack reload)
        }
        for (GrandMultiblockRecipe recipe : all) {
            if ((choice.isEmpty() || FactorySupply.produces(recipe, choice))
                    && recipe.matches(inputInv, fluidInA.getFluid(), fluidInB.getFluid()))
                return recipe;
        }
        return null;
    }

    /** The best heat of the block under the controller and under every Heat Input Hatch. */
    private AutoclaveHeat readHeat() {
        AutoclaveHeat best = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        for (BlockPos p : heatFeeds) {
            if (!level.isLoaded(p))
                continue;
            AutoclaveHeat h = AutoclaveHeat.of(level.getBlockState(p.below()));
            if (h.ultra() && !best.ultra() || !best.ultra() && h.level().ordinal() > best.level().ordinal())
                best = h;
        }
        return best;
    }

    private void ventGases() {
        for (FluidTank t : outputTanks()) {
            if (!t.getFluid().isEmpty() && t.getFluid().getFluid().is(GASES))
                t.setFluid(FluidStack.EMPTY);
        }
        dirty = true;
        setChanged();
    }

    /** Recipe Lock Hatch, empty hand: pin the controller to the recipe it is working on right now. */
    public void lockToCurrentRecipe(Player player) {
        ResourceLocation id = lastRecipe == null ? null : RECIPE_IDS.get(lastRecipe);
        if (id == null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.gm.lock.nothing")
                .withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        lockedRecipe = id;
        lockedLabel = label(lastRecipe);
        recheck = true;
        dirty = true;
        setChanged();
        player.displayClientMessage(Component.translatable("createevenmorerecipes.gm.lock.set", lockedLabel)
            .withStyle(ChatFormatting.GREEN), true);
    }

    public void clearRecipeLock() {
        lockedRecipe = null;
        lockedLabel = "";
        recheck = true;
        dirty = true;
        setChanged();
    }

    /** Short name of what a recipe makes (first item or fluid result). */
    private static String label(GrandMultiblockRecipe recipe) {
        for (var out : recipe.getRollableResults()) {
            if (!out.getStack().isEmpty())
                return out.getStack().getHoverName().getString();
        }
        for (FluidStack f : recipe.getFluidResults()) {
            if (!f.isEmpty())
                return f.getHoverName().getString();
        }
        return "recipe";
    }

    private boolean hasOutputSpace(GrandMultiblockRecipe recipe) {
        for (var out : recipe.getRollableResults()) {
            ItemStack stack = out.getStack().copy();
            if (!stack.isEmpty() && !ItemHandlerHelper.insertItemStacked(outputInv, stack, true).isEmpty())
                return false;
        }
        return fillOutputs(recipe.getFluidResults(), IFluidHandler.FluidAction.SIMULATE);
    }

    private FluidTank[] outputTanks() {
        return new FluidTank[]{fluidOutA, fluidOutB, fluidOutC, fluidOutD};
    }

    /** Puts each result in the tank holding its fluid, else an empty one; false if any would not fit whole. */
    private boolean fillOutputs(List<FluidStack> results, IFluidHandler.FluidAction action) {
        FluidTank[] tanks = outputTanks();
        boolean[] taken = new boolean[tanks.length];
        for (FluidStack f : results) {
            if (f.isEmpty())
                continue;
            int slot = -1;
            for (int i = 0; i < tanks.length && slot < 0; i++)
                if (!taken[i] && FluidStack.isSameFluidSameComponents(tanks[i].getFluid(), f))
                    slot = i;
            for (int i = 0; i < tanks.length && slot < 0; i++)
                if (!taken[i] && tanks[i].isEmpty())
                    slot = i;
            if (slot < 0 || tanks[slot].fill(f, IFluidHandler.FluidAction.SIMULATE) < f.getAmount())
                return false;
            taken[slot] = true;
            if (action.execute())
                tanks[slot].fill(f.copy(), action);
        }
        return true;
    }

    private void completeRecipe(GrandMultiblockRecipe recipe) {
        // Parallel Hatches add runs and raise the cap (the cycle gets longer for each one, see PARALLEL_SLOWDOWN).
        int runs = Math.min(def.tier.batchFactor * hatchMultiplier + parallelBonus, 64 + 16 * parallelCount);
        int executed = 0;
        while (executed < runs && recipe.matches(inputInv, fluidInA.getFluid(), fluidInB.getFluid())
                && hasOutputSpace(recipe)) {
            recipe.consumeItems(inputInv);
            for (SizedFluidIngredient ing : recipe.fluidInputs()) {
                if (!fluidInA.getFluid().isEmpty() && ing.test(fluidInA.getFluid()))
                    fluidInA.drain(ing.amount(), IFluidHandler.FluidAction.EXECUTE);
                else if (!fluidInB.getFluid().isEmpty() && ing.test(fluidInB.getFluid()))
                    fluidInB.drain(ing.amount(), IFluidHandler.FluidAction.EXECUTE);
            }
            for (ItemStack rolled : recipe.rollResults(level.getRandom())) {
                if (!rolled.isEmpty())
                    ItemHandlerHelper.insertItemStacked(outputInv, rolled, false);
            }
            fillOutputs(recipe.getFluidResults(), IFluidHandler.FluidAction.EXECUTE);
            if (economizer && def.needsHeat) {
                var steam = BuiltInRegistries.FLUID.get(STEAM_ID);
                if (steam != Fluids.EMPTY)
                    wasteTank.fill(new FluidStack(steam, ECONOMIZER_STEAM_PER_RUN), IFluidHandler.FluidAction.EXECUTE);
            }
            if (ashTrap && def.needsHeat && level.getRandom().nextInt(ASH_ONE_IN) == 0)
                trapAsh();
            executed++;
        }
    }

    @SuppressWarnings("unchecked")
    public static List<GrandMultiblockRecipe> recipesFor(RecipeManager manager, String machineId) {
        if (manager != cachedManager) {
            cachedManager = manager;
            RECIPE_CACHE.clear();
            RECIPE_IDS.clear();
            RecipeType<GrandMultiblockRecipe> type = GrandMultiblocks.RECIPE_TYPE.getType();
            for (RecipeHolder<GrandMultiblockRecipe> holder : manager.getAllRecipesFor(type)) {
                GrandMultiblockRecipe r = holder.value();
                RECIPE_CACHE.computeIfAbsent(r.machine(), k -> new ArrayList<>()).add(r);
                RECIPE_IDS.put(r, holder.id());
            }
        }
        return RECIPE_CACHE.getOrDefault(machineId, List.of());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.literal(def.displayName).withStyle(def.tier.formatting)));
        tooltip.add(Component.literal("    Tier: " + def.tier.displayName + " (" + def.width + "x" + def.height + "x" + def.depth + ")")
            .withStyle(ChatFormatting.GRAY));
        if (!formed) {
            tooltip.add(Component.literal("    Status: UNFORMED (" + missingCount + " missing)")
                .withStyle(ChatFormatting.RED));
            ResourceLocation wallId = BuiltInRegistries.BLOCK.getKey(GrandMultiblocks.WALLS.get(def.wallId).get());
            tooltip.add(Component.literal("    Shell: " + wallId.getPath() + " or hatches/ports")
                .withStyle(ChatFormatting.DARK_GRAY));
            return true;
        }
        tooltip.add(Component.literal("    Status: " + state().name()
            + (running ? " (" + progressPercent() + "%)" : ""))
            .withStyle(stalled ? ChatFormatting.RED : running ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    Hatch Tier: " + hatchMultiplier + "x"
            + (lubricated ? "  | Lubricated (+25%)" : ""))
            .withStyle(ChatFormatting.AQUA));
        if (parallelCount > 0) {
            tooltip.add(Component.literal("    Parallel: +" + parallelBonus + " runs (" + parallelCount + " hatch"
                + (parallelCount > 1 ? "es" : "") + ", -" + Math.round(PARALLEL_SLOWDOWN * parallelCount * 100)
                + "% speed)").withStyle(ChatFormatting.AQUA));
        }
        if (muffler) {
            tooltip.add(Component.literal("    Muffler: vents jammed gas after " + VENT_DELAY / 20 + " s")
                .withStyle(ChatFormatting.AQUA));
        }
        if (def.flueable() && flue.segments() > 0) {
            flue.addGoggles(tooltip, true, false);
        }
        if (laggingCount > 0) {
            tooltip.add(Component.literal("    Lagging: " + laggingCount + " panel" + (laggingCount > 1 ? "s" : "")
                + " (+" + Math.round(LAGGING_PER_PANEL * laggingCount * 100) + "% speed)").withStyle(ChatFormatting.AQUA));
        }
        if (catalystBasket) {
            tooltip.add(Component.literal("    Catalyst: " + (catalystActive()
                ? catalystInv.getStackInSlot(0).getHoverName().getString() + " x" + catalystInv.getStackInSlot(0).getCount()
                    + " (+" + Math.round(CATALYST_BONUS * 100) + "% speed)"
                : "empty")).withStyle(catalystActive() ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        }
        if (economizer && def.needsHeat) {
            tooltip.add(Component.literal("    Economizer: " + wasteTank.getFluidAmount() + " / " + wasteTank.getCapacity()
                + " mB Steam").withStyle(ChatFormatting.AQUA));
        }
        if (ashTrap && def.needsHeat) {
            int ash = 0;
            for (int i = 0; i < ashInv.getSlots(); i++)
                ash += ashInv.getStackInSlot(i).getCount();
            tooltip.add(Component.literal("    Ash Trap: " + ash + " Wood Ash").withStyle(ChatFormatting.AQUA));
        }
        if (feederCount > 0) {
            tooltip.add(Component.literal("    Auto-Feeder: " + feederCount + " hatch" + (feederCount > 1 ? "es" : ""))
                .withStyle(ChatFormatting.AQUA));
        }
        if (def.coldRequirement() != ColdLevel.NONE) {
            boolean ok = cold.satisfies(def.coldRequirement());
            tooltip.add(Component.literal("    Cold: ").append(Component.translatable("createevenmorerecipes.cold." + cold.key()))
                .append(ok ? Component.empty() : Component.literal(" (needs ")
                    .append(Component.translatable("createevenmorerecipes.cold." + def.coldRequirement().key())).append(")"))
                .withStyle(ok ? ChatFormatting.AQUA : ChatFormatting.RED));
        }
        if (def.requiresSun()) {
            tooltip.add(Component.literal("    Sunlight: " + (sunny ? "open sky, daytime" : "needs open sky and daytime"))
                .withStyle(sunny ? ChatFormatting.YELLOW : ChatFormatting.RED));
        }
        if (!linkBuses.isEmpty()) {
            tooltip.add(Component.literal("    Link Bus: " + linkBuses.size() + " hatch" + (linkBuses.size() > 1 ? "es" : ""))
                .withStyle(ChatFormatting.AQUA));
        }
        if (def.needsHeat && !heatFeeds.isEmpty()) {
            tooltip.add(Component.literal("    Heat: " + heat.key() + " (Heat Input Hatch)")
                .withStyle(ChatFormatting.AQUA));
        }
        if (recipeLockHatch) {
            tooltip.add(Component.literal("    Recipe: " + (lockedRecipe == null ? "not locked" : "locked to " + lockedLabel))
                .withStyle(lockedRecipe == null ? ChatFormatting.GRAY : ChatFormatting.AQUA));
        }
        if (!choice.isEmpty()) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.gm.supply.makes",
                choiceName()).withStyle(ChatFormatting.AQUA)));
        }
        if (def.storageOnly) {
            tooltip.add(Component.literal("    Fill: " + storageFillPercent() + "%")
                .withStyle(ChatFormatting.YELLOW));
        }
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Formed", formed);
        tag.putInt("Missing", missingCount);
        tag.putInt("HatchMult", hatchMultiplier);
        tag.putInt("Throttle", redstoneThrottle);
        tag.putFloat("Progress", progress);
        tag.putInt("RecipeTime", recipeTime);
        tag.putBoolean("Running", running);
        tag.putBoolean("Stalled", stalled);
        tag.putBoolean("NeedsHeat", needsHeat);
        tag.putBoolean("NeedsKinetic", needsKinetic);
        tag.putBoolean("Lubricated", lubricated);
        tag.putInt("ParallelCount", parallelCount);
        tag.putInt("ParallelBonus", parallelBonus);
        tag.putBoolean("Muffler", muffler);
        tag.putBoolean("RecipeLockHatch", recipeLockHatch);
        tag.putInt("Lagging", laggingCount);
        tag.putBoolean("CatalystBasket", catalystBasket);
        tag.putBoolean("Economizer", economizer);
        tag.putBoolean("AshTrap", ashTrap);
        tag.putBoolean("NeedsSun", needsSun);
        tag.putBoolean("Sunny", sunny);
        tag.putBoolean("NeedsCold", needsCold);
        tag.putInt("Cold", cold.ordinal());
        tag.putInt("Feeders", feederCount);
        tag.put("AshInv", ashInv.serializeNBT(registries));
        tag.putInt("Flue", flue.pack());
        tag.put("CatalystInv", catalystInv.serializeNBT(registries));
        tag.put("WasteTank", wasteTank.writeToNBT(registries, new CompoundTag()));
        if (lockedRecipe != null) {
            tag.putString("LockedRecipe", lockedRecipe.toString());
            tag.putString("LockedLabel", lockedLabel);
        }
        if (!choice.isEmpty())
            tag.put("Choice", choice.save(registries));
        if (!clientPacket) {
            if (supplyRecipe != null)
                tag.putString("SupplyRecipe", supplyRecipe.toString());
            ListTag heatList = new ListTag();
            for (BlockPos p : heatFeeds)
                heatList.add(NbtUtils.writeBlockPos(p));
            tag.put("HeatFeeds", heatList);
            tag.putInt("CatalystCycles", catalystCycles);
            ListTag linkList = new ListTag();
            for (BlockPos p : linkBuses)
                linkList.add(NbtUtils.writeBlockPos(p));
            tag.put("LinkBuses", linkList);
            tag.put("InputInv", inputInv.serializeNBT(registries));
            tag.put("OutputInv", outputInv.serializeNBT(registries));
            tag.put("FluidInA", fluidInA.writeToNBT(registries, new CompoundTag()));
            tag.put("FluidInB", fluidInB.writeToNBT(registries, new CompoundTag()));
            tag.put("FluidOutA", fluidOutA.writeToNBT(registries, new CompoundTag()));
            tag.put("FluidOutB", fluidOutB.writeToNBT(registries, new CompoundTag()));
            tag.put("FluidOutC", fluidOutC.writeToNBT(registries, new CompoundTag()));
            tag.put("FluidOutD", fluidOutD.writeToNBT(registries, new CompoundTag()));
            tag.put("MaintTank", maintenanceTank.writeToNBT(registries, new CompoundTag()));
            ListTag hList = new ListTag();
            for (BlockPos p : linkedHatches)
                hList.add(NbtUtils.writeBlockPos(p));
            tag.put("Hatches", hList);
            ListTag kList = new ListTag();
            for (BlockPos p : kineticPorts)
                kList.add(NbtUtils.writeBlockPos(p));
            tag.put("KineticPorts", kList);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        formed = tag.getBoolean("Formed");
        missingCount = tag.getInt("Missing");
        hatchMultiplier = Math.max(1, tag.getInt("HatchMult"));
        redstoneThrottle = tag.getInt("Throttle");
        progress = tag.getFloat("Progress");
        recipeTime = tag.getInt("RecipeTime");
        running = tag.getBoolean("Running");
        stalled = tag.getBoolean("Stalled");
        needsHeat = tag.getBoolean("NeedsHeat");
        needsKinetic = tag.getBoolean("NeedsKinetic");
        lubricated = tag.getBoolean("Lubricated");
        parallelCount = tag.getInt("ParallelCount");
        parallelBonus = tag.getInt("ParallelBonus");
        muffler = tag.getBoolean("Muffler");
        recipeLockHatch = tag.getBoolean("RecipeLockHatch");
        laggingCount = tag.getInt("Lagging");
        catalystBasket = tag.getBoolean("CatalystBasket");
        economizer = tag.getBoolean("Economizer");
        ashTrap = tag.getBoolean("AshTrap");
        feederCount = tag.getInt("Feeders");
        needsSun = tag.getBoolean("NeedsSun");
        needsCold = tag.getBoolean("NeedsCold");
        cold = ColdLevel.byOrdinal(tag.getInt("Cold"));
        sunny = tag.contains("Sunny") ? tag.getBoolean("Sunny") : !def.requiresSun();
        ashInv.deserializeNBT(registries, tag.getCompound("AshInv"));
        flue = SmokestackDraft.Draft.unpack(tag.getInt("Flue"));
        catalystInv.deserializeNBT(registries, tag.getCompound("CatalystInv"));
        wasteTank.readFromNBT(registries, tag.getCompound("WasteTank"));
        lockedRecipe = tag.contains("LockedRecipe") ? ResourceLocation.tryParse(tag.getString("LockedRecipe")) : null;
        lockedLabel = lockedRecipe == null ? "" : tag.getString("LockedLabel");
        choice = tag.contains("Choice") ? ItemStack.parseOptional(registries, tag.getCompound("Choice")) : ItemStack.EMPTY;
        if (!clientPacket) {
            supplyRecipe = tag.contains("SupplyRecipe") ? ResourceLocation.tryParse(tag.getString("SupplyRecipe")) : null;
            heatFeeds.clear();
            for (Tag t : tag.getList("HeatFeeds", Tag.TAG_COMPOUND))
                NbtUtils.readBlockPos((CompoundTag) t, "").ifPresent(heatFeeds::add);
            catalystCycles = tag.getInt("CatalystCycles");
            linkBuses.clear();
            for (Tag t : tag.getList("LinkBuses", Tag.TAG_COMPOUND))
                NbtUtils.readBlockPos((CompoundTag) t, "").ifPresent(linkBuses::add);
            inputInv.deserializeNBT(registries, tag.getCompound("InputInv"));
            outputInv.deserializeNBT(registries, tag.getCompound("OutputInv"));
            fluidInA.readFromNBT(registries, tag.getCompound("FluidInA"));
            fluidInB.readFromNBT(registries, tag.getCompound("FluidInB"));
            fluidOutA.readFromNBT(registries, tag.getCompound("FluidOutA"));
            fluidOutB.readFromNBT(registries, tag.getCompound("FluidOutB"));
            fluidOutC.readFromNBT(registries, tag.getCompound("FluidOutC"));
            fluidOutD.readFromNBT(registries, tag.getCompound("FluidOutD"));
            maintenanceTank.readFromNBT(registries, tag.getCompound("MaintTank"));
            linkedHatches.clear();
            for (Tag t : tag.getList("Hatches", Tag.TAG_COMPOUND))
                NbtUtils.readBlockPos((CompoundTag) t, "").ifPresent(linkedHatches::add);
            kineticPorts.clear();
            for (Tag t : tag.getList("KineticPorts", Tag.TAG_COMPOUND))
                NbtUtils.readBlockPos((CompoundTag) t, "").ifPresent(kineticPorts::add);
        }
    }

    private record CombinedFluidHandler(FluidTank[] tanks, boolean allowFill, boolean allowDrain)
            implements IFluidHandler {

        @Override
        public int getTanks() {
            return tanks.length;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tanks[tank].getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tanks[tank].getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return allowFill;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!allowFill || resource.isEmpty())
                return 0;
            FluidStack rem = resource.copy();
            int total = 0;
            for (FluidTank t : tanks) {
                if (rem.isEmpty())
                    break;
                int filled = t.fill(rem, action);
                total += filled;
                rem.shrink(filled);
            }
            return total;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (!allowDrain || resource.isEmpty())
                return FluidStack.EMPTY;
            for (FluidTank t : tanks) {
                FluidStack drained = t.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (!allowDrain || maxDrain <= 0)
                return FluidStack.EMPTY;
            for (FluidTank t : tanks) {
                FluidStack drained = t.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }
    }
}
