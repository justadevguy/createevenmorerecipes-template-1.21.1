package com.more_recipes.even_more_recipes.frontier.kiln;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Pottery Kiln and the Compressed Pottery Kiln (see {@link PotteryKilnBlockEntity}). {@code facing} is the
 * direction the door looks (towards the player when placed); {@code lit} says the kiln is burning (the door glows,
 * light 13). A held fluid container fills the fuel tank (or takes Creosote), a held item goes into the first slot it
 * fits (material, glaze, fuel), an empty hand takes the outputs, else the inputs and fuel.
 */
public class PotteryKilnBlock extends HorizontalDirectionalBlock implements IBE<PotteryKilnBlockEntity> {

    public static final MapCodec<PotteryKilnBlock> CODEC = simpleCodec(p -> new PotteryKilnBlock(p, false));
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final boolean compressed;

    public PotteryKilnBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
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
        super.createBlockStateDefinition(builder.add(FACING, LIT));
    }

    /** The door faces the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        // A bucket, tank or bottle of liquid fuel fills the fuel tank; an empty one takes Creosote.
        if (stack.getCapability(Capabilities.FluidHandler.ITEM) != null) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
                return ItemInteractionResult.SUCCESS;
        }
        PotteryKilnBlockEntity kiln = getBlockEntity(level, pos);
        if (kiln == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        IItemHandler handler = kiln.itemHandler();
        ItemStack left = stack.copy();
        for (int slot = PotteryKilnBlockEntity.SLOT_MATERIAL; slot <= PotteryKilnBlockEntity.SLOT_FUEL && !left.isEmpty(); slot++)
            left = handler.insertItem(slot, left, level.isClientSide);
        if (left.getCount() == stack.getCount())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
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
        withBlockEntityDo(level, pos, kiln -> {
            if (!takeAll(kiln.outputInv, player) && !takeAll(kiln.inputInv, player))
                takeAll(kiln.fuelInv, player);
            kiln.notifyUpdate();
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

    /** Items dropped onto the kiln go in through its item handler. */
    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        super.updateEntityAfterFallOn(level, entity);
        if (entity.level().isClientSide || !(entity instanceof ItemEntity item) || !item.isAlive())
            return;
        PotteryKilnBlockEntity kiln = getBlockEntity(level, entity.blockPosition().below());
        if (kiln == null)
            kiln = getBlockEntity(level, entity.blockPosition());
        if (kiln == null)
            return;
        ItemStack remainder = item.getItem().copy();
        for (int slot = PotteryKilnBlockEntity.SLOT_MATERIAL; slot <= PotteryKilnBlockEntity.SLOT_FUEL && !remainder.isEmpty(); slot++)
            remainder = kiln.itemHandler().insertItem(slot, remainder, false);
        if (remainder.isEmpty())
            item.discard();
        else if (remainder.getCount() < item.getItem().getCount())
            item.setItem(remainder);
    }

    /** The block entity drops its contents in {@code destroy()}. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    /** Fire crackle while burning. */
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
    public Class<PotteryKilnBlockEntity> getBlockEntityClass() {
        return PotteryKilnBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PotteryKilnBlockEntity> getBlockEntityType() {
        return (compressed ? PotteryKilns.COMPRESSED_KILN : PotteryKilns.KILN).type().get();
    }
}
