package com.more_recipes.even_more_recipes.fluids.tap;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.DrainOnlyHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Tree Tap's block entity. Every {@value #INTERVAL} ticks it looks at the log behind it: if a {@code tree_tapping}
 * recipe taps that log and the log belongs to a living tree ({@link #isLivingTree}), the pot gets the recipe's amount
 * (x1.5 in rain, with the half milli-bucket carried over). The pot is drain-only: pipes, buckets and clicks take
 * the sap out, nothing goes in.
 */
public class TreeTapBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 1000;
    /** Ticks between two draws. */
    public static final int INTERVAL = 200;
    /** Tree radius: leaves must be within this many blocks of the log column. */
    public static final int LEAF_RADIUS = 4;
    /** Leaf blocks (not player-placed) a tree needs. */
    public static final int MIN_LEAVES = 3;
    /** How far up and down the log column is followed. */
    private static final int MAX_COLUMN = 32;

    /** Why the tap is not (or is) giving sap, for goggles. */
    public enum Status { WORKING, NO_RECIPE, NO_TREE, FULL }

    public final FluidTank pot = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide)
                sendData();
        }
    };
    private final IFluidHandler handler = new DrainOnlyHandler(pot);

    private int timer;
    /** Half milli-buckets carried between cycles (rain gives x1.5 of an odd amount). */
    private int carry;
    private boolean raining;
    private Status status = Status.NO_TREE;

    public TreeTapBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public Status status() {
        return status;
    }

    private Direction facing() {
        return getBlockState().getValue(TreeTapBlock.FACING);
    }

    /** The log this tap is driven into. */
    public BlockPos logPos() {
        return worldPosition.relative(facing().getOpposite());
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (++timer < INTERVAL)
            return;
        timer = 0;
        cycle();
    }

    /** One draw. Package-private so a game test can run it. */
    void cycle() {
        BlockPos log = logPos();
        BlockState logState = level.getBlockState(log);
        TreeTapRecipe recipe = findRecipe(logState);
        Status old = status;
        boolean oldRain = raining;
        if (recipe == null) {
            status = Status.NO_RECIPE;
        } else if (!isLivingTree(level, log)) {
            status = Status.NO_TREE;
        } else {
            raining = rainOnTree(level, log);
            int twice = recipe.result().getAmount() * (raining ? 3 : 2) + carry;
            int amount = twice / 2;
            carry = twice % 2;
            FluidStack draw = recipe.result().copyWithAmount(amount);
            if (pot.fill(draw, IFluidHandler.FluidAction.SIMULATE) <= 0) {
                status = Status.FULL;
            } else {
                pot.fill(draw, IFluidHandler.FluidAction.EXECUTE);
                status = Status.WORKING;
            }
        }
        if (old != status || oldRain != raining) {
            setChanged();
            sendData();
        }
    }

    private @Nullable TreeTapRecipe findRecipe(BlockState log) {
        for (RecipeHolder<TreeTapRecipe> holder : level.getRecipeManager()
            .getAllRecipesFor(TreeTaps.TREE_TAPPING.<SingleRecipeInput, TreeTapRecipe>getType()))
            if (holder.value().taps(log))
                return holder.value();
        return null;
    }

    // ---- The tree ------------------------------------------------------------------------------------------------

    /**
     * True if the log belongs to a living tree: at least {@value #MIN_LEAVES} leaf blocks with {@code persistent=false}
     * within {@value #LEAF_RADIUS} blocks of the log column (the connected logs above and below it).
     */
    public static boolean isLivingTree(Level level, BlockPos log) {
        int[] span = columnSpan(level, log);
        int minY = log.getY() - span[0] - LEAF_RADIUS;
        int maxY = log.getY() + span[1] + LEAF_RADIUS;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int leaves = 0;
        for (int dx = -LEAF_RADIUS; dx <= LEAF_RADIUS; dx++)
            for (int dz = -LEAF_RADIUS; dz <= LEAF_RADIUS; dz++) {
                pos.set(log.getX() + dx, log.getY(), log.getZ() + dz);
                if (!level.hasChunkAt(pos))
                    continue;
                for (int y = minY; y <= maxY; y++) {
                    pos.setY(y);
                    BlockState state = level.getBlockState(pos);
                    if (state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT)
                        && !state.getValue(LeavesBlock.PERSISTENT) && ++leaves >= MIN_LEAVES)
                        return true;
                }
            }
        return false;
    }

    /** Logs below and above {@code log} that continue its column: {down, up}. */
    private static int[] columnSpan(Level level, BlockPos log) {
        int down = 0, up = 0;
        while (down < MAX_COLUMN && level.getBlockState(log.below(down + 1)).is(BlockTags.LOGS))
            down++;
        while (up < MAX_COLUMN && level.getBlockState(log.above(up + 1)).is(BlockTags.LOGS))
            up++;
        return new int[] {down, up};
    }

    /** Rain falling on the tree: raining here, with nothing but leaves over the top of the log column. */
    private static boolean rainOnTree(Level level, BlockPos log) {
        int[] span = columnSpan(level, log);
        BlockPos top = log.above(span[1]);
        if (!level.isRaining())
            return false;
        Biome biome = level.getBiome(top).value();
        if (biome.getPrecipitationAt(top) != Biome.Precipitation.RAIN)
            return false;
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, top.getX(), top.getZ()) <= top.getY() + 1;
    }

    // ---- Block entity plumbing -----------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Pot", pot.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Timer", timer);
        compound.putInt("Carry", carry);
        compound.putBoolean("Raining", raining);
        compound.putInt("Status", status.ordinal());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        pot.readFromNBT(registries, compound.getCompound("Pot"));
        timer = compound.getInt("Timer");
        carry = compound.getInt("Carry");
        raining = compound.getBoolean("Raining");
        Status[] all = Status.values();
        status = all[Math.max(0, Math.min(all.length - 1, compound.getInt("Status")))];
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles -------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        ChatFormatting colour = status == Status.WORKING ? ChatFormatting.GREEN : ChatFormatting.RED;
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.tree_tap.status",
            Component.translatable("createevenmorerecipes.tree_tap.status." + status.name().toLowerCase())
                .withStyle(colour))).withStyle(ChatFormatting.GRAY));
        if (status == Status.WORKING && raining)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.tree_tap.rain"))
                .withStyle(ChatFormatting.AQUA));
        containedFluidTooltip(tooltip, isPlayerSneaking, handler);
        return true;
    }
}
