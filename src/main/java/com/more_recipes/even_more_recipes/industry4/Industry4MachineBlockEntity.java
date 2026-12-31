package com.more_recipes.even_more_recipes.industry4;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.oilworks.vacuum.VacuumPumpBlockEntity;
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
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * One block entity for every Industry IV machine ({@link Industry4Kind}): a Workshop-base machine with, depending on its
 * kind, an input tank, a heater below (each recipe's {@code heat_requirement}; the shaft is then on top), a Vacuum Pump
 * beside it, and a product filter. Recipes are searched in id order from a per-kind cache, so "the first match" is the
 * same everywhere. Heat and vacuum are rescanned on lazy ticks and neighbour changes only; without them the machine sits
 * in {@code NEEDS_HEAT}: no progress and nothing consumed.
 */
public class Industry4MachineBlockEntity extends WorkshopMachineBlockEntity<Industry4Recipe> implements HeatDemander, ColdDemander {

    private record Sorted(RecipeManager manager, List<RecipeHolder<Industry4Recipe>> recipes) {}

    private static final Map<Industry4Kind, Sorted> SORTED = new EnumMap<>(Industry4Kind.class);

    // No initialisers: addBehaviours runs inside the super constructor.
    private FilteringBehaviour filtering;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean vacuum;
    /** The best Cold Plate on the 6 sides, cached (server; synced for the goggles). */
    private ColdLevel cold = ColdLevel.NONE;
    private boolean scanRequested = true;
    private Industry4Kind kind;

    public Industry4MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, layout(kindOf(state), compressed));
        this.kind = kindOf(state);
    }

    private static Industry4Kind kindOf(BlockState state) {
        return ((Industry4MachineBlock) state.getBlock()).kind();
    }

    public static MachineLayout layout(Industry4Kind kind, boolean compressed) {
        MachineLayout layout = MachineLayout.items(kind.inputSlots, kind.outputSlots).withMaxRuns(kind.maxRuns);
        if (kind.tankMb > 0)
            layout = layout.withInputTank(kind.tankMb);
        return compressed ? layout.compressed() : layout;
    }

    public Industry4Kind kind() {
        return kind != null ? kind : kindOf(getBlockState());
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Industry4.recipeType(kind());
    }

    // ---- Filter and recipes -------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        if (kind().filter) {
            filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side.getAxis().isHorizontal()))
                .forRecipes()
                .withCallback(filter -> filterChanged());
            behaviours.add(filtering);
        }
        super.addBehaviours(behaviours);
    }

    /** A new filter: forget the current recipe and search again (re-storing a slot flags the inputs as changed). */
    private void filterChanged() {
        currentRecipe = null;
        progress = 0;
        if (inputInv != null && inputInv.getSlots() > 0)
            inputInv.setStackInSlot(0, inputInv.getStackInSlot(0));
    }

    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    private boolean makesFilter(Industry4Recipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        for (ProcessingOutput output : recipe.getRollableResults())
            if (filtering.test(output.getStack()))
                return true;
        return false;
    }

    @Override
    protected boolean matches(Industry4Recipe recipe) {
        return makesFilter(recipe) && super.matches(recipe);
    }

    /** The kind's recipes by id, cached per recipe manager (the slot and tank checks walk this list too). */
    @Override
    protected List<RecipeHolder<Industry4Recipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Industry4Kind k = kind();
        Sorted cached;
        synchronized (SORTED) {
            cached = SORTED.get(k);
            if (cached == null || cached.manager() != manager) {
                List<RecipeHolder<Industry4Recipe>> all = new ArrayList<>(super.recipes());
                all.sort(Comparator.comparing(holder -> holder.id().toString()));
                cached = new Sorted(manager, List.copyOf(all));
                SORTED.put(k, cached);
            }
        }
        return cached.recipes();
    }

    // ---- Hand interaction ---------------------------------------------------------------------------------------

    /** True if the machine takes this item into its input slots. */
    public boolean accepts(ItemStack stack) {
        return canInsert(0, stack);
    }

    /** Server: a click with material fills the input slots. */
    public void insertFrom(Player player, InteractionHand hand) {
        ItemStack rest = player.getItemInHand(hand).copy();
        for (int slot = 0; slot < kind().inputSlots && !rest.isEmpty(); slot++)
            rest = itemHandler().insertItem(slot, rest, false);
        if (!player.isCreative())
            player.setItemInHand(hand, rest);
        notifyUpdate();
    }

    /** Server: a click with a fluid container; true if it filled the tank. */
    public boolean fillFrom(Player player, InteractionHand hand) {
        IFluidHandler handler = fluidHandler(Direction.UP);
        return handler != null && FluidUtil.interactWithFluidHandler(player, hand, handler);
    }

    // ---- Heat and vacuum ----------------------------------------------------------------------------------------

    public AutoclaveHeat heat() {
        return heat;
    }

    public boolean hasVacuum() {
        return vacuum;
    }

    /** The heat the current recipe needs (none on kinds without a heater, or while idle). */
    public HeatCondition requiredHeat() {
        return !kind().heated || currentRecipe == null ? HeatCondition.NONE : currentRecipe.getRequiredHeat();
    }

    /** True if the current recipe's heat is there (always, on kinds without a heater). */
    public boolean heated() {
        HeatCondition needed = requiredHeat();
        return needed == HeatCondition.NONE || heat.satisfies(needed);
    }

    /** The Cold Plate level beside the machine, as last scanned (always NONE on kinds without a cold need). */
    public ColdLevel cold() {
        return cold;
    }

    /** True if the kind's cold is there (always, on kinds without a cold need). */
    public boolean coldMet() {
        return cold.satisfies(kind().cold);
    }

    /** The cold the kind needs while it has a recipe running or waiting; idle, stalled or no cold need: NONE. */
    @Override
    public ColdLevel coldDemand() {
        if (!kind().needsCold() || currentRecipe == null || stalled || workingSpeed() == 0)
            return ColdLevel.NONE;
        return kind().cold;
    }

    /** True if the heat, the cold and, on a vacuum kind, a running Vacuum Pump are there. */
    public boolean ready() {
        return heated() && coldMet() && (!kind().vacuum || vacuum);
    }

    public void requestScan() {
        scanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        scanRequested = true;
    }

    private void scan() {
        Industry4Kind k = kind();
        boolean changed = false;
        if (k.heated) {
            AutoclaveHeat found = holdHeat(AutoclaveHeat.of(level.getBlockState(worldPosition.below())));
            if (!found.equals(heat)) {
                heat = found;
                changed = true;
            }
        }
        if (k.needsCold()) {
            ColdLevel found = ColdLevel.around(level, worldPosition);
            if (found != cold) {
                cold = found;
                changed = true;
            }
        }
        if (k.vacuum) {
            boolean found = false;
            for (Direction side : Direction.Plane.HORIZONTAL)
                if (level.getBlockEntity(worldPosition.relative(side)) instanceof VacuumPumpBlockEntity pump && pump.isRunning()) {
                    found = true;
                    break;
                }
            if (found != vacuum) {
                vacuum = found;
                changed = true;
            }
        }
        if (changed)
            markDirty();
    }

    @Override
    public HeatCondition heatDemand() {
        if (!kind().heated || currentRecipe == null || stalled || workingSpeed() == 0)
            return HeatCondition.NONE;
        return currentRecipe.getRequiredHeat();
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide && (kind().heated || kind().vacuum || kind().needsCold())) {
            if (scanRequested) {
                scanRequested = false;
                scan();
            }
            // Never finish a run without the heat or vacuum, even one that was full before they went away.
            if (!ready() && currentRecipe != null)
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    @Override
    protected float speedMultiplier() {
        return ready() ? super.speedMultiplier() : 0;
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.RUNNING && level != null && !level.isClientSide && !ready())
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected MutableComponent needsHeatText() {
        if (!coldMet())
            return Component.translatable("createevenmorerecipes.industry4.needs_cold",
                Component.translatable("createevenmorerecipes.cold." + kind().cold.key()));
        if (kind().vacuum && !vacuum)
            return Component.translatable("createevenmorerecipes.industry4.needs_vacuum");
        return Component.translatable("createevenmorerecipes.industry4.needs_heat",
            Component.translatable("createevenmorerecipes.industry4.heat." + requiredHeat().getSerializedName()));
    }

    @Override
    protected void onRunsCompleted(Industry4Recipe recipe, int runs) {
        if (level == null)
            return;
        float pitch = 0.9f + level.random.nextFloat() * 0.2f;
        switch (kind()) {
            case VACUUM_ARC_REMELTER -> machineSound(SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.3f, 1.6f);
            case CEMENTATION_FURNACE -> machineSound(SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.8f, pitch);
            case QUENCH_TEMPER_LINE -> machineSound(SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4f, pitch);
            case RAIL_MILL -> machineSound(SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.25f, 0.7f * pitch);
            case REBAR_MILL -> machineSound(SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.2f, 0.9f * pitch);
            case SPRING_COILER -> machineSound(SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.6f, pitch);
            case EDGE_GRINDER -> machineSound(SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.4f, pitch);
            case WIRE_ROPE_WALK -> machineSound(SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.5f, 0.8f * pitch);
            case CASE_HARDENING_BATH -> machineSound(SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.3f, 0.8f * pitch);
            case GUN_BARREL_DRILL -> machineSound(SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.3f, 0.6f * pitch);
            case CORE_OVEN -> machineSound(SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.6f, 1.1f * pitch);
            case SAND_RECLAIMER -> machineSound(SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.6f, pitch);
            case PATTERN_SHOP_BENCH -> machineSound(SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.5f, 1.2f * pitch);
            case CASTING_CONVEYOR -> machineSound(SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.4f, 0.9f * pitch);
            case BELT_GRINDER -> machineSound(SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.4f, 1.3f * pitch);
            case DRILL_PRESS -> machineSound(SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.3f, 0.5f * pitch);
            case CRYOGENIC_TREATER -> machineSound(SoundEvents.POWDER_SNOW_BREAK, SoundSource.BLOCKS, 0.6f, 0.8f * pitch);
            case SUPERCONDUCTOR_WINDER -> machineSound(SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.25f, 1.9f);
            case FREEZE_DRYER -> machineSound(SoundEvents.POWDER_SNOW_STEP, SoundSource.BLOCKS, 0.5f, 1.2f * pitch);
            case CRYO_SHATTER_MILL -> machineSound(SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.5f, 1.3f * pitch);
            case FLASH_FREEZER -> machineSound(SoundEvents.POWDER_SNOW_PLACE, SoundSource.BLOCKS, 0.6f, 1.1f * pitch);
            case CRYO_CRYSTALLIZER -> machineSound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.5f, 1.4f * pitch);
            case VACUUM_DEPOSITION_CHAMBER -> machineSound(SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.2f, 1.2f);
            default -> {}
        }
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(3) != 0)
            return;
        double x = worldPosition.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
        double z = worldPosition.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
        double y = worldPosition.getY() + 0.7;
        switch (kind()) {
            case VACUUM_ARC_REMELTER -> level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0, 0.02, 0);
            case CEMENTATION_FURNACE -> {
                level.addParticle(ParticleTypes.SMOKE, x, y + 0.3, z, 0, 0.03, 0);
                if (random.nextInt(4) == 0)
                    level.addParticle(ParticleTypes.FLAME, x, y - 0.2, z, 0, 0.01, 0);
            }
            case QUENCH_TEMPER_LINE -> level.addParticle(ParticleTypes.CLOUD, x, y + 0.3, z, 0, 0.05, 0);
            case RAIL_MILL, REBAR_MILL, SPRING_COILER -> level.addParticle(ParticleTypes.CRIT, x, y - 0.1, z, 0, 0.05, 0);
            case EDGE_GRINDER, GUN_BARREL_DRILL -> level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y - 0.1, z,
                (random.nextDouble() - 0.5) * 0.1, 0.04, (random.nextDouble() - 0.5) * 0.1);
            case WIRE_ROPE_WALK -> {
                if (random.nextInt(3) == 0)
                    level.addParticle(ParticleTypes.CRIT, x, y - 0.1, z, 0, 0.02, 0);
            }
            case CASE_HARDENING_BATH -> level.addParticle(ParticleTypes.SMOKE, x, y + 0.2, z, 0, 0.03, 0);
            case CORE_OVEN -> level.addParticle(ParticleTypes.SMOKE, x, y + 0.3, z, 0, 0.03, 0);
            case SAND_RECLAIMER -> level.addParticle(ParticleTypes.CLOUD, x, y - 0.1, z, 0, 0.02, 0);
            case PATTERN_SHOP_BENCH -> level.addParticle(ParticleTypes.CRIT, x, y - 0.1, z, 0, 0.03, 0);
            case CASTING_CONVEYOR -> {
                if (random.nextInt(2) == 0)
                    level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
            }
            case BELT_GRINDER, DRILL_PRESS -> level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y - 0.1, z,
                (random.nextDouble() - 0.5) * 0.1, 0.04, (random.nextDouble() - 0.5) * 0.1);
            case CRYOGENIC_TREATER, FREEZE_DRYER, FLASH_FREEZER -> level.addParticle(ParticleTypes.SNOWFLAKE, x, y + 0.2, z, 0, 0.02, 0);
            case SUPERCONDUCTOR_WINDER, VACUUM_DEPOSITION_CHAMBER -> level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0, 0.03, 0);
            case CRYO_CRYSTALLIZER -> level.addParticle(ParticleTypes.END_ROD, x, y, z, 0, 0.01, 0);
            case CRYO_SHATTER_MILL -> level.addParticle(ParticleTypes.ITEM_SNOWBALL, x, y - 0.1, z,
                (random.nextDouble() - 0.5) * 0.1, 0.04, (random.nextDouble() - 0.5) * 0.1);
            default -> {}
        }
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        compound.putBoolean("Vacuum", vacuum);
        compound.putInt("Cold", cold.ordinal());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        vacuum = compound.getBoolean("Vacuum");
        cold = ColdLevel.byOrdinal(compound.getInt("Cold"));
        scanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    /** Goggles: the base's name, state, tanks and stress, then the heat, the vacuum and the filter. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        Industry4Kind k = kind();
        if (k.heated)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.crucible.heat",
                Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())))
                .withStyle(heated() ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        if (k.needsCold())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.industry4.cold",
                Component.translatable("createevenmorerecipes.cold." + cold.key()),
                Component.translatable("createevenmorerecipes.cold." + k.cold.key())))
                .withStyle(coldMet() ? ChatFormatting.AQUA : ChatFormatting.GOLD));
        if (k.vacuum)
            tooltip.add(Component.literal("    ").append(Component.translatable(vacuum
                ? "createevenmorerecipes.industry4.vacuum_on" : "createevenmorerecipes.industry4.needs_vacuum"))
                .withStyle(vacuum ? ChatFormatting.AQUA : ChatFormatting.GOLD));
        if (k.filter) {
            ItemStack filter = filter();
            tooltip.add(Component.literal("    ").append(filter.isEmpty()
                ? Component.translatable("createevenmorerecipes.armory.any").withStyle(ChatFormatting.GRAY)
                : Component.translatable("createevenmorerecipes.armory.making", filter.getHoverName()).withStyle(ChatFormatting.AQUA)));
        }
        return true;
    }
}
