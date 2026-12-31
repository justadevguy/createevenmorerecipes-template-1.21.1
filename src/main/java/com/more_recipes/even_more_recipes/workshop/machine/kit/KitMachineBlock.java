package com.more_recipes.even_more_recipes.workshop.machine.kit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The block of a {@link MachineKit} machine; it knows its recipe type, which the shared block entity reads. */
public class KitMachineBlock extends WorkshopMachineBlock<KitMachineBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends KitMachineBlockEntity>> type;
    private final WorkshopRecipeType recipes;
    private final boolean heated;
    private final boolean cooled;

    KitMachineBlock(Properties properties, boolean compressed, Supplier<? extends BlockEntityType<? extends KitMachineBlockEntity>> type,
                    WorkshopRecipeType recipes, boolean heated, boolean cooled) {
        super(properties, compressed);
        this.type = type;
        this.recipes = recipes;
        this.heated = heated;
        this.cooled = cooled;
    }

    /** A heated machine has its burner below, so it takes its shaft from above. */
    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return heated ? face == Direction.UP : super.hasShaftTowards(world, pos, state, face);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if ((heated || cooled) && !level.isClientSide)
            withBlockEntityDo(level, pos, KitMachineBlockEntity::requestHeatScan);
    }

    WorkshopRecipeType recipes() {
        return recipes;
    }

    @Override
    public Class<KitMachineBlockEntity> getBlockEntityClass() {
        return KitMachineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends KitMachineBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, type.get());
    }
}
