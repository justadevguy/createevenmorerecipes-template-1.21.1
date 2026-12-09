package com.more_recipes.even_more_recipes.fluids.evaporation;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Evaporation Pan: a shallow bronze pan, five sixteenths high. {@link #SALT} (0 to 2) is the thickness of the salt
 * layer, kept up to date by the block entity from what is in the output slots. A bucket or tank fills it with a recipe
 * fluid or takes the syrup; an empty hand takes the salt.
 */
public class EvaporationPanBlock extends Block implements IBE<EvaporationPanBlockEntity> {

    public static final IntegerProperty SALT = IntegerProperty.create("salt", 0, 2);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 5, 16);

    public EvaporationPanBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(SALT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SALT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty()) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, pan -> {
                ItemStackHandler inv = pan.outputInv;
                for (int slot = 0; slot < inv.getSlots(); slot++) {
                    ItemStack inSlot = inv.getStackInSlot(slot);
                    if (inSlot.isEmpty())
                        continue;
                    player.getInventory().placeItemBackInInventory(inSlot.copy());
                    inv.setStackInSlot(slot, ItemStack.EMPTY);
                }
            });
            return ItemInteractionResult.SUCCESS;
        }
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<EvaporationPanBlockEntity> getBlockEntityClass() {
        return EvaporationPanBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EvaporationPanBlockEntity> getBlockEntityType() {
        return EvaporationPans.PAN.type().get();
    }
}
