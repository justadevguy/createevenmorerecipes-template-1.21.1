package com.more_recipes.even_more_recipes.indlog.andon;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Andon Tower: a light tower for the Production Port next to it (see {@link AndonTowerBlockEntity}). */
public class AndonTowerBlock extends Block implements IBE<AndonTowerBlockEntity>, IWrenchable {

    public static final EnumProperty<AndonLight> LIGHT = EnumProperty.create("light", AndonLight.class);
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);

    public AndonTowerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIGHT, AndonLight.OFF));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(LIGHT));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<AndonTowerBlockEntity> getBlockEntityClass() {
        return AndonTowerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AndonTowerBlockEntity> getBlockEntityType() {
        return IndLog.ANDON_TOWER_BE.get();
    }
}
