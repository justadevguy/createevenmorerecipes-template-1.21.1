package com.more_recipes.even_more_recipes.workshop.vacuum;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.quartz.ender.EnderLens;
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
 * The Andesite, Brass and Galvanized Item Vacuum (see {@link ItemVacuumBlockEntity}): a kinetic block turned by a shaft from
 * below, like the Millstone. An empty-handed click empties its buffer into the player's inventory.
 */
public class ItemVacuumBlock extends KineticBlock implements IBE<ItemVacuumBlockEntity> {

    private final VacuumTier tier;

    public ItemVacuumBlock(Properties properties, VacuumTier tier) {
        super(properties);
        this.tier = tier;
    }

    public VacuumTier tier() {
        return tier;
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
        // Quartz Q9: an Ender Lens is fitted by right-click (one per vacuum).
        if (EnderLens.matches(stack)) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof ItemVacuumBlockEntity vacuum && vacuum.fitEnderLens()) {
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 0.8f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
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
        return WorkshopMachines.typeOf(this, ItemVacuums.machine(tier).type().get());
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
