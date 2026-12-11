package com.more_recipes.even_more_recipes.tacz.armory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.maintenance.CuttingMachine;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * One block entity for the six Armory machines ({@link ArmoryKind}): a Workshop-base machine (shaft from below, the Forge-Fold
 * Anvil's on top) with, depending on its kind, a tool slot after the material slots (Rifling Die / End Mill: not an
 * ingredient, any tier works every recipe, 1 durability per run), an input tank, and a Heated block below. Filter on the side
 * faces picks the product; with no filter the first matching recipe by id runs.
 */
public class ArmoryMachineBlockEntity extends WorkshopMachineBlockEntity<ArmoryRecipe> implements HeatDemander {
    public static final int DEFAULT_TIME = 100;

    /** Cutting kinds also take Maintenance's Cutting Fluid. */
    public static class Cutting extends ArmoryMachineBlockEntity implements CuttingMachine {
        public Cutting(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
            super(type, pos, state, compressed);
        }
    }

    private record Sorted(RecipeManager manager, List<RecipeHolder<ArmoryRecipe>> recipes) {}

    private static final Map<ArmoryKind, Sorted> SORTED = new EnumMap<>(ArmoryKind.class);

    // No initialisers: addBehaviours runs inside the super constructor.
    private FilteringBehaviour filtering;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;
    private ArmoryKind kind;

