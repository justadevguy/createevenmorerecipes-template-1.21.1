package com.more_recipes.even_more_recipes.culinary2.industrial;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.culinary.pantry.PantryCabinetBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Refrigerator: a Pantry Cabinet with 27 slots that only takes food in while a Cold Plate at CHILLED or colder touches it (taking out
 * always works). Its block entity is a {@code ColdDemander}, so the plate drains its fluid only while the Refrigerator holds something.
 * The comparator, GUI, drops and Display Link are the cabinet's.
 */
public class RefrigeratorBlock extends PantryCabinetBlock {

    public RefrigeratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RefrigeratorBlockEntity(Industrial.REFRIGERATOR_BE.get(), pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != Industrial.REFRIGERATOR_BE.get())
            return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<RefrigeratorBlockEntity>) (l, pos, st, be) -> be.serverTick();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer && level.getBlockEntity(pos) instanceof RefrigeratorBlockEntity fridge
                && !fridge.isCold())
            player.displayClientMessage(Component.translatable("createevenmorerecipes.refrigerator.warm"), true);
        return super.useWithoutItem(state, level, pos, player, hit);
    }
}
