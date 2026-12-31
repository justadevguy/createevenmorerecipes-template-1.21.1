package com.more_recipes.even_more_recipes.workshop.sifter;

import com.more_recipes.even_more_recipes.workshop.meshes.MeshPatchKitItem;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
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
 * Kinetic Sifter and Compressed Kinetic Sifter (see {@link SifterBlockEntity}). On top of the machine base: a click
 * with a mesh puts it in the mesh slot (swapping a worn one out), a click with material tops up the input, a click with
 * a filled fluid container (a water bucket) fills the tank, and an empty sneaking hand takes the mesh back.
 */
public class SifterBlock extends WorkshopMachineBlock<SifterBlockEntity> {

    public SifterBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<SifterBlockEntity> getBlockEntityClass() {
        return SifterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SifterBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? Sifters.COMPRESSED_SIFTER.type().get() : Sifters.SIFTER.type().get());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        SifterBlockEntity sifter = getBlockEntity(level, pos);
        if (sifter == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.isEmpty()) {
            if (!player.isShiftKeyDown() || !sifter.hasMesh())
                return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
            if (!level.isClientSide)
                sifter.giveMeshTo(player);
            return ItemInteractionResult.SUCCESS;
        }
        if (stack.getItem() instanceof MeshPatchKitItem kit) {
            if (!level.isClientSide)
                sifter.patch(player, stack, kit);
            return ItemInteractionResult.SUCCESS;
        }
        if (!sifter.accepts(stack)) {
            // A bucket or other fluid container: pour its fluid into the tank (wet sifting takes water).
            if (stack.getCapability(Capabilities.FluidHandler.ITEM) == null)
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            return sifter.fillFrom(player, hand) ? ItemInteractionResult.SUCCESS
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide)
            sifter.insertFrom(player, hand);
        return ItemInteractionResult.SUCCESS;
    }
}
