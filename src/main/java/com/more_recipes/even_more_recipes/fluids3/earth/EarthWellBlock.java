package com.more_recipes.even_more_recipes.fluids3.earth;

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

/** The Aquifer Well and the Geothermal Well: passive well heads with an 8000 mB drain-only tank (see {@link EarthWellBlockEntity}). */
public class EarthWellBlock extends Block implements IBE<EarthWellBlockEntity>, Tiered {

    public enum Kind { AQUIFER, GEOTHERMAL }

    private final Kind kind;
    private final boolean compressed;

    public EarthWellBlock(Properties properties, Kind kind, boolean compressed) {
        super(properties);
        this.kind = kind;
        this.compressed = compressed;
    }

    @Override
    public boolean compressedTier() {
        return compressed;
    }

    public Kind kind() {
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
    public Class<EarthWellBlockEntity> getBlockEntityClass() {
        return EarthWellBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EarthWellBlockEntity> getBlockEntityType() {
        BlockEntityType<EarthWellBlockEntity> own = compressed
            ? (kind == Kind.AQUIFER ? Earth.COMPRESSED_AQUIFER_WELL.type().get() : Earth.COMPRESSED_GEOTHERMAL_WELL.type().get())
            : (kind == Kind.AQUIFER ? Earth.AQUIFER_WELL.type().get() : Earth.GEOTHERMAL_WELL.type().get());
        return WorkshopMachines.typeOf(this, own);
    }
}
