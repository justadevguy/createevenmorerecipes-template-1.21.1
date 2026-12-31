package com.more_recipes.even_more_recipes.industry4;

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
 * An Industry IV machine block ({@link Industry4Kind}, base or Compressed). A click with material tops up the input,
 * with a fluid container fills the tank; an empty hand takes the outputs (the Workshop base). Heated kinds are turned
 * from the TOP (a heater sits below); a neighbour change rescans the heat and the Vacuum Pumps.
 */
public class Industry4MachineBlock extends WorkshopMachineBlock<Industry4MachineBlockEntity> {
    private final Industry4Kind kind;

    public Industry4MachineBlock(Properties properties, Industry4Kind kind, boolean compressed) {
        super(properties, compressed);
        this.kind = kind;
    }

    public Industry4Kind kind() {
        return kind;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return kind.heated || kind.needsCold() ? face == Direction.UP : super.hasShaftTowards(world, pos, state, face);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if ((kind.heated || kind.vacuum || kind.needsCold()) && !level.isClientSide)
            withBlockEntityDo(level, pos, Industry4MachineBlockEntity::requestScan);
    }

    @Override
    public Class<Industry4MachineBlockEntity> getBlockEntityClass() {
        return Industry4MachineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends Industry4MachineBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this,
            isCompressed() ? Industry4.compressedMachine(kind).type().get() : Industry4.machine(kind).type().get());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        Industry4MachineBlockEntity machine = getBlockEntity(level, pos);
        if (machine == null || stack.isEmpty())
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        if (!machine.accepts(stack)) {
            if (kind.tankMb == 0 || stack.getCapability(Capabilities.FluidHandler.ITEM) == null)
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
