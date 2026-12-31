package com.more_recipes.even_more_recipes.millworks.kitchen;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base of the Pressure Cooker and the Rendering Vat: a Workshop machine (shaft from below) whose recipes may ask for
 * heat. The shaft takes the block below, so the heat is read from the block against the machine's back (opposite of
 * {@code facing}) or the block above, with Create's Basin rule ({@link BasinBlockEntity#getHeatLevelOf}), whichever is
 * hotter. A recipe whose {@code heat_requirement} is not met makes no progress and consumes nothing
 * ({@link State#NEEDS_HEAT}); recipes without a requirement always run. Heat is looked at every 10 ticks.
 */
public abstract class HeatedKitchenBlockEntity<R extends ProcessingRecipe<SingleRecipeInput, ?>> extends WorkshopMachineBlockEntity<R> {

    /** Ticks between two looks at the heat sources. */
    public static final int HEAT_INTERVAL = 10;

    private HeatLevel heat = HeatLevel.NONE;

    protected HeatedKitchenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineLayout layout) {
        this(type, pos, state, layout, false);
    }

    /** {@code compressed}: the layout is the Compressed one (the Supercompressed tier is read from the block). */
    protected HeatedKitchenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineLayout layout, boolean compressed) {
        super(type, pos, state, compressed, layout);
    }

    /** The heat at the machine's back or above, as last looked at. */
    public HeatLevel heat() {
        return heat;
    }

    private boolean heatOk() {
        return currentRecipe == null || currentRecipe.getRequiredHeat().testBlazeBurner(heat);
    }

    private void scanHeat() {
        if (level == null)
            return;
        HeatLevel best = BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.above()));
        Direction facing = KitchenMachineBlock.facingOf(getBlockState());
        if (facing != null) {
            HeatLevel back = BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.relative(facing.getOpposite())));
            if (back.ordinal() > best.ordinal())
                best = back;
        }
        heat = best;
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide && (level.getGameTime() + worldPosition.hashCode()) % HEAT_INTERVAL == 0)
            scanHeat();
        super.tick();
    }

    /** No progress (and so nothing consumed) while the current recipe's heat is missing. */
    @Override
    protected float workingSpeed() {
        return heatOk() ? super.workingSpeed() : 0;
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.NO_POWER && level != null && !level.isClientSide && getSpeed() != 0 && !heatOk())
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected MutableComponent needsHeatText() {
        return Component.translatable("createevenmorerecipes.kitchen.needs_heat");
    }

    /** Puffs of {@code particle} over the open top while it runs. */
    protected void puff(ParticleOptions particle, int oneIn, double y) {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(oneIn) != 0)
            return;
        level.addParticle(particle, worldPosition.getX() + 0.3 + random.nextDouble() * 0.4, worldPosition.getY() + y,
            worldPosition.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.03, 0);
    }
}
