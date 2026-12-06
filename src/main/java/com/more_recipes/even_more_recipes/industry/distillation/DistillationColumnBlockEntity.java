package com.more_recipes.even_more_recipes.industry.distillation;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Distillation Column's base, the controller of the tower (recipe type {@code createevenmorerecipes:distilling}).
 * <p>
 * <b>Tower.</b> Distillation Segments stacked directly on the base are its levels, counted upward and stopping at the
 * first block that isn't a segment, at most {@value DistillingRecipe#MAX_LEVELS}. Fluid result k goes into segment
 * k's tank; a result whose level has no segment is simply not produced (a taller tower unlocks more outputs).
 * <p>
 * <b>Heat.</b> Not kinetic: the heat of the block below is read on lazy ticks and neighbour changes, as the Autoclave
 * does ({@link AutoclaveHeat}). A recipe whose {@code heat_requirement} isn't met never makes progress or consumes.
 * <p>
 * <b>Stall rule.</b> Progress is 1 per tick. A run completes only if every result that is produced fits (each fluid
 * in its segment's tank, the items in the {@value #OUTPUT_SLOTS}-slot buffer); otherwise it stalls at full progress
 * without consuming anything until there is room.
 * <p>
 * The input tank ({@value #TANK_CAPACITY} mB) is fill-only and takes only fluids some recipe uses (one that no recipe
 * takes anymore, e.g. after a reload, may be drained so it never jams); the item handler is extract-only.
 */
public class DistillationColumnBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int TANK_CAPACITY = 4000;
    public static final int OUTPUT_SLOTS = 9;

    public final FluidTank input = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            recheck = true;
            dirty = true;
            setChanged();
        }
    };
    public final ItemStackHandler outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            dirty = true;
            setChanged();
        }
    };
    private final IFluidHandler fluidHandler = new InputTank();
    private final IItemHandler itemHandler = new ExtractOnly();

    private int progress;
    private boolean stalled;
    private boolean running;
    private boolean needsHeat;
    private int levels;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    /** The active recipe's id (synced, so goggles can name it on the client). */
    private @Nullable ResourceLocation recipeId;
    private @Nullable DistillingRecipe recipe;
    private boolean dirty;
    private boolean scanRequested = true;
    private boolean recheck = true;

    public DistillationColumnBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(10);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    /** What the column is doing, for goggles. */
    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT }

    public State state() {
        if (recipeId == null)
            return State.IDLE;
        if (stalled)
            return State.STALLED;
        if (needsHeat)
            return State.NEEDS_HEAT;
        return running ? State.RUNNING : State.IDLE;
    }

    /** The number of segments in the tower (0-3), as last scanned. */
    public int levels() {
        return levels;
    }

    public AutoclaveHeat heat() {
        return heat;
    }

    public int progressPercent() {
        DistillingRecipe active = activeRecipe();
        return active == null ? 0 : Math.min(100, progress * 100 / active.time());
    }

    /** Asks for a new look at the burner below and the segments above (a neighbour changed). */
    public void requestScan() {
        scanRequested = true;
    }

    // ---- Tower and heat ---------------------------------------------------------------------------------------

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            scanRequested = true;
    }

    private void scan() {
        AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        if (!found.equals(heat)) {
            heat = found;
            recheck = true;
            markDirty();
        }
        int count = countLevels();
        if (count != levels) {
            levels = count;
            markDirty();
        }
    }

    /** Segments directly above the base, counted upward and stopping at the first non-segment. */
    private int countLevels() {
        int count = 0;
        while (count < DistillingRecipe.MAX_LEVELS
            && level.getBlockEntity(worldPosition.above(count + 1)) instanceof DistillationSegmentBlockEntity)
            count++;
        return count;
    }

    /** The tank of tower level k (1 = just above the base), or null if there is no segment there. */
    public @Nullable FluidTank levelTank(int k) {
        if (level == null || k < 1 || k > DistillingRecipe.MAX_LEVELS)
            return null;
        BlockEntity be = level.getBlockEntity(worldPosition.above(k));
        return be instanceof DistillationSegmentBlockEntity segment ? segment.tank() : null;
    }

    // ---- Processing -------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            clientTick();
            return;
        }
        if (scanRequested) {
            scanRequested = false;
            scan();
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        DistillingRecipe current = findRecipe();
        if (current == null) {
            setFlags(false, false, false);
            return;
        }
        if (!heat.satisfies(current.getRequiredHeat())) {
            setFlags(false, false, true);
            return;
        }
        int time = current.time();
        if (progress < time) {
            progress++;
            setFlags(false, true, false);
            if (progress < time)
                return;
        }
        if (complete(current)) {
            progress = 0;
            setFlags(false, true, false);
        } else {
            setFlags(true, false, false);
        }
    }

    /** Wisps of vapour from the top of the tower while it runs. */
    private void clientTick() {
        if (!running || level.getGameTime() % 8 != 0)
            return;
        var random = level.random;
        double x = worldPosition.getX() + 0.3 + random.nextDouble() * 0.4;
        double z = worldPosition.getZ() + 0.3 + random.nextDouble() * 0.4;
        level.addParticle(ParticleTypes.CLOUD, x, worldPosition.getY() + levels + 1.05, z, 0, 0.04, 0);
    }

    private void setFlags(boolean stalled, boolean running, boolean needsHeat) {
        if (this.stalled == stalled && this.running == running && this.needsHeat == needsHeat)
            return;
        this.stalled = stalled;
        this.running = running;
        this.needsHeat = needsHeat;
        markDirty();
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    private void setRecipe(@Nullable RecipeHolder<DistillingRecipe> holder) {
        DistillingRecipe value = holder == null ? null : holder.value();
        if (value == recipe)
            return;
        recipe = value;
        recipeId = holder == null ? null : holder.id();
        progress = 0;
        markDirty();
    }

    /**
     * The recipe the input tank satisfies, preferring one whose heat is met. Searches again only after the input or
     * the heat changed, or once the current recipe no longer matches.
     */
    private @Nullable DistillingRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (fluid.isEmpty()) {
            setRecipe(null);
            return null;
        }
        if (recipe != null && recipe.matches(fluid) && (!recheck || heat.satisfies(recipe.getRequiredHeat())))
            return recipe;
        if (recipe == null && !recheck)
            return null;
        recheck = false;
        RecipeHolder<DistillingRecipe> found = null;
        for (RecipeHolder<DistillingRecipe> holder : recipes()) {
            if (!holder.value().matches(fluid))
                continue;
            if (heat.satisfies(holder.value().getRequiredHeat())) {
                found = holder;
                break;
            }
            if (found == null)
                found = holder;
        }
        setRecipe(found);
        return recipe;
    }

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<DistillingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<DistillingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(Distillation.DISTILLING.<SingleRecipeInput, DistillingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** The active recipe on either side (the client resolves the synced id). */
    private @Nullable DistillingRecipe activeRecipe() {
        if (recipe != null || recipeId == null || level == null)
            return recipe;
        return level.getRecipeManager().byKey(recipeId)
            .map(holder -> holder.value() instanceof DistillingRecipe r ? r : null).orElse(null);
    }

    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<DistillingRecipe> holder : recipes())
            if (holder.value().takes(fluid))
                return true;
        return false;
    }

    /** Finishes one run if every produced result fits; returns whether it did. */
    private boolean complete(DistillingRecipe current) {
        int count = countLevels();
        if (count != levels) {
            levels = count;
            markDirty();
        }
        if (!current.matches(input.getFluid()))
            return false;
        List<FluidStack> results = current.getFluidResults();
        List<FluidTank> targets = new ArrayList<>();
        for (int k = 1; k <= results.size(); k++) {
            FluidStack result = results.get(k - 1);
            FluidTank tank = k <= count ? levelTank(k) : null;
            targets.add(tank);
            if (tank != null && tank.fill(result.copy(), IFluidHandler.FluidAction.SIMULATE) < result.getAmount())
                return false;
        }
        List<ItemStack> items = current.rollResults(level.random);
        if (!ProcessingOutputs.itemsFit(outputInv, items))
            return false;

        input.drain(current.input().amount(), IFluidHandler.FluidAction.EXECUTE);
        boolean topLevel = false;
        for (int k = 1; k <= results.size(); k++) {
            FluidTank tank = targets.get(k - 1);
            if (tank == null)
                continue;
            tank.fill(results.get(k - 1).copy(), IFluidHandler.FluidAction.EXECUTE);
            if (k == DistillingRecipe.MAX_LEVELS)
                topLevel = true;
        }
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        if (topLevel)
            Distillation.FULL_COLUMN_TRIGGER.get().triggerNear(level, worldPosition);
        markDirty();
        return true;
    }

    // ---- Block entity plumbing --------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Progress", progress);
        compound.putBoolean("Stalled", stalled);
        compound.putBoolean("Running", running);
        compound.putBoolean("NeedsHeat", needsHeat);
        compound.putInt("Levels", levels);
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        if (recipeId != null)
            compound.putString("Recipe", recipeId.toString());
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getInt("Progress");
        stalled = compound.getBoolean("Stalled");
        running = compound.getBoolean("Running");
        needsHeat = compound.getBoolean("NeedsHeat");
        levels = compound.getInt("Levels");
        HeatLevel[] heatLevels = HeatLevel.values();
        heat = new AutoclaveHeat(heatLevels[Math.max(0, Math.min(heatLevels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        ResourceLocation id = compound.contains("Recipe") ? ResourceLocation.tryParse(compound.getString("Recipe")) : null;
        if (clientPacket) {
            recipeId = id;
        } else {
            // The server finds the recipe again on its first tick; keep the progress if it is the same one.
            recipeId = null;
            recipe = null;
            pendingId = id;
        }
        input.readFromNBT(registries, compound.getCompound("Input"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        scanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    /** The recipe saved with the world: its progress is kept if the first search finds it again. */
    private @Nullable ResourceLocation pendingId;

    @Override
    public void onLoad() {
        super.onLoad();
        if (level == null || level.isClientSide || pendingId == null)
            return;
        int saved = progress;
        ResourceLocation id = pendingId;
        pendingId = null;
        level.getRecipeManager().byKey(id).ifPresent(holder -> {
            if (holder.value() instanceof DistillingRecipe r) {
                recipe = r;
                recipeId = id;
                progress = Math.min(saved, r.time());
            }
        });
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        DistillingRecipe active = activeRecipe();

        MutableComponent status = switch (state()) {
            case RUNNING -> Component.translatable("createevenmorerecipes.distillation.running", progressPercent())
                .withStyle(ChatFormatting.GREEN);
            case STALLED -> Component.translatable("createevenmorerecipes.distillation.stalled").withStyle(ChatFormatting.RED);
            case NEEDS_HEAT -> Component.translatable("createevenmorerecipes.distillation.needs_heat",
                active == null ? "" : CreateLang.translateDirect(active.getRequiredHeat().getTranslationKey()))
                .withStyle(ChatFormatting.RED);
            default -> Component.translatable("createevenmorerecipes.distillation.idle").withStyle(ChatFormatting.GRAY);
        };
        tooltip.add(line(status));

        if (active != null && !active.getFluidResults().isEmpty()) {
            MutableComponent products = Component.empty();
            List<FluidStack> results = active.getFluidResults();
            for (int i = 0; i < results.size(); i++) {
                if (i > 0)
                    products.append(", ");
                products.append(results.get(i).getHoverName());
            }
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.recipe",
                active.input().ingredient().getStacks().length == 0 ? Component.literal("?")
                    : active.input().ingredient().getStacks()[0].getHoverName(), products).withStyle(ChatFormatting.GRAY)));
            if (active.fullHeight() > levels)
                tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.too_short", active.fullHeight())
                    .withStyle(ChatFormatting.GOLD)));
        }

        tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.heat",
            Component.translatable("createevenmorerecipes.autoclave.heat." + heat.key())).withStyle(ChatFormatting.GRAY)));
        tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.levels", levels,
            DistillingRecipe.MAX_LEVELS).withStyle(ChatFormatting.GRAY)));

        tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.input", fluidText(input))
            .withStyle(ChatFormatting.GRAY)));
        for (int k = DistillingRecipe.MAX_LEVELS; k >= 1; k--) {
            FluidTank tank = levelTank(k);
            Component contents = tank == null || k > levels
                ? Component.translatable("createevenmorerecipes.distillation.no_segment").withStyle(ChatFormatting.DARK_GRAY)
                : fluidText(tank);
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.level", k, contents)
                .withStyle(ChatFormatting.GRAY)));
        }
        int stacks = 0;
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            if (!outputInv.getStackInSlot(slot).isEmpty())
                stacks++;
        if (stacks > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.items", stacks, OUTPUT_SLOTS)
                .withStyle(ChatFormatting.GRAY)));
        return true;
    }

    private static Component fluidText(FluidTank tank) {
        if (tank.isEmpty())
            return Component.translatable("createevenmorerecipes.distillation.empty", tank.getCapacity())
                .withStyle(ChatFormatting.DARK_GRAY);
        return Component.empty().append(tank.getFluid().getHoverName())
            .append(" " + tank.getFluidAmount() + " / " + tank.getCapacity() + " mB").withStyle(ChatFormatting.AQUA);
    }

    private static MutableComponent line(Component text) {
        return Component.literal("    ").append(text);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** One fill-only tank: only fluids some recipe takes (or more of what it already holds). */
    private class InputTank implements IFluidHandler {

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!input.isEmpty())
                return FluidStack.isSameFluidSameComponents(input.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        private boolean stuck() {
            return !input.isEmpty() && !isRecipeFluid(input.getFluid());
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return input.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return input.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return accepts(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return accepts(resource) ? input.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return stuck() ? input.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return stuck() ? input.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }

    /** The item results: extract only. */
    private class ExtractOnly implements IItemHandler {
        @Override
        public int getSlots() {
            return outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return outputInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return outputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return outputInv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}
