package com.more_recipes.even_more_recipes.fabrication.hobber;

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
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * The Gear Hobber (see {@link GearHobberBlockEntity}). On top of the machine base: a click with a Hob fits it (a worn one
 * comes back), a click with material tops up the input, a click with a Coolant container fills the tank, and an empty
 * sneaking hand takes the Hob back.
 */
public class GearHobberBlock extends WorkshopMachineBlock<GearHobberBlockEntity> {

    public GearHobberBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<GearHobberBlockEntity> getBlockEntityClass() {
        return GearHobberBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GearHobberBlockEntity> getBlockEntityType() {
        return GearHobbers.HOBBER.type().get();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        GearHobberBlockEntity hobber = getBlockEntity(level, pos);
        if (hobber == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.isEmpty()) {
            if (!player.isShiftKeyDown() || !hobber.hasHob())
                return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
            if (!level.isClientSide)
                hobber.giveHobTo(player);
            return ItemInteractionResult.SUCCESS;
        }
        if (!hobber.accepts(stack)) {
            // A bucket, canister or other fluid container: pour its Coolant into the tank.
            if (stack.getCapability(Capabilities.FluidHandler.ITEM) == null)
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            return hobber.fillFrom(player, hand) ? ItemInteractionResult.SUCCESS
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide)
            hobber.insertFrom(player, hand);
        return ItemInteractionResult.SUCCESS;
    }
}
