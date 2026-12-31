package com.more_recipes.even_more_recipes.logext.vault;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.LogExtLockBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Vault Lock: while it is powered nothing can be taken out of the vault (hoppers, chutes, Packagers, Stock Keepers, arms all
 * see an empty vault); inserting still works. Works on any vault, this mod's metal vaults and Create's own, and on
 * the whole multiblock. Any powered Lock locks the vault.
 */
public class VaultLockBlockEntity extends VaultExtBlockEntity {

    public VaultLockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean powered() {
        BlockState state = getBlockState();
        return state.hasProperty(LogExtLockBlock.POWERED) && state.getValue(LogExtLockBlock.POWERED);
    }

    @Override
    public boolean locks() {
        return powered();
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + (powered() ? "lock.locked" : "lock.open")));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + (powered() ? "lock.locked" : "lock.open")),
            powered() ? ChatFormatting.RED : ChatFormatting.GREEN));
    }
}
