package com.more_recipes.even_more_recipes.culinary.larder;

import java.util.List;

import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Ice Cream Churn: a Workshop machine (shaft from below) that only makes progress while a Cold Plate at CHILLED or colder
 * touches it (any side but the bottom, where the shaft is). Like the Distillation Column it is a {@link ColdDemander}, so the
 * plate drains its fluid only while a recipe is waiting. The cold is looked at every {@value #SCAN_INTERVAL} ticks (never per
 * tick); a recipe without cold makes no progress and consumes nothing ({@link State#NEEDS_HEAT}, worded "Needs a Cold Plate").
 */
public class ChilledStationBlockEntity extends WorkshopMachineBlockEntity<StandardProcessingRecipe<SingleRecipeInput>> implements ColdDemander {

    /** Ticks between two looks at the Cold Plates. */
    public static final int SCAN_INTERVAL = 10;

    private final Station station;
    private ColdLevel cold = ColdLevel.NONE;

    public ChilledStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station) {
        this(type, pos, state, station, false);
    }

    /** {@code compressed}: a Compressed twin (chat 5); a Supercompressed block builds this too and the tier is read from the block. */
    public ChilledStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station, boolean compressed) {
        super(type, pos, state, compressed, compressed ? station.layout.compressed() : station.layout);
        this.station = station;
    }

    /** The best Cold Plate beside the machine, as last looked at. */
    public ColdLevel cold() {
        return cold;
    }

    private boolean coldOk() {
        return currentRecipe == null || cold.satisfies(ColdLevel.CHILLED);
    }

    @Override
    public ColdLevel coldDemand() {
        return currentRecipe == null ? ColdLevel.NONE : ColdLevel.CHILLED;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return station.recipeType();
    }

    @Override
    protected List<RecipeHolder<StandardProcessingRecipe<SingleRecipeInput>>> recipes() {
        return Station.mostSpecificFirst(super.recipes());
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide && (level.getGameTime() + worldPosition.hashCode()) % SCAN_INTERVAL == 0)
            cold = ColdLevel.around(level, worldPosition, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP);
        super.tick();
    }

    /** No progress (and so nothing consumed) while the plate is missing. */
    @Override
    protected float workingSpeed() {
        return coldOk() ? super.workingSpeed() : 0;
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.NO_POWER && level != null && !level.isClientSide && getSpeed() != 0 && !coldOk())
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected MutableComponent needsHeatText() {
        return Component.translatable("createevenmorerecipes.kitchen.needs_cold");
    }

    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null || level.random.nextInt(6) != 0)
            return;
        level.addParticle(ParticleTypes.SNOWFLAKE, worldPosition.getX() + 0.3 + level.random.nextDouble() * 0.4,
            worldPosition.getY() + 0.9, worldPosition.getZ() + 0.3 + level.random.nextDouble() * 0.4, 0, 0.02, 0);
    }
}
