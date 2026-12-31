package com.more_recipes.even_more_recipes.fluids.electrolyzer;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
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

/** The Electrolyzer: a click with a Copper Electrode fits it into the electrode slot. */
public class ElectrolyzerBlock extends WorkshopMachineBlock<ElectrolyzerBlockEntity> {

    public ElectrolyzerBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!ElectrolyzerBlockEntity.isElectrode(stack))
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        ElectrolyzerBlockEntity machine = getBlockEntity(level, pos);
        if (machine == null || !machine.inputInv.getStackInSlot(0).isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack remainder = machine.inputInv.insertItem(0, stack.copy(), false);
        if (!player.getAbilities().instabuild)
            player.setItemInHand(hand, remainder);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public Class<ElectrolyzerBlockEntity> getBlockEntityClass() {
        return ElectrolyzerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ElectrolyzerBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? Electrolyzers.COMPRESSED_ELECTROLYZER.type().get() : Electrolyzers.ELECTROLYZER.type().get());
    }
}
