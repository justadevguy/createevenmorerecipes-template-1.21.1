package com.more_recipes.even_more_recipes.indlog.bulk;

import java.util.function.Supplier;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A shelf of canisters or cylinders that pipes fill or drain (see {@link RackBlockEntity}). A wrench flips between
 * loading and unloading, an empty hand takes the last item out, a matching item goes in.
 */
public class RackBlock extends Block implements IBE<RackBlockEntity>, IWrenchable {

    public static final BooleanProperty UNLOADING = BooleanProperty.create("unloading");

    private final RackBlockEntity.Kind kind;
    private final Supplier<BlockEntityType<RackBlockEntity>> type;

    public RackBlock(Properties properties, RackBlockEntity.Kind kind, Supplier<BlockEntityType<RackBlockEntity>> type) {
        super(properties);
        this.kind = kind;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(UNLOADING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(UNLOADING));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (!kind.accepts(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        RackBlockEntity be = getBlockEntity(level, pos);
        if (be == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack left = ItemHandlerHelper.insertItem(be.items(), stack.copyWithCount(1), false);
            if (!left.isEmpty())
                return ItemInteractionResult.FAIL;
            if (!player.isCreative())
                stack.shrink(1);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        RackBlockEntity be = getBlockEntity(level, pos);
        if (be == null)
            return InteractionResult.PASS;
        ItemStackHandler items = be.items();
        for (int i = items.getSlots() - 1; i >= 0; i--) {
            if (items.getStackInSlot(i).isEmpty())
                continue;
            if (!level.isClientSide)
                player.getInventory().placeItemBackInInventory(items.extractItem(i, 1, false));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            level.setBlock(context.getClickedPos(), state.cycle(UNLOADING), Block.UPDATE_ALL);
            IWrenchable.playRotateSound(level, context.getClickedPos());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        RackBlockEntity be = getBlockEntity(level, pos);
        return be == null ? 0 : be.comparator();
    }

    @Override
    public Class<RackBlockEntity> getBlockEntityClass() {
        return RackBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RackBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
