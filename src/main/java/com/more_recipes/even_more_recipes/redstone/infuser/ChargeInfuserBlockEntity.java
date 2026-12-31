package com.more_recipes.even_more_recipes.redstone.infuser;

import java.util.List;

import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.recipe.ChargeInfusingRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Charge Infuser: one item in, one item out, turned by a shaft through its side. A recipe ({@code charge_infusing})
 * needs its {@code min_speed} RPM or the machine idles ("Too slow"); progress per tick is |RPM| / 128 (x lubrication,
 * x upgrades), so a recipe's {@code processing_time} is its length in ticks at 128 RPM. Items go in from the top and
 * the sides, out from below; the comparator reads the progress.
 * <p>
 * Tiers (R11) pass the layout, {@code compressed} flag and speed factor to the protected constructor: the layout sets
 * the batch size ({@link MachineLayout#maxRuns()}) and slots, {@code speedFactor} multiplies progress, and the stress
 * per RPM is the block's registered impact (times 8 when compressed).
 */
public class ChargeInfuserBlockEntity extends WorkshopMachineBlockEntity<ChargeInfusingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 32;
    /** The speed at which a recipe's {@code processing_time} is its length in ticks. */
    public static final float RECIPE_RPM = 128;
    /** One input slot and one output slot, one run per cycle. */
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 1);

    private final float speedFactor;
    private final IItemHandler fromAbove;
    private final IItemHandler fromBelow;
    private int lastSignal;

    public ChargeInfuserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, false, LAYOUT, 1);
    }

    public ChargeInfuserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed,
                                       MachineLayout layout, float speedFactor) {
        super(type, pos, state, compressed, layout);
        this.speedFactor = speedFactor;
        IItemHandler all = itemHandler();
        fromAbove = new View(all, 0, this.layout.inputSlots(), true, false);
        fromBelow = new View(all, this.layout.inputSlots(), this.layout.outputSlots(), false, true);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return RedstoneSynthesis.CHARGE_INFUSING;
    }

    /** A recipe's {@code processing_time} is in ticks at {@value #RECIPE_RPM} RPM; the base counts at 16. */
    @Override
    protected int processingTime(ChargeInfusingRecipe recipe) {
        return Math.round(recipe.time() * (RECIPE_RPM / REFERENCE_RPM));
    }

    @Override
    protected float speedMultiplier() {
        return super.speedMultiplier() * speedFactor;
    }

    /** The current recipe's own {@code min_speed}. */
    @Override
    public float requiredRpm() {
        return currentRecipe != null ? currentRecipe.minSpeed() : layout.minRpm();
    }

    // ---- Capabilities and signal ----------------------------------------------------------------------------------

    /** Items in from the top and the sides, out from below; no side (goggles, tools) sees everything. */
    public IItemHandler itemHandler(Direction side) {
        if (side == null)
            return itemHandler();
        return side == Direction.DOWN ? fromBelow : fromAbove;
    }

    /** Progress of the current run as 0 to 15 (0 while idle). */
    public int comparatorSignal() {
        return currentRecipe == null ? 0 : progressPercent() * 15 / 100;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        boolean working = state() == State.RUNNING;
        BlockState state = getBlockState();
        if (state.getValue(ChargeInfuserBlock.WORKING) != working)
            level.setBlock(worldPosition, state.setValue(ChargeInfuserBlock.WORKING, working), Block.UPDATE_CLIENTS);
        int signal = comparatorSignal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    // ---- Goggles and effects --------------------------------------------------------------------------------------

    /** Goggles: the base's name, status and stress, then speed against what the recipe needs. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (currentRecipe != null || clientState() != State.IDLE) {
            int speed = Math.round(Math.abs(getSpeed()));
            int needed = Math.round(requiredRpm());
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.charge_infuser.speed", speed, needed)
                .withStyle(speed >= needed ? ChatFormatting.GREEN : ChatFormatting.GOLD)));
        }
        return true;
    }

    /** Blue-white sparks arc off the coil while it works. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(5) != 0)
            return;
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.2 + random.nextDouble() * 0.6,
            worldPosition.getY() + 0.5 + random.nextDouble() * 0.3, worldPosition.getZ() + 0.2 + random.nextDouble() * 0.6,
            0, 0.02, 0);
    }

    /** A slice of the machine's item handler that only inserts or only extracts. */
    private record View(IItemHandler inner, int offset, int slots, boolean insert, boolean extract) implements IItemHandler {

        @Override
        public int getSlots() {
            return slots;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inner.getStackInSlot(offset + slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return insert ? inner.insertItem(offset + slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return extract ? inner.extractItem(offset + slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inner.getSlotLimit(offset + slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return insert && inner.isItemValid(offset + slot, stack);
        }
    }
}
