package com.more_recipes.even_more_recipes.frontier.sprinkler;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.quartz.verdant.VerdantNozzle;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Irrigation Sprinkler (see {@link IrrigationSprinklerBlockEntity}): a kinetic block turned by a shaft from below,
 * like the Millstone. A bucket (or any fluid item) fills its tank; pipes fill it from every other side.
 */
public class IrrigationSprinklerBlock extends KineticBlock implements IBE<IrrigationSprinklerBlockEntity> {

    private final FrontierTier tier;

    public IrrigationSprinklerBlock(Properties properties, FrontierTier tier) {
        super(properties);
        this.tier = tier;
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
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        // Quartz update (Q10): a Verdant Nozzle is fitted by right-click (one per sprinkler).
        if (VerdantNozzle.matches(stack)) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof IrrigationSprinklerBlockEntity sprinkler
                && sprinkler.fitVerdantNozzle()) {
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, Direction.UP))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public Class<IrrigationSprinklerBlockEntity> getBlockEntityClass() {
        return IrrigationSprinklerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends IrrigationSprinklerBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, switch (tier) {
            case BASE -> Sprinklers.SPRINKLER.type().get();
            case CALLOY -> Sprinklers.CALLOY_SPRINKLER.type().get();
            case COMPRESSED -> Sprinklers.COMPRESSED_SPRINKLER.type().get();
        });
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
