package com.more_recipes.even_more_recipes.tacz.gunsmith;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Mechanical Gunsmith (see {@link MechanicalGunsmithBlockEntity}). Powered by a shaft from below, like Create's
 * Millstone. An empty-handed click takes the finished items; when there are none, it takes back the materials.
 */
public class MechanicalGunsmithBlock extends KineticBlock implements IBE<MechanicalGunsmithBlockEntity> {

    public MechanicalGunsmithBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, gunsmith -> {
            if (!giveAll(gunsmith.outputInv, player))
                giveAll(gunsmith.inputInv, player);
        });
        return ItemInteractionResult.SUCCESS;
    }

    /** Moves everything in the inventory to the player; false if it was empty. */
    private static boolean giveAll(ItemStackHandler inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack stack = inv.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(stack.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
    }

    @Override
    public Class<MechanicalGunsmithBlockEntity> getBlockEntityClass() {
        return MechanicalGunsmithBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalGunsmithBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.MECHANICAL_GUNSMITH_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
