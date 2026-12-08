package com.more_recipes.even_more_recipes.workshop.machine;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Base block of a Workshop machine (see {@link WorkshopMachineBlockEntity}): turned by a shaft from below, like
 * Create's Millstone. An empty-handed click takes the output buffer (or, when it is empty, the inputs); items dropped
 * onto it are inserted through its item handler. Subclasses give the block entity class and type (pick the type by
 * {@link #isCompressed()}). Register it with {@code noOcclusion()} if its model has gaps.
 */
public abstract class WorkshopMachineBlock<BE extends WorkshopMachineBlockEntity<?>> extends KineticBlock implements IBE<BE> {

    private final boolean compressed;

    protected WorkshopMachineBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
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
        withBlockEntityDo(level, pos, machine -> {
            if (!takeAll(machine.outputInv, player))
                takeAll(machine.inputInv, player);
            machine.notifyUpdate();
        });
        return ItemInteractionResult.SUCCESS;
    }

    /** Moves an inventory into the player's; true if it held anything. */
    private static boolean takeAll(ItemStackHandler inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack inSlot = inv.getStackInSlot(slot);
            if (inSlot.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        super.updateEntityAfterFallOn(level, entity);
        if (entity.level().isClientSide || !(entity instanceof ItemEntity item) || !item.isAlive())
            return;
        BE machine = getBlockEntity(level, entity.blockPosition().below());
        if (machine == null)
            machine = getBlockEntity(level, entity.blockPosition());
        if (machine == null)
            return;
        ItemStack remainder = item.getItem().copy();
        for (int slot = 0; slot < machine.layout().inputSlots() && !remainder.isEmpty(); slot++)
            remainder = machine.itemHandler().insertItem(slot, remainder, false);
        if (remainder.isEmpty())
            item.discard();
        else if (remainder.getCount() < item.getItem().getCount())
            item.setItem(remainder);
    }

    /** Signal Tuning Crystal: a comparator reads the machine's progress (0 without the crystal). */
    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BE machine = getBlockEntity(level, pos);
        return machine == null ? 0 : machine.comparatorSignal();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
