package com.more_recipes.even_more_recipes.homestead.dairy;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

public class SolarPanBlock extends Block implements IBE<SolarPanBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);
    private final boolean compressed;

    public SolarPanBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SolarPanBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (FluidUtil.interactWithFluidHandler(player, hand, be.inputTank())) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && stack.isEmpty()) {
            ItemStack out = be.outputInv().extractItem(0, 64, false);
            if (!out.isEmpty()) {
                player.getInventory().placeItemBackInInventory(out);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SolarPanBlockEntity be) {
            be.dropOutputs(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<SolarPanBlockEntity> getBlockEntityClass() {
        return SolarPanBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SolarPanBlockEntity> getBlockEntityType() {
        return com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.typeOf(this,
            compressed ? HomesteadDairy.COMPRESSED_SOLAR_PAN_BE.get() : HomesteadDairy.SOLAR_PAN_BE.get());
    }

    @Override
    public <S extends BlockEntity> BlockEntityTicker<S> getTicker(Level level, BlockState state, BlockEntityType<S> type) {
        if (level.isClientSide) return null;
        return (lvl, p, st, be) -> {
            if (be instanceof SolarPanBlockEntity pan) pan.serverTick();
        };
    }
}
