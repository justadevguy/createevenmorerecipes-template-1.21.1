package com.more_recipes.even_more_recipes.arsenal;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Field Cannon and the Field Mortar: load a shell by hand, then click to fire the way you look. */
public class WarGunBlock extends HorizontalFacingBlock implements EntityBlock {
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 12, 14);
    private final boolean lobbed;

    public WarGunBlock(Properties properties, boolean lobbed) {
        super(properties);
        this.lobbed = lobbed;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return Block.simpleCodec(p -> new WarGunBlock(p, lobbed));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return (lobbed ? Arsenal.MORTAR : Arsenal.CANNON).type().create(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WarGunBlockEntity gun) || !WarGunBlockEntity.isShell(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            gun.load(player, stack);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof WarGunBlockEntity gun) {
            if (lobbed && player.isShiftKeyDown())
                gun.nextRange(player);
            else
                gun.fire(server, player, lobbed);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof WarGunBlockEntity gun)
            Block.popResource(level, pos, gun.shell());
        super.onRemove(state, level, pos, newState, moved);
    }
}
