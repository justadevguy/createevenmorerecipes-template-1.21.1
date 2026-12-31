package com.more_recipes.even_more_recipes.fluids.power;

import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Sells the fuel in its tank: the owner names a price, anyone else pays it per 1000 mB. */
public class FillingStationBlock extends DeviceBlock<FillingStationBlockEntity> {

    public FillingStationBlock(Properties properties,
                               Supplier<BlockEntityType<? extends FillingStationBlockEntity>> type) {
        super(properties, FillingStationBlockEntity.class, type);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof FillingStationBlockEntity station)
            station.setOwner(player.getUUID());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof FillingStationBlockEntity station))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            station.use(player, hand, stack);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof FillingStationBlockEntity station && !station.isOwner(player))
            return InteractionResult.PASS;
        return super.useWithoutItem(state, level, pos, player, hit);
    }
}
