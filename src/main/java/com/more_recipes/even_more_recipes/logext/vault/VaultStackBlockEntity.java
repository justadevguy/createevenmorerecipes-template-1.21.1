package com.more_recipes.even_more_recipes.logext.vault;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Vault Stack I / II / III: every slot of the vault holds {@code multiplier} times as many items (x2 / x4 / x8 of the item's
 * stack size, so 128 / 256 / 512 of a 64-stack). Items that do not stack stay single. Several Vault Stacks on one vault: the
 * best one counts. The work is in {@link LogExtVaultInv} (inserts) and {@link VaultInvIO} (saving counts past 99).
 */
public class VaultStackBlockEntity extends VaultExtBlockEntity {

    public static final int[] MULTIPLIERS = {2, 4, 8};

    private final int multiplier;

    public VaultStackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int multiplier) {
        super(type, pos, state);
        this.multiplier = multiplier;
    }

    @Override
    public int stackMultiplier() {
        return multiplier;
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + "stack.readout", multiplier));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "stack.goggles", multiplier), ChatFormatting.GREEN));
        net.minecraft.world.level.block.entity.BlockEntity vault = vault();
        if (vault instanceof com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity controller) {
            int best = VaultExt.of(controller).stackMultiplier();
            if (best > multiplier)
                tooltip.add(line(Component.translatable(KEY + "stack.beaten", best), ChatFormatting.DARK_GRAY));
        }
    }
}
