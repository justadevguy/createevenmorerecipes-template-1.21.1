package com.more_recipes.even_more_recipes.workshop.vacuum;

import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.content.kinetics.base.KineticBlock;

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

/**
 * The Andesite and Brass Item Vacuum (see {@link ItemVacuumBlockEntity}): a kinetic block turned by a shaft from
 * below, like the Millstone. An empty-handed click empties its buffer into the player's inventory.
 */
public class ItemVacuumBlock extends KineticBlock implements IBE<ItemVacuumBlockEntity> {

    private final boolean brass;

    public ItemVacuumBlock(Properties properties, boolean brass) {
        super(properties);
        this.brass = brass;
    }

    public boolean isBrass() {
        return brass;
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
        withBlockEntityDo(level, pos, vacuum -> vacuum.giveBuffer(player));
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public Class<ItemVacuumBlockEntity> getBlockEntityClass() {
        return ItemVacuumBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ItemVacuumBlockEntity> getBlockEntityType() {
        return brass ? ItemVacuums.BRASS.type().get() : ItemVacuums.ANDESITE.type().get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
