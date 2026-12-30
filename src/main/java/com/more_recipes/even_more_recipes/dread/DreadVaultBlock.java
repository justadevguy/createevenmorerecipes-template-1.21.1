package com.more_recipes.even_more_recipes.dread;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.state.BlockState;
import javax.annotation.Nullable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.phys.BlockHitResult;

/** The purple vault: a vanilla vault opened by the Dread Key, once per player, with the Dread loot. */
public class DreadVaultBlock extends VaultBlock {

    public DreadVaultBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OMINOUS, true));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        VaultBlockEntity vault = new VaultBlockEntity(pos, state);
        vault.setConfig(new VaultConfig(Dread.loot("vault"), 4.0, 4.5, new ItemStack(Dread.key()), Optional.empty()));
        return vault;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(OMINOUS, true);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        BlockEntityTicker<T> vanilla = super.getTicker(level, state, type);
        if (vanilla == null)
            return null;
        return (l, pos, s, be) -> {
            vanilla.tick(l, pos, s, be);
            if (l instanceof ServerLevel server && l.getGameTime() % 20 == 0 && server.getBlockState(pos).getBlock() == this)
                DreadSwap.restoreVaultIfIdle(server, pos);
        };
    }

    /** A key that takes (the vault starts unlocking) also pays the pact and Omen bonus. */
    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level instanceof ServerLevel server && state.getValue(STATE) == VaultState.ACTIVE
            && server.getBlockState(pos).getValue(STATE) == VaultState.UNLOCKING)
            DreadPacts.pay(server, pos, player);
        return result;
    }
}
