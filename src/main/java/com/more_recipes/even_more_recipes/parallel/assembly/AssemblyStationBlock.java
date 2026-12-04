package com.more_recipes.even_more_recipes.parallel.assembly;

import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * Assembly Station (see {@link AssemblyStationBlockEntity}). Powered by a shaft from below. An empty-handed click
 * takes the finished items; when there are none, it takes back the supplies, then the work in progress.
 */
public class AssemblyStationBlock extends KineticBlock implements IBE<AssemblyStationBlockEntity> {

    /** Parallel, Routed or Compressed; each has its own block entity type. */
    public final ParallelTier tier;

    public AssemblyStationBlock(Properties properties, ParallelTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, station -> {
            if (!giveAll(station.outputInv, player) && !giveAll(station.supplyInv, player))
                giveAll(station.workInv, player);
            station.clearDone();
        });
        return ItemInteractionResult.SUCCESS;
    }

    /** Moves everything in the inventory to the player; false if it was empty. */
    private static boolean giveAll(IItemHandlerModifiable inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack stack = inv.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(stack.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
    }

    /**
     * Routed and Compressed: a wrench opens a lane's route, the lane under the click on top (lanes are rows from north
     * to south), otherwise lane 1.
     */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (!tier.routed())
            return super.onWrenched(state, context);
        int lane = 0;
        if (context.getClickedFace() == Direction.UP && context.getLevel().getBlockEntity(context.getClickedPos()) instanceof AssemblyStationBlockEntity station) {
            double z = context.getClickLocation().z - context.getClickedPos().getZ();
            lane = Mth.clamp((int) (z * station.lanes), 0, station.lanes - 1);
        }
        return RoutedMachines.wrench(context, context.getClickedPos(), lane);
    }

    @Override
    public Class<AssemblyStationBlockEntity> getBlockEntityClass() {
        return AssemblyStationBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AssemblyStationBlockEntity> getBlockEntityType() {
        return tier.pick(ParallelMachines.ASSEMBLY_STATION_BE, ParallelMachines.ROUTED_ASSEMBLY_STATION_BE, ParallelMachines.COMPRESSED_ASSEMBLY_STATION_BE).get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