    public ArmoryMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, layout(kindOf(state), compressed));
        this.kind = kindOf(state);
    }

    private static ArmoryKind kindOf(BlockState state) {
        return ((ArmoryMachineBlock) state.getBlock()).kind();
    }

    public static MachineLayout layout(ArmoryKind kind, boolean compressed) {
        MachineLayout layout = MachineLayout.items(kind.materialSlots + (kind.hasTool() ? 1 : 0), kind.outputSlots);
        if (kind.tankMb > 0)
            layout = layout.withInputTank(kind.tankMb);
        return compressed ? layout.compressed() : layout;
    }

    public ArmoryKind kind() {
        return kind != null ? kind : kindOf(getBlockState());
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Armory.recipeType(kind());
    }

    // ---- Tool ---------------------------------------------------------------------------------------------------

    public int toolSlot() {
        return kind().materialSlots;
    }

    private TagKey<Item> toolTag() {
        return Armory.toolTag(kind());
    }

    public boolean hasTool() {
        return kind().hasTool() && !inputInv.getStackInSlot(toolSlot()).isEmpty();
    }

    // ---- Filter and recipes -------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side.getAxis().isHorizontal()))
            .forRecipes()
            .withCallback(filter -> filterChanged());
        behaviours.add(filtering);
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

    private boolean makesFilter(ArmoryRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        for (ProcessingOutput output : recipe.getRollableResults())
            if (filtering.test(output.getStack()))
                return true;
        return false;
    }

    /** A tool with uses left (tool kinds), the filter's product, and one run of the ingredients. */
    @Override
    protected boolean matches(ArmoryRecipe recipe) {
        if (kind().hasTool() && !hasTool())
            return false;
        return makesFilter(recipe) && super.matches(recipe);
    }

    /** The machine's recipes by id, so "the first match" is the same everywhere. */
    @Override
    protected List<RecipeHolder<ArmoryRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        ArmoryKind k = kind();
        Sorted cached;
        synchronized (SORTED) {
            cached = SORTED.get(k);
            if (cached == null || cached.manager() != manager) {
                List<RecipeHolder<ArmoryRecipe>> all = new ArrayList<>(super.recipes());
                all.sort(Comparator.comparing(holder -> holder.id().toString()));
                cached = new Sorted(manager, List.copyOf(all));
                SORTED.put(k, cached);
            }
        }
        return cached.recipes();
    }

    @Override
    protected int processingTime(ArmoryRecipe recipe) {
        int time = recipe.getProcessingDuration();
        return time > 0 ? time : DEFAULT_TIME;
    }

    // ---- Wear ---------------------------------------------------------------------------------------------------

    /** One run: its ingredients and 1 durability of the tool. */
    @Override
    protected List<ItemStack> consume(ArmoryRecipe recipe) {
        List<ItemStack> remainders = super.consume(recipe);
        if (kind().hasTool())
            wearTool();
        return remainders;
    }

    private void wearTool() {
        ItemStack worn = inputInv.getStackInSlot(toolSlot()).copy();
        if (worn.isEmpty() || !(level instanceof ServerLevel server))
            return;
        if (MachineBuffs.wearDamage(this, 1, level.random) <= 0)
            return; // Maintenance Cutting Fluid
        boolean[] broke = {false};
        worn.hurtAndBreak(1, server, null, item -> broke[0] = true);
        inputInv.setStackInSlot(toolSlot(), worn);
        if (broke[0]) {
            machineSound(SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.8f, 1f);
            FanAdvancements.awardNear(server, Vec3.atCenterOf(worldPosition), "tacz_armory/worn_tool");
        }
    }

    // ---- Slots --------------------------------------------------------------------------------------------------

    @Override
    protected int inputSlotLimit(int slot) {
        return kind().hasTool() && slot == toolSlot() ? 1 : 64;
    }

    /** The tool slot takes only tools of the kind; the material slots take what some recipe uses (never a tool). */
    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        if (kind().hasTool()) {
            if (slot == toolSlot())
                return stack.is(toolTag());
            if (stack.is(toolTag()))
                return false;
        }
        return super.canInsert(slot, stack);
    }

    // ---- Hand interaction ---------------------------------------------------------------------------------------

    /** True if the machine takes this item (a tool or a material). */
    public boolean accepts(ItemStack stack) {
        return (kind().hasTool() && canInsert(toolSlot(), stack)) || canInsert(0, stack);
    }

    public boolean hasTank() {
        return kind().tankMb > 0;
    }

    public void giveToolTo(Player player) {
        ItemStack tool = inputInv.getStackInSlot(toolSlot()).copy();
        inputInv.setStackInSlot(toolSlot(), ItemStack.EMPTY);
        player.getInventory().placeItemBackInInventory(tool);
        notifyUpdate();
    }

    /** Server: a click with the item in {@code hand}: a tool fits (the old one comes back), material fills the material slots. */
    public void insertFrom(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (kind().hasTool() && canInsert(toolSlot(), held)) {
            ItemStack old = inputInv.getStackInSlot(toolSlot()).copy();
            inputInv.setStackInSlot(toolSlot(), held.copyWithCount(1));
            if (!player.isCreative())
                held.shrink(1);
            if (!old.isEmpty())
                player.getInventory().placeItemBackInInventory(old);
        } else {
            ItemStack rest = held.copy();
            for (int slot = 0; slot < kind().materialSlots && !rest.isEmpty(); slot++)
                rest = itemHandler().insertItem(slot, rest, false);
            if (!player.isCreative())
                player.setItemInHand(hand, rest);
        }
        notifyUpdate();
    }

    /** Server: a click with a fluid container; true if it filled the tank. */
    public boolean fillFrom(Player player, InteractionHand hand) {
        IFluidHandler handler = fluidHandler(Direction.UP);
        return handler != null && FluidUtil.interactWithFluidHandler(player, hand, handler);
    }

    // ---- Heat (Forge-Fold Anvil) --------------------------------------------------------------------------------

    public AutoclaveHeat heat() {
        return heat;
    }

    /** True if no heat is needed, or the block below is Heated or hotter. */
    public boolean heated() {
        return !kind().needsHeat || heat.satisfies(HeatCondition.HEATED);
    }

    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    private void scanHeat() {
        AutoclaveHeat found = holdHeat(AutoclaveHeat.of(level.getBlockState(worldPosition.below())));
        if (found.equals(heat))
            return;
        heat = found;
        markDirty();
    }

    @Override
    public HeatCondition heatDemand() {
        if (!kind().needsHeat || currentRecipe == null || stalled || workingSpeed() == 0)
            return HeatCondition.NONE;
        return HeatCondition.HEATED;
    }

    @Override
    public void tick() {
        if (kind().needsHeat && level != null && !level.isClientSide) {
            if (heatScanRequested) {
                heatScanRequested = false;
                scanHeat();
            }
            if (!heated() && currentRecipe != null)
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    @Override
    protected float speedMultiplier() {
        return heated() ? 1 : 0;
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
        return Component.translatable("createevenmorerecipes.armory.needs_heat");
    }

    @Override
    protected void onRunsCompleted(ArmoryRecipe recipe, int runs) {
        if (level == null)
            return;
        switch (kind()) {
            case RIFLING_BENCH -> machineSound(SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.3f, 0.8f + level.random.nextFloat() * 0.2f);
            case RECEIVER_MILL -> machineSound(SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.35f, 1.3f + level.random.nextFloat() * 0.3f);
            case FURNITURE_PRESS -> machineSound(SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7f, 0.8f);
            case OPTICS_BENCH -> machineSound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.5f, 1.4f);
            case FILLING_STATION -> machineSound(SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.4f, 1.2f);
            case FORGE_FOLD_ANVIL -> machineSound(SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4f, 1.1f);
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
        double y = worldPosition.getY() + 0.6;
        switch (kind()) {
            case RIFLING_BENCH, RECEIVER_MILL -> level.addParticle(ParticleTypes.CRIT, x, y, z, 0, 0.05, 0);
            case FURNITURE_PRESS -> level.addParticle(ParticleTypes.COMPOSTER, x, y, z, 0, 0.03, 0);
            case OPTICS_BENCH -> level.addParticle(ParticleTypes.END_ROD, x, y, z, 0, 0.02, 0);
            case FILLING_STATION -> level.addParticle(ParticleTypes.DRIPPING_WATER, x, y, z, 0, 0, 0);
            case FORGE_FOLD_ANVIL -> {
                level.addParticle(ParticleTypes.SMOKE, x, y, z, 0, 0.03, 0);
                if (random.nextInt(3) == 0)
                    level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
            }
        }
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

    /** Goggles: the base's name, state, tank and stress, then the tool, the heat and the filter. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (kind().hasTool()) {
            ItemStack tool = inputInv.getStackInSlot(toolSlot());
            tooltip.add(Component.literal("    ").append(tool.isEmpty()
                ? Component.translatable("createevenmorerecipes.armory.no_tool").withStyle(ChatFormatting.GOLD)
                : Component.translatable("createevenmorerecipes.armory.tool", tool.getHoverName(),
                    tool.getMaxDamage() - tool.getDamageValue(), tool.getMaxDamage()).withStyle(ChatFormatting.AQUA)));
        }
        if (kind().needsHeat)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.crucible.heat",
                Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())))
                .withStyle(heated() ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        ItemStack filter = filter();
        tooltip.add(Component.literal("    ").append(filter.isEmpty()
            ? Component.translatable("createevenmorerecipes.armory.any").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.armory.making", filter.getHoverName()).withStyle(ChatFormatting.AQUA)));
        return true;
    }
}
