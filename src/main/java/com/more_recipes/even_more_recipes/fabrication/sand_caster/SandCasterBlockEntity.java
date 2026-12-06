package com.more_recipes.even_more_recipes.fabrication.sand_caster;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Sand Caster: a kinetic foundry flask, turned by a shaft on top, that needs <b>Heated</b> (or hotter) directly
 * below (a Blaze Burner, Lava Heater, Heat Exchanger or Coke Firebox) or it makes no progress and consumes nothing
 * ({@link State#NEEDS_HEAT}). A 2000 mB fill-only tank takes the molten metal of a {@code sand_casting} recipe (molten
 * Cast Iron or Steel), two material slots take its items (planks for a pattern, an Andesite Alloy...), and a dedicated
 * <b>sand slot</b> takes {@code createevenmorerecipes:casting_sand}: every recipe uses 1 sand per cast, since the mould
 * is broken to get the parts out. A 6 slot buffer holds the parts.
 * <p>
 * The <b>filter</b> slot (on any side face) picks the product when inputs can make several; with an empty filter the
 * first matching recipe by id runs. It is a {@link HeatDemander}, so a Lava Heater or Coke Firebox burns only while
 * the Sand Caster has work. {@code processing_time} is in ticks at 16 RPM.
 */
public class SandCasterBlockEntity extends WorkshopMachineBlockEntity<SandCastingRecipe> implements HeatDemander {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 12;
    public static final int TANK_CAPACITY = 2000;
    /** Slots 0 and 1 take materials, slot 2 is the sand slot. */
    public static final int MATERIAL_SLOTS = 2;
    public static final int SAND_SLOT = 2;
    public static final int INPUT_SLOTS = 3;
    public static final MachineLayout LAYOUT = MachineLayout.items(INPUT_SLOTS, 6).withInputTank(TANK_CAPACITY);
    public static final int DEFAULT_CAST_TIME = 100;
    public static final ResourceLocation CASTING_SAND = ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "casting_sand");

    /** Recipes in the order the caster tries them (by id), for one recipe manager (shared by every Sand Caster). */
    private record Sorted(RecipeManager manager, List<RecipeHolder<SandCastingRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    // No initialisers: addBehaviours runs inside the super constructor.
    private FilteringBehaviour filtering;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;

    public SandCasterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return SandCasters.SAND_CASTING;
    }

    // ---- Sand slot ----------------------------------------------------------------------------------------------

    /** True for a stack of Casting Sand (looked up by id at use time: another stage registers the item). */
    public static boolean isCastingSand(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(CASTING_SAND);
    }

    /** The sand slot takes only Casting Sand, the material slots anything else a recipe uses. */
    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (isCastingSand(stack) != (slot == SAND_SLOT))
            return false;
        return super.canInsert(slot, stack);
    }

    /** Casting Sand in the sand slot. */
    public int sandCount() {
        return inputInv.getStackInSlot(SAND_SLOT).getCount();
    }

    // ---- Filter and recipes -------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // The shaft is on top and the heater below, so the slot goes on the side faces.
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side.getAxis().isHorizontal()))
            .forRecipes()
            .withCallback(filter -> filterChanged());
        behaviours.add(filtering);
        super.addBehaviours(behaviours);
    }

    /** A new filter: forget the current recipe and search again (re-storing a slot is what flags the inputs as changed). */
    private void filterChanged() {
        currentRecipe = null;
        progress = 0;
        if (inputInv != null && inputInv.getSlots() > 0)
            inputInv.setStackInSlot(0, inputInv.getStackInSlot(0));
    }

    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    @Override
    protected boolean matches(SandCastingRecipe recipe) {
        return makesFilter(recipe) && super.matches(recipe);
    }

    /** True if the filter is empty or the recipe's result passes it. */
    private boolean makesFilter(SandCastingRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        for (ProcessingOutput output : recipe.getRollableResults())
            if (filtering.test(output.getStack()))
                return true;
        return false;
    }

    /** The caster's recipes by id, so "the first match" is the same everywhere. */
    @Override
    protected List<RecipeHolder<SandCastingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<SandCastingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator.comparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    /** The heat under the caster as last scanned (synced to the client). */
    public AutoclaveHeat heat() {
        return heat;
    }

    /** True if the block below is Heated or hotter. */
    public boolean heated() {
        return heat.satisfies(HeatCondition.HEATED);
    }

    /** Asks for a new look at the heater below (a neighbour changed). Done on the next tick. */
    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    private void scanHeat() {
        AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        if (found.equals(heat))
            return;
        heat = found;
        markDirty();
    }

    /** A burning heater under the caster burns only while this says Heated: when there is something to cast and it turns. */
    @Override
    public HeatCondition heatDemand() {
        if (currentRecipe == null || stalled || Math.abs(getSpeed()) == 0)
            return HeatCondition.NONE;
        return HeatCondition.HEATED;
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        if (level != null && !level.isClientSide) {
            if (heatScanRequested) {
                heatScanRequested = false;
                scanHeat();
            }
            // A finished cycle that was waiting for room (or heat) must not complete while the heat is missing.
            if (!heated() && currentRecipe != null)
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    /** Normal speed on Heated, nothing without it. */
    @Override
    protected float speedMultiplier() {
        return heated() ? 1 : 0;
    }

    @Override
    protected int processingTime(SandCastingRecipe recipe) {
        int time = recipe.getProcessingDuration();
        return time > 0 ? time : DEFAULT_CAST_TIME;
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.RUNNING && level != null && !level.isClientSide && !heated())
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected MutableComponent needsHeatText() {
        return Component.translatable("createevenmorerecipes.sand_caster.needs_heat");
    }

    @Override
    protected void onRunsCompleted(SandCastingRecipe recipe, int runs) {
        if (level == null)
            return;
        level.playSound(null, worldPosition, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4f,
            0.7f + level.random.nextFloat() * 0.2f);
        level.playSound(null, worldPosition, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.6f,
            0.9f + level.random.nextFloat() * 0.2f);
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Sparks and a little smoke over the flask while it runs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(3) != 0)
            return;
        double x = worldPosition.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
        double z = worldPosition.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
        double y = worldPosition.getY() + 0.6;
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0, 0.03, 0);
        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    /** Goggles: the base's name, state, tank and stress, then the heat, the sand and what the filter is set to make. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.crucible.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())))
            .withStyle(heated() ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.sand_caster.sand", sandCount()))
            .withStyle(sandCount() > 0 ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY));
        ItemStack filter = filter();
        tooltip.add(Component.literal("    ").append(filter.isEmpty()
            ? Component.translatable("createevenmorerecipes.sand_caster.any").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.sand_caster.making", filter.getHoverName()).withStyle(ChatFormatting.AQUA)));
        return true;
    }
}
