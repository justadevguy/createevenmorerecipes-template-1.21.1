package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Blast Furnace controller: the middle of the door face of the multiblock, in its second layer (see
 * {@link BlastFurnaceStructure}). FACING is the direction the door looks; the furnace extends behind it. FORMED says
 * the structure is complete, LIT that a Coke is burning (the door glows).
 */
public class BlastFurnaceControllerBlock extends HorizontalDirectionalBlock implements IBE<BlastFurnaceBlockEntity> {

    public static final MapCodec<BlastFurnaceControllerBlock> CODEC = simpleCodec(p -> new BlastFurnaceControllerBlock(p, false));
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final boolean compressed;

    public BlastFurnaceControllerBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(FORMED, false).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, FORMED, LIT));
    }

    /** The door faces the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /** A hand with fuel or an item a recipe takes feeds the furnace. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        BlastFurnaceBlockEntity furnace = getBlockEntity(level, pos);
        if (furnace == null || !furnace.isFormed())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!BlastFurnaceBlockEntity.isFuel(stack) && !BlastSmeltingRecipe.isIngredient(level, stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        ItemStack left = furnace.insertByHand(stack.copy(), true);
        if (left.getCount() == stack.getCount())
            return ItemInteractionResult.FAIL;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        left = furnace.insertByHand(stack.copy(), false);
        if (!player.getAbilities().instabuild)
            stack.setCount(left.getCount());
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        // Only an empty hand takes things out: with a block in hand the click must still place it.
        if (!player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, furnace -> {
            if (!takeAll(furnace.outputInv, player) && !takeAll(furnace.inputInv, player))
                takeAll(furnace.fuelInv, player);
            furnace.notifyUpdate();
        });
        return InteractionResult.SUCCESS;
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

    /** Re-check the structure and the redstone signal soon after a neighbour changes. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, BlastFurnaceBlockEntity::updatePowered);
    }

    /** The block entity drops its contents in {@code destroy()}. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** How full the output slots are. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlastFurnaceBlockEntity furnace = getBlockEntity(level, pos);
        return furnace == null ? 0 : ItemHelper.calcRedstoneFromInventory(furnace.outputInv);
    }

    /** Fire crackle at the door while it burns. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        if (random.nextInt(40) == 0)
            level.playLocalSound(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5,
                SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS,
                0.5f, random.nextFloat() * 0.7f + 0.3f, false);
    }

    @Override
    public Class<BlastFurnaceBlockEntity> getBlockEntityClass() {
        return BlastFurnaceBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BlastFurnaceBlockEntity> getBlockEntityType() {
        return BlastFurnaces.controller(compressed).type().get();
    }
}
