package com.more_recipes.even_more_recipes.utility_alloys.quench;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * Tempering Bath: quenches hot ingots/parts in Water, Oil, or Coolant to temper alloys like Spring Steel,
 * Tool Steel, and Titanium Carbide. Inline horizontal shaft.
 */
public class TemperingBathBlock extends HorizontalAxisKineticBlock implements IBE<TemperingBathBlockEntity> {

    private final boolean compressed;

    public TemperingBathBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public Class<TemperingBathBlockEntity> getBlockEntityClass() {
        return TemperingBathBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TemperingBathBlockEntity> getBlockEntityType() {
        return compressed
            ? TemperingBaths.COMPRESSED_TEMPERING_BATH_BE.get()
            : TemperingBaths.TEMPERING_BATH_BE.get();
    }
}
