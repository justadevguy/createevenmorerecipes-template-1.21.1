package com.more_recipes.even_more_recipes.fluids3.power;

import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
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

/** The Redox Charger: a kinetic cell stack (shaft along FACING's axis) that charges electrolyte. */
public class RedoxChargerBlock extends HorizontalKineticBlock implements IBE<RedoxChargerBlockEntity>, Tiered {

    private final boolean compressed;

    public RedoxChargerBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean compressedTier() {
        return compressed;
    }

    @Override
    public Class<RedoxChargerBlockEntity> getBlockEntityClass() {
        return RedoxChargerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RedoxChargerBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, compressed ? Power.COMPRESSED_REDOX_CHARGER.type().get() : Power.REDOX_CHARGER.type().get());
    }
}
