package com.more_recipes.even_more_recipes.ownedkit;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import com.mojang.serialization.MapCodec;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A hand-fired gun: right-click with a round to load, again to fire the way you look; a lobbed one changes range when sneaking. */
public class KitGunBlock extends HorizontalFacingBlock implements EntityBlock {
    public final OwnedSpec spec;
    private final VoxelShape shape;

    public KitGunBlock(Properties properties, OwnedSpec spec) {
        super(properties);
        this.spec = spec;
        double height = 1;
        for (double[] box : spec.boxes())
            height = Math.max(height, Math.min(box[4], 16));
        shape = Block.box(2, 0, 2, 14, height, 14);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return Block.simpleCodec(p -> new KitGunBlock(p, spec));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return OwnedKit.GUNS.get(spec.id()).type().create(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape.isEmpty() ? Shapes.block() : shape;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof KitGunBlockEntity gun) || gun.ammo(stack) == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            gun.load(player, stack);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof KitGunBlockEntity gun) {
            if (spec.lobbed() && player.isShiftKeyDown())
                gun.nextRange(player);
            else
                gun.fire(server, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof KitGunBlockEntity gun)
            Block.popResource(level, pos, gun.shell());
        super.onRemove(state, level, pos, newState, moved);
    }
}
