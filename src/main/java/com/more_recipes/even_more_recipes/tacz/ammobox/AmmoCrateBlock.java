package com.more_recipes.even_more_recipes.tacz.ammobox;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.storagekit.StorageBlock;
import com.more_recipes.even_more_recipes.storagekit.StorageBlockEntity;
import com.more_recipes.even_more_recipes.storagekit.StorageSpec;
import com.tacz.guns.api.item.IAmmoBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A storage block for ammo (tools/tables/storage_table.py): it fills Ammo Boxes by hand and feeds Deployers next to it. */
public class AmmoCrateBlock extends StorageBlock {

    public AmmoCrateBlock(Properties properties, StorageSpec spec, Supplier<BlockEntityType<StorageBlockEntity>> type) {
        super(properties, spec, type);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof IAmmoBox))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AmmoCrateBlockEntity crate) {
            int moved = crate.fill(stack);
            if (moved > 0)
                level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.8f, 1);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.ammo_crate.filled", moved), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide ? null : (world, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof AmmoCrateBlockEntity crate && (world.getGameTime() + pos.hashCode()) % 20 == 0)
                crate.feedDeployers();
        };
    }
}
