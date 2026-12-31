package com.more_recipes.even_more_recipes.logistics2.fluid;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlock;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * The Fluid Packager and Tank Port blocks: Compressed Packagers that turn their back to a tank when placed next to
 * one (Create's packager only looks for item inventories). Clicking a Fluid Packager with an empty Canister puts it
 * in the buffer.
 */
public class CanisterPackagerBlock extends CompressedPackagerBlock {

    private final Supplier<? extends BlockEntityType<? extends PackagerBlockEntity>> type;
    private final boolean takesEmptiesByHand;

    public CanisterPackagerBlock(Properties properties, Supplier<? extends BlockEntityType<? extends PackagerBlockEntity>> type,
                                 boolean takesEmptiesByHand) {
        super(properties);
        this.type = type;
        this.takesEmptiesByHand = takesEmptiesByHand;
    }

    @Override
    public BlockEntityType<? extends PackagerBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null)
            return null;
        Level level = context.getLevel();
        for (Direction face : context.getNearestLookingDirections()) {
            BlockPos pos = context.getClickedPos().relative(face);
            BlockEntity be = level.getBlockEntity(pos);
            if (be == null || be instanceof PackagerBlockEntity)
                continue;
            if (level.getCapability(Capabilities.FluidHandler.BLOCK, pos, face.getOpposite()) != null)
                return state.setValue(FACING, face.getOpposite());
        }
        return state;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (takesEmptiesByHand && CanisterStock.isEmptyCanister(stack)
            && level.getBlockEntity(pos) instanceof CanisterPackagerBlockEntity packager) {
            if (!packager.storeEmpty(stack, true).isEmpty())
                return ItemInteractionResult.SUCCESS;
            if (!level.isClientSide) {
                packager.storeEmpty(stack, false);
                stack.shrink(1);
                AllSoundEvents.DEPOT_PLOP.playOnServer(level, pos);
            }
            return ItemInteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
}
