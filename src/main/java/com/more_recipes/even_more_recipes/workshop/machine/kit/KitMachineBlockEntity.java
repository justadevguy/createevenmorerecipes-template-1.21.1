package com.more_recipes.even_more_recipes.workshop.machine.kit;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;

/** The block entity of every {@link MachineKit} machine. */
public class KitMachineBlockEntity extends WorkshopMachineBlockEntity<KitRecipe> implements HeatDemander {

    /** The heat below, for machines with {@link MachineLayout#withHeat}; always NONE for the others. */
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    /** The best Cold Plate around, for machines with {@link MachineLayout#withCold}. */
    private ColdLevel cold = ColdLevel.NONE;
    /** Client copy of what the running recipe lacks, for the status line. */
    private boolean needsUltra;
    private ColdLevel needsCold = ColdLevel.NONE;
    private boolean heatScanRequested = true;

    KitMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed, MachineLayout layout) {
        super(type, pos, state, compressed, layout);
    }

    /** Read from the block, because the base constructor may ask before our own fields are set. */
    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return ((KitMachineBlock) getBlockState().getBlock()).recipes();
    }

    void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    /** Whether the heat and cold here are enough for the recipe (row machines also ask for packaged goods). */
    boolean satisfied(KitRecipe recipe) {
        return recipe.heatSatisfied(heat) && cold.satisfies(recipe.cold());
    }

    private boolean heatOk() {
        return currentRecipe == null || !layout.heated() && !layout.cooled()
            || satisfied(currentRecipe);
    }

    @Override
    public void tick() {
        if ((layout.heated() || layout.cooled()) && level != null && !level.isClientSide) {
            if (heatScanRequested) {
                heatScanRequested = false;
                AutoclaveHeat found = layout.heated() ? holdHeat(AutoclaveHeat.of(level.getBlockState(worldPosition.below())))
                    : AutoclaveHeat.NONE;
                ColdLevel foundCold = layout.cooled() ? ColdLevel.around(level, worldPosition) : ColdLevel.NONE;
                if (!found.equals(heat) || foundCold != cold) {
                    heat = found;
                    cold = foundCold;
                    markDirty();
                }
            }
            if (!heatOk())
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    @Override
    protected float speedMultiplier() {
        return heatOk() ? super.speedMultiplier() : 0;
    }

    @Override
    public State state() {
        State state = super.state();
        return state == State.RUNNING && level != null && !level.isClientSide && !heatOk() ? State.NEEDS_HEAT : state;
    }

    /** Whether it is cold it waits for, not heat (for the Display Link). */
    public boolean needsCold() {
        return needsCold != ColdLevel.NONE;
    }

    @Override
    protected MutableComponent needsHeatText() {
        if (needsCold != ColdLevel.NONE)
            return Component.translatable("createevenmorerecipes.chiller.needs_cold",
                Component.translatable("createevenmorerecipes.cold." + needsCold.key()));
        return Component.translatable("createevenmorerecipes.gemworks." + (needsUltra ? "needs_ultra" : "needs_heat"));
    }

    @Override
    public HeatCondition heatDemand() {
        return !layout.heated() || currentRecipe == null || currentRecipe.ultra() || stalled || workingSpeed() < layout.minRpm() ? HeatCondition.NONE
            : currentRecipe.getRequiredHeat();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (layout.heated()) {
            compound.putInt("HeatLevel", heat.level().ordinal());
            compound.putBoolean("HeatUltra", heat.ultra());
        }
        if (layout.cooled())
            compound.putInt("Cold", cold.ordinal());
        if (clientPacket && currentRecipe != null && !heatOk()) {
            compound.putBoolean("NeedsUltra", currentRecipe.ultra());
            compound.putInt("NeedsCold", cold.satisfies(currentRecipe.cold()) ? 0 : currentRecipe.cold().ordinal());
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (layout.heated()) {
            HeatLevel[] levels = HeatLevel.values();
            heat = new AutoclaveHeat(levels[Math.clamp(compound.getInt("HeatLevel"), 0, levels.length - 1)], compound.getBoolean("HeatUltra"));
        }
        cold = ColdLevel.byOrdinal(compound.getInt("Cold"));
        heatScanRequested = true;
        needsUltra = compound.getBoolean("NeedsUltra");
        needsCold = ColdLevel.byOrdinal(compound.getInt("NeedsCold"));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (layout.heated())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.crucible.heat",
                Component.translatable("createevenmorerecipes.crucible.heat." + heat.key()))).withStyle(ChatFormatting.GRAY));
        if (layout.cooled())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.machine_kit.cold",
                Component.translatable("createevenmorerecipes.cold." + cold.key()))).withStyle(ChatFormatting.GRAY));
        return true;
    }
}
