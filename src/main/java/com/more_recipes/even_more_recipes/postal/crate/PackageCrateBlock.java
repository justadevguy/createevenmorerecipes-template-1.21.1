package com.more_recipes.even_more_recipes.postal.crate;

import com.more_recipes.even_more_recipes.postal.Postal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A shulker-like box for packages only: keeps its contents when broken, has a hopper / handler face and a comparator. */
public class PackageCrateBlock extends Block implements EntityBlock {

    public PackageCrateBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PackageCrateBlockEntity(Postal.PACKAGE_CRATE_BE.get(), pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PackageCrateBlockEntity crate)
            player.openMenu(crate);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PackageCrateBlockEntity crate
            ? AbstractContainerMenu.getRedstoneSignalFromContainer(crate) : 0;
    }
}
