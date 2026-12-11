package com.more_recipes.even_more_recipes.fluids2.brewing;

import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Brewing Kettle and the Carbonator: powered by a shaft from the top, because the burner that heats the Kettle sits
 * below. A click with an ingredient puts it in an input slot; an empty-handed click takes the output buffer (or, when it
 * is empty, the inputs). Subclassed by the Parallel / Routed master and lane blocks.
 */
public class KettleBlock extends KineticBlock implements IBE<KettleBlockEntity> {

    private final boolean compressed;
    private final Supplier<? extends BlockEntityType<? extends KettleBlockEntity>> type;

    public KettleBlock(Properties properties, boolean compressed,
                       Supplier<? extends BlockEntityType<? extends KettleBlockEntity>> type) {
        super(properties);
        this.compressed = compressed;
        this.type = type;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty()) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, kettle -> {
                if (!takeAll(kettle.outputInv, player))
                    takeAll(kettle.inputInv, player);
                kettle.notifyUpdate();
            });
            return ItemInteractionResult.SUCCESS;
        }
        KettleBlockEntity kettle = getBlockEntity(level, pos);
        if (kettle == null || !kettle.acceptsByHand(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack remainder = kettle.insertByHand(stack.copy());
        if (remainder.getCount() != stack.getCount() && !player.getAbilities().instabuild)
            player.setItemInHand(hand, remainder);
        return ItemInteractionResult.SUCCESS;
    }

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

    /** The burner below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, KettleBlockEntity::requestHeatScan);
    }

    @Override
    public Class<KettleBlockEntity> getBlockEntityClass() {
        return KettleBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends KettleBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
