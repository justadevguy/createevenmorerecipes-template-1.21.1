package com.more_recipes.even_more_recipes.workshop.honey;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.AllFluids;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Honey Extractor. Two jobs on one shaft:
 * <ul>
 * <li><b>Spinning</b> (the Workshop machine base): a Full Apiary Frame in an input slot is spun into honey, honeycomb
 * and the empty frame ({@code honey_extracting} recipes).</li>
 * <li><b>Remote harvesting</b>: every {@value #SCAN_INTERVAL} ticks while it turns at {@value #MIN_RPM} RPM or more it
 * looks for beehives and bee nests in a cube of {@link #reach()} blocks around it. A hive at honey level 5 is
 * harvested calmly (the honey level resets exactly like vanilla's smoked harvest, no bee is released or angered) for
 * {@value #HONEY_PER_HIVE} mB of honey and one honeycomb. Like every Workshop machine it stalls rather than waste: a
 * hive is only harvested when the honey, the comb and (for a framed hive) the Full Frame all fit. A framed hive's
 * frame comes out as a Full Apiary Frame, which goes into the input slots to be spun right here (or into the output
 * buffer when they are full). If the extractor holds empty Apiary Frames (input slots first, then the output buffer
 * where spun frames land) it slots one into every hive it just harvested, so the loop closes itself.</li>
 * </ul>
 * Hive positions are compared on the extractor's own level, so a Sable sub-level needs no conversion (everything is
 * in one frame).
 */
public class HoneyExtractorBlockEntity extends WorkshopMachineBlockEntity<HoneyExtractingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    /** 3 frame slots, 9 output slots, one 4000 mB honey tank; harvesting and spinning both need 8 RPM. */
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 9).withOutputTanks(1, 4000).withMinRpm(8);

    public static final int MIN_RPM = 8;
    /** Ticks between two scans for hives. */
    public static final int SCAN_INTERVAL = 40;
    /** mB of honey one harvested hive gives. */
    public static final int HONEY_PER_HIVE = 250;
    /** Reach in blocks: 2 + RPM / 64, up to 6. */
    public static final int BASE_REACH = 2;
    public static final int MAX_REACH = 6;
    /** Hives harvested per scan at most. */
    private static final int MAX_PER_SCAN = 4;
    private static final int HONEY_LEVEL_FULL = 5;

    private int scanCooldown;

    public HoneyExtractorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    /** Organic: the Verdant Tuning Crystal boosts its chanced outputs. */
    @Override
    protected boolean organic() {
        return true;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return HoneyExtractors.HONEY_EXTRACTING;
    }

    /** Empty frames go in the input too (the extractor hangs them in hives); everything else is the recipe's. */
    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        return stack.is(HoneyExtractors.APIARY_FRAME.get()) || super.canInsert(slot, stack);
    }

    /** How far, in blocks, the extractor reaches for hives at its current speed. */
    public int reach() {
        return Math.min(MAX_REACH, BASE_REACH + (int) (workingSpeed() / 64));
    }

    // ---- Remote harvesting ----------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || workingSpeed() < MIN_RPM)
            return;
        if (scanCooldown-- > 0)
            return;
        scanCooldown = SCAN_INTERVAL;
        harvestNearby();
    }

    private void harvestNearby() {
        int r = reach();
        int harvested = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = -r; dy <= r; dy++)
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!level.hasChunkAt(pos))
                        continue;
                    BlockState state = level.getBlockState(pos);
                    if (!(state.getBlock() instanceof BeehiveBlock) || !state.hasProperty(BeehiveBlock.HONEY_LEVEL)
                        || state.getValue(BeehiveBlock.HONEY_LEVEL) < HONEY_LEVEL_FULL)
                        continue;
                    if (harvest(pos.immutable(), state) && ++harvested >= MAX_PER_SCAN)
                        return;
                }
    }

    /** Harvests one hive if everything it gives fits; false if it doesn't (the hive keeps its honey). */
    private boolean harvest(BlockPos pos, BlockState state) {
        BeehiveBlockEntity hive = level.getBlockEntity(pos) instanceof BeehiveBlockEntity h ? h : null;
        boolean framed = hive != null && ApiaryFrames.hasFrame(hive);

        FluidTank tank = outputTanks.get(0);
        Fluid honeyFluid = AllFluids.HONEY.getSource();
        FluidStack honey = new FluidStack(honeyFluid, HONEY_PER_HIVE);
        if (tank.fill(honey, FluidAction.SIMULATE) < HONEY_PER_HIVE)
            return false;

        // Room check on copies: the comb (and, for a framed hive, the Full Frame: input slots first, else output).
        ItemStack comb = new ItemStack(Items.HONEYCOMB);
        ItemStack fullFrame = new ItemStack(HoneyExtractors.FULL_APIARY_FRAME.get());
        ItemStackHandler outTest = copyOf(outputInv);
        if (!ItemHandlerHelper.insertItemStacked(outTest, comb.copy(), false).isEmpty())
            return false;
        ItemStackHandler frameTarget = null;
        if (framed) {
            ItemStackHandler inTest = copyOf(inputInv);
            if (ItemHandlerHelper.insertItemStacked(inTest, fullFrame.copy(), false).isEmpty())
                frameTarget = inputInv;
            else if (ItemHandlerHelper.insertItemStacked(outTest, fullFrame.copy(), false).isEmpty())
                frameTarget = outputInv;
            else
                return false;
        }

        tank.fill(honey, FluidAction.EXECUTE);
        ItemHandlerHelper.insertItemStacked(outputInv, comb, false);
        if (framed) {
            ApiaryFrames.setFrame(hive, false);
            ItemHandlerHelper.insertItemStacked(frameTarget, fullFrame, false);
        }
        if (hive != null && takeEmptyFrame())
            ApiaryFrames.setFrame(hive, true);

        // Vanilla's smoked harvest: only the honey level resets, no bee is released.
        level.setBlock(pos, state.setValue(BeehiveBlock.HONEY_LEVEL, 0), 3);
        if (!isSilent())
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.2f);
        if (!isSilent() && level instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.FALLING_HONEY, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 8, .4, .4, .4, 0);
        markDirty();
        return true;
    }

    /** Takes one empty Apiary Frame from the input slots, else from the output buffer; false if there is none. */
    private boolean takeEmptyFrame() {
        for (ItemStackHandler inv : List.of(inputInv, outputInv))
            for (int slot = 0; slot < inv.getSlots(); slot++)
                if (inv.getStackInSlot(slot).is(HoneyExtractors.APIARY_FRAME.get())) {
                    inv.extractItem(slot, 1, false);
                    return true;
                }
        return false;
    }

    private static ItemStackHandler copyOf(ItemStackHandler source) {
        ItemStackHandler copy = new ItemStackHandler(source.getSlots());
        for (int slot = 0; slot < source.getSlots(); slot++)
            copy.setStackInSlot(slot, source.getStackInSlot(slot).copy());
        return copy;
    }

    // ---- Client -----------------------------------------------------------------------------------------------------

    /** Honey drips off the spigot while it spins. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(8) == 0)
            level.addParticle(ParticleTypes.DRIPPING_HONEY, worldPosition.getX() + 0.5, worldPosition.getY() + 0.3,
                worldPosition.getZ() + 0.97, 0, 0, 0);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean result = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.workshop.honey.reach",
            reach()).withStyle(ChatFormatting.GOLD)));
        return result;
    }
}
