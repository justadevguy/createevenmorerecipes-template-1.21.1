package com.more_recipes.even_more_recipes.oilworks.fuel;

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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Fuel Pump: a Cast Iron pillar with a 4000 mB tank. Pipes fill it (only fuels from the {@code jerrycan_fuels}
 * tag) but never drain it; by hand an empty Jerrycan, bucket or fluid container takes fuel from it and one holding a
 * fuel pours it in.
 */
public class FuelPumpBlock extends Block implements IBE<FuelPumpBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

    public FuelPumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        FuelPumpBlockEntity pump = getBlockEntity(level, pos);
        if (pump != null && FluidUtil.interactWithFluidHandler(player, hand, pump.hand()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(FuelPumpBlockEntity::signal).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<FuelPumpBlockEntity> getBlockEntityClass() {
        return FuelPumpBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FuelPumpBlockEntity> getBlockEntityType() {
        return OilFuel.FUEL_PUMP_BE.get();
    }
}
