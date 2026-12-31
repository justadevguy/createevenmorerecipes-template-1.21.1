package com.more_recipes.even_more_recipes.fluids4.air;

import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * A pressure-swing gas bed (Air Prepurifier, Noble Gas Adsorber and their Compressed / Supercompressed twins): a pipe-fed cube, no
 * rotation (see {@link GasBedBlockEntity}).
 */
public class GasBedBlock extends Block implements IBE<GasBedBlockEntity>, Tiered {

    private final GasBedBlockEntity.Kind kind;
    private final boolean compressed;

    public GasBedBlock(Properties properties, GasBedBlockEntity.Kind kind, boolean compressed) {
        super(properties);
        this.kind = kind;
        this.compressed = compressed;
    }

    @Override
    public boolean compressedTier() {
        return compressed;
    }

    public GasBedBlockEntity.Kind kind() {
        return kind;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public Class<GasBedBlockEntity> getBlockEntityClass() {
        return GasBedBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasBedBlockEntity> getBlockEntityType() {
        BlockEntityType<GasBedBlockEntity> own = kind == GasBedBlockEntity.Kind.PREPURIFIER
            ? (compressed ? Air.COMPRESSED_PREPURIFIER : Air.PREPURIFIER).type().get()
            : (compressed ? Air.COMPRESSED_ADSORBER : Air.ADSORBER).type().get();
        return WorkshopMachines.typeOf(this, own);
    }
}
