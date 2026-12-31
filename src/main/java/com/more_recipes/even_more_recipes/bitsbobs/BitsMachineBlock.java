package com.more_recipes.even_more_recipes.bitsbobs;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * One of the Bits & Bobs machines (Washer Punch, Cold Header, Thread Roller, Wire Former): the Workshop machine block
 * with a shaft from below. All four share this class and {@link BitsMachineBlockEntity}; each has its own block entity
 * type and recipe type (see {@link BitsBobs}). A click with stock tops up the input.
 */
public class BitsMachineBlock extends WorkshopMachineBlock<BitsMachineBlockEntity> {

    private final String id;

    public BitsMachineBlock(Properties properties, String id) {
        super(properties, false);
        this.id = id;
    }

    @Override
    public Class<BitsMachineBlockEntity> getBlockEntityClass() {
        return BitsMachineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BitsMachineBlockEntity> getBlockEntityType() {
        return BitsBobs.MACHINES.get(id).type().get();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        BitsMachineBlockEntity machine = getBlockEntity(level, pos);
        if (machine == null || !machine.accepts(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            machine.insertFrom(player, hand);
        return ItemInteractionResult.SUCCESS;
    }
}
