package com.more_recipes.even_more_recipes.nature.genetics;

import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.nature.NatureMaterials;
import com.more_recipes.even_more_recipes.nature.farm.CropPlanterBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Seed Sorter and the Cross-breeder, one class with two modes (see {@link Genetics} for what vigor does).
 * <ul>
 * <li><b>Seed Sorter</b>: four input slots (seeds), four output slots. Each cycle ({@value #SORTER_TICKS} ticks at 16 RPM) it
 * sorts up to {@value #SORTER_BATCH} seeds (Compressed {@value #COMPRESSED_BATCH}, Supercompressed twice that): a plain seed (no vigor) has a
 * {@value #SORT_PERCENT}% chance to come out as a vigor 1 seed; every seed comes out, so the count never changes.</li>
 * <li><b>Cross-breeder</b>: slot 0 and 1 hold two seeds of the same item, slot 2 optionally a Royal Jelly. Each cycle
 * ({@value #BREEDER_TICKS} ticks at 16 RPM) consumes one of each parent and makes <b>two</b> children (never more) of the
 * higher parent vigor: 25% chance +1 (60% with Royal Jelly, which is used up), 10% chance -1 (none with Royal Jelly), at
 * most {@value Genetics#PLAIN_CAP} without Royal Jelly and {@value Genetics#MAX_VIGOR} with it.</li>
 * </ul>
 * Needs 8 RPM; speed is {@code |rpm| / 16} (Compressed x2, Supercompressed x3; 8 + 8 slots). Item handler: seeds (and jelly) in, everything from the output
 * out, never from below.
 */
public class GeneticsBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 4;
    public static final float MIN_RPM = 8;
    public static final int SORTER_TICKS = 20, BREEDER_TICKS = 160, SORTER_BATCH = 4, COMPRESSED_BATCH = 16, SORT_PERCENT = 10;
    public static final int IN = 4, OUT = 4;

    private final boolean breeder, compressed;
    private final CompressionTier tier;
    /** Slots per side: {@link #IN} / {@link #OUT} (twice as many when Supercompressed). */
    private final int in, out;
    private final ItemStackHandler input;
    private final ItemStackHandler output;
    private final IItemHandler outside = new Combined();
    private float progress;

    public GeneticsBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean breeder, boolean compressed) {
        super(type, pos, state);
        this.breeder = breeder;
        this.compressed = compressed;
        this.tier = WorkshopMachines.tierOf(compressed, state);
        this.in = tier.slots(IN);
        this.out = tier.slots(OUT);
        this.input = new ItemStackHandler(in) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (GeneticsBlockEntity.this.breeder)
                    return slot == 2 ? stack.is(NatureMaterials.ROYAL_JELLY.get()) : slot < 2 && CropPlanterBlockEntity.isSeed(stack);
                return CropPlanterBlockEntity.isSeed(stack);
            }
        };
        this.output = new ItemStackHandler(out) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    public boolean isBreeder() {
        return breeder;
    }

    public IItemHandler handler() {
        return outside;
    }

    public int progressPercent() {
        return (int) Math.min(100, progress * 100 / cycleTicks());
    }

    public int storedItems() {
        int count = 0;
        for (int i = 0; i < in; i++)
            count += input.getStackInSlot(i).getCount();
        for (int i = 0; i < out; i++)
            count += output.getStackInSlot(i).getCount();
        return count;
    }

    private int cycleTicks() {
        return breeder ? BREEDER_TICKS : SORTER_TICKS;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || Math.abs(getSpeed()) < MIN_RPM)
            return;
        progress += Math.abs(getSpeed()) / 16f * tier.speedFactor();
        if (progress < cycleTicks())
            return;
        boolean done = breeder ? breed() : sort();
        progress = done ? 0 : cycleTicks(); // a stalled machine waits at the end of its cycle
    }

    // ---- Seed Sorter -------------------------------------------------------------------------------------------------

    private boolean sort() {
        int budget = compressed ? tier.batch(COMPRESSED_BATCH) : SORTER_BATCH;
        boolean any = false;
        for (int slot = 0; slot < in && budget > 0; slot++) {
            while (budget > 0 && !input.getStackInSlot(slot).isEmpty()) {
                ItemStack seed = input.getStackInSlot(slot);
                int vigor = Genetics.vigorOf(seed);
                ItemStack result = Genetics.withVigor(seed.copyWithCount(1),
                    vigor == 0 && level.random.nextInt(100) < SORT_PERCENT ? 1 : vigor);
                if (!ItemHandlerHelper.insertItemStacked(output, result, true).isEmpty())
                    return any;
                ItemHandlerHelper.insertItemStacked(output, result, false);
                input.extractItem(slot, 1, false);
                budget--;
                any = true;
            }
        }
        return any;
    }

    // ---- Cross-breeder -----------------------------------------------------------------------------------------------

    private boolean breed() {
        ItemStack a = input.getStackInSlot(0), b = input.getStackInSlot(1);
        if (a.isEmpty() || b.isEmpty() || !a.is(b.getItem()))
            return false;
        boolean jelly = input.getStackInSlot(2).is(NatureMaterials.ROYAL_JELLY.get());
        int parent = Math.max(Genetics.vigorOf(a), Genetics.vigorOf(b));
        float roll = level.random.nextFloat();
        float up = jelly ? 0.6f : 0.25f, down = jelly ? 0 : 0.10f;
        int cap = jelly ? Genetics.MAX_VIGOR : Genetics.PLAIN_CAP;
        int child = parent;
        if (roll < up && parent < cap)
            child = parent + 1;
        else if (roll >= up && roll < up + down)
            child = Math.max(0, parent - 1);
        ItemStack kid = Genetics.withVigor(a.copyWithCount(2), child);
        if (!ItemHandlerHelper.insertItemStacked(output, kid, true).isEmpty())
            return false;
        ItemHandlerHelper.insertItemStacked(output, kid, false);
        input.extractItem(0, 1, false);
        input.extractItem(1, 1, false);
        if (jelly)
            input.extractItem(2, 1, false);
        return true;
    }

    // ---- Saving, goggles, handlers ----------------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        if (level == null)
            return;
        for (ItemStackHandler inv : List.of(input, output))
            for (int i = 0; i < inv.getSlots(); i++)
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, inv.getStackInSlot(i));
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Input", input.serializeNBT(registries));
        compound.put("Output", output.serializeNBT(registries));
        compound.putFloat("Progress", progress);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        input.deserializeNBT(registries, compound.getCompound("Input"));
        output.deserializeNBT(registries, compound.getCompound("Output"));
        progress = compound.getFloat("Progress");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tier.addGoggleLine(tooltip);
        boolean fast = Math.abs(getSpeed()) >= MIN_RPM;
        tooltip.add(Component.literal("    ").append(fast
            ? Component.translatable("createevenmorerecipes.nature.genetics.progress", (int) Math.min(100, progress * 100 / cycleTicks()))
            : Component.translatable("createevenmorerecipes.nature.farm.too_slow", (int) MIN_RPM))
            .withStyle(fast ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    /** Slots 0-3 are the input (insert only), 4-7 the output (extract only). */
    private class Combined implements IItemHandler {
        @Override
        public int getSlots() {
            return in + out;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < in ? input.getStackInSlot(slot) : output.getStackInSlot(slot - in);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < in ? input.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < in ? ItemStack.EMPTY : output.extractItem(slot - in, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < in && input.isItemValid(slot, stack);
        }
    }
}
