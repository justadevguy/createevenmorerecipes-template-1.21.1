package com.more_recipes.even_more_recipes.fluids.scale;

import com.simibubi.create.foundation.block.IBE;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Watches the machines linked to it. Link: use the item on each machine before placing it (RefineryControl's event),
 * or place it and use a new Control Room item on it to hand its links over.
 */
public class ControlRoomBlock extends Block implements IBE<ControlRoomBlockEntity> {

    private final Supplier<BlockEntityType<? extends ControlRoomBlockEntity>> type;

    public ControlRoomBlock(Properties properties, Supplier<BlockEntityType<? extends ControlRoomBlockEntity>> type) {
        super(properties);
        this.type = type;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ControlRoomBlockEntity room)
            room.link(ControlRoomLinks.read(stack));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(asItem()) || !(level.getBlockEntity(pos) instanceof ControlRoomBlockEntity room))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            room.link(ControlRoomLinks.read(stack));
            ControlRoomLinks.clear(stack);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(ControlRoomBlockEntity::problems).map(n -> Math.min(15, n)).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<ControlRoomBlockEntity> getBlockEntityClass() {
        return ControlRoomBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ControlRoomBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
