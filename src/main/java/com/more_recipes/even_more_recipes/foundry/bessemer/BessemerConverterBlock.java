package com.more_recipes.even_more_recipes.foundry.bessemer;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Bessemer Converter: a pear-shaped vessel on trunnions. FACING is the side the vessel tips towards when it pours
 * (the trunnions run along the perpendicular horizontal axis). Right-click with a Refractory Lining to reline it, with
 * a flux to fill the flux slot, empty-handed to take the outputs.
 */
public class BessemerConverterBlock extends Block implements IBE<BessemerConverterBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public BessemerConverterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Pours towards the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        RefractoryLiningItem liningItem = stack.getItem() instanceof RefractoryLiningItem item ? item : null;
        boolean lining = liningItem != null;
        boolean flux = stack.is(BessemerConverters.FLUX);
        if (!lining && !flux)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level.getBlockEntity(pos) instanceof BessemerConverterBlockEntity converter))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (lining) {
            if (converter.lining() >= liningItem.blows())
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!level.isClientSide) {
                converter.reline(liningItem.blows());
                if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                    com.more_recipes.even_more_recipes.foundry.FoundryAdvancements.BESSEMER_RELINE.get().trigger(serverPlayer);
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
                SoundType sound = SoundType.STONE;
                level.playSound(null, pos, sound.getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS,
                    (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        // Flux by hand into the flux slot.
        ItemStack held = stack;
        ItemStack left = ItemHandlerHelper.insertItem(converter.fluxInv, held.copy(), true);
        if (left.getCount() == held.getCount())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack remaining = ItemHandlerHelper.insertItem(converter.fluxInv, held.copy(), false);
            if (!player.getAbilities().instabuild)
                stack.setCount(remaining.getCount());
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Empty-handed: take everything in the output slots. */
    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                                   BlockHitResult hitResult) {
        if (level.isClientSide)
            return net.minecraft.world.InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, converter -> {
            ItemStackHandler inv = converter.outputInv;
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack inSlot = inv.getStackInSlot(slot);
                if (inSlot.isEmpty())
                    continue;
                player.getInventory().placeItemBackInInventory(inSlot.copy());
                inv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        });
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<BessemerConverterBlockEntity> getBlockEntityClass() {
        return BessemerConverterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BessemerConverterBlockEntity> getBlockEntityType() {
        return BessemerConverters.CONVERTER.type().get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
