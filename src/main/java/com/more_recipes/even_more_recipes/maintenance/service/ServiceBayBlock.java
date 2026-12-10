package com.more_recipes.even_more_recipes.maintenance.service;

import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Service Bay (and Compressed Service Bay): a steel-cased station on a shaft ({@code AXIS}) that services every
 * machine of its kinetic network in range from its three fluid tanks and its buff item slots. Right-click with a
 * fluid container to fill it, with buff items or greases to load them.
 */
public class ServiceBayBlock extends RotatedPillarKineticBlock implements IBE<ServiceBayBlockEntity> {

    private final Supplier<BlockEntityType<? extends ServiceBayBlockEntity>> type;

    public ServiceBayBlock(Properties properties, Supplier<BlockEntityType<? extends ServiceBayBlockEntity>> type) {
        super(properties);
        this.type = type;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof ServiceBayBlockEntity bay))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (ServiceBayBlockEntity.isServiceItem(stack)) {
            if (!level.isClientSide) {
                ItemStack rest = ItemHandlerHelper.insertItemStacked(bay.items(), stack.copy(), false);
                if (!player.getAbilities().instabuild)
                    player.setItemInHand(hand, rest);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ServiceBayBlockEntity bay)
            for (int i = 0; i < bay.items().getSlots(); i++)
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), bay.items().getStackInSlot(i));
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    public Class<ServiceBayBlockEntity> getBlockEntityClass() {
        return ServiceBayBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ServiceBayBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
