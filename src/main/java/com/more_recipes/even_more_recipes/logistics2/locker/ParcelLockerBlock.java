package com.more_recipes.even_more_recipes.logistics2.locker;

import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlock;
import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A mailbox for one player: a Compressed Frogport whose address is its owner's name, which only the owner opens and
 * breaks. Extending the Compressed Frogport keeps every widened frogport check (chain conveyor targets, placement
 * reach, packager placement).
 */
public class ParcelLockerBlock extends CompressedFrogportBlock {

    /** How far in blocks the locker may be placed from its target. */
    public static final int REACH = 8;

    public ParcelLockerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends FrogportBlockEntity> getBlockEntityType() {
        return Logistics2.PARCEL_LOCKER_BE.get();
    }

    @Override
    public int reach() {
        return REACH;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player && level.getBlockEntity(pos) instanceof ParcelLockerBlockEntity locker)
            locker.claim(player);
    }

    /** Only the owner (and creative players, or operators) can break it. */
    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ParcelLockerBlockEntity locker && !locker.mayUse(player))
            return 0;
        return super.getDestroyProgress(state, player, level, pos);
    }
}
