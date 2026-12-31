package com.more_recipes.even_more_recipes.tacz.armory;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * An Armory machine block ({@link ArmoryKind}, base or Compressed). A click with a tool fits it (a worn one comes back),
 * with material tops up the input, with a fluid container fills the tank; a sneaking empty hand takes the tool back.
 * The Forge-Fold Anvil is turned from the TOP (a heater sits below).
 */
public class ArmoryMachineBlock extends WorkshopMachineBlock<ArmoryMachineBlockEntity> {
    private final ArmoryKind kind;

    public ArmoryMachineBlock(Properties properties, ArmoryKind kind, boolean compressed) {
        super(properties, compressed);
        this.kind = kind;
    }

    public ArmoryKind kind() {
        return kind;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return kind.needsHeat ? face == Direction.UP : super.hasShaftTowards(world, pos, state, face);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (kind.needsHeat && !level.isClientSide)
            withBlockEntityDo(level, pos, ArmoryMachineBlockEntity::requestHeatScan);
    }

    @Override
    public Class<ArmoryMachineBlockEntity> getBlockEntityClass() {
        return ArmoryMachineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ArmoryMachineBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this,
            isCompressed() ? Armory.compressedMachine(kind).type().get() : Armory.machine(kind).type().get());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        ArmoryMachineBlockEntity machine = getBlockEntity(level, pos);
        if (machine == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.isEmpty()) {
            if (!player.isShiftKeyDown() || !machine.hasTool())
                return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
            if (!level.isClientSide)
                machine.giveToolTo(player);
            return ItemInteractionResult.SUCCESS;
        }
        if (!machine.accepts(stack)) {
            if (!machine.hasTank() || stack.getCapability(Capabilities.FluidHandler.ITEM) == null)
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            return machine.fillFrom(player, hand) ? ItemInteractionResult.SUCCESS
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide)
            machine.insertFrom(player, hand);
        return ItemInteractionResult.SUCCESS;
    }
}
