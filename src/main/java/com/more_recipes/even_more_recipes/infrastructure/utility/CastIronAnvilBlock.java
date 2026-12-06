package com.more_recipes.even_more_recipes.infrastructure.utility;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;

/** An anvil that never cracks and costs one level less per repair (see {@link CastIronAnvilMenu}). */
public class CastIronAnvilBlock extends AnvilBlock {

    public static final MapCodec<CastIronAnvilBlock> CODEC = simpleCodec(CastIronAnvilBlock::new);
    private static final Component TITLE = Component.translatable("container.repair");

    public CastIronAnvilBlock(Properties properties) {
        super(properties);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public MapCodec<AnvilBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider(
            (id, inventory, player) -> new CastIronAnvilMenu(id, inventory, ContainerLevelAccess.create(level, pos)), TITLE);
    }
}
